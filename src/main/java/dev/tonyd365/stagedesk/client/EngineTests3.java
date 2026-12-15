package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import java.util.Arrays;

/** Engine-only self tests of the third Eos audit batch (manual control). Run from {@link SelfTest}. */
final class EngineTests3 {

    private EngineTests3() {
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
        DeskEngine e = new DeskEngine();
        fk(e, "1 THRU 1 2 OFFSET 4 SLASH 4 ENTER");
        expect("Offset 4 / 4: every 4th starting at the 4th", Arrays.equals(e.selection, new int[] {3, 7, 11}));
        fk(e, "CLR CLR 1 THRU 1 0 OFFSET 3 ENTER");
        expect("Offset 3: every 3rd from the first", Arrays.equals(e.selection, new int[] {0, 3, 6, 9}));

        e = new DeskEngine();
        fk(e, "1 AT 5 ENTER");
        fk(e, "2 AT 6 ENTER");
        fk(e, "3 AT 7 ENTER");
        fk(e, "REPOST");
        String l1 = e.commandLine();
        fk(e, "REPOST");
        String l2 = e.commandLine();
        fk(e, "REPOST");
        expect("Shift+Enter loops the last command lines", !l1.equals(l2) && e.commandLine().length() > 0);

        e = new DeskEngine();
        fk(e, "1 AT 5 0 ENTER 3 AT 5 0 ENTER 5 AT 5 0 ENTER");
        fk(e, "CLR CLR 1 PARK ENTER");
        boolean one = e.parked[0] >= 0 && e.parked[1] < 0;
        fk(e, "CLR CLR 1 THRU 3 PARK ENTER");
        expect("Park on a mixed list unparks all, not a swap", one && e.parked[0] < 0 && e.parked[1] < 0 && e.parked[2] < 0);

        e = new DeskEngine();
        e.flexi = 2; // Manual Channels
        fk(e, "2 AT 5 0 ENTER 4 AT 5 0 ENTER CLR CLR 1 THRU 5 ENTER");
        expect("Thru follows the flexi state (Manual)", Arrays.equals(e.selection, new int[] {0, 1, 3, 4}));
        fk(e, "CLR CLR 1 THRU THRU 5 ENTER");
        expect("Thru Thru ignores it", e.selection.length == 5);

        e = new DeskEngine();
        fk(e, "1 PARAM2 5 0 ENTER");
        expect("a parameter without At does not complain about At", !e.message.startsWith("Error"));
        expect("Displays browser rows scroll with the wheel (list scrolls, scroll bar needs it)",
                dev.tonyd365.stagedesk.client.DeskHud.scrollable(new dev.tonyd365.stagedesk.desk.DeskLayout.Hit("dopen", 1, null, 0)));

        // per-parameter Capture / Null / Park / Make Manual (Eos: 1 Focus Capture, 8 Focus Make Null, 2 Pan Park)
        e = new DeskEngine();
        fk(e, "1 CATFOCUS CAPTURE ENTER");
        expect("Focus Capture holds the focus parameters only", e.capP[0] != 0 && !e.captured[0] && e.capturedP(0, DeskEngine.PAN)
                && !e.capturedP(0, DeskEngine.INT));
        fk(e, "CLR CLR 1 CATFOCUS CAPTURE ENTER");
        expect("Focus Capture again releases", e.capP[0] == 0);
        fk(e, "2 CATCOLOR MAKENULL ENTER");
        expect("Color Make Null is per parameter", e.nullP[1] != 0 && !e.nulled[1]);
        fk(e, "CLR CLR 3 PARAM0 PARK ENTER");
        expect("one parameter Park", e.parkP[2] == 1 << (DeskEngine.PAN + 1) || !e.hasParam(2, DeskEngine.PAN));
        fk(e, "CLR CLR PARK ENTER ENTER");
        expect("Park Enter unparks parameters too", e.parkP[2] == 0);

        e = new DeskEngine();
        fk(e, "1 THRU 2 0 OFFSET EVEN PLUS 6 0 THRU 8 0 OFFSET 3 ENTER");
        expect("Offset per sub-list", Arrays.equals(e.selection, new int[] {1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 59, 62, 65, 68, 71, 74, 77}));
        e = new DeskEngine();
        fk(e, "CLR CLR 1 AT 5 0 ENTER 2 AT 5 0 ENTER 1 REMDIM ENTER");
        boolean on = e.remDim;
        fk(e, "NEXT");
        expect("Next keeps Rem Dim", on && e.remDim);
        fk(e, "1");
        expect("another key ends Rem Dim", !e.remDim);

        // masks saved with the show
        e = new DeskEngine();
        fk(e, "1 CATFOCUS CAPTURE ENTER CLR CLR 2 CATCOLOR MAKENULL ENTER");
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        e.save(tag, true);
        DeskEngine e2 = new DeskEngine();
        e2.load(tag);
        expect("Per-parameter Capture / Null masks are saved and loaded", e2.capP[0] == e.capP[0] && e2.nullP[1] == e.nullP[1] && e2.capP[0] != 0);
        net.minecraft.nbt.CompoundTag old = new net.minecraft.nbt.CompoundTag();
        old.merge(tag);
        old.remove("capP");
        old.remove("nullP");
        e2 = new DeskEngine();
        e2.load(old);
        expect("A show without the masks loads", e2.capP[0] == 0);

        // units
        expect("Pan unit range -270..270 (0 deg is the middle)", DeskEngine.unitToPct(DeskEngine.PAN, 0) == 50 && DeskEngine.unitToPct(DeskEngine.PAN, -270) == 0);
        expect("Tilt degrees", Math.round(DeskEngine.pctToUnit(DeskEngine.TILT, 100)) == 135);

        // Select Manual forms
        e = new DeskEngine();
        fk(e, "1 AT 5 0 ENTER 2 AT 5 0 ENTER 3 AT 5 0 ENTER 1 THRU 3 SELMAN ENTER");
        expect("1 Thru 3 Select Manual", e.selection.length == 3);
        fk(e, "MINUS 2 SELMAN");
        expect("- Select Manual takes the manual channels out", e.selection.length == 0 || e.selection.length < 3);
        fk(e, "CLR CLR SELMAN");
        e.key("SHIFT");
        e.key("SELACT");
        expect("Shift+Select Active works", e.selection.length >= 0 && e.message.startsWith("Select Active"));

        // Query by Sub / Park, Recall From Park
        e = new DeskEngine();
        fk(e, "4 AT 5 0 ENTER 4 PARK ENTER CLR CLR QUERY PARK ENTER");
        expect("Query Park selects the parked channels", Arrays.equals(e.selection, new int[] {3}));
        fk(e, "CLR CLR 4 AT OUT ENTER CLR CLR RECALL PARK ENTER");
        expect("Recall From Park with no channels takes the parked ones", e.prog[3] == 50);

        // Chan Check
        e = new DeskEngine();
        fk(e, "1 AT 7 0 CHCHECK ENTER");
        expect("Chan Check lights the channel", e.checkMode() == 1 && e.prog[0] == 70);
        fk(e, "NEXT");
        expect("Next steps Chan Check", e.prog[0] < 0 && e.prog[1] == 70);
        fk(e, "CLR");
        expect("Another key ends Chan Check", e.checkMode() == 0 && e.prog[1] < 0);
        fk(e, "ADDRESS 5 AT FULL CHECK ENTER");
        expect("Address Check", e.checkMode() == 2 && e.addrLive.containsKey(5));
        fk(e, "NEXT");
        expect("Address Check steps", e.addrLive.containsKey(6) && !e.addrLive.containsKey(5));
        fk(e, "CLR");

        // search
        e = new DeskEngine();
        e.key("SHIFT");
        e.key("ABOUT");
        expect("Shift+About opens command line search", e.searchOn);
        fk(e, "ENTER");

        // Offset sub-groups
        e = new DeskEngine();
        fk(e, "1 THRU 6 OFFSET CHPERGRP 2 INTERLEAVE ENTER");
        expect("Offset Chan Per Group 2 Interleave (Eos p.509: 3 sets spread through the list)", Arrays.equals(e.selection, new int[] {0, 3, 1, 4, 2, 5}));
        fk(e, "CLR CLR 1 THRU 1 2 OFFSET CHPERGRP 4 INTERLEAVE ENTER");
        expect("Eos p.509 example: 1 Thru 12 Chan Per Group 4 Interleave = (1,4,7,10)(2,5,8,11)(3,6,9,12)", Arrays.equals(e.selection, new int[] {0, 3, 6, 9, 1, 4, 7, 10, 2, 5, 8, 11}));
        fk(e, "CLR CLR 1 THRU 1 2 OFFSET CHPERGRP 3 JUMP 1 ENTER");
        expect("Eos p.509 example: Chan Per Group 3 Jump 1 = 1-3, 5-7, 9-11", Arrays.equals(e.selection, new int[] {0, 1, 2, 4, 5, 6, 8, 9, 10}));
        fk(e, "CLR CLR 1 THRU 1 0 OFFSET 2 PLUS 2 0 THRU 3 0 OFFSET JUMP 1 ENTER");
        expect("Eos p.510 example: Offset 2 + 20 Thru 30 Offset Jump 1 = 1,3,5,7,9 and 20,22..30", Arrays.equals(e.selection, new int[] {0, 2, 4, 6, 8, 19, 21, 23, 25, 27, 29}));
        fk(e, "CLR CLR 1 THRU 8 OFFSET MIRROROUT ENTER");
        expect("Eos p.509 example: Mirror Out = (4,5)(3,6)(2,7)(1,8)", Arrays.equals(e.selection, new int[] {3, 4, 2, 5, 1, 6, 0, 7}));
        expect("softkeys: no Univ / B.O. / Stop FX in the fixed set", java.util.Arrays.stream(dev.tonyd365.stagedesk.desk.DeskLayout.SOFT_PAGES)
                .flatMap(java.util.Arrays::stream).noneMatch(x -> x.equals("UNIV-") || x.equals("BO") || x.equals("STOPFX")));

        // About modifiers
        e = new DeskEngine();
        fk(e, "1 ABOUT PARK");
        expect("About + Park shows the Park view", e.aboutMode.equals("PARK") && e.aboutModeLines(0).size() > 0);
        fk(e, "PARK");
        expect("Double tap latches", e.aboutMode.equals("PARK"));
        fk(e, "CLR");
        expect("A latched About mode stays", e.aboutMode.equals("PARK"));
        fk(e, "1 ABOUT LIVE");
        expect("Another modifier changes the view", e.aboutMode.equals("LIVE"));

        // Offset groups: Reorder, Mirror
        e = new DeskEngine();
        fk(e, "1 THRU 6 OFFSET CHPERGRP 2 REORDER ENTER");
        expect("Offset Reorder: numeric order (Eos p.509)", Arrays.equals(e.selection, new int[] {0, 1, 2, 3, 4, 5}));
        fk(e, "CLR CLR 1 THRU 6 OFFSET CHPERGRP 2 MIRRORIN ENTER");
        expect("Offset Mirror In pairs the groups", Arrays.equals(e.selection, new int[] {0, 1, 4, 5, 2, 3}));

        // Query conditions
        e = new DeskEngine();
        fk(e, "1 AT 8 0 ENTER 2 AT 3 0 ENTER 3 AT 5 0 ENTER CLR CLR 1 THRU 3 QUERY LESS 5 0 ENTER");
        expect("Query Less Than 50 includes equal to (Eos)", Arrays.equals(e.selection, new int[] {1, 2}));
        fk(e, "CLR CLR 1 THRU 3 QUERY GREATER 5 0 ENTER");
        expect("Query Greater Than 50 includes equal to (Eos)", Arrays.equals(e.selection, new int[] {0, 2}));
        fk(e, "CLR CLR 1 THRU 3 QUERY GREATER 4 0 ENTER");
        expect("Query Greater Than 40", Arrays.equals(e.selection, new int[] {0, 2}));
        fk(e, "CLR CLR 1 THRU 3 QUERY LESS 4 0 OR GREATER 7 0 ENTER");
        expect("Query ... Or ...", Arrays.equals(e.selection, new int[] {0, 1}));
        fk(e, "CLR CLR 1 THRU 3 QUERY ISNTIN FULL ENTER");
        final DeskEngine ef = e;
        expect("Query Isn't In Full", e.selection.length > 0 && Arrays.stream(e.selection).allMatch(c -> ef.output(c) < 100));
        fk(e, "CLR CLR 1 THRU 3 QUERY GREATER 2 0 ENTER NEXT");
        expect("Next steps the query result", e.selection.length == 1);

        // Recall From options
        e = new DeskEngine();
        fk(e, "1 AT 8 0 ENTER 2 AT 4 0 ENTER REC CUE 1 ENTER CLR CLR 1 AT 1 0 ENTER 2 AT 9 0 ENTER");
        fk(e, "CLR CLR 1 THRU 2 RECALL CUE 1 HTP ENTER");
        expect("Recall From ... HTP only raises", e.prog[0] == 80 && e.prog[1] == 90);
        fk(e, "CLR CLR 1 AT 1 0 ENTER CLR CLR 1 RECALL CUE 1 ONLYLEV ENTER");
        expect("Recall From Only Levels", e.prog[0] == 80);
        expect("Blind softkeys have Make Null", java.util.Arrays.asList(dev.tonyd365.stagedesk.desk.DeskLayout.BLIND_PAGES[0]).contains("MAKENULL"));
    }
}
