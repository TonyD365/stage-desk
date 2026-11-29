package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskBlockEntity;
import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.DeskLayout;
import dev.tonyd365.stagedesk.desk.SdxLayout;
import java.util.List;

import static dev.tonyd365.stagedesk.desk.SdxLayout.*;

/** Draws the SD-X: body, fader wing, encoders, keypad and playback, and the two monitors on one arm. */
final class SdxRenderer {

    private SdxRenderer() {
    }

    private static final int FRAME = 0x232528, PALM = 0x1C1E21, PLATE = 0x3A3F47, KEY = 0x2A2C30, KEY_NUM = 0x34373C, SCREEN = 0x05070A;
    private static final int FB = PanelDraw.FULL_BRIGHT, TXT = 0xFFE8ECF2, DIM = 0xFF7A808A, CYAN = 0xFF6FD3FF, AMBER = 0xFFFFB070;

    private static double cw(String s, double size, double u0, double u1) {
        return (u0 + u1) / 2 - PanelDraw.width(s, size) / 2;
    }

    private static void label(PanelDraw p, String s, double u0, double u1, double d, double h, double size, int c) {
        p.topText(s, cw(s, size, u0, u1), d, h, size, c);
    }

    static void draw(PanelDraw p, DeskBlockEntity be, int light, int tier) {
        DeskEngine e = be.engine;
        double dk = DECK;
        // body: frame, palm rest, dark top plate
        p.box(0, WIDTH, 0, 32, 0, dk - 0.3, FRAME, light);
        p.box(0, WIDTH, 0, DeskLayout.PALM_D - 1.5, 0, dk + 0.3, PALM, light);
        p.box(1.2, WIDTH - 1.2, DeskLayout.PALM_D - 1.5, 31, dk - 0.3, dk, PLATE, light);
        p.box(0, WIDTH, 31, 32, dk - 0.3, dk + 0.4, FRAME, light);
        p.box(0, 1.2, 0, 32, dk - 0.3, dk + 0.4, FRAME, light);
        p.box(WIDTH - 1.2, WIDTH, 0, 32, dk - 0.3, dk + 0.4, FRAME, light);
        // section dividers
        for (double u : new double[] {55.2, 85.6}) {
            p.box(u - 0.15, u + 0.15, DeskLayout.PALM_D - 1.5, 31, dk, dk + 0.05, 0x1A1C1F, light);
        }
        p.topText("StageDesk SD-X", 2, 2.6, dk + 0.3, 1.1, 0xFF5A606A);

        // fader wing: ten motorised faders with scroll wheels, select and bump keys
        for (int i = 0; i < FADERS; i++) {
            double c = faderU(i);
            int f = engineFader(be.xPage, i), fch = e.faderChannel(f), sub = e.faderSub(f);
            int lvl = fch >= 0 ? (e.chanFlash[fch] ? 100 : e.chanFader[fch]) : sub >= 0 ? (e.subBump[sub] ? 100 : e.subLevel[sub]) : 0;
            DeskRenderer.fader(p, c, TRACK_D0, TRACK_D0 + TRACK_LEN, lvl, 0x4A4D52, light);
            p.box(c - 1.1, c + 1.1, SCROLL_D0, SCROLL_D1, dk, dk + 0.9, 0x18191C, light);
            p.box(c - 1.0, c + 1.0, SCROLL_D0 + 0.3, SCROLL_D1 - 0.3, dk + 0.9, dk + 1.0, 0x2E5A8A, FB);
            boolean on = sub >= 0 ? e.subBump[sub] : fch >= 0 && e.chanFlash[fch];
            p.box(c - BTN_W, c + BTN_W, SEL_D0, SEL_D0 + SEL_LEN, dk, dk + 0.4, KEY, light);
            p.box(c - BTN_W, c + BTN_W, BUMP_D0, BUMP_D0 + BUMP_LEN, dk, dk + 0.4, on ? 0x6A5A10 : KEY, on ? FB : light);
            label(p, Integer.toString(f + 1), c - BTN_W, c + BTN_W, SEL_D0 + SEL_LEN - 0.35, dk + 0.4, 0.5, TXT);
        }
        // the two fader displays above the wing: what each fader holds and its level
        p.box(F_U0 - 2.2, FD_SPLIT - 0.2, FD_D0, FD_D1, dk, dk + 0.25, SCREEN, FB);
        p.box(FD_SPLIT + 0.2, faderU(FADERS - 1) + 2.2, FD_D0, FD_D1, dk, dk + 0.25, SCREEN, FB);
        for (int i = 0; i < FADERS; i++) {
            double c = faderU(i);
            int f = engineFader(be.xPage, i), fch = e.faderChannel(f), sub = e.faderSub(f);
            String what = fch >= 0 ? "Ch " + (fch + 1) : sub >= 0 ? "S" + (sub + 1) : "-";
            String lv = fch >= 0 ? e.chanFader[fch] + "%" : sub >= 0 ? e.subLevel[sub] + "%" : "";
            label(p, what, c - 2.1, c + 2.1, FD_D1 - 0.6, dk + 0.26, 0.55, CYAN);
            label(p, lv, c - 2.1, c + 2.1, FD_D1 - 1.6, dk + 0.26, 0.55, TXT);
        }
        label(p, "Page " + (be.xPage + 1) + "  " + DeskEngine.FADER_MODES[e.faderMode], F_U0 - 2, FD_SPLIT, FD_D0 + 1.0, dk + 0.26, 0.5, AMBER);
        // target keys: four rows of ten, each showing its Direct Selects item
        for (int r = 0; r < TK_ROWS; r++) {
            double d0 = TK_D0 + (TK_ROWS - 1 - r) * TK_ROW;
            for (int i = 0; i < FADERS; i++) {
                double c = faderU(i);
                int[] t = target(r, i);
                List<String[]> items = e.dsItems(t[0]);
                String name = t[1] < items.size() ? items.get(t[1])[0] : "";
                p.box(c - TK_W / 2, c + TK_W / 2, d0, d0 + TK_ROW - 0.2, dk, dk + 0.35, name.isEmpty() ? 0x15171A : 0x10243A, name.isEmpty() ? light : FB);
                if (!name.isEmpty()) {
                    label(p, name.length() > 7 ? name.substring(0, 7) : name, c - TK_W / 2, c + TK_W / 2, d0 + TK_ROW - 0.65, dk + 0.36, 0.3, TXT);
                }
            }
        }
        // fader page and mode keys
        String[][] pg = {{"Page", "Up"}, {"Page", "Down"}, {"Fader", "Mode"}};
        double[] pd = {PGUP_D0, PGDN_D0, MODE_D0};
        for (int k = 0; k < 3; k++) {
            p.box(PG_U0, PG_U1, pd[k], pd[k] + PG_LEN, dk, dk + 0.45, KEY, light);
            label(p, pg[k][0], PG_U0, PG_U1, pd[k] + PG_LEN - 0.4, dk + 0.45, 0.42, TXT);
            label(p, pg[k][1], PG_U0, PG_U1, pd[k] + PG_LEN - 1.0, dk + 0.45, 0.42, TXT);
        }

        // centre: encoder display, six large encoders, eight mini encoders, navigation encoder
        p.box(ED_U0, ED_U1, ED_D0, ED_D1, dk, dk + 0.3, SCREEN, FB);
        int[] ps = e.encParams();
        label(p, "Encoders: " + DeskEngine.ENC_PAGES[Math.max(0, Math.min(DeskEngine.ENC_PAGES.length - 1, e.encPage))], ED_U0, ED_U1, ED_D1 - 0.8, dk + 0.31, 0.6, AMBER);
        for (int i = 0; i < 6; i++) {
            double c = encU(i);
            String name = i < ps.length ? (ps[i] == DeskEngine.INT ? "Intens" : DeskEngine.PARAMS[ps[i]]) : "";
            String val = "";
            if (i < ps.length && e.selection.length > 0) {
                int ch = e.selection[0];
                val = Math.round(ps[i] == DeskEngine.INT ? e.output(ch) : e.paramOut(ch, ps[i])) + "%";
            }
            label(p, name, c - 2.3, c + 2.3, ED_D0 + 3.0, dk + 0.31, 0.5, TXT);
            label(p, val, c - 2.3, c + 2.3, ED_D0 + 1.8, dk + 0.31, 0.5, CYAN);
            p.box(c - ENC_R, c + ENC_R, ENC_D - ENC_R, ENC_D + ENC_R, dk, dk + 1.6, 0x18191C, light);
            p.box(c - 0.2, c + 0.2, ENC_D + ENC_R - 0.9, ENC_D + ENC_R - 0.2, dk + 1.6, dk + 1.7, 0xD8DCE2, light);
        }
        String[] mini = {"Int", "Focus", "Color", "Beam", "Home", "Center", "White", "Flip"};
        for (int i = 0; i < 8; i++) {
            double c = miniU(i);
            boolean on = i < 4 && e.encPage == i;
            p.box(c - MINI_R, c + MINI_R, MINI_D - MINI_R, MINI_D + MINI_R, dk, dk + 1.0, on ? 0x2E5A8A : 0x18191C, on ? FB : light);
            label(p, mini[i], c - 1.7, c + 1.7, MINI_D - MINI_R - 0.25, dk + 0.05, 0.4, DIM);
        }
        p.box(NAV_U - MINI_R, NAV_U + MINI_R, NAV_D - MINI_R, NAV_D + MINI_R, dk, dk + 1.0, 0x18191C, light);
        label(p, "Nav", NAV_U - 1.5, NAV_U + 1.5, NAV_D - MINI_R - 0.25, dk + 0.05, 0.4, DIM);

        // right: main playback pair, Back, Go
        DeskRenderer.fader(p, A_U, MT_D0, MT_D1, e.master, 0x4A4D52, light);
        DeskRenderer.fader(p, B_U, MT_D0, MT_D1, e.masterB, 0x4A4D52, light);
        label(p, "Main", GO_U0, GO_U1, MT_D1 + 1.4, dk, 0.45, DIM);
        p.box(GO_U0, GO_U1, STOP_D0, STOP_D1, dk, dk + 0.45, KEY, light);
        label(p, "Back", GO_U0, GO_U1, STOP_D1 - 0.55, dk + 0.45, 0.45, TXT);
        p.box(GO_U0, GO_U1, GO_D0, GO_D1, dk, dk + 0.45, e.fading() ? 0x1E5A2A : KEY, e.fading() ? FB : light);
        label(p, "GO", GO_U0, GO_U1, GO_D1 - 0.95, dk + 0.45, 0.8, TXT);

        // keypad touchscreen: the softkeys
        p.box(KT_U0, KT_U1, KT_D0, KT_D1, dk, dk + 0.3, SCREEN, FB);
        String[] sk = DeskLayout.softkeys(e);
        double kw = (KT_U1 - KT_U0) / (sk.length + 1);
        for (int i = 0; i <= sk.length; i++) {
            double u0 = KT_U0 + i * kw;
            p.box(u0 + 0.15, u0 + kw - 0.15, KT_D0 + 0.3, KT_D1 - 0.3, dk + 0.3, dk + 0.32, 0x1A2E44, FB);
            String s = i < sk.length ? DeskLayout.keyLabel(sk[i]).replace('\n', ' ') : "More";
            label(p, s.length() > 9 ? s.substring(0, 9) : s, u0, u0 + kw, KT_D0 + 1.9, dk + 0.33, 0.36, TXT);
        }

        // keypad (the SD-1's keys)
        for (DeskLayout.Key k : SdxLayout.KEYS) {
            boolean num = Character.isDigit(k.key().charAt(0)) || k.key().equals(".");
            boolean shortKey = DeskLayout.SHORT.contains(k.key());
            p.box(k.u0(), k.u1(), k.d0(), k.d1(), dk, dk + (shortKey ? 0.3 : 0.45), num ? KEY_NUM : KEY, light);
            String[] lines = DeskLayout.keyLabel(k.key()).split("\n");
            if (shortKey) {
                p.topText(lines[0], cw(lines[0], 0.55, k.u0(), k.u1()), k.d1() + 0.85, dk, 0.55, 0xFFB8BEC8);
                continue;
            }
            int longest = 0;
            for (String l : lines) {
                longest = Math.max(longest, l.length());
            }
            double sz = longest > 7 ? 0.3 : longest > 5 ? 0.34 : longest > 3 ? 0.4 : longest > 1 ? 0.5 : 0.7;
            double mid = (k.d0() + k.d1()) / 2, lh = sz * 1.15;
            int color = k.key().equals("HILITE") && e.highlight ? 0xFFFFD54A : TXT;
            for (int i = 0; i < lines.length; i++) {
                p.topText(lines[i], cw(lines[i], sz, k.u0(), k.u1()), mid + lines.length * lh / 2 - i * lh, dk + 0.45, sz, color);
            }
        }
        // level wheel in its well
        p.box(WELL_U0, WELL_U1, DeskLayout.WELL_D0, DeskLayout.WELL_D1, dk - 0.3, dk + 0.32, 0x141518, light);
        p.box(WH_U0, WH_U1, WH_D0, WH_D1, dk, dk + 2.2, 0x26282C, light);
        double off = Math.floorMod(e.wheelPos, 4) * 0.3;
        for (double d = WH_D0 + 0.3 + off; d < WH_D1 - 0.3; d += 1.2) {
            p.box(WH_U0 - 0.05, WH_U1 + 0.05, d, d + 0.25, dk + 2.2, dk + 2.3, 0x4A4D52, light);
        }

        // DMX network dropdown on the palm rest
        p.box(NET_U0, NET_U1, NET_D0, NET_D1, dk + 0.3, dk + 0.6, 0x101114, light);
        p.topText("DMX: " + (be.netName.isEmpty() ? "none" : be.netName), NET_U0 + 0.5, NET_D1 - 1.0, dk + 0.6, 0.8, AMBER);
        p.topText(be.netOpen ? "^" : "v", NET_U1 - 1.4, NET_D1 - 1.0, dk + 0.6, 0.8, TXT);
        if (be.netOpen) {
            for (int i = 0; i < be.netNames.size(); i++) {
                double d0 = DeskLayout.netRowD0(i);
                p.box(NET_U0, NET_U1, d0, d0 + DeskLayout.NET_ROW - 0.1, dk + 1.6, dk + 1.8, 0x1E2A3A, FB);
                p.topText(be.netNames.get(i), NET_U0 + 0.5, d0 + DeskLayout.NET_ROW - 0.5, dk + 1.8, 0.8, TXT);
            }
        }

        // the two large touchscreens on one articulating arm across the back
        double s0 = DeskLayout.S1_U0 + SCR_SHIFT, s1 = DeskLayout.S2_U1 + SCR_SHIFT;
        p.box(s0 + 8, s1 - 8, 37, 44, 0, 0.6, 0x111214, light);
        p.box((s0 + s1) / 2 - 2, (s0 + s1) / 2 + 2, 40, 41.6, 0.6, 12, 0x111214, light);
        p.box(s0 + 6, s1 - 6, 39.6, 42, 11, 13, 0x16181B, light);
        p.shift(SCR_SHIFT);
        p.tilt(DeskLayout.SCR_D0, DeskLayout.SCR_H0, DeskLayout.TILT_DEG);
        p.box(DeskLayout.S1_U0 - 0.6, DeskLayout.S2_U1 + 0.6, 0, 1.0, 0, DeskLayout.SCR_LEN, 0x111214, light);
        for (double[] s : new double[][] {{DeskLayout.S1_U0, DeskLayout.S1_U1}, {DeskLayout.S2_U0, DeskLayout.S2_U1}}) {
            p.box(s[0], s[1], -0.05, 0, DeskLayout.GLASS_S0, DeskLayout.GLASS_S1, 0x000000, FB);
        }
        if (tier < 2) {
            PanelDraw.drawText = tier == 0;
            DisplayRenderer.draw(p, be, 0);
            DisplayRenderer.draw(p, be, 1);
            PanelDraw.drawText = true;
        }
        p.untilt();
        p.untilt();
    }
}
