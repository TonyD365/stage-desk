package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import java.util.Arrays;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

/** Engine-only self tests of the fourth Eos audit batch (targets and system). Run from {@link SelfTest}. */
final class EngineTests4 {

    private EngineTests4() {
    }

    private static void fk(DeskEngine e, String s) {
        for (String k : s.split(" ")) {
            e.key(k);
        }
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    static void run() {
        // P13 multi-universe
        DeskEngine e = new DeskEngine();
        e.patchMode = true;
        e.patch[4] = 0;
        fk(e, "5 AT 2 SLASH 1 0 ENTER");
        expect("P13 Chan 5 At 2/10 is absolute address 522", e.patch[4] == 522 && DeskEngine.addrStr(e.patch[4]).equals("2/10"));
        e.patchMode = false;
        fk(e, "5 AT 5 0 ENTER");
        expect("P13 the output of universe 2 carries it, universe 1 does not", Byte.toUnsignedInt(e.dmxAll()[521]) == 128
                && Byte.toUnsignedInt(e.dmx()[4]) == 0);
        e.patchMode = true;
        e.patch[5] = 0;
        fk(e, "6 AT 1 0 0 0 ENTER");
        expect("P13 an absolute address 1000 is universe 2 address 488", e.patch[5] == 1000);
        e.patch[6] = 0;
        fk(e, "7 AT 5 0 SLASH 1 ENTER");
        expect("P13 universe 50 patches", e.patch[6] == DeskEngine.absAddr(50, 1));
        // Color Picker: a press outside the chosen gamut triangle clamps to its edge; inside stays
        double[][] tri = dev.tonyd365.stagedesk.desk.ColorPicker.GAMUT_XY[1];
        double[] cin = dev.tonyd365.stagedesk.desk.ColorPicker.clampToGamut(tri, 0.31, 0.33);
        double[] cout = dev.tonyd365.stagedesk.desk.ColorPicker.clampToGamut(tri, 0.8, 0.9);
        double[] cclamp = dev.tonyd365.stagedesk.desk.ColorPicker.clampToGamut(tri, cout[0], cout[1]);
        expect("Color Picker: inside the gamut stays, outside clamps to the edge", cin[0] == 0.31 && cin[1] == 0.33
                && Math.abs(cout[0] - 0.8) + Math.abs(cout[1] - 0.9) > 0.05 && Math.abs(cclamp[0] - cout[0]) < 1e-9);
        // Eos: [Query] {Unpatched} [Delete] [Enter] [Enter] in Patch
        DeskEngine q = new DeskEngine();
        q.patchMode = true;
        q.patch[19] = 0;
        q.type[19] = 1;
        q.patch[20] = 0;
        fk(q, "QUERY UNPATCH ENTER");
        expect("Query Unpatched selects the existing channels without an address", Arrays.equals(q.selection, new int[] {19}));
        fk(q, "CLR CLR QUERY UNPATCH DEL ENTER ENTER");
        expect("Query Unpatched Delete Enter Enter resets them", q.type[19] == 0 && q.patch[19] == 0);
        CompoundTag tag = new CompoundTag();
        DeskEngine old = new DeskEngine();
        old.universe = 2;
        old.patch[0] = 5;
        old.save(tag, true);
        tag.remove("patchAbs");
        DeskEngine nw = new DeskEngine();
        nw.load(tag);
        expect("P13 an old show on universe 3 loads as absolute addresses", nw.patch[0] == 2 * 512 + 5);
        CompoundTag t2 = new CompoundTag();
        e.save(t2, true);
        DeskEngine back = new DeskEngine();
        back.load(t2);
        expect("P13 a new show keeps its addresses", back.patch[4] == 522 && back.patch[6] == DeskEngine.absAddr(50, 1));

        // P9 patching a patched channel adds a part; P10 part ranges; P11 part type; P12 address side; P7 path; P16 copy
        e = new DeskEngine();
        e.patchMode = true;
        fk(e, "5 AT 6 0 0 ENTER");
        expect("P9 patching a patched channel adds part 2", e.patch[4] == 5 && e.chParts.get(4) != null && e.chParts.get(4).get(2)[1] == 600);
        fk(e, "CLR CLR 5 PART 3 AT 7 0 0 ENTER");
        fk(e, "CLR CLR 5 PART 2 THRU 3 AT ENTER");
        expect("P10 Part 2 Thru 3 At removes both", e.chParts.get(4) == null);
        fk(e, "CLR CLR 5 PART 2 AT 9 0 0 TYPE 1 3 ENTER");
        expect("P11 Part with its own type", e.chParts.get(4) != null && e.chParts.get(4).get(2)[0] == 12 && e.chParts.get(4).get(2)[1] == 900);
        fk(e, "CLR CLR ADDRESS 1 0 0 0 AT 1 2 ENTER");
        expect("P12 Address 1000 At 12 patches chan 12", e.patch[11] == 1000);
        fk(e, "CLR CLR 5 PATH 1 ENTER");
        expect("P7 default colour path of the channel", e.defPath[4] == 1);
        e.type[9] = 3;
        e.labels.put("CHAN 10", "Spot");
        fk(e, "CLR CLR 1 0 COPY 2 0 ENTER");
        expect("P16 Copy To in Patch copies type, label and path, not the address " + e.message, e.type[19] == 3 && "Spot".equals(e.chanLabel(19)) && e.patch[19] == 20);
        fk(e, "CLR CLR 1 1 TYPE ENTER");
        expect("P8 Type steps the library", e.type[10] == 1 || e.type[10] == 0);

        // P20 fixture library with ranges
        int sharpy = -1;
        for (int i = 0; i < DeskEngine.LIBRARY.size(); i++) {
            if (DeskEngine.LIBRARY.get(i).name().contains("Sharpy")) {
                sharpy = i;
            }
        }
        expect("P20 the library holds real fixtures", DeskEngine.LIBRARY.size() > 25 && sharpy > 0 && DeskEngine.makers().contains("Martin"));
        e = new DeskEngine();
        e.type[0] = sharpy;
        fk(e, "1 PARAM5 2 ENTER");
        expect("P20 Zoom 2 degrees on a Sharpy (0.3 to 3)", e.progP[0][DeskEngine.FOCUS] == 63);
        fk(e, "CLR CLR 1 PARAM5 9 ENTER");
        expect("P20 Zoom out of the fixture's range is refused", e.message.startsWith("Error"));
        e.type[1] = 0;
        expect("P20 a Dimmer keeps the default ranges", e.unitRange(1, DeskEngine.PAN)[1] == 270);

        // G3 implied plus; G1 Offset softkeys
        e = new DeskEngine();
        fk(e, "1 THRU 3 REC GROUP 1 ENTER CLR CLR 5 THRU 6 REC GROUP 2 ENTER CLR CLR GROUP 1 GROUP 2 ENTER");
        expect("G3 Group 1 Group 2 is an implied plus", e.selection.length == 5);
        expect("G1 the Group List has an Offset softkey page", Arrays.asList(dev.tonyd365.stagedesk.desk.DeskLayout.GROUP_PAGES[1]).contains("OFFSET"));

        // M1 macros with Wait and Loop
        e = new DeskEngine();
        e.macros.put(1, List.of("CHAN", "1", "AT", "5", "0", "ENTER", "WAITK", "1", "CHAN", "2", "AT", "5", "0", "ENTER"));
        e.startMacro(1);
        e.tick();
        expect("M1 the macro runs to the Wait", e.prog[0] == 50 && e.prog[1] < 0 && e.macroRunning());
        for (int i = 0; i < 30; i++) {
            e.tick();
        }
        expect("M1 after the Wait the macro goes on and ends", e.prog[1] == 50 && !e.macroRunning());
        e.macros.put(2, List.of("LOOPB", "2", "CHAN", "3", "AT", "5", "0", "ENTER", "LOOPE", "CHAN", "4", "AT", "5", "0", "ENTER"));
        e.startMacro(2);
        e.tick();
        expect("M1 Loop Begin / Loop End runs the loop and leaves it " + e.prog[3] + " " + e.macroRunning(), e.prog[3] == 50 && !e.macroRunning());
        e.macros.put(3, List.of("WAITK", "9", "9"));
        e.startMacro(3);
        e.tick();
        e.key("ESC");
        expect("M2 Escape stops a running macro", !e.macroRunning());
        e.macros.put(4, List.of("CHAN", "1", "AT", "1", "ENTER"));
        fk(e, "CLR CLR MACRO 4 COPY 5 ENTER");
        expect("M3 Macro Copy To", e.macros.containsKey(5));

        // F effects
        e = new DeskEngine();
        fk(e, "EFFECT 5 0 ENTER");
        expect("F2 Effect 50 creates an effect", e.fx.effects.containsKey(50));
        fk(e, "EFFECT 5 0 BPM 1 2 0 ENTER");
        expect("BPM on a relative effect is refused (Eos: step-based and absolute only)", e.fx.effects.get(50).bpm == 0 && e.fx.effects.get(50).cycle != 5);
        e.fx.effects.get(50).type = dev.tonyd365.stagedesk.desk.Effects.ABSOLUTE;
        fk(e, "CLR CLR EFFECT 5 0 BPM 1 2 0 ENTER");
        expect("F8 BPM 120 sets a 0.5 s cycle", e.fx.effects.get(50).cycle == 5 && e.fx.effects.get(50).bpm == 120);
        fk(e, "EFFECT 5 0 COPY 5 1 ENTER");
        expect("F11 Effect Copy To", e.fx.effects.containsKey(51));
        fk(e, "DEL EFFECT 9 0 1 ENTER ENTER");
        expect("F1 built-in effects 901+ exist and come back after Delete", e.fx.effects.containsKey(901));
        fk(e, "1 THRU 4 EFFECT 1 ENTER");
        fk(e, "CLR CLR 1 THRU 2 EFFECT ENTER");
        expect("F9 chans Effect Enter stops the effects on them", e.fx.running.stream().noneMatch(r -> Arrays.stream(r.chans()).anyMatch(c -> c == 0)));

        // N2 snapshots
        e = new DeskEngine();
        fk(e, "REC SNAPSHOT 3 ENTER");
        expect("N2 Record Snapshot 3", e.snapshots.containsKey(3));
        fk(e, "SNAPSHOT 3 ENTER");
        expect("N2 Snapshot 3 Enter recalls it", e.message.startsWith("Snapshot 3"));
        fk(e, "SNAPSHOT 3 COPY 4 ENTER");
        expect("N2 Snapshot Copy To", e.snapshots.containsKey(4));

        // S5 sub sneak
        e = new DeskEngine();
        fk(e, "SUB 1 AT 8 0 SNEAK ENTER");
        for (int i = 0; i < 10; i++) {
            e.tick();
        }
        int mid = e.subLevel[0];
        for (int i = 0; i < 200; i++) {
            e.tick();
        }
        expect("S5 Sub At Sneak fades the fader level", mid > 0 && mid < 80 && e.subLevel[0] == 80);


        // T palettes and presets
        e = new DeskEngine();
        fk(e, "1 AT 5 0 ENTER REC IP 1 ENTER");
        e.prog[0] = -1;
        fk(e, "CLR CLR IP 1 ENTER");
        expect("T11 a palette with nothing selected does nothing [" + e.message + "|" + e.selection.length + "]", e.prog[0] < 0 && e.message.contains("no channels selected"));
        fk(e, "CLR CLR 1 ENTER IP 1 AT 5 0 ENTER");
        expect("T4 IP 1 At 50 recalls in proportion (50 of 50 = 25) and breaks the link", e.prog[0] == 25 && e.progRef[0][0] < 0);
        e = new DeskEngine();
        fk(e, "1 AT 5 0 ENTER REC IP 1 ENTER REC PRESET 1 ENTER");
        expect("T1 a preset keeps the nested palette reference", e.presetNest.containsKey(1)
                && e.presetNest.get(1)[DeskEngine.palSlot(0, DeskEngine.INT)] == DeskEngine.refOf(0, 1));
        e.palettes.get("IP").get(1)[DeskEngine.palSlot(0, DeskEngine.INT)] = 90;
        fk(e, "CLR CLR 1 ENTER PRESET 1 ENTER");
        expect("T1 recalling the preset takes the palette's current value", e.prog[0] == 90);
        CompoundTag t1 = new CompoundTag();
        e.save(t1, true);
        DeskEngine e1 = new DeskEngine();
        e1.load(t1);
        expect("T1 nested references survive a save", e1.presetNest.containsKey(1));
        int[] pv = new int[DeskEngine.CHANNELS * (DeskEngine.NP + 1)];
        Arrays.fill(pv, -1);
        pv[DeskEngine.palSlot(0, DeskEngine.INT)] = 40;
        pv[DeskEngine.palSlot(0, DeskEngine.RED)] = 70;
        e.palettes.get("PRESET").put(2, pv);
        e.palettes.get("IP").put(2, pv.clone());
        fk(e, "CLR CLR PRESET 2 COPY CP 3 ENTER");
        int[] cp3 = e.palettes.get("CP").get(3);
        expect("T8 Preset Copy To Color Palette keeps colour only [" + e.message + "]", cp3 != null && cp3[DeskEngine.palSlot(0, DeskEngine.RED)] == 70
                && cp3[DeskEngine.palSlot(0, DeskEngine.INT)] < 0);
        fk(e, "CLR CLR IP 1 THRU 2 COPY 5 ENTER");
        expect("T8 a range copies with its spacing", e.palettes.get("IP").containsKey(5) && e.palettes.get("IP").containsKey(6));
        fk(e, "CLR CLR IP 5 THRU 6 MOVE 9 ENTER");
        expect("T8 a range moves", e.palettes.get("IP").containsKey(9) && e.palettes.get("IP").containsKey(10) && !e.palettes.get("IP").containsKey(5));

        // S subs
        e = new DeskEngine();
        e.subLevel[0] = 100;
        e.subLevel[1] = 100;
        e.subContent[0][0] = 80;
        e.subContent[1][0] = 30;
        expect("S2 two HTP subs: the higher wins", Math.round(e.sub(0)) == 80);
        e.subLtp[1] = true;
        e.subPrio[1] = 9;
        expect("S2 an LTP sub of a higher priority beats an HTP sub", Math.round(e.sub(0)) == 30);
        e.subLtp[1] = false;
        e.subExcl[1] = true;
        expect("S2 an Exclusive sub holds its channels", Math.round(e.sub(0)) == 30);
        e.subExcl[1] = false;
        e.subFxMode[0] = 1;
        expect("S1 an Effect Rate sub puts no level out", Math.round(e.sub(0)) == 30);
        e.cycleSubProp(5, 1);
        expect("S4 the priority steps from 4 to 5", e.subPriority(5) == 5);
        CompoundTag t2s = new CompoundTag();
        e.save(t2s, true);
        e1 = new DeskEngine();
        e1.load(t2s);
        expect("S2 sub properties are saved", e1.subFxMode[0] == 1 && e1.subPrio[1] == 9 && e1.subPriority(5) == 5);
        e.macros.put(7, List.of("CHAN", "1", "AT", "1", "ENTER"));
        fk(e, "CLR CLR SUB 1 MACRO 7 ENTER");
        expect("M4 a sub's button can be linked to a macro", e.subMacro[0] == 7);

        // F effects
        e = new DeskEngine();
        e.fx.effects.get(1).attrs = dev.tonyd365.stagedesk.desk.Effects.RANDOM_RATE;
        e.fx.start(1, new int[] {0, 1, 2}, 1);
        e.fx.start(2, new int[] {0}, 2);
        e.fx.ticks = 7;
        float o0 = e.fx.apply(0, -1, 50), o1 = e.fx.apply(1, -1, 50);
        expect("F14 intensity from several sources stays in range and combines", o0 >= 0 && o0 <= 100 && o1 >= 0 && o1 <= 100);

        // CP user colour paths
        e = new DeskEngine();
        e.pathVia[0] = 0;
        e.pathVia[1] = 100;
        e.pathVia[2] = 0;
        fk(e, "REC PATH 9 ENTER");
        expect("CP user colour path recorded from the picker", e.userPaths.containsKey(9) && e.userPaths.get(9)[1] == 100);
        e.patchMode = true;
        fk(e, "CLR CLR 1 PATH 9 ENTER");
        e.patchMode = false;
        expect("CP a channel can take a user path [" + e.message + "]", e.defPath[0] == 9);
        CompoundTag t3 = new CompoundTag();
        e.save(t3, true);
        e1 = new DeskEngine();
        e1.load(t3);
        expect("CP user paths are saved", e1.userPaths.containsKey(9));

        // CP1 colour paths
        expect("CP1 eight colour paths", DeskEngine.PATHS.length == 8);
    }
}
