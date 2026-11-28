package dev.tonyd365.stagedesk.desk;

/**
 * Where everything on the SD-1 is, in model units (1/16 block) of the front-left block's frame:
 * {@code u} to the operator's right (0-64), {@code depth} away from the front edge (0-32),
 * {@code h} up. The front row's top (h = {@link #DECK}) holds faders and keys; the screens stand on
 * the back row's front face (depth = {@link #SCREEN_D}).
 */
public final class DeskLayout {

    private DeskLayout() {
    }

    public static final double DECK = 6;
    public static final double SCREEN_D = 16;
    public static final double SCREEN_H0 = 7, SCREEN_H1 = 15.5;
    public static final double S1_U0 = 1, S1_U1 = 31.5, S2_U0 = 32.5, S2_U1 = 63;
    public static final double FADER_D0 = 5.5, FADER_D1 = 14.5;
    public static final int GRID_COLS = 12, GRID_ROWS = 4;
    public static final double GRID_TOP = 14.5, GRID_ROW_H = 1.4;
    public static final int CUE_ROWS = 6;
    public static final double CUE_TOP = 14.4, CUE_ROW_H = 1.0;
    public static final double SOFT_H0 = 7.1, SOFT_H1 = 8.2;
    public static final String[] SOFTKEYS = {"PATCH", "UNIV-", "UNIV+", "HILITE", "LOWLT", "REL"};

    public static final String[][] KEYS = {
        {"REC", "CUE", "TIME", "SUB", "CLR"},
        {"CHAN", "AT", "THRU", "FULL", "OUT"},
        {"7", "8", "9", "PLUS", "MINUS"},
        {"4", "5", "6", "NEXT", "LAST"},
        {"1", "2", "3", "DEL", "BKSP"},
        {"GROUP", "COPY", "MOVE", "SNEAK", "UNDO"},
        {"0", ".", "ENTER", "ENTER", "ENTER"},
    };
    public static final double KEY_U0 = 46, KEY_W = 3.4, KEY_D_TOP = 15.2, KEY_ROW_D = 2.0;

    public static String keyLabel(String k) {
        return switch (k) {
            case "REC" -> "REC";
            case "AT" -> "@";
            case "PLUS" -> "+";
            case "MINUS" -> "-";
            case "BKSP" -> "<-";
            case "COPY" -> "COPY>";
            case "MOVE" -> "MOVE>";
            case "HILITE" -> "HILITE";
            case "LAST" -> "LAST";
            default -> k;
        };
    }

    public static double faderU(int i) {
        return 3 + i * 2.7;
    }

    public static final double MASTER_U = 36;
    public static final double GO_U0 = 38.5, GO_U1 = 44.5, GO_D0 = 1, GO_D1 = 5, BACK_D0 = 6, BACK_D1 = 9.5;

    /** What a click hits. kind: fader, bump, master, key, grid, cue, soft. */
    public record Hit(String kind, int index, String key, double value) {
    }

    /** A click on the deck (front row top). */
    public static Hit deck(double u, double d) {
        for (int i = 0; i < DeskEngine.SUBS; i++) {
            double c = faderU(i);
            if (Math.abs(u - c) <= 1.2) {
                if (d >= FADER_D0 - 0.8 && d <= FADER_D1 + 0.8) {
                    return new Hit("fader", i, null, level(d));
                }
                if (d >= 1.3 && d <= 3.7) {
                    return new Hit("bump", i, null, 0);
                }
            }
        }
        if (Math.abs(u - MASTER_U) <= 1.2 && d >= FADER_D0 - 0.8 && d <= FADER_D1 + 0.8) {
            return new Hit("master", 0, null, level(d));
        }
        if (u >= GO_U0 && u <= GO_U1) {
            if (d >= GO_D0 && d <= GO_D1) {
                return new Hit("key", 0, "GO", 0);
            }
            if (d >= BACK_D0 && d <= BACK_D1) {
                return new Hit("key", 0, "BACK", 0);
            }
        }
        int col = (int) Math.floor((u - KEY_U0) / KEY_W);
        int row = (int) Math.floor((KEY_D_TOP - d) / KEY_ROW_D);
        if (u >= KEY_U0 && col < 5 && row >= 0 && row < KEYS.length) {
            return new Hit("key", 0, KEYS[row][col], 0);
        }
        return null;
    }

    private static double level(double d) {
        return Math.max(0, Math.min(100, (d - FADER_D0) / (FADER_D1 - FADER_D0) * 100));
    }

    /** A click on the screens (back row front face): u and height. */
    public static Hit screen(double u, double h) {
        if (u >= S1_U0 && u < S1_U1) {
            int col = (int) ((u - S1_U0) / ((S1_U1 - S1_U0) / GRID_COLS));
            int row = (int) Math.floor((GRID_TOP - h) / GRID_ROW_H);
            if (row >= 0 && row < GRID_ROWS && col < GRID_COLS) {
                return new Hit("grid", row * GRID_COLS + col, null, 0);
            }
        } else if (u >= S2_U0 && u < S2_U1) {
            if (h >= SOFT_H0 && h <= SOFT_H1) {
                int i = (int) ((u - S2_U0) / ((S2_U1 - S2_U0) / SOFTKEYS.length));
                return new Hit("soft", i, SOFTKEYS[Math.min(i, SOFTKEYS.length - 1)], 0);
            }
            int row = (int) Math.floor((CUE_TOP - h) / CUE_ROW_H);
            if (row >= 0 && row < CUE_ROWS) {
                return new Hit("cue", row, null, 0);
            }
        }
        return null;
    }

    /** First cue key shown in the cue list (keeps the current cue in view). */
    public static java.util.List<Integer> visibleCues(DeskEngine e) {
        java.util.List<Integer> all = new java.util.ArrayList<>(e.cues.keySet());
        int idx = Math.max(0, all.indexOf(e.current));
        int start = Math.max(0, Math.min(idx - 2, all.size() - CUE_ROWS));
        return all.subList(start, Math.min(all.size(), start + CUE_ROWS));
    }
}
