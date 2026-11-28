package dev.tonyd365.stagedesk.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tonyd365.stagedesk.desk.DeskBlock;
import dev.tonyd365.stagedesk.desk.DeskBlockEntity;
import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.DeskLayout;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

import static dev.tonyd365.stagedesk.desk.DeskLayout.*;

/** Draws the whole SD-1 (all twelve blocks) from its front-left block. */
public class DeskRenderer implements BlockEntityRenderer<DeskBlockEntity> {

    private static final int BODY = 0x26292E, DECK_C = 0x17191C, TRIM = 0xFF8A2A, GLASS = 0x000000, FB = PanelDraw.FULL_BRIGHT;
    private static final int TXT = 0xFFE8ECF2, DIM = 0xFF7A808A, CYAN = 0xFF6FD3FF;

    @Override
    public boolean shouldRenderOffScreen(DeskBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    private static double cw(String s, double size, double u0, double u1) {
        return (u0 + u1) / 2 - PanelDraw.width(s, size) / 2;
    }

    @Override
    public void render(DeskBlockEntity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        DeskEngine e = be.engine;
        PanelDraw p = PanelDraw.begin(pose, buf, be.getBlockState().getValue(DeskBlock.FACING));
        // body: deck (front row) and the display bridge (back row)
        p.box(0, WIDTH, 0, 16, 0, DECK - 0.4, BODY, light);
        p.box(0.3, WIDTH - 0.3, 0.3, 15.7, DECK - 0.4, DECK, DECK_C, light);
        p.box(0, WIDTH, 0, 0.6, DECK - 0.5, DECK + 0.1, TRIM, light);
        p.box(0, WIDTH, 16, 32, 0, SCR_H0, BODY, light);
        p.box(0, WIDTH, SCR_D0 + SCR_DD * SCR_LEN, 32, 0, 16, BODY, light);
        p.box(0, WIDTH, 31.2, 32, 15.6, 16.2, TRIM, light);
        p.topText("StageDesk SD-1", WIDTH - 22, 30.5, 16, 1.4, 0xFFFF8A2A);
        // dividers between sections
        for (double u : new double[] {48.4, 64.6, 71.2}) {
            p.box(u - 0.1, u + 0.1, 0.8, 15.4, DECK, DECK + 0.05, 0x3A3E45, light);
        }

        // 40 faders in two rows, each with bump and select buttons
        for (int i = 0; i < DeskEngine.SUBS; i++) {
            double c = faderU(i), d0 = faderD0(i);
            int lvl = e.subBump[i] ? 100 : e.subLevel[i];
            fader(p, c, d0 + TRACK_OFF, d0 + TRACK_OFF + TRACK_LEN, lvl, 0xD8DCE2, light);
            boolean loaded = false;
            for (byte b : e.subContent[i]) {
                loaded |= b != 0;
            }
            p.box(c - 0.9, c + 0.9, d0, d0 + BTN_D, DECK, DECK + 0.4, e.subBump[i] ? 0xFFD54A : 0x3A3D44, e.subBump[i] ? FB : light);
            p.box(c - 0.9, c + 0.9, d0 + SEL_OFF, d0 + SEL_OFF + BTN_D, DECK, DECK + 0.4, loaded ? 0x2C6E9E : 0x30343B, loaded ? FB : light);
            String n = Integer.toString(i + 1);
            p.topText(n, c - PanelDraw.width(n, 0.5) / 2, d0 + 0.65, DECK + 0.4, 0.5, 0xFFB0B6C0);
        }
        p.topText("Faders 1-20", faderU(0) - 0.9, 15.6, DECK, 0.5, DIM);
        p.topText("Faders 21-40", faderU(0) - 0.9, 7.75, DECK, 0.5, DIM);

        // master pair, Stop/Back and Go
        fader(p, A_U, MT_D0, MT_D1, e.master, 0xFF8A2A, light);
        fader(p, B_U, MT_D0, MT_D1, e.rate, 0xFF8A2A, light);
        p.topText("Master", cw("Master", 0.5, A_U - 1, A_U + 1), 15.4, DECK, 0.5, DIM);
        p.topText("Rate", cw("Rate", 0.5, B_U - 1, B_U + 1), 15.4, DECK, 0.5, DIM);
        p.box(BACK_U0, BACK_U1, PB_D0, PB_D1, DECK, DECK + 0.6, 0xE0A21E, light);
        p.topText("Stop", cw("Stop", 0.7, BACK_U0, BACK_U1), PB_D1 - 1.0, DECK + 0.6, 0.7, 0xFF2A1A00);
        p.topText("Back", cw("Back", 0.7, BACK_U0, BACK_U1), PB_D1 - 2.2, DECK + 0.6, 0.7, 0xFF2A1A00);
        p.box(GO_U0, GO_U1, PB_D0, PB_D1, DECK, DECK + 0.8, 0x2FBF5A, FB);
        p.topText("Go", cw("Go", 1.3, GO_U0, GO_U1), PB_D1 - 1.3, DECK + 0.8, 1.3, 0xFF0B2A12);

        // Grand Master and Blackout
        fader(p, GM_U, MT_D0, MT_D1, e.grandMaster, 0xE04848, light);
        p.topText("GM", cw("GM", 0.5, GM_U - 1, GM_U + 1), 15.4, DECK, 0.5, DIM);
        p.box(BO_U0, BO_U1, BO_D0, BO_D1, DECK, DECK + 0.5, e.blackout ? 0xFF3030 : 0x5A1E1E, e.blackout ? FB : light);
        p.topText("B.O.", cw("B.O.", 0.6, BO_U0, BO_U1), BO_D1 - 1.0, DECK + 0.5, 0.6, TXT);

        // level wheel: a drum rolling front to back, its ribs follow the wheel position
        p.box(WH_U0 - 0.4, WH_U1 + 0.4, WH_D0 - 0.4, WH_D1 + 0.4, DECK, DECK + 0.2, 0x0C0D0F, light);
        p.box(WH_U0, WH_U1, WH_D0 + 0.6, WH_D1 - 0.6, DECK, DECK + 1.3, 0x2A2C30, light);
        double off = Math.floorMod(e.wheelPos, 4) * 0.3;
        for (double d = WH_D0 + 0.9 + off; d < WH_D1 - 0.7; d += 1.2) {
            p.box(WH_U0, WH_U1, d, d + 0.25, DECK + 1.3, DECK + 1.4, 0x55595F, light);
        }
        p.topText("Level", cw("Level", 0.5, WH_U0, WH_U1), 15.0, DECK, 0.5, DIM);

        // keypad (keys repeated across a row or down a column are one bigger key)
        for (int r = 0; r < KEYS.length; r++) {
            for (int c = 0; c < 6; c++) {
                String k = KEYS[r][c];
                if (c > 0 && KEYS[r][c - 1].equals(k) || r > 0 && KEYS[r - 1][c].equals(k)) {
                    continue;
                }
                int w = 1, h = 1;
                while (c + w < 6 && KEYS[r][c + w].equals(k)) {
                    w++;
                }
                while (r + h < KEYS.length && KEYS[r + h][c].equals(k)) {
                    h++;
                }
                double u0 = KEY_U0 + c * KEY_W + 0.2, u1 = KEY_U0 + (c + w) * KEY_W - 0.2;
                double d1 = KEY_D_TOP - r * KEY_ROW_D - 0.2, d0 = KEY_D_TOP - (r + h) * KEY_ROW_D + 0.2;
                boolean num = Character.isDigit(k.charAt(0)) || k.equals(".");
                int col = num ? 0x4A4E57 : k.equals("ENTER") ? 0x2C6E9E : k.equals("REC") ? 0xA23434
                        : k.equals("CLR") ? 0x6A4A1A : 0x2F3238;
                p.box(u0, u1, d0, d1, DECK, DECK + 0.45, col, light);
                String l = keyLabel(k);
                double s = l.length() > 5 ? 0.45 : l.length() > 3 ? 0.55 : 0.8;
                p.topText(l, cw(l, s, u0, u1), (d0 + d1) / 2 + s / 2, DECK + 0.45, s, TXT);
            }
        }

        // the two displays, tilted back toward the operator
        p.tilt(SCR_D0, SCR_H0, TILT_DEG);
        p.box(0.6, WIDTH - 0.6, 0, 1.4, 0, SCR_LEN, 0x15171B, light);
        for (double[] s : new double[][] {{S1_U0, S1_U1}, {S2_U0, S2_U1}}) {
            p.box(s[0], s[1], -0.05, 0, GLASS_S0, GLASS_S1, GLASS, FB);
        }
        live(p, e);
        psd(p, e);
        p.untilt();
        p.end();
    }

    private static void fader(PanelDraw p, double c, double t0, double t1, int level, int cap, int light) {
        p.box(c - 0.2, c + 0.2, t0, t1, DECK, DECK + 0.05, 0x050506, light);
        double d = t0 + (t1 - t0) * level / 100.0;
        p.box(c - 0.8, c + 0.8, d - 0.45, d + 0.45, DECK, DECK + 1.0, cap, light);
    }

    private static final double Z = -0.06;

    private static void bar(PanelDraw p, double u0, double u1, double s0, double s1, int rgb) {
        p.box(u0, u1, Z - 0.01, Z, s0, s1, rgb, FB);
    }

    /** Live channel display: tab header, channel grid, command line, softkeys. */
    private static void live(PanelDraw p, DeskEngine e) {
        bar(p, S1_U0, S1_U1, TITLE_S - 0.9, GLASS_S1, 0x1C2733);
        String tab = e.patchMode ? "Patch" : "Live";
        p.frontText(tab + ": Channel", S1_U0 + 0.5, TITLE_S + 0.05, Z - 0.02, 0.7, CYAN);
        String right = "Univ " + (e.universe + 1) + (e.highlight ? "  HIGHLIGHT" : "") + (e.blackout ? "  BLACKOUT" : "");
        p.frontText(right, S1_U1 - 0.5 - PanelDraw.width(right, 0.6), TITLE_S, Z - 0.02, 0.6, e.blackout ? 0xFFFF5050 : DIM);
        double cw = (S1_U1 - S1_U0) / GRID_COLS;
        for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
            int row = ch / GRID_COLS, col = ch % GRID_COLS;
            double u = S1_U0 + col * cw, s = GRID_TOP - row * GRID_ROW_H;
            boolean sel = false;
            for (int x : e.selection) {
                sel |= x == ch;
            }
            bar(p, u + 0.15, u + cw - 0.15, s - GRID_ROW_H + 0.15, s - 0.1, sel ? 0x3A3410 : 0x101418);
            p.frontText(Integer.toString(ch + 1), u + 0.35, s - 0.2, Z - 0.02, 0.5, sel ? 0xFFFFE070 : DIM);
            String v;
            int color;
            if (e.patchMode) {
                v = e.patch[ch] == 0 ? "--" : Integer.toString(e.patch[ch]);
                color = 0xFFFFB070;
            } else {
                int out = Math.round(e.output(ch));
                v = out == 0 ? "" : out >= 100 ? "Full" : Integer.toString(out);
                color = e.prog[ch] >= 0 ? 0xFFFF5050 : e.sub(ch) > e.base(ch) ? 0xFFFFD54A : 0xFF6E9CFF;
            }
            p.frontText(v, u + cw - 0.4 - PanelDraw.width(v, 0.75), s - 0.75, Z - 0.02, 0.75, color);
        }
        // command line, as on the real software: the mode, then the command
        bar(p, S1_U0, S1_U1, CMD_S - 1.1, CMD_S + 0.2, 0x0B0F14);
        String cmd = (e.patchMode ? "PATCH: " : "LIVE: ") + e.commandLine() + "_";
        p.frontText(cmd, S1_U0 + 0.5, CMD_S - 0.05, Z - 0.02, 0.85, TXT);
        p.frontText(e.message, S1_U0 + 0.5, MSG_S - 0.1, Z - 0.02, 0.55, e.message.startsWith("Error") ? 0xFFFF6060 : DIM);
        double w = (S1_U1 - S1_U0) / SOFTKEYS.length;
        for (int i = 0; i < SOFTKEYS.length; i++) {
            double u0 = S1_U0 + i * w + 0.25;
            String k = SOFTKEYS[i];
            boolean on = k.equals("PATCH") && e.patchMode || k.equals("HILITE") && e.highlight || k.equals("LOWLT") && e.lowlight;
            bar(p, u0, u0 + w - 0.5, SOFT_S0, SOFT_S1, on ? 0x8A5A20 : 0x263445);
            String l = keyLabel(k);
            p.frontText(l, cw(l, 0.6, u0, u0 + w - 0.5), SOFT_S1 - 0.25, Z - 0.03, 0.6, TXT);
        }
    }

