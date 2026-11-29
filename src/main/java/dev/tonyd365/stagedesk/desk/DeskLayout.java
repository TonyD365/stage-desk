package dev.tonyd365.stagedesk.desk;

import java.util.ArrayList;
import java.util.List;

/**
 * Where everything on the SD-1 is, in model units (1/16 block) of the front-left block's frame:
 * {@code u} to the operator's right (0-96), {@code depth} away from the front edge (0-32),
 * {@code h} up. The deck (h = {@link #DECK}) spans both rows: left, 40 faders in two rows, each row
 * four groups of five, one button under each fader; centre, the master fader pair with Stop/Back
 * and Go below it; right, two key clusters under the name plate, then a small cluster above the
 * recessed level wheel. Two monitors on stands stand behind the deck, leaning back slightly; on
 * them a point is (u, s), s measured up the glass.
 */
public final class DeskLayout {

    private DeskLayout() {
    }

    public static final int COLS = 6;
    public static final double WIDTH = COLS * 16;
    public static final double DECK = 5;
    /** The deck's usable plate, between the front palm rest and the back edge. */
    public static final double PLATE_D0 = 3.2, PLATE_D1 = 24;

    // ---- faders: 1-20 on the back row, 21-40 on the front row; four groups of five per row ----
    public static final int PER_ROW = 20;
    private static final double[] GROUP_U = {2.7, 15.3, 27.9, 40.4};

    public static double faderU(int i) {
        int j = i % PER_ROW;
        return GROUP_U[j / 5] + (j % 5) * 2.15 + 0.9;
    }

    private static boolean back(int i) {
        return i < PER_ROW;
    }

    /** Fader track (depth), the select button above the bump button (with its LED), all under the track. */
    public static double trackD0(int i) {
        return back(i) ? 25.6 : 12.2;
    }

    public static final double TRACK_LEN = 5.0, BTN_W = 0.85;

    public static double selD0(int i) {
        return back(i) ? 23.3 : 9.9;
    }

    public static double bumpD0(int i) {
        return back(i) ? 20.6 : 7.2;
    }

    public static final double SEL_LEN = 1.4, BUMP_LEN = 1.8;

    // ---- centre column: paging knob, Master button, fader pair, Stop, Go ----
    public static final double C_U0 = 52.9, C_U1 = 57.6, KNOB_D = 27.7, MASTER_D0 = 23.4, MASTER_D1 = 24.8;
    public static final double A_U = 54.1, B_U = 56.4, MT_D0 = 15.0, MT_D1 = 21.8;
    public static final double STOP_D0 = 11.7, STOP_D1 = 13.2, GO_D0 = 9.6, GO_D1 = 11.1;

    // ---- level wheel in its well (into the palm rest) ----
    public static final double WELL_U0 = 85.5, WELL_U1 = 92.8, WELL_D0 = 4.3, WELL_D1 = 14.1;
    public static final double WH_U0 = 87.6, WH_U1 = 90.7, WH_D0 = 7.2, WH_D1 = 13.2;
    public static final double PALM_D = 6;

    // ---- DMX network dropdown, bottom right on the palm rest; its list opens upward ----
    public static final double NET_U0 = 62, NET_U1 = 84, NET_D0 = 1.2, NET_D1 = 4.6, NET_ROW = 1.8;

    public static double netRowD0(int i) {
        return NET_D1 + 0.3 + i * NET_ROW;
    }

    // ---- keys ----
    public record Key(String key, double u0, double u1, double d0, double d1) {
    }

    /** Every key on the deck (fader buttons and the centre column are separate). */
    public static final List<Key> KEYS = new ArrayList<>();

    /** Adds a cluster of keys; a key repeated across a row or down a column becomes one bigger key. */
    private static void cluster(double u0, double dTop, double kw, double kd, String[][] g) {
        for (int r = 0; r < g.length; r++) {
            for (int c = 0; c < g[r].length; c++) {
                String k = g[r][c];
                if (c > 0 && g[r][c - 1].equals(k) || r > 0 && g[r - 1][c].equals(k)) {
                    continue;
                }
                int w = 1, h = 1;
                while (c + w < g[r].length && g[r][c + w].equals(k)) {
                    w++;
                }
                while (r + h < g.length && g[r + h][c].equals(k)) {
                    h++;
                }
                KEYS.add(new Key(k, u0 + c * kw + 0.12, u0 + (c + w) * kw - 0.12, dTop - (r + h) * kd + 0.15, dTop - r * kd - 0.15));
            }
        }
    }

