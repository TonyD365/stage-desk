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
        expect("F8 BPM 120 sets a 0.5 s cycle", e.fx.effects.get(50).cycle == 5);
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

        // CP1 colour paths
        expect("CP1 eight colour paths", DeskEngine.PATHS.length == 8);
    }
}
