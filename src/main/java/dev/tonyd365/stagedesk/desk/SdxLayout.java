package dev.tonyd365.stagedesk.desk;

import dev.tonyd365.stagedesk.desk.DeskLayout.Hit;
import dev.tonyd365.stagedesk.desk.DeskLayout.Key;
import java.util.ArrayList;
import java.util.List;

/**
 * The SD-X surface: a larger flagship-style desk, eight blocks wide, driving the same engine and
 * displays as the SD-1. Panel coordinates as DeskLayout (u across, depth from the front, h up; 1/16 block).
 * Left to right on the deck: fader wing (ten motorised faders with scroll wheels, two fader displays,
 * four rows of ten target keys), centre (encoder display, six large encoders, eight mini encoders and a
 * navigation encoder), right (main playback pair with Go/Back, keypad touchscreen, keypad, level wheel).
 * The two large touchscreens sit on one articulating arm across the back.
 */
public final class SdxLayout {

    private SdxLayout() {
    }

    public static final int COLS = 8;
    public static final double WIDTH = COLS * 16, DECK = DeskLayout.DECK;
    /** The monitors are the SD-1's, moved right so the pair is centred on the wider desk. */
    public static final double SCR_SHIFT = (WIDTH - DeskLayout.WIDTH) / 2;

    // ---- fader wing ----
    public static final int FADERS = 10;
    public static final double F_U0 = 5.0, F_DU = 4.4, TRACK_D0 = 7.6, TRACK_LEN = 8.4, SCROLL_D0 = 16.6, SCROLL_D1 = 18.4;
    public static final double SEL_D0 = 18.9, SEL_LEN = 1.3, BUMP_D0 = 5.2, BUMP_LEN = 1.6, BTN_W = 1.3;
    public static final double FD_D0 = 20.8, FD_D1 = 24.6, FD_SPLIT = F_U0 + 4.5 * F_DU + F_DU / 2;
    public static final double TK_D0 = 25.0, TK_ROW = 1.45, TK_W = 1.75;
    public static final int TK_ROWS = 4;
    /** Fader page keys and the fader mode key, right of the wing. */
    public static final double PG_U0 = 49.4, PG_U1 = 53.4, PGUP_D0 = 14.6, PGDN_D0 = 11.8, MODE_D0 = 8.6, PG_LEN = 2.2;

    public static double faderU(int i) {
        return F_U0 + i * F_DU;
    }

    // ---- centre: encoders ----
    public static final double ED_U0 = 57.0, ED_U1 = 85.0, ED_D0 = 20.2, ED_D1 = 30.4;
    public static final double ENC_D = 15.6, ENC_R = 1.9, MINI_D = 9.8, MINI_R = 1.0, NAV_U = 82.6, NAV_D = 6.0;

    public static double encU(int i) {
        return ED_U0 + 2.4 + i * 4.65;
    }

    public static double miniU(int i) {
        return ED_U0 + 1.6 + i * 3.4;
    }

    // ---- right: main playback, keypad touchscreen, keypad, level wheel ----
    public static final double KX = 30.0;
    public static final double A_U = 87.6, B_U = 90.4, MT_D0 = 15.6, MT_D1 = 24.0;
    public static final double GO_U0 = 86.6, GO_U1 = 91.4, STOP_D0 = 11.8, STOP_D1 = 13.6, GO_D0 = 8.0, GO_D1 = 10.8;
    public static final double KT_U0 = DeskLayout.PX_U0 + KX, KT_U1 = 125.4, KT_D0 = 27.6, KT_D1 = 30.8;
    public static final double WH_U0 = DeskLayout.WH_U0 + KX, WH_U1 = DeskLayout.WH_U1 + KX, WH_D0 = DeskLayout.WH_D0, WH_D1 = DeskLayout.WH_D1;
    public static final double WELL_U0 = DeskLayout.WELL_U0 + KX, WELL_U1 = DeskLayout.WELL_U1 + KX;
    public static final double NET_U0 = 57, NET_U1 = 79, NET_D0 = 1.2, NET_D1 = 4.6;

    /** The SD-1 keypad, moved to the right of the deck. */
    public static final List<Key> KEYS = new ArrayList<>();

    static {
        for (Key k : DeskLayout.KEYS) {
            // the first band's softkeys live on the keypad touchscreen here
            if (!k.key().startsWith("SK") && !k.key().equals("MORESK")) {
                KEYS.add(new Key(k.key(), k.u0() + KX, k.u1() + KX, k.d0(), k.d1()));
            }
        }
    }

    /** Fader i of the wing, on the current page, as an engine fader (0-39). */
    public static int engineFader(int page, int i) {
        return page * FADERS + i;
    }

    /** Target key (row r from the top, column c): Direct Selects bank and item. */
    public static int[] target(int r, int c) {
        return new int[] {r % 3, (r / 3) * 10 + c};
    }

    private static double level(double d, double d0, double d1) {
        return Math.max(0, Math.min(100, (d - d0) / (d1 - d0) * 100));
    }