    static {
        // upper clusters (display, modifier and system keys), three keys wide
        cluster(59.6, 25.1, 2.3, 1.95, new String[][] {
            {"LIVE", "BLIND", "FLEXI"}, {"FORMAT", "EXPAND", "DATA"}, {"TIME", "DELAY", "LABEL"}});
        cluster(67.1, 25.1, 2.3, 1.95, new String[][] {
            {"MARK", "BLOCK", "ASSERT"}, {"ALLNPS", "QUERY", "FAN"}, {"ADDRESS", "PATCH", "UNDO"}});
        cluster(74.6, 25.1, 2.3, 1.95, new String[][] {
            {"MACRO", "SNAP", "MAGIC"}, {"LEARN", "FREEZE", "STOPFX"}, {"PARK", "ABOUT", "HELP"}});
        cluster(82.3, 25.1, 2.1, 1.95, new String[][] {{"UNIV+"}, {"UNIV-"}, {"REL"}});
        cluster(86.4, 25.1, 2.2, 1.95, new String[][] {
            {"HILITE", "LOWLT", "BO"}, {"GM-", "GM+", "SELECT"}, {"PGUP", "PGDN", "SHIFT"}});
        cluster(86.4, 18.4, 2.2, 1.3, new String[][] {{"ESC", "TAB", "TRACE"}});
        // lower clusters: record targets, numeric pad, level keys
        cluster(59.6, 17.9, 2.3, 1.62, new String[][] {
            {"CUE", "PART", "REC"}, {"SUB", "GROUP", "UPDATE"}, {"COPY", "MOVE", "DEL"}, {"IP", "FP", "CP"}, {"BP", "PRESET", "EFFECT"}});
        cluster(67.1, 17.9, 2.3, 1.62, new String[][] {
            {"PLUS", "THRU", "MINUS"}, {"7", "8", "9"}, {"4", "5", "6"}, {"1", "2", "3"}, {"CLR", "0", "."}});
        cluster(74.6, 17.9, 2.3, 1.62, new String[][] {
            {"AT", "FULL", "OUT"}, {"LEVEL", "HOME", "SNEAK"}, {"MINUSP", "PLUSP", "BKSP"}, {"CHAN", "LAST", "NEXT"}, {"ENTER", "ENTER", "ENTER"}});
        cluster(82.3, 17.9, 2.1, 1.62, new String[][] {{"GOTOCUE"}, {"RECONLY"}, {"CUEONLY"}, {"SNEAK2"}, {"BKSP2"}});
    }

    /** Keys the SD-1 software runs today; the rest say so when pressed. */
    public static final java.util.Set<String> WORKING = java.util.Set.of(
        "REC", "CUE", "SUB", "GROUP", "IP", "FP", "CP", "BP", "PRESET", "COPY", "MOVE", "DEL", "TIME", "PATCH", "UNDO", "UNIV+", "UNIV-", "REL",
        "HILITE", "LOWLT", "BO", "GM-", "GM+", "PLUS", "THRU", "MINUS", "CLR", "AT", "FULL", "OUT", "SNEAK",
        "MINUSP", "PLUSP", "BKSP", "HOME", "CHAN", "LAST", "NEXT", "ENTER", "GOTOCUE", "SNEAK2", "BKSP2", "GO", "BACK",
        "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", ".");

