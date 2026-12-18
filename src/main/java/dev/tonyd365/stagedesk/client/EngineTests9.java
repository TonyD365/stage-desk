package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.Effects;

/** Engine-only self tests: a label typed on the command line with the keyboard ({@code Sub 1 Label Front Wash}). Run from {@link SelfTest}. */
final class EngineTests9 {

    private EngineTests9() {
    }

    private static void fk(DeskEngine e, String s) {
        for (String k : s.split(" ")) {
            e.key(k);
        }
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    /** Types the keys of {@code line} (ending in LABEL), then the label text and Enter as the keyboard does. */
    private static void typed(DeskEngine e, String line, String text) {
        e.tokens.clear();
        fk(e, line);
        expect("L0 " + line + ": the line ends with Label, no keyboard " + e.commandLine(), e.labelOnLine() && e.labelTarget.isEmpty());
        e.typedLabel(text);
    }

    static void run() {
        DeskEngine e = new DeskEngine();
        typed(e, "SUB 1 LABEL", "Front Wash");
        expect("L1 Sub 1 Label Front Wash " + e.message, "Front Wash".equals(e.subLabel(0)) && e.labelTarget.isEmpty() && e.tokens.isEmpty());

        fk(e, "1 AT FULL ENTER REC CUE 5 ENTER");
        typed(e, "CUE 5 LABEL", "Act 1 - Door's open (#2) & go/now.");
        expect("L2 cue label keeps case, spaces and punctuation " + e.cues.get(5000).label,
                e.cues.get(5000).label.equals("Act 1 - Door's open (#2) & go/now.".substring(0, 24)));
        typed(e, "CUE 1 SLASH LABEL", "Main");
        expect("L3 cue list label " + e.message, "Main".equals(e.labels.get("LIST 1")));

        fk(e, "1 THRU 3 REC GROUP 2 ENTER");
        typed(e, "GROUP 2 LABEL", "Pipe 1");
        expect("L4 group label", "Pipe 1".equals(e.labels.get(DeskEngine.labelKeyOf("GROUP 2"))));
        String[][] pals = {{"IP", "Half"}, {"FP", "DSC"}, {"CP", "FOH Blue"}, {"BP", "Tight"}, {"PRESET", "Look A"}};
        for (String[] p : pals) {
            typed(e, p[0] + " 3 LABEL", p[1]);
            expect("L5 " + p[0] + " 3 label " + e.message, p[1].equals(e.labels.get(DeskEngine.labelKeyOf(p[0] + " 3"))));
        }
        typed(e, "MACRO 4 LABEL", "Reset all");
        expect("L6 macro label", "Reset all".equals(e.labels.get("MACRO 4")));
        typed(e, "SNAPSHOT 2 LABEL", "Focus");
        expect("L7 snapshot label", "Focus".equals(e.labels.get("SNAPSHOT 2")));
        typed(e, "CHAN 7 LABEL", "S4 house right");
        expect("L8 channel label", "S4 house right".equals(e.chanLabel(6)));
        e.fx.effects.put(9, new Effects.Effect());
        typed(e, "EFFECT 9 LABEL", "Wave");
        expect("L9 effect label", "Wave".equals(e.fx.effects.get(9).label));

        // nothing typed: the label stays (Eos shows it for editing); "label" again: [Label] [Label] clears it
        typed(e, "SUB 1 LABEL", "");
        expect("L10 empty text keeps the label, no keyboard", "Front Wash".equals(e.subLabel(0)) && e.labelTarget.isEmpty() && e.tokens.isEmpty());
        typed(e, "SUB 1 LABEL", "Label");
        expect("L11 Label Label clears " + e.message, e.subLabel(0).isEmpty() && e.labelTarget.isEmpty());
        // Escape takes [Label] off the line ([Clear]), the old label stays
        e.labels.put("SUB 1", "Front Wash");
        fk(e, "SUB 1 LABEL CLR");
        expect("L12 cancel leaves the label " + e.commandLine(), "Front Wash".equals(e.subLabel(0)) && !e.labelOnLine());
        e.tokens.clear();
        // a record command still records, and takes the label
        fk(e, "4 AT FULL ENTER");
        typed(e, "REC GROUP 6 LABEL", "Specials");
        expect("L13 Record Group 6 Label Specials " + e.message, e.groups.containsKey(6000) || e.groups.containsKey(6)
                ? "Specials".equals(e.labels.get(DeskEngine.labelKeyOf("GROUP 6"))) : false);
        typed(e, "REC CUE 7 LABEL", "Blackout");
        expect("L13b Record Cue 7 Label Blackout " + e.message, e.cues.containsKey(7000) && "Blackout".equals(e.cues.get(7000).label));
        typed(e, "REC SUB 4 LABEL", "Side");
        expect("L13c Record Sub 4 Label Side " + e.message, "Side".equals(e.subLabel(3)));
        // the limit as before
        typed(e, "MACRO 5 LABEL", "abcdefghijklmnopqrstuvwxyz0123");
        expect("L14 labels are cut at 24", "abcdefghijklmnopqrstuvwx".equals(e.labels.get("MACRO 5")));
        // the desk's own keys still open the label keyboard
        e.tokens.clear();
        fk(e, "MACRO 4 LABEL ENTER");
        expect("L15 Label Enter on the desk keys opens the keyboard", e.labelTarget.equals("MACRO 4"));
        fk(e, "ESC");
        expect("L16 old show labels untouched", "Reset all".equals(e.labels.get("MACRO 4")));
    }
}