    /** Playback status display: active/pending cue with fade progress, cue list, fader status. */
    private static void psd(PanelDraw p, DeskEngine e) {
        bar(p, S2_U0, S2_U1, TITLE_S - 0.9, GLASS_S1, 0x1C2733);
        p.frontText("Playback Status", S2_U0 + 0.5, TITLE_S + 0.05, Z - 0.02, 0.7, CYAN);
        String cur = e.current >= 0 ? DeskEngine.cueName(e.current) : "-";
        Integer next = e.current < 0 ? (e.cues.isEmpty() ? null : e.cues.firstKey()) : e.cues.higherKey(e.current);
        p.frontText("Active Cue " + cur, S2_U0 + 0.5, 9.9, Z - 0.02, 0.85, 0xFF6CFF8E);
        p.frontText("Pending " + (next == null ? "-" : DeskEngine.cueName(next)), S2_U0 + 22, 9.9, Z - 0.02, 0.85, 0xFFFFD54A);
        double pct = e.fading() ? e.fadeElapsed / Math.max(1, e.fadeTicks) : (e.current >= 0 ? 1 : 0);
        bar(p, S2_U0 + 0.5, S2_U1 - 0.5, 8.3, 8.6, 0x1A1E24);
        bar(p, S2_U0 + 0.5, S2_U0 + 0.5 + (S2_U1 - S2_U0 - 1) * pct, 8.28, 8.62, e.fadePaused ? 0xE0A21E : 0x2FBF5A);
        // column header
        double[] col = {S2_U0 + 1.5, S2_U0 + 8, S2_U0 + 14, S2_U0 + 20, S2_U0 + 27};
        String[] head = {"Cue", "Up", "Down", "Chans", "Status"};
        for (int i = 0; i < head.length; i++) {
            p.frontText(head[i], col[i], CUE_TOP + 0.6, Z - 0.02, 0.55, DIM);
        }
        List<Integer> vis = DeskLayout.visibleCues(e);
        for (int r = 0; r < vis.size(); r++) {
            int k = vis.get(r);
            DeskEngine.Cue c = e.cues.get(k);
            int on = 0;
            for (byte b : c.levels) {
                on += b != 0 ? 1 : 0;
            }
            boolean isCur = k == e.current;
            double s = CUE_TOP - r * CUE_ROW_H;
            if (isCur) {
                bar(p, S2_U0 + 0.3, S2_U1 - 0.3, s - CUE_ROW_H + 0.1, s, 0x103018);
            }
            int color = isCur ? 0xFF6CFF8E : next != null && k == next ? 0xFFFFD54A : TXT;
            String t = (c.time / 10F) + "";
            String[] cells = {DeskEngine.cueName(k), t, t, Integer.toString(on), isCur ? (e.fading() ? "Fading" : "Active") : next != null && k == next ? "Pending" : ""};
            for (int i = 0; i < cells.length; i++) {
                p.frontText(cells[i], col[i], s - 0.2, Z - 0.02, 0.65, color);
            }
        }
        if (vis.isEmpty()) {
            p.frontText("No cues. Record Cue 1 Enter", S2_U0 + 1.5, CUE_TOP - 0.2, Z - 0.02, 0.65, DIM);
        }
        String st = "Master " + e.master + "%   Rate " + e.rate + "%   GM " + e.grandMaster + "%" + (e.blackout ? "   B.O." : "");
        bar(p, S2_U0, S2_U1, SOFT_S0, SOFT_S1, 0x0B0F14);
        p.frontText(st, S2_U0 + 0.5, SOFT_S1 - 0.25, Z - 0.02, 0.6, TXT);
    }
}
