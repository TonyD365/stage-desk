package dev.tonyd365.stagedesk.desk;

/**
 * Where everything on the SD-1 is, in model units (1/16 block) of the front-left block's frame:
 * {@code u} to the operator's right (0-96), {@code depth} away from the front edge (0-32),
 * {@code h} up. The front row's top (h = {@link #DECK}) holds, left to right: two rows of 20
 * faders (each with a bump and a select button), the master fader pair with Stop/Back and Go, the
 * Grand Master with Blackout, the level wheel and the keypad. The back row carries two displays
 * tilted back toward the operator; on them a point is (u, s), s measured up the glass.
 */
public final class DeskLayout {

    private DeskLayout() {
    }

    public static final int COLS = 6;
    public static final double WIDTH = COLS * 16;
    public static final double DECK = 6;

    // ---- faders: 1-20 on the back row, 21-40 on the front row ----
    public static final int PER_ROW = 20;

    public static double faderU(int i) {
        return 3.2 + (i % PER_ROW) * 2.25;
    }

    /** Depth of the fader's bump button (front edge); select is 1.0 behind, the track starts 2.4 behind. */
    public static double faderD0(int i) {
        return i < PER_ROW ? 7.9 : 0.6;
    }

    public static final double BTN_D = 0.8, SEL_OFF = 1.0, TRACK_OFF = 2.4, TRACK_LEN = 4.4;

    // ---- master pair, Grand Master, Blackout ----
    public static final double A_U = 52, B_U = 56, GM_U = 61.5, MT_D0 = 6.5, MT_D1 = 14.5;
    public static final double BACK_U0 = 50.3, BACK_U1 = 53.8, GO_U0 = 54.2, GO_U1 = 57.9, PB_D0 = 0.8, PB_D1 = 4.8;
    public static final double BO_U0 = 59.9, BO_U1 = 63.1, BO_D0 = 0.8, BO_D1 = 3.8;

    // ---- level wheel ----
    public static final double WH_U0 = 66.3, WH_U1 = 69.7, WH_D0 = 2.5, WH_D1 = 12.5;

