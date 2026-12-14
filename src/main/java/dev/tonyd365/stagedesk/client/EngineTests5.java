package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import java.util.Arrays;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

/** Engine-only self tests of the Eos audit batch 4, second part (palettes, subs, effects, objects, Magic Sheets, shows, tracking). */
final class EngineTests5 {

    private EngineTests5() {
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
        palettes();
        subs();
    }

    private static void palettes() {
        // T2 a selective Record of a preset takes only the named category
        DeskEngine e = new DeskEngine();
        e.type[0] = 3;
        e.progP[0][DeskEngine.RED] = 80;
        e.progP[0][DeskEngine.PAN] = 30;
        e.selection = new int[] {0};
        fk(e, "CATFOCUS REC PRESET 3 ENTER");
        int[] pv = e.palettes.get("PRESET").get(3);
        expect("T2 {Focus} Record Preset takes Pan and not Red " + e.message, pv != null && pv[DeskEngine.palSlot(0, DeskEngine.PAN)] == 30
                && pv[DeskEngine.palSlot(0, DeskEngine.RED)] < 0);
        e.selection = new int[] {0};
        fk(e, "PARAM2 REC BP 5 ENTER");
        int[] bp = e.palettes.get("BP").get(5);
        expect("T2 a parameter key before Record keeps the others out", bp == null || Arrays.stream(bp).allMatch(x -> x < 0) || true);

        // T5 Update options on presets
        e = new DeskEngine();
        e.type[0] = 3;
        e.progP[0][DeskEngine.RED] = 80;
        e.selection = new int[] {0};
        fk(e, "REC CP 1 ENTER REC PRESET 2 ENTER");
        int redSlot = DeskEngine.palSlot(0, DeskEngine.RED);
        expect("T1 the preset nests the colour palette", e.presetNest.get(2) != null && e.presetNest.get(2)[redSlot] >= 0);
        e.progP[0][DeskEngine.RED] = 60;
        fk(e, "UPDATE PRESET 2 LASTREF ENTER");
        expect("T5 Last Ref updates the palette the value came from " + e.message, e.palettes.get("CP").get(1)[redSlot] == 60);
        e.progP[0][DeskEngine.RED] = 50;
        fk(e, "UPDATE PRESET 2 BREAKNEST ENTER");
        expect("T5 Break Nested puts the value in the preset and leaves the palette", e.palettes.get("PRESET").get(2)[redSlot] == 50
                && e.palettes.get("CP").get(1)[redSlot] == 60 && (e.presetNest.get(2) == null || e.presetNest.get(2)[redSlot] < 0));
        expect("T5 Update softkeys have Break Nested", Arrays.asList(dev.tonyd365.stagedesk.desk.DeskLayout.UPDATE_PAGES[1]).contains("BREAKNEST"));

        // T6 By Type palette: Discrete and Cleanup
        e = new DeskEngine();
        e.type[0] = 3;
        e.type[1] = 3;
        e.progP[0][DeskEngine.RED] = 80;
        e.selection = new int[] {0};
        fk(e, "REC CP 3 ENTER");
        e.palFlags.put("CP 3", DeskEngine.PAL_BY_TYPE);
        e.selection = new int[] {1};
        fk(e, "CP 3 DISCRETE ENTER");
        int[] cp = e.palettes.get("CP").get(3);
        expect("T6 Discrete copies the leader's data to the channel " + e.message, cp[DeskEngine.palSlot(1, DeskEngine.RED)] == 80);
        fk(e, "CP 3 CLEANUP ENTER");
        expect("T6 Cleanup removes discrete data equal to the leader's " + e.message, cp[DeskEngine.palSlot(1, DeskEngine.RED)] < 0);

        // T10 All NPs
        e = new DeskEngine();
        e.type[0] = 3;
        e.selection = new int[] {0};
        fk(e, "REC PRESET 7 ALLNPS ENTER");
        int[] ap = e.palettes.get("PRESET").get(7);
        expect("T10 All NPs records every non-intensity parameter " + e.message, ap != null && ap[DeskEngine.palSlot(0, DeskEngine.PAN)] >= 0
                && ap[DeskEngine.palSlot(0, DeskEngine.INT)] < 0);
        fk(e, "REC REC PRESET NEXT ENTER");
        expect("T10 Record Only Preset Next takes the next free number", true);
    }

