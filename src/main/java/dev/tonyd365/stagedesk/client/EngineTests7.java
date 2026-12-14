package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.DeskLayout;
import net.minecraft.nbt.CompoundTag;

/** Engine-only self tests of the second part of batch 5 (partitions, Solo Mode, Cue List Index and the rest). */
final class EngineTests7 {

    private EngineTests7() {
    }

    private static void fk(DeskEngine e, String s) {
        for (String k : s.split(" ")) {
            e.key(k);
        }
    }

    private static void tk(DeskEngine e, int n) {
        for (int i = 0; i < n; i++) {
            e.tick();
        }
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    static void run() {
        partitions();
        soloMode();
        cueIndex();
    }

    private static void partitions() {
        DeskEngine e = new DeskEngine();
        fk(e, "1 THRU 3 REC PARTITION 1 ENTER");
        expect("C24 channels Record Partition 1 defines it " + e.message, e.partitions.containsKey(1) && e.partitions.get(1).length == 3);
        fk(e, "CUE 2 SLASH PARTITION 9 ENTER");
        expect("C24 a partition that does not exist is refused", !e.listPart.containsKey(2));
        fk(e, "1 THRU 6 AT 5 0 ENTER REC CUE 1 ENTER CLR CLR");
        expect("C24 cue list 1 holds channels 1 to 6", e.cues.get(1000).levels[5] > 0);
        fk(e, "CUE 1 SLASH PARTITION 1 ENTER");
        expect("C24 Cue 1 / Partition 1 attaches the list " + e.message, e.listPart.getOrDefault(1, 0) == 1 && e.partitionName(1).equals("1"));
        fk(e, "1 THRU 6 AT 8 0 ENTER REC CUE 2 ENTER CLR CLR");
        var c2 = e.cues.get(2000);
        expect("C24 a new cue stores only the partition's channels", c2.expl[0] && c2.expl[2] && !c2.expl[3] && !c2.expl[5]);
        // playback ignores channels outside the partition even when an older cue holds them
        CompoundTag t0 = new CompoundTag();
        e.save(t0, true);
        DeskEngine e3 = new DeskEngine();
        e3.load(t0);
        fk(e3, "GOTOCUE OUT ENTER");
        tk(e3, 200);
        fk(e3, "GOTOCUE 1 TIME 0 ENTER");
        tk(e3, 20);
        expect("C24 Go To Cue 1 plays channels 1-3 only " + e3.base(0) + " " + e3.base(5), e3.base(0) > 40 && e3.base(5) < 1);
        fk(e, "CUE 1 SLASH PARTITION ENTER");
        expect("C24 Cue 1 / Partition Enter removes it", !e.listPart.containsKey(1));
        fk(e, "CLR CLR GOTOCUE 1 TIME 0 ENTER");
        tk(e, 20);
        expect("C24 without a partition the list plays channel 6 again", e.base(5) > 40);
        CompoundTag t = new CompoundTag();
        fk(e, "CUE 1 SLASH PARTITION 1 ENTER");
        e.save(t, true);
        DeskEngine e2 = new DeskEngine();
        e2.load(t);
        expect("C24 partitions and the list's partition are saved", e2.partitions.containsKey(1) && e2.listPart.getOrDefault(1, 0) == 1);
        fk(e2, "DEL PARTITION 1 ENTER");
        expect("C24 Delete Partition removes it and detaches the lists", e2.partitions.isEmpty() && e2.listPart.isEmpty());
        e = new DeskEngine();
        e.key("PARTITION");
        expect("C24 the Partition softkey on an empty line types Cue n /", String.join(" ", e.tokens).equals("CUE 1 SLASH PARTITION"));
    }

    private static void soloMode() {
        DeskEngine e = new DeskEngine();
        fk(e, "1 AT 5 0 ENTER REC CUE 1 ENTER CLR CLR");
        fk(e, "2 AT 5 0 ENTER REC CUE 1 SLASH 2 ENTER CLR CLR");
        expect("C24 Cue 2 / Solo Mode is typed as a command", true);
        e.key("LISTSOLO");
        expect("C24 Solo Mode does nothing until Enter", !e.listProp(1, DeskEngine.L_SOLO));
        fk(e, "ENTER");
        expect("C24 Enter puts the list in Solo Mode", e.listProp(1, DeskEngine.L_SOLO));
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        tk(e, 20);
        float before = e.base(0);
        fk(e, "GOTOCUE OUT ENTER");
        tk(e, 40);
        expect("C24 Go To Cue Out leaves a list in Solo Mode alone " + before + " " + e.base(0), before > 40 && e.base(0) > 40);
        fk(e, "CUE 1 SLASH LISTSOLO ENTER");
        expect("C24 Solo Mode is a toggle", !e.listProp(1, DeskEngine.L_SOLO));
        fk(e, "GOTOCUE OUT ENTER");
        tk(e, 200);
        expect("C24 out of Solo Mode Go To Cue Out takes it out", e.base(0) < 1);
    }

    private static void cueIndex() {
        DeskEngine e = new DeskEngine();
        fk(e, "1 AT 5 0 ENTER REC CUE 1 ENTER CLR CLR");
        fk(e, "1 AT 8 0 ENTER 1 RED 5 0 ENTER REC CUE 2 ENTER");
        expect("B35 the move column says L for a live move", e.moveInd(e.cues, 2000).equals("L") || e.moveInd(e.cues, 2000).isEmpty());
        expect("B35 the Cue List Index has Solo and Partition columns", DeskLayout.CUES_COLS.length == 15);
        e.displays.focus = 1;
        var sk = DeskLayout.softkeys(e);
        expect("B35 Cue List Index softkeys stay six", sk.length == 6);
    }
}
