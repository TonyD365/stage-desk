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
    }
}
