package dev.tonyd365.stagedesk.desk;

import dev.tonyd365.stagedesk.desk.DeskEngine.Cue;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;

/**
 * Eos gap batch 4 (kept apart from {@link DeskEngine}): Staging Mode in Blind and its Stage key LED, parameter tile hiding with
 * [Data], the Tab Configuration menus, playback filters and the Exclude flags of cue lists and submasters, priority marks, the
 * mark prompt, the Blind Spreadsheet and CSV / USITT ASCII import and export.
 */
public final class Gap4 {
    private final DeskEngine e;

    Gap4(DeskEngine e) {
        this.e = e;
    }

    private static final int NP = DeskEngine.NP;
    private static final int CH = DeskEngine.CHANNELS;

    // ---- Staging Mode in Blind ----

    private Cue sCue;
    private int[] sPal, sPalCopy;
    private int sSub = -1;
    private byte[] sSubI, sSubP;
    private byte[] cLev, cPar;
    private boolean[] cExp, cExpP;

    /** Copies the data of the Blind target, to put it back after a staged edit. */
    void blindSnapshot() {
        sCue = null;
        sPal = null;
        sSub = -1;
        if (DeskEngine.palKind(e.blindKind) >= 0) {
            sPal = e.palettes.get(e.blindKind).get(e.blindKey);
            sPalCopy = sPal == null ? null : sPal.clone();
        } else if (e.blindKind.equals("SUB")) {
            sSub = e.blindKey;
            sSubI = e.subContent[sSub].clone();
            sSubP = e.sp(sSub).clone();
        } else {
            sCue = e.blindCues().get(e.blindKey);
            if (sCue != null) {
                cLev = sCue.levels.clone();
                cPar = sCue.params.clone();
                cExp = sCue.expl.clone();
                cExpP = sCue.explP.clone();
            }
        }
    }

    /** The snapshotted target as one array (channel x intensity and parameters), -1 where it holds nothing. */
    int[] blindRaw() {
        int[] r = new int[CH * (NP + 1)];
        java.util.Arrays.fill(r, -1);
        for (int ch = 0; ch < CH; ch++) {
            for (int sl = 0; sl <= NP; sl++) {
                int i = ch * (NP + 1) + sl, q = sl - 1;
                if (sCue != null) {
                    r[i] = sl == 0 ? (sCue.expl[ch] ? sCue.levels[ch] : -1) : sCue.explP[ch * NP + q] ? sCue.params[ch * NP + q] : -1;
                } else if (sPal != null) {
                    r[i] = sPal[i];
                } else if (sSub >= 0) {
                    r[i] = sl == 0 ? (e.subContent[sSub][ch] != 0 ? e.subContent[sSub][ch] : -1) : e.sp(sSub)[ch * NP + q];
                }
            }
        }
        return r;
    }

    void blindRestore() {
        if (sCue != null) {
            System.arraycopy(cLev, 0, sCue.levels, 0, cLev.length);
            System.arraycopy(cPar, 0, sCue.params, 0, cPar.length);
            System.arraycopy(cExp, 0, sCue.expl, 0, cExp.length);
            System.arraycopy(cExpP, 0, sCue.explP, 0, cExpP.length);
        } else if (sPal != null && sPalCopy != null) {
            System.arraycopy(sPalCopy, 0, sPal, 0, sPalCopy.length);
        } else if (sSub >= 0) {
            System.arraycopy(sSubI, 0, e.subContent[sSub], 0, sSubI.length);
            System.arraycopy(sSubP, 0, e.sp(sSub), 0, sSubP.length);
        }
    }

    /** The [Stage] key LED: 0 dark, 1 lit (in Staging Mode), 2 blinking (out of it, with content in the buffer). */
    public int stageLed() {
        return e.staging ? 1 : e.stagedCount() > 0 ? 2 : 0;
    }

    // ---- Data + parameter tile: hide or show a parameter in the table and the spreadsheet ----

