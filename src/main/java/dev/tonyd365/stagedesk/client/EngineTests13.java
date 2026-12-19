package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.Gap4;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

/**
 * Engine-only self tests, Eos gap batch 4: Staging Mode in Blind and the Stage LED (G1), Data + parameter tiles (D4), Tab
 * Configuration (C4), playback filters and Exclude flags (F4), priority marks and the Mark prompt (M4), the Blind Spreadsheet
 * (B4), CSV and USITT ASCII (X4), computer-keyboard shortcuts (K4), Frames and Magic Sheet tools (Y4). Run from {@link SelfTest}.
 */
final class EngineTests13 {

    private EngineTests13() {
    }

    private static void fk(DeskEngine e, String s) {
        for (String k : s.split(" ")) {
            e.key(k);
        }
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    private static DeskEngine fresh() {
        DeskEngine e = new DeskEngine();
        for (int i = 0; i < 10; i++) {
            e.type[i] = 3; // moving lights
        }
        return e;
    }

    private static void tick(DeskEngine e, int n) {
        for (int i = 0; i < n; i++) {
            e.tick();
        }
    }

    static void run() {
        staging();
        data();
        tabConfig();
        shortcuts();
    }

    /** G1: Staging Mode in Blind, orange parameters, the Stage LED. */
    private static void staging() {
        DeskEngine e = fresh();
        fk(e, "1 AT 5 0 ENTER REC CUE 1 ENTER");
        fk(e, "CLR CLR BLIND CUE 1 ENTER");
        expect("G1a Blind on cue 1 " + e.blind + " " + e.blindKey, e.blind && e.blindKey == 1000);
        fk(e, "STAGE");
        expect("G1b Stage works in Blind", e.staging && e.g4.stageLed() == 1);
        fk(e, "1 AT 8 0 ENTER");
        expect("G1c the Blind edit is staged, the cue is not changed " + e.stagedLevel(0) + " " + e.blindValue(0, DeskEngine.INT), e.stagedLevel(0) == 80 && e.blindValue(0, DeskEngine.INT) == 50);
        e.selection = new int[] {0};
        e.setParam(DeskEngine.PAN, 33);
        expect("G1d a staged parameter " + e.stagedParam(0, DeskEngine.PAN) + " " + e.blindValue(0, DeskEngine.PAN), e.stagedParam(0, DeskEngine.PAN) == 33 && e.blindValue(0, DeskEngine.PAN) != 33);
        e.encoder(0, 5);
        expect("G1e a staged encoder turn keeps adding to the buffer " + e.stagedParam(0, DeskEngine.PAN) + " " + e.stagedCount(), e.stagedCount() == 1);
        fk(e, "STAGE");
        expect("G1f leaving with content: the LED blinks", !e.staging && e.g4.stageLed() == 2);
        fk(e, "STAGE");
        fk(e, "COPY ENTER");
        expect("G1g Copy To Enter commits to the Blind cue " + e.blindValue(0, DeskEngine.INT) + " " + e.blindValue(0, DeskEngine.PAN) + " " + e.stagedCount(),
                e.blindValue(0, DeskEngine.INT) == 80 && e.blindValue(0, DeskEngine.PAN) >= 33 && e.stagedCount() == 0);
        expect("G1h still staging after the commit: the LED is lit", e.g4.stageLed() == 1);
        fk(e, "STAGE");
        expect("G1i dark when not staging and the buffer is empty", e.g4.stageLed() == 0);
        // Live too
        fk(e, "LIVE");
        e.selection = new int[] {1};
        fk(e, "STAGE");
        e.setParam(DeskEngine.TILT, 44);
        expect("G1j a staged parameter in Live, not manual " + e.stagedParam(1, DeskEngine.TILT) + " " + e.progP[1][DeskEngine.TILT], e.stagedParam(1, DeskEngine.TILT) == 44 && e.progP[1][DeskEngine.TILT] < 0);
    }

    /** D4: [Data] and a parameter tile hide that parameter in the table; [Data] and a category folds it. */
    private static void data() {
        DeskEngine e = fresh();
        var ft = e.fixture(0);
        int all = dev.tonyd365.stagedesk.desk.DeskLayout.tableParams(ft, e.g4.tableFold()).length;
        e.g4.toggleHidden(DeskEngine.PAN);
        int[] ps = dev.tonyd365.stagedesk.desk.DeskLayout.tableParams(ft, e.g4.tableFold());
        expect("D4a a hidden parameter leaves the table " + ps.length + "/" + all, ps.length == all - 1 && java.util.Arrays.stream(ps).noneMatch(q -> q == DeskEngine.PAN));
        expect("D4b the hidden one is listed " + e.message, e.g4.hidden(DeskEngine.PAN) && e.message.contains("hidden"));
        e.g4.toggleHidden(DeskEngine.PAN);
        expect("D4c again shows it", dev.tonyd365.stagedesk.desk.DeskLayout.tableParams(ft, e.g4.tableFold()).length == all);
        e.g4.toggleHidden(DeskEngine.PAN);
        e.foldCategory(2);
        ps = dev.tonyd365.stagedesk.desk.DeskLayout.tableParams(ft, e.g4.tableFold());
        expect("D4d a folded category keeps its summary column next to hidden parameters", java.util.Arrays.stream(ps).noneMatch(q -> q == DeskEngine.RED)
                && java.util.Arrays.stream(ps).anyMatch(q -> q <= dev.tonyd365.stagedesk.desk.DeskLayout.SUM));
        CompoundTag t = new CompoundTag();
        e.save(t, true);
        DeskEngine f = fresh();
        f.load(t);
        expect("D4e hidden parameters are saved with the show", f.g4.hidden(DeskEngine.PAN) && !f.g4.hidden(DeskEngine.TILT));
        e.g4.toggleHidden(99);
        expect("D4f a bad index changes nothing", e.g4.hiddenParams == 1L << DeskEngine.PAN);
    }

    /** C4: Tab Configuration menus per display. */
    private static void tabConfig() {
        DeskEngine e = fresh();
        for (int d : new int[] {dev.tonyd365.stagedesk.desk.Displays.PSD, dev.tonyd365.stagedesk.desk.Displays.CUES, dev.tonyd365.stagedesk.desk.Displays.INUSE,
            dev.tonyd365.stagedesk.desk.Displays.DIRECT, dev.tonyd365.stagedesk.desk.Displays.SHEET, dev.tonyd365.stagedesk.desk.Displays.FADERS}) {
            expect("C4a display " + d + " has a configuration menu", Gap4.hasConfig(d) && !e.g4.cfgRows(d).isEmpty());
        }
        int psd = dev.tonyd365.stagedesk.desk.Displays.PSD;
        expect("C4b Display Master Playback Status is on by default", e.g4.cfgOn(psd, "master"));
        e.g4.cfgPick("cfg:" + psd + ":master");
        expect("C4c a tap switches it off", !e.g4.cfgOn(psd, "master"));
        e.g4.cfgPick("cfg:" + psd + ":countdown");
        expect("C4d PSD Time Countdown is the Setup switch " + e.psdCountdown, e.psdCountdown && e.g4.cfgOn(dev.tonyd365.stagedesk.desk.Displays.CUES, "countdown"));
        // channels in use
        fk(e, "1 AT 5 0 ENTER REC CUE 1 ENTER");
        fk(e, "2 AT 5 0 ENTER REC LIST 2 CUE 1 ENTER");
        int inuse = dev.tonyd365.stagedesk.desk.Displays.INUSE;
        expect("C4e all cue lists by default", e.g4.inUseShown(0) && e.g4.inUseShown(1));
        e.g4.cfgPick("cfg:" + inuse + ":list=1");
        expect("C4f a cue list limits Channels In Use " + e.g4.inUseShown(0) + e.g4.inUseShown(1), e.g4.inUseShown(0) && !e.g4.inUseShown(1));
        int sheet = dev.tonyd365.stagedesk.desk.Displays.SHEET;
        e.g4.cfgPick("cfg:" + sheet + ":lock");
        expect("C4g the Magic Sheet lock", e.g4.sheetLocked());
        int ds = dev.tonyd365.stagedesk.desk.Displays.DIRECT;
        expect("C4h Direct Selects banks default 3, then 1", e.g4.cfg(ds, "banks") == 3);
        e.g4.cfgPick("cfg:" + ds + ":banks=1");
        expect("C4i a radio keeps its choice", e.g4.cfg(ds, "banks") == 1);
        CompoundTag t = new CompoundTag();
        e.save(t, true);
        DeskEngine f = fresh();
        f.load(t);
        expect("C4j options are saved " + f.g4.cfg(ds, "banks"), f.g4.cfg(ds, "banks") == 1 && f.g4.sheetLocked() && !f.g4.cfgOn(psd, "master"));
    }

    /** K4: the Eos computer-keyboard shortcuts. */
    private static void shortcuts() {
        var sc = dev.tonyd365.stagedesk.desk.Shortcuts.KEYS;
        int bad = 0;
        StringBuilder why = new StringBuilder();
        for (var en : sc.entrySet()) {
            String w = dev.tonyd365.stagedesk.desk.Shortcuts.word(en.getValue());
            String back = DeskEngine.typedKeyOf(w);
            if (!en.getValue().equals(back) && !(en.getValue().equals("TIME") && "TIME2".equals(back))) {
                bad++;
                why.append(en.getKey()).append("=").append(en.getValue()).append("/").append(w).append("/").append(back).append(" ");
            }
        }
        expect("K4a every shortcut's word types back to its key " + why, bad == 0);
        var S = dev.tonyd365.stagedesk.desk.Shortcuts.class;
        expect("K4b F1 Live, F2 Blind, F4 Format, F6 Stage, F9 Displays", "LIVE".equals(S_lookup("F1", false)) && "BLIND".equals(S_lookup("F2", false))
                && "FORMAT".equals(S_lookup("F4", false)) && "STAGE".equals(S_lookup("F6", false)) && "DISPLAYS".equals(S_lookup("F9", false)));
        expect("K4c Control+D is Data, Alt+C is Color Palette, Alt+1 is softkey 1", "DATA".equals(S_lookup("CONTROL+D", false)) && "CP".equals(S_lookup("ALT+C", false))
                && "SK1".equals(S_lookup("ALT+1", false)));
        expect("K4d plain letters need hotkeys on", S_lookup("Q", false) == null && "CUE".equals(S_lookup("Q", true)) && "REC".equals(S_lookup("R", true)));
        expect("K4e the editing keys are not shortcuts (the command line edits with them)", S_lookup("BACKSPACE", true) == null && S_lookup("ENTER", true) == null);
        expect("K4f Shift+Backspace is Clear, Shift+= is Plus %", "CLR".equals(S_lookup("SHIFT+BACKSPACE", false)) && "PLUSP".equals(S_lookup("SHIFT+EQUALS", true)));
        String j = dev.tonyd365.stagedesk.desk.Shortcuts.json();
        expect("K4g the web table is JSON with the plain keys marked " + j.substring(0, Math.min(60, j.length())), j.startsWith("{\"F1\":\"Live\"") && j.contains("\"Q\":\"!Cue\""));
        expect("K4h GLFW names: F1, Enter, a letter", "F1".equals(dev.tonyd365.stagedesk.desk.Shortcuts.glfwName(290)) && "ENTER".equals(dev.tonyd365.stagedesk.desk.Shortcuts.glfwName(257))
                && "Q".equals(dev.tonyd365.stagedesk.desk.Shortcuts.glfwName(81)));
        // a shortcut's key works on the engine as the key itself does
        DeskEngine e = fresh();
        fk(e, dev.tonyd365.stagedesk.desk.Shortcuts.KEYS.get("F2"));
        expect("K4i F2 puts the engine in Blind", e.blind);
        fk(e, dev.tonyd365.stagedesk.desk.Shortcuts.KEYS.get("F1"));
        expect("K4j F1 back to Live", !e.blind);
    }

    private static String S_lookup(String combo, boolean hot) {
        return dev.tonyd365.stagedesk.desk.Shortcuts.lookup(combo, hot);
    }
}