    public static String keyLabel(String k) {
        return switch (k) {
            case "REC" -> "Record";
            case "CUE" -> "Cue";
            case "GROUP" -> "Group";
            case "SUB" -> "Sub";
            case "TIME" -> "Time";
            case "DEL" -> "Delete";
            case "COPY" -> "Copy To";
            case "MOVE" -> "Move To";
            case "SNEAK" -> "Sneak";
            case "UNDO" -> "Undo";
            case "HILITE" -> "Highlt";
            case "LOWLT" -> "Lowlt";
            case "CHAN" -> "Chan";
            case "AT" -> "@";
            case "PLUS" -> "+";
            case "THRU" -> "Thru";
            case "MINUS" -> "-";
            case "CLR" -> "Clear";
            case "LAST" -> "Last";
            case "NEXT" -> "Next";
            case "FULL" -> "Full";
            case "OUT" -> "Out";
            case "PATCH" -> "Patch";
            case "UNIV+" -> "Univ+";
            case "UNIV-" -> "Univ-";
            case "REL" -> "Release";
            case "BKSP" -> "<-";
            case "ENTER" -> "Enter";
            case "BO" -> "B.O.";
            case "GM-" -> "GM -";
            case "GM+" -> "GM +";
            case "FLEXI" -> "Flexi";
            case "LIVE" -> "Live";
            case "BLIND" -> "Blind";
            case "FORMAT" -> "Format";
            case "EXPAND" -> "Expand";
            case "DATA" -> "Data";
            case "DELAY" -> "Delay";
            case "LABEL" -> "Label";
            case "MARK" -> "Mark";
            case "BLOCK" -> "Block";
            case "ASSERT" -> "Assert";
            case "ALLNPS" -> "All NPs";
            case "QUERY" -> "Query";
            case "FAN" -> "Fan";
            case "ADDRESS" -> "Addr";
            case "MACRO" -> "Macro";
            case "SNAP" -> "Snap";
            case "MAGIC" -> "Magic";
            case "LEARN" -> "Learn";
            case "FREEZE" -> "Freeze";
            case "STOPFX" -> "Stop FX";
            case "PARK" -> "Park";
            case "ABOUT" -> "About";
            case "HELP" -> "Help";
            case "SELECT" -> "Select";
            case "PGUP" -> "Page +";
            case "PGDN" -> "Page -";
            case "SHIFT" -> "Shift";
            case "ESC" -> "Esc";
            case "TAB" -> "Tab";
            case "TRACE" -> "Trace";
            case "PART" -> "Part";
            case "UPDATE" -> "Update";
            case "IP" -> "Int Pal";
            case "FP" -> "Foc Pal";
            case "CP" -> "Col Pal";
            case "BP" -> "Bm Pal";
            case "PRESET" -> "Preset";
            case "EFFECT" -> "Effect";
            case "LEVEL" -> "Level";
            case "HOME" -> "Home";
            case "MINUSP" -> "-%";
            case "PLUSP" -> "+%";
            case "GOTOCUE" -> "Go To Cue";
            case "RECONLY" -> "Rec Only";
            case "CUEONLY" -> "Cue Only";
            case "SNEAK2" -> "Sneak";
            case "BKSP2" -> "<-";
            default -> k;
        };
    }