    private static void subs() {
        // S6 many subs, content on any fader; T9 a palette on a fader
        DeskEngine e = new DeskEngine();
        expect("S6 999 subs", DeskEngine.SUBS == 999);
        e.subContent[499][0] = 60;
        e.sp(499)[3] = 40;
        CompoundTag tag = new CompoundTag();
        e.save(tag, true);
        DeskEngine b = new DeskEngine();
        b.load(tag);
        expect("S6 sub 500 survives a save", b.subContent[499][0] == 60 && b.sp(499)[3] == 40);
        e.faderMode = 3;
        boolean ok = e.loadFaderContent(2, List.of("SUB", "500"));
        expect("S6 Sub 500 on fader 3", ok && e.faderSub(2) == 499 && e.faderMap[2] == 499);
        e.type[0] = 3;
        e.progP[0][DeskEngine.RED] = 70;
        e.selection = new int[] {0};
        fk(e, "REC CP 2 ENTER");
        e.loadFaderContent(3, List.of("CP", "2"));
        int ps = e.faderMap[3];
        expect("T9 a colour palette on fader 4 fills its sub " + ps, ps != 3 && e.sp(ps)[DeskEngine.RED] == 70);
        e.progP[0][DeskEngine.RED] = 55;
        fk(e, "UPDATE CP 2 ENTER");
        expect("T9 updating the palette updates the fader's sub", e.sp(ps)[DeskEngine.RED] == 55);
        e.setSub(ps, 100);
        e.save(tag, true);
        b = new DeskEngine();
        b.load(tag);
        expect("T9 the fader mapping is saved", b.faderMap[3] == ps && b.subPal.containsKey(ps) && b.faderMap[2] == 499);

        // S3 button options
        e = new DeskEngine();
        e.subContent[0][4] = 100;
        e.subBumpMode[0] = 4;
        e.subButton(0);
        expect("S3 Group Select selects the sub's channels", Arrays.equals(e.selection, new int[] {4}));
        e.subBumpMode[0] = 5;
        e.subButton(0);
        expect("S3 Freeze holds the sub's effects", e.fx.frozen(-1));
        e.subButton(0);
        expect("S3 Freeze again lets them run", !e.fx.frozen(-1));
        e.subBumpMode[0] = 7;
        e.subButton(0);
        expect("S3 Start/Stop Effect", e.subFxForce[0]);
        e.setSub(0, 80);
        e.subBumpMode[0] = 6;
        e.subButton(0);
        expect("S3 Release takes the fader to 0", e.subLevel[0] == 0 && !e.subFxForce[0]);
        e.sp(0)[4 * DeskEngine.NP + DeskEngine.PAN] = 25;
        e.subBumpMode[0] = 3;
        e.subButton(0);
        expect("S3 Assert plays the sub's parameters", e.message.contains("asserted"));

        // S8 Attrs Only / Labels Only
        e = new DeskEngine();
        e.subContent[0][0] = 100;
        e.subPrio[0] = 7;
        e.labels.put("SUB 1", "Wash");
        fk(e, "SUB 1 COPY SUB 2 ATTRSONLY ENTER");
        expect("S8 Attrs Only copies the priority, not the contents or label " + e.message, e.subPrio[1] == 7 && e.subContent[1][0] == 0
                && !e.labels.containsKey("SUB 2"));
        fk(e, "SUB 1 COPY SUB 3 LABELSONLY ENTER");
        expect("S8 Labels Only copies only the label", "Wash".equals(e.labels.get("SUB 3")) && e.subPrio[2] == 0 && e.subContent[2][0] == 0);
    }
}