    public static Hit deck(double u, double d, int netRows, int page) {
        if (u >= NET_U0 && u <= NET_U1) {
            for (int i = 0; i < netRows; i++) {
                if (d >= DeskLayout.netRowD0(i) && d < DeskLayout.netRowD0(i) + DeskLayout.NET_ROW) {
                    return new Hit("netpick", i, null, 0);
                }
            }
            if (d >= NET_D0 && d <= NET_D1) {
                return new Hit("net", 0, null, 0);
            }
        }
        for (int i = 0; i < FADERS; i++) {
            double c = faderU(i);
            if (Math.abs(u - c) <= 1.4) {
                int f = engineFader(page, i);
                if (d >= BUMP_D0 && d < BUMP_D0 + BUMP_LEN) {
                    return new Hit("bump", f, null, 0);
                }
                if (d >= SEL_D0 && d < SEL_D0 + SEL_LEN) {
                    return new Hit("select", f, null, 0);
                }
                if (d >= SCROLL_D0 && d <= SCROLL_D1) {
                    // the scroll wheel: up or down a step per click, or the mouse wheel
                    return new Hit("fscroll", f, null, d > (SCROLL_D0 + SCROLL_D1) / 2 ? 5 : -5);
                }
                if (d >= TRACK_D0 - 0.5 && d <= TRACK_D0 + TRACK_LEN + 0.5) {
                    return new Hit("fader", f, null, level(d, TRACK_D0, TRACK_D0 + TRACK_LEN));
                }
            }
            if (Math.abs(u - c) <= TK_W / 2 + 0.2) {
                for (int r = 0; r < TK_ROWS; r++) {
                    double d0 = TK_D0 + (TK_ROWS - 1 - r) * TK_ROW;
                    if (d >= d0 && d < d0 + TK_ROW - 0.2) {
                        int[] t = target(r, i);
                        return new Hit("target", t[0] * 100 + t[1], null, 0);
                    }
                }
            }
        }
        if (u >= PG_U0 && u <= PG_U1) {
            if (d >= PGUP_D0 && d <= PGUP_D0 + PG_LEN) {
                return new Hit("xpage", 0, null, 1);
            }
            if (d >= PGDN_D0 && d <= PGDN_D0 + PG_LEN) {
                return new Hit("xpage", 0, null, -1);
            }
            if (d >= MODE_D0 && d <= MODE_D0 + PG_LEN) {
                return new Hit("fswitch", 0, null, 0);
            }
        }
        for (int i = 0; i < 6; i++) {
            if (Math.abs(u - encU(i)) <= ENC_R && Math.abs(d - ENC_D) <= ENC_R) {
                return new Hit("enc", i, null, d > ENC_D ? 2 : -2);
            }
        }
        for (int i = 0; i < 8; i++) {
            if (Math.abs(u - miniU(i)) <= MINI_R && Math.abs(d - MINI_D) <= MINI_R) {
                // mini encoders 1-4 pick the encoder page, 5-8 the fixture actions
                return i < 4 ? new Hit("encpage", i, null, 0) : new Hit("mlact", i - 4, null, 0);
            }
        }
        if (Math.abs(u - NAV_U) <= MINI_R && Math.abs(d - NAV_D) <= MINI_R) {
            return new Hit("wheel", 0, null, d > NAV_D ? 1 : -1);
        }
        if (d >= MT_D0 - 0.6 && d <= MT_D1 + 0.6) {
            if (Math.abs(u - A_U) <= 1.2) {
                return new Hit("master", 0, null, level(d, MT_D0, MT_D1));
            }
            if (Math.abs(u - B_U) <= 1.2) {
                return new Hit("rate", 0, null, level(d, MT_D0, MT_D1));
            }
        }
        if (u >= GO_U0 && u <= GO_U1) {
            if (d >= STOP_D0 && d <= STOP_D1) {
                return new Hit("key", 0, "BACK", 0);
            }
            if (d >= GO_D0 && d <= GO_D1) {
                return new Hit("key", 0, "GO", 0);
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

    /** Keypad touchscreen (flat, at the back of the keypad): softkeys and More SK. */
    public static Hit keypadScreen(double u, double d, DeskEngine e) {
        if (u < KT_U0 || u > KT_U1 || d < KT_D0 || d > KT_D1) {
            return null;
        }
        String[] sk = DeskLayout.softkeys(e);
        int i = (int) ((u - KT_U0) / ((KT_U1 - KT_U0) / (sk.length + 1)));
        return i >= sk.length ? new Hit("key", 0, "MORESK", 0) : new Hit("soft", i, sk[i], 0);
    }

    /** A click: the monitors (the SD-1's, shifted), else the deck and its flat touchscreens. */
    public static Hit ray(double ou, double od, double oh, double vu, double vd, double vh, DeskEngine e, int netRows, int page) {
        Hit h = DeskLayout.rayScreens(ou - SCR_SHIFT, od, oh, vu, vd, vh, e);
        if (h != null) {
            return h;
        }
        if (vh < 0) {
            double t = (DECK - oh) / vh, u = ou + vu * t, d = od + vd * t;
            Hit k = keypadScreen(u, d, e);
            return k != null ? k : deck(u, d, netRows, page);
        }
        return null;
    }
}