    // ---- monitors, on stands behind the desk ----
    /** Bottom edge of the glass, and the direction up the glass (unit vector in depth, h). */
    public static final double SCR_D0 = 36, SCR_H0 = 4.5, SCR_DD = 0.139, SCR_DH = 0.990, SCR_LEN = 27.4;
    public static final double TILT_DEG = Math.toDegrees(Math.atan2(SCR_DD, SCR_DH));
    public static final double S1_U0 = 1.2, S1_U1 = 47.2, S2_U0 = 48.8, S2_U1 = 94.8, GLASS_S0 = 0.8, GLASS_S1 = 26.6;
    // monitor regions, in s (up the glass)
    public static final double TOP_S0 = 25.2, CONTENT_S0 = 3.9, CONTENT_S1 = 25.0, TAB_S0 = 2.3, TAB_S1 = 3.6, CMD_S0 = 0.8, CMD_S1 = 2.1;
    public static final double TAB_X0 = 1.4, TAB_W = 8, PLUS_W = 1.6;
    // Channels (Table): tiles, and the cue strip under them
    public static final int GRID_COLS = 12, GRID_ROWS = 4;
    public static final double GRID_X0 = 0.6, GRID_X1 = 45.4, GRID_TOP = 23.4, GRID_ROW_H = 3.5, STRIP_S0 = 4.2, STRIP_S1 = 8.6;
    // PSD cue rows and the softkey row
    public static final int CUE_ROWS = 5;
    // PSD encoder band: page buttons, then four encoders
    public static final double ENC_S0 = 6.3, ENC_S1 = 9.9, ENC_PAGE_W = 4.6, ENC_X0 = 19.6, ENC_W = 6.5;
    // Patch display: Auto Patch button, and the Type column (tap to change the type)
    public static final double AP_X0 = 34, AP_X1 = 45.5, AP_S0 = 23.9, AP_S1 = 25.0, TYPE_X0 = 16, TYPE_X1 = 26;
    public static final double CUE_TOP = 18.6, CUE_ROW_H = 1.7, SOFT_S0 = 4.2, SOFT_S1 = 5.7;
    public static final String[] SOFTKEYS = {"PATCH", "HILITE", "LOWLT", "REL", "UNIV-", "UNIV+"};
    // list displays
    public static final int LIST_ROWS = 14;
    public static final double LIST_HEAD = 23.6, LIST_TOP = 22.6, LIST_ROW_H = 1.3;
    // Faders display: two banks of twenty strips
    public static final double FD_TOP0 = 15.2, FD_TOP1 = 5.2, FD_H = 7.6;
    // Displays browser
    public static final double BR_TOP = 23.2, BR_ROW_H = 1.3, BR_COL_W = 14.8;
    // Virtual keyboard
    public static final String[] VKEYS = {
        "REC", "CUE", "GROUP", "SUB", "TIME", "DEL", "COPY", "MOVE",
        "CHAN", "AT", "THRU", "PLUS", "MINUS", "FULL", "OUT", "SNEAK",
        "7", "8", "9", "+%", "4", "5", "6", "-%",
        "1", "2", "3", "LAST", "0", ".", "BKSP", "NEXT",
        "UNDO", "HILITE", "LOWLT", "REL", "PATCH", "UNIV-", "UNIV+", "CLR",
        "GO", "BACK", "BO", "GM-", "GM+", "ENTER", "ENTER", "ENTER"};
    public static final int VK_COLS = 8;
    public static final double VK_TOP = 23.2, VK_ROW_H = 3.0;

    public static double monitorU0(int m) {
        return m == 0 ? S1_U0 : S2_U0;
    }

    /** What a click hits. kind: fader, select, bump, master, rate, wheel, key, grid, cue, soft, none. */
    public record Hit(String kind, int index, String key, double value) {
    }

    private static double level(double d, double d0, double d1) {
        return Math.max(0, Math.min(100, (d - d0) / (d1 - d0) * 100));
    }

    /** A point on the deck. */
    public static Hit deck(double u, double d, int netRows) {
        if (u >= NET_U0 && u <= NET_U1) {
            for (int i = 0; i < netRows; i++) {
                if (d >= netRowD0(i) && d < netRowD0(i) + NET_ROW) {
                    return new Hit("netpick", i, null, 0);
                }
            }
            if (d >= NET_D0 && d <= NET_D1) {
                return new Hit("net", 0, null, 0);
            }
        }
        for (int i = 0; i < DeskEngine.SUBS; i++) {
            if (Math.abs(u - faderU(i)) <= 0.95) {
                if (d >= bumpD0(i) && d < bumpD0(i) + BUMP_LEN) {
                    return new Hit("bump", i, null, 0);
                }
                if (d >= selD0(i) && d < selD0(i) + SEL_LEN) {
                    return new Hit("select", i, null, 0);
                }
                double t0 = trackD0(i), t1 = t0 + TRACK_LEN;
                if (d >= t0 - 0.5 && d <= t1 + 0.5) {
                    return new Hit("fader", i, null, level(d, t0, t1));
                }
            }
        }
        if (d >= MT_D0 - 0.6 && d <= MT_D1 + 0.6) {
            if (Math.abs(u - A_U) <= 1.0) {
                return new Hit("master", 0, null, level(d, MT_D0, MT_D1));
            }
            if (Math.abs(u - B_U) <= 1.0) {
                return new Hit("rate", 0, null, level(d, MT_D0, MT_D1));
            }
        }
        if (u >= C_U0 && u <= C_U1) {
            if (d >= STOP_D0 && d <= STOP_D1) {
                return new Hit("key", 0, "BACK", 0);
            }
            if (d >= GO_D0 && d <= GO_D1) {
                return new Hit("key", 0, "GO", 0);
            }
            if (d >= MASTER_D0 && d <= MASTER_D1) {
                return new Hit("key", 0, "MASTERBTN", 0);
            }
        }
        if (u >= WH_U0 && u <= WH_U1 && d >= WH_D0 && d <= WH_D1) {
            double c = (WH_D0 + WH_D1) / 2;
            int step = (int) Math.ceil(Math.abs(d - c) / 1.2);
            return new Hit("wheel", 0, null, d > c ? step : -step);
        }
        for (Key k : KEYS) {
            if (u >= k.u0() && u <= k.u1() && d >= k.d0() && d <= k.d1()) {
                return new Hit("key", 0, k.key(), 0);
            }
        }
        return null;
    }