    /** Parameters hidden from the Table and the Blind Spreadsheet (bit per parameter index). */
    public long hiddenParams;
    /** [Shift] & [Format] in the Blind Spreadsheet: intensity only. */
    public boolean sheetIntOnly;

    /** [Data] held and a parameter button pressed: that parameter is hidden, or shown again. */
    public void toggleHidden(int q) {
        if (q < 0 || q >= NP) {
            return;
        }
        hiddenParams ^= 1L << q;
        e.message = DeskEngine.PARAMS[q] + ((hiddenParams & (1L << q)) != 0 ? " hidden" : " shown");
    }

    public boolean hidden(int q) {
        return q >= 0 && q < NP && (hiddenParams & (1L << q)) != 0;
    }

    /** What the table's column layout is told: the collapsed categories (bits 0-2) and the hidden parameters above them. */
    public long tableFold() {
        return e.collapsedCats | hiddenParams << 3;
    }


    // ---- Tab Configuration menus (Eos p.340-370, 750): the options of a display, kept for the display type ----

    /** Options per display: "check|key|label|default" or "radio|group|value|label|default". */
    private static final java.util.Map<Integer, String[]> CFG = java.util.Map.of(
        Displays.PSD, new String[] {"check|parts|Display Cue Parts|0", "check|links|Display Cue Links|1", "check|scenes|Display Scenes|1",
            "check|followhang|Display Follow/Hang Indicator|1", "check|countdown|Display PSD Time Countdown|0", "check|master|Display Master Playback Status|1",
            "check|ribbon|Display Fader Ribbon|1", "check|notes|Display Notes|0", "check|pnotes|Display Pending Cue Notes|0", "check|alert|Display Alert Column|0"},
        Displays.CUES, new String[] {"check|parts|Display Cue Parts|0", "check|links|Display Cue Links|1", "check|scenes|Display Scenes|1",
            "check|countdown|Display PSD Time Countdown|0", "check|cues|Display Cues|1"},
        Displays.SHEET, new String[] {"check|lock|Lock|0", "check|reflabels|Show Reference Labels|0"},
        Displays.DIRECT, new String[] {"radio|banks|1|1 Bank|0", "radio|banks|2|2 Banks|0", "radio|banks|3|3 Banks|1", "check|ctrlleft|Control Buttons On The Left|0",
            "check|dblclick|Double Click Jumps To The Target|0"},
        Displays.FADERS, new String[] {"check|mainpair|Show Main Fader Pair|0", "radio|size|0|Fader Display Small|1", "radio|size|1|Fader Display Large|0",
            "radio|size|2|Fader Display Hidden|0", "check|nudge|Use Nudge Buttons|0"},
        Displays.COLOR, new String[] {"check|gel|Show Gel Dots|1", "check|brightest|Brightest Match|0"});

    private final TreeMap<String, Integer> cfgVal = new TreeMap<>();

    /** Whether a display has a configuration submenu (the Live and Blind one is the engine's own). */
    public static boolean hasConfig(int disp) {
        return disp == Displays.INUSE || CFG.containsKey(disp);
    }

    private static String[] def(int disp, String key) {
        for (String r : CFG.getOrDefault(disp, new String[0])) {
            String[] p = r.split("\\|");
            if (p[1].equals(key)) {
                return p;
            }
        }
        return null;
    }

    /** The value of a display option: a check 0 / 1, a radio group its chosen value. */
    public int cfg(int disp, String key) {
        Integer v = cfgVal.get(disp + "." + key);
        if (v != null) {
            return v;
        }
        if (disp == Displays.INUSE) {
            return 0;
        }
        String[] rows = CFG.getOrDefault(disp, new String[0]);
        for (String r : rows) {
            String[] p = r.split("\\|");
            if (p[0].equals("check") && p[1].equals(key)) {
                return Integer.parseInt(p[3]);
            }
            if (p[0].equals("radio") && p[1].equals(key) && p[4].equals("1")) {
                return Integer.parseInt(p[2]);
            }
        }
        return 0;
    }

