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
    }
}