    /**
     * A click from the eye ({@code o}) along {@code v}, both in panel coordinates (u, depth, h):
     * the monitors if the ray meets their glass, otherwise the deck.
     */
    public static Hit ray(double ou, double od, double oh, double vu, double vd, double vh, DeskEngine e, int netRows) {
        double nd = SCR_DH, nh = -SCR_DD;
        double den = vd * nd + vh * nh;
        if (Math.abs(den) > 1e-6) {
            double t = ((SCR_D0 - od) * nd + (SCR_H0 - oh) * nh) / den;
            if (t > 0) {
                double pu = ou + vu * t, pd = od + vd * t, ph = oh + vh * t;
                Hit h = screen(pu, (pd - SCR_D0) * SCR_DD + (ph - SCR_H0) * SCR_DH, e);
                if (h != null) {
                    return h;
                }
            }
        }
        if (vh < 0) {
            double t = (DECK - oh) / vh;
            return deck(ou + vu * t, od + vd * t, netRows);
        }
        return null;
    }

    /** Whether the ray meets the monitors' glass. */
    public static boolean onGlass(double ou, double od, double oh, double vu, double vd, double vh) {
        double nd = SCR_DH, nh = -SCR_DD, den = vd * nd + vh * nh;
        if (Math.abs(den) < 1e-6) {
            return false;
        }
        double t = ((SCR_D0 - od) * nd + (SCR_H0 - oh) * nh) / den;
        double pu = ou + vu * t, s = (od + vd * t - SCR_D0) * SCR_DD + (oh + vh * t - SCR_H0) * SCR_DH;
        return t > 0 && s >= GLASS_S0 && s <= GLASS_S1 && (pu >= S1_U0 && pu < S1_U1 || pu >= S2_U0 && pu < S2_U1);
    }