    // ---- keypad ----
    public static final String[][] KEYS = {
        {"REC", "CUE", "GROUP", "SUB", "TIME", "DEL"},
        {"COPY", "MOVE", "SNEAK", "UNDO", "HILITE", "LOWLT"},
        {"CHAN", "AT", "PLUS", "THRU", "MINUS", "CLR"},
        {"LAST", "NEXT", "7", "8", "9", "FULL"},
        {"PATCH", "UNIV+", "4", "5", "6", "OUT"},
        {"REL", "UNIV-", "1", "2", "3", "ENTER"},
        {"BKSP", "0", "0", "0", ".", "ENTER"},
    };
    public static final double KEY_U0 = 72, KEY_W = 22.0 / 6, KEY_D_TOP = 15.2, KEY_ROW_D = 2.0;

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
            default -> k;
        };
    }

    // ---- displays (tilted) ----
    /** Bottom edge of the glass plane, and its direction up the glass (unit vector in depth, h). */
    public static final double SCR_D0 = 17, SCR_H0 = 6.5, SCR_DD = 0.6, SCR_DH = 0.8, SCR_LEN = 12;
    public static final double TILT_DEG = Math.toDegrees(Math.atan2(SCR_DD, SCR_DH));
    public static final double S1_U0 = 3, S1_U1 = 46, S2_U0 = 50, S2_U1 = 93, GLASS_S0 = 0.6, GLASS_S1 = 11.6;
    public static final int GRID_COLS = 12, GRID_ROWS = 4;
    public static final double TITLE_S = 11.3, GRID_TOP = 10.3, GRID_ROW_H = 1.6, CMD_S = 3.5, MSG_S = 2.4;
    public static final double SOFT_S0 = 0.8, SOFT_S1 = 1.8;
    public static final String[] SOFTKEYS = {"PATCH", "HILITE", "LOWLT", "REL", "UNIV-", "UNIV+"};
    public static final int CUE_ROWS = 6;
    public static final double CUE_TOP = 7.4, CUE_ROW_H = 1.0;

    /** What a click hits. kind: fader, bump, select, master, rate, gm, wheel, key, grid, cue, soft. */
    public record Hit(String kind, int index, String key, double value) {
    }

    private static double level(double d, double d0, double d1) {
        return Math.max(0, Math.min(100, (d - d0) / (d1 - d0) * 100));
    }

    /** A click on the deck (front row top). */
    public static Hit deck(double u, double d) {
        for (int i = 0; i < DeskEngine.SUBS; i++) {
            if (Math.abs(u - faderU(i)) <= 1.05) {
                double d0 = faderD0(i);
                if (d >= d0 && d < d0 + BTN_D) {
                    return new Hit("bump", i, null, 0);
                }
                if (d >= d0 + SEL_OFF && d < d0 + SEL_OFF + BTN_D) {
                    return new Hit("select", i, null, 0);
                }
                double t0 = d0 + TRACK_OFF, t1 = t0 + TRACK_LEN;
                if (d >= t0 - 0.6 && d <= t1 + 0.6) {
                    return new Hit("fader", i, null, level(d, t0, t1));
                }
            }
        }
        if (d >= MT_D0 - 0.6 && d <= MT_D1 + 0.6) {
            if (Math.abs(u - A_U) <= 1.2) {
                return new Hit("master", 0, null, level(d, MT_D0, MT_D1));
            }
            if (Math.abs(u - B_U) <= 1.2) {
                return new Hit("rate", 0, null, level(d, MT_D0, MT_D1));
            }
            if (Math.abs(u - GM_U) <= 1.2) {
                return new Hit("gm", 0, null, level(d, MT_D0, MT_D1));
            }
        }
        if (d >= PB_D0 && d <= PB_D1) {
            if (u >= BACK_U0 && u <= BACK_U1) {
                return new Hit("key", 0, "BACK", 0);
            }
            if (u >= GO_U0 && u <= GO_U1) {
                return new Hit("key", 0, "GO", 0);
            }
        }
        if (u >= BO_U0 && u <= BO_U1 && d >= BO_D0 && d <= BO_D1) {
            return new Hit("key", 0, "BO", 0);
        }
        if (u >= WH_U0 && u <= WH_U1 && d >= WH_D0 && d <= WH_D1) {
            double c = (WH_D0 + WH_D1) / 2;
            int step = (int) Math.ceil(Math.abs(d - c) / 1.4);
            return new Hit("wheel", 0, null, d > c ? step : -step);
        }
        int col = (int) Math.floor((u - KEY_U0) / KEY_W);
        int row = (int) Math.floor((KEY_D_TOP - d) / KEY_ROW_D);
        if (u >= KEY_U0 && col < 6 && row >= 0 && row < KEYS.length) {
            return new Hit("key", 0, KEYS[row][col], 0);
        }
        return null;
    }

    /**
     * A click on the displays: the ray from the eye ({@code o}) along {@code v}, both in panel
     * coordinates (u, depth, h), is met with the tilted glass.
     */
    public static Hit screenRay(double ou, double od, double oh, double vu, double vd, double vh) {
        double nd = SCR_DH, nh = -SCR_DD; // glass normal, toward the operator side flipped
        double den = vd * nd + vh * nh;
        if (Math.abs(den) < 1e-6) {
            return null;
        }
        double t = ((SCR_D0 - od) * nd + (SCR_H0 - oh) * nh) / den;
        if (t < 0) {
            return null;
        }
        double pu = ou + vu * t, pd = od + vd * t, ph = oh + vh * t;
        double s = (pd - SCR_D0) * SCR_DD + (ph - SCR_H0) * SCR_DH;
        return screen(pu, s);
    }

    /** A point on the displays: u across, s up the glass. */
    public static Hit screen(double u, double s) {
        if (s < GLASS_S0 || s > GLASS_S1) {
            return null;
        }
        if (u >= S1_U0 && u < S1_U1) {
            if (s >= SOFT_S0 && s <= SOFT_S1) {
                int i = (int) ((u - S1_U0) / ((S1_U1 - S1_U0) / SOFTKEYS.length));
                return new Hit("soft", i, SOFTKEYS[Math.min(i, SOFTKEYS.length - 1)], 0);
            }
            int col = (int) ((u - S1_U0) / ((S1_U1 - S1_U0) / GRID_COLS));
            int row = (int) Math.floor((GRID_TOP - s) / GRID_ROW_H);
            if (row >= 0 && row < GRID_ROWS && col < GRID_COLS) {
                return new Hit("grid", row * GRID_COLS + col, null, 0);
            }
        } else if (u >= S2_U0 && u < S2_U1) {
            int row = (int) Math.floor((CUE_TOP - s) / CUE_ROW_H);
            if (row >= 0 && row < CUE_ROWS) {
                return new Hit("cue", row, null, 0);
            }
        }
        return null;
    }

    /** Cues shown in the cue list (keeps the current cue in view). */
    public static java.util.List<Integer> visibleCues(DeskEngine e) {
        java.util.List<Integer> all = new java.util.ArrayList<>(e.cues.keySet());
        int idx = Math.max(0, all.indexOf(e.current));
        int start = Math.max(0, Math.min(idx - 2, all.size() - CUE_ROWS));
        return all.subList(start, Math.min(all.size(), start + CUE_ROWS));
    }
}