    public boolean cfgOn(int disp, String key) {
        if (disp == Displays.PSD && key.equals("countdown") || disp == Displays.CUES && key.equals("countdown")) {
            return e.psdCountdown; // the Setup item and the two menus are one switch
        }
        if (disp == Displays.SHEET && key.equals("reflabels")) {
            return e.refLabels;
        }
        return cfg(disp, key) != 0;
    }

    /** The rows of a display's configuration submenu: {kind, key, text, on}. */
    public List<String[]> cfgRows(int disp) {
        List<String[]> r = new ArrayList<>();
        if (disp == Displays.INUSE) {
            int cur = cfg(disp, "list");
            r.add(new String[] {"radio", "cfg:" + disp + ":list=0", "All cue lists", cur == 0 ? "1" : "0"});
            for (int l : e.lists.keySet()) {
                if (r.size() < 9) {
                    r.add(new String[] {"radio", "cfg:" + disp + ":list=" + l, "Cue list " + l, cur == l ? "1" : "0"});
                }
            }
            return r;
        }
        for (String row : CFG.getOrDefault(disp, new String[0])) {
            String[] p = row.split("\\|");
            if (p[0].equals("check")) {
                r.add(new String[] {"check", "cfg:" + disp + ":" + p[1], p[2], cfgOn(disp, p[1]) ? "1" : "0"});
            } else {
                r.add(new String[] {"radio", "cfg:" + disp + ":" + p[1] + "=" + p[2], p[3], cfg(disp, p[1]) == Integer.parseInt(p[2]) ? "1" : "0"});
            }
        }
        return r;
    }

    /** A tap in a configuration submenu (key "cfg:disp:key" or "cfg:disp:group=value"). */
    public void cfgPick(String k) {
        String[] a = k.split(":", 3);
        int disp = Integer.parseInt(a[1]);
        if (a[2].contains("=")) {
            String[] g = a[2].split("=");
            cfgVal.put(disp + "." + g[0], Integer.parseInt(g[1]));
            return;
        }
        if (a[2].equals("countdown") && (disp == Displays.PSD || disp == Displays.CUES)) {
            e.psdCountdown = !e.psdCountdown;
        } else if (a[2].equals("reflabels") && disp == Displays.SHEET) {
            e.refLabels = !e.refLabels;
        } else {
            cfgVal.put(disp + "." + a[2], cfg(disp, a[2]) != 0 ? 0 : 1);
        }
    }

    /** Channels In Use with a cue list chosen in its configuration menu: only the channels that list's cues use. */
    public boolean inUseShown(int ch) {
        int l = cfg(Displays.INUSE, "list");
        if (l == 0) {
            return true;
        }
        TreeMap<Integer, Cue> cs = e.lists.get(l);
        if (cs == null) {
            return false;
        }
        for (Cue c : cs.values()) {
            if (c.expl[ch]) {
                return true;
            }
        }
        return false;
    }

    /** The Magic Sheet is locked: it cannot be zoomed or panned. */
    public boolean sheetLocked() {
        return cfg(Displays.SHEET, "lock") != 0;
    }

    // ---- save / load ----

    void save(CompoundTag tag) {
        tag.putLong("g4hidden", hiddenParams);
        tag.putBoolean("g4sheetInt", sheetIntOnly);
        CompoundTag cv = new CompoundTag();
        cfgVal.forEach(cv::putInt);
        tag.put("g4cfg", cv);
    }

    void load(CompoundTag tag) {
        hiddenParams = tag.getLong("g4hidden");
        sheetIntOnly = tag.getBoolean("g4sheetInt");
        cfgVal.clear();
        CompoundTag cv = tag.getCompound("g4cfg");
        for (String k : cv.getAllKeys()) {
            cfgVal.put(k, cv.getInt(k));
        }
    }

    void reset() {
        hiddenParams = 0;
        sheetIntOnly = false;
    }
}