    /** A point on the monitors: u across, s up the glass. */
    public static Hit screen(double u, double s, DeskEngine e) {
        int m = u >= S1_U0 && u < S1_U1 ? 0 : u >= S2_U0 && u < S2_U1 ? 1 : -1;
        if (m < 0 || s < GLASS_S0 || s > GLASS_S1) {
            return null;
        }
        double x = u - monitorU0(m);
        Displays ds = e.displays;
        if (s >= TAB_S0 && s <= TAB_S1) {
            int n = ds.tabs.get(m).size();
            for (int i = 0; i < n; i++) {
                double t0 = TAB_X0 + i * TAB_W;
                if (x >= t0 && x < t0 + TAB_W - 0.2) {
                    return new Hit(x >= t0 + TAB_W - 1.4 ? "dclose" : "dtab", m * 32 + i, null, 0);
                }
            }
            double p0 = TAB_X0 + n * TAB_W;
            if (x >= p0 && x < p0 + PLUS_W) {
                return new Hit("dplus", m, null, 0);
            }
            return new Hit("none", 0, null, 0);
        }
        if (s < CONTENT_S0 || s > CONTENT_S1) {
            return new Hit("none", 0, null, 0);
        }
        int tab = ds.current(m);
        switch (tab) {
            case Displays.BROWSER -> {
                int col = (int) ((x - 1) / BR_COL_W);
                int row = (int) Math.floor((BR_TOP - s) / BR_ROW_H);
                if (col >= 0 && col < 3 && row >= 0) {
                    int k = 0;
                    for (Displays.Def d : Displays.ALL) {
                        if (d.column() == col && k++ == row) {
                            return new Hit("dopen", m * 1000 + d.tab(), null, 0);
                        }
                    }
                }
            }
            case Displays.CHANNELS -> {
                int col = (int) ((x - GRID_X0) / ((GRID_X1 - GRID_X0) / GRID_COLS));
                int row = (int) Math.floor((GRID_TOP - s) / GRID_ROW_H);
                if (x >= GRID_X0 && row >= 0 && row < GRID_ROWS && col < GRID_COLS) {
                    return new Hit("grid", row * GRID_COLS + col, null, 0);
                }
            }
            case Displays.PSD -> {
                if (s >= SOFT_S0 && s <= SOFT_S1) {
                    int i = (int) (x / (46.0 / SOFTKEYS.length));
                    return new Hit("soft", i, SOFTKEYS[Math.min(i, SOFTKEYS.length - 1)], 0);
                }
                if (s >= ENC_S0 && s <= ENC_S1) {
                    if (x < ENC_X0 - 0.4) {
                        int pg = (int) (x / ENC_PAGE_W);
                        return pg < DeskEngine.ENC_PAGES.length ? new Hit("encpage", pg, null, 0) : new Hit("none", 0, null, 0);
                    }
                    int i = (int) ((x - ENC_X0) / ENC_W);
                    // upper half raises, lower half lowers; further from the middle is faster
                    double mid = (ENC_S0 + ENC_S1) / 2;
                    int step = (int) Math.ceil(Math.abs(s - mid) / 0.6);
                    return new Hit("enc", i, null, s > mid ? step : -step);
                }
                int row = (int) Math.floor((CUE_TOP - s) / CUE_ROW_H);
                if (row >= 0 && row < CUE_ROWS) {
                    return new Hit("cue", row, null, 0);
                }
            }
            case Displays.PATCH, Displays.CUES, Displays.GROUPS, Displays.SUBS, Displays.HISTORY,
                    Displays.IP, Displays.FP, Displays.CP, Displays.BP, Displays.PRESETS -> {
                if (tab == Displays.PATCH && x >= AP_X0 && x <= AP_X1 && s >= AP_S0 && s <= AP_S1) {
                    return new Hit("autopatch", m, null, 0);
                }
                int row = (int) Math.floor((LIST_TOP - s) / LIST_ROW_H);
                if (row >= 0 && row < LIST_ROWS) {
                    return new Hit("drow", m * 1000 + row + ds.scroll[m], null, x);
                }
                return new Hit("dlist", m, null, 0);
            }
            case Displays.FADERS -> {
                int i = (int) (x / (46.0 / PER_ROW));
                for (int bank = 0; bank < 2; bank++) {
                    double s0 = bank == 0 ? FD_TOP0 : FD_TOP1;
                    if (s >= s0 && s <= s0 + FD_H && i < PER_ROW) {
                        return new Hit("fader", bank * PER_ROW + i, null, Math.max(0, Math.min(100, (s - s0 - 0.6) / (FD_H - 2.0) * 100)));
                    }
                }
            }
            case Displays.VKEY -> {
                int col = (int) (x / (46.0 / VK_COLS));
                int row = (int) Math.floor((VK_TOP - s) / VK_ROW_H);
                int i = row * VK_COLS + col;
                if (row >= 0 && col < VK_COLS && i < VKEYS.length) {
                    String k = VKEYS[i];
                    return new Hit("key", 0, k.equals("+%") ? "PLUSP" : k.equals("-%") ? "MINUSP" : k, 0);
                }
            }
            default -> {
            }
        }
        return new Hit("none", 0, null, 0);
    }

    /** Cues shown in the cue list (keeps the current cue in view). */
    public static List<Integer> visibleCues(DeskEngine e) {
        List<Integer> all = new ArrayList<>(e.cues.keySet());
        int idx = Math.max(0, all.indexOf(e.current));
        int start = Math.max(0, Math.min(idx - 2, all.size() - CUE_ROWS));
        return all.subList(start, Math.min(all.size(), start + CUE_ROWS));
    }
}
