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

    private static final int FRAME = 0x2B2D31, PALM = 0x222427, PLATE = 0x8E9BAD, KEY = 0x2A2C30, KEY_NUM = 0x34373C;
    private static final int GLASS = 0x000000, FB = PanelDraw.FULL_BRIGHT;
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
        // body: dark frame and palm rest, blue-grey top plate
        p.box(0, WIDTH, 0, 32, 0, DECK - 0.3, FRAME, light);
        p.box(0, WIDTH, 0, PALM_D, 0, DECK + 0.3, PALM, light);
        p.box(1.2, WIDTH - 1.2, PALM_D, 31, DECK - 0.3, DECK, PLATE, light);
        p.box(0, WIDTH, 31, 32, DECK - 0.3, DECK + 0.4, FRAME, light);
        p.box(0, 1.2, PALM_D, 32, DECK - 0.3, DECK + 0.4, FRAME, light);
        p.box(WIDTH - 1.2, WIDTH, PALM_D, 32, DECK - 0.3, DECK + 0.4, FRAME, light);
        p.topText("StageDesk SD-1", 63.3, 29.0, DECK, 1.7, 0xFF3A3F47);

        // 40 faders: track, cap, select button and bump button (with its LED) under each
        for (int i = 0; i < DeskEngine.SUBS; i++) {
            double c = faderU(i);
            int lvl = e.subBump[i] ? 100 : e.subLevel[i];
            fader(p, c, trackD0(i), trackD0(i) + TRACK_LEN, lvl, 0x3A3D42, light);
            boolean loaded = false;
            for (byte b : e.subContent[i]) {
                loaded |= b != 0;
            }
            p.box(c - BTN_W, c + BTN_W, selD0(i), selD0(i) + SEL_LEN, DECK, DECK + 0.4, KEY, light);
            p.box(c - BTN_W, c + BTN_W, bumpD0(i), bumpD0(i) + BUMP_LEN, DECK, DECK + 0.4, KEY, light);
            int led = e.subBump[i] ? 0xFFF04A : loaded ? 0x9AA82A : 0x2A2C20;
            p.box(c - 0.2, c + 0.2, bumpD0(i) + BUMP_LEN - 0.7, bumpD0(i) + BUMP_LEN - 0.3, DECK + 0.4, DECK + 0.5, led, e.subBump[i] || loaded ? FB : light);
        }

        // centre column: paging knob, Master button, fader pair, Stop, Go
        double cu = (C_U0 + C_U1) / 2;
        p.box(cu - 0.9, cu + 0.9, KNOB_D - 0.9, KNOB_D + 0.9, DECK, DECK + 1.2, 0x1A1B1E, light);
        for (int k = 0; k < 4; k++) {
            p.box(C_U1 - 0.6, C_U1 - 0.2, KNOB_D - 1.2 + k * 0.8, KNOB_D - 0.9 + k * 0.8, DECK, DECK + 0.1, 0x4A4E44, light);
        }
        p.box(C_U0, C_U1, MASTER_D0, MASTER_D1, DECK, DECK + 0.45, KEY, light);
        p.topText("Master", cw("Master", 0.5, C_U0, C_U1), MASTER_D1 - 0.45, DECK + 0.45, 0.5, TXT);
        fader(p, A_U, MT_D0, MT_D1, e.master, 0x3A3D42, light);
        fader(p, B_U, MT_D0, MT_D1, e.rate, 0x3A3D42, light);
        p.box(C_U0, C_U1, STOP_D0, STOP_D1, DECK, DECK + 0.45, KEY, light);
        p.box(cu - 0.35, cu + 0.35, STOP_D0 + 0.4, STOP_D1 - 0.4, DECK + 0.45, DECK + 0.5, 0xE8ECF2, light);
        p.box(C_U0, C_U1, GO_D0, GO_D1, DECK, DECK + 0.45, KEY, light);
        p.topText(">", cw(">", 0.9, C_U0, C_U1), GO_D1 - 0.3, DECK + 0.45, 0.9, e.fading() ? 0xFF6CFF8E : TXT);

        // keys
        for (DeskLayout.Key k : KEYS) {
            boolean num = Character.isDigit(k.key().charAt(0)) || k.key().equals(".");
            p.box(k.u0(), k.u1(), k.d0(), k.d1(), DECK, DECK + 0.45, num ? KEY_NUM : KEY, light);
            String l = keyLabel(k.key());
            double sz = l.length() > 6 ? 0.32 : l.length() > 4 ? 0.38 : l.length() > 2 ? 0.45 : 0.7;
            boolean on = k.key().equals("BO") && e.blackout || k.key().equals("HILITE") && e.highlight || k.key().equals("LOWLT") && e.lowlight;
            p.topText(l, cw(l, sz, k.u0(), k.u1()), (k.d0() + k.d1()) / 2 + sz / 2, DECK + 0.45, sz, on ? 0xFFFFD54A : TXT);
        }

        // level wheel: a drum in a recessed well, its ribs follow the wheel
        p.box(WELL_U0, WELL_U1, WELL_D0, WELL_D1, DECK - 0.3, DECK + 0.32, 0x141518, light);
        p.box(WH_U0, WH_U1, WH_D0, WH_D1, DECK, DECK + 2.2, 0x26282C, light);
        double off = Math.floorMod(e.wheelPos, 4) * 0.3;
        for (double d = WH_D0 + 0.3 + off; d < WH_D1 - 0.3; d += 1.2) {
            p.box(WH_U0 - 0.05, WH_U1 + 0.05, d, d + 0.25, DECK + 2.2, DECK + 2.3, 0x4A4D52, light);
        }

        // DMX network dropdown, bottom right; its list opens upward over the deck
        p.box(NET_U0, NET_U1, NET_D0, NET_D1, DECK + 0.3, DECK + 0.6, 0x101114, light);
        String nn = "DMX: " + (be.netName.isEmpty() ? "none" : be.netName);
        p.topText(nn, NET_U0 + 0.5, NET_D1 - 1.0, DECK + 0.6, 0.8, 0xFFFFB070);
        p.topText(be.netOpen ? "^" : "v", NET_U1 - 1.4, NET_D1 - 1.0, DECK + 0.6, 0.8, TXT);
        if (be.netOpen) {
            for (int i = 0; i < be.netNames.size(); i++) {
                double d0 = netRowD0(i);
                p.box(NET_U0, NET_U1, d0, d0 + NET_ROW - 0.1, DECK + 1.6, DECK + 1.8, 0x1E2A3A, FB);
                p.topText(be.netNames.get(i), NET_U0 + 0.5, d0 + NET_ROW - 0.5, DECK + 1.8, 0.8, TXT);
            }
        }

        // monitors on stands behind the desk
        for (double[] m : new double[][] {{S1_U0, S1_U1}, {S2_U0, S2_U1}}) {
            double mu = (m[0] + m[1]) / 2;
            p.box(mu - 5, mu + 5, 37, 44, 0, 0.6, 0x111214, light);
            p.box(mu - 1.2, mu + 1.2, 40, 41.4, 0.6, 14, 0x111214, light);
        }
        // the two displays, tilted back toward the operator
        p.tilt(SCR_D0, SCR_H0, TILT_DEG);
        for (double[] s : new double[][] {{S1_U0, S1_U1}, {S2_U0, S2_U1}}) {
            p.box(s[0] - 0.6, s[1] + 0.6, 0, 1.0, 0, SCR_LEN, 0x111214, light);
            p.box(s[0], s[1], -0.05, 0, GLASS_S0, GLASS_S1, GLASS, FB);
        }
        live(p, e);
        psd(p, e);
        p.untilt();
        p.end();
    }

    private static void fader(PanelDraw p, double c, double t0, double t1, int level, int cap, int light) {
        p.box(c - 0.15, c + 0.15, t0, t1, DECK, DECK + 0.05, 0x101114, light);
        double d = t0 + (t1 - t0) * level / 100.0;
        p.box(c - 0.55, c + 0.55, d - 0.5, d + 0.5, DECK, DECK + 1.4, cap, light);
    }

    private static final double Z = -0.06;

    private static void bar(PanelDraw p, double u0, double u1, double s0, double s1, int rgb) {
        p.box(u0, u1, Z - 0.01, Z, s0, s1, rgb, FB);
    }

    /** Live channel display: tab header, channel grid, command line, softkeys. */
    private static void live(PanelDraw p, DeskEngine e) {
        bar(p, S1_U0, S1_U1, TITLE_S - 1.4, GLASS_S1, 0x1C2733);
        String tab = e.patchMode ? "Patch" : "Live";
        p.frontText(tab + ": Channel", S1_U0 + 0.5, TITLE_S + 0.05, Z - 0.02, 1.1, CYAN);
        String right = "Univ " + (e.universe + 1) + (e.highlight ? "  HIGHLIGHT" : "") + (e.blackout ? "  BLACKOUT" : "");
        p.frontText(right, S1_U1 - 0.5 - PanelDraw.width(right, 0.9), TITLE_S, Z - 0.02, 0.9, e.blackout ? 0xFFFF5050 : DIM);
        double cw = (S1_U1 - S1_U0) / GRID_COLS;
        for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
            int row = ch / GRID_COLS, col = ch % GRID_COLS;
            double u = S1_U0 + col * cw, s = GRID_TOP - row * GRID_ROW_H;
            boolean sel = false;
            for (int x : e.selection) {
                sel |= x == ch;
            }
            bar(p, u + 0.15, u + cw - 0.15, s - GRID_ROW_H + 0.15, s - 0.1, sel ? 0x3A3410 : 0x101418);
            p.frontText(Integer.toString(ch + 1), u + 0.35, s - 0.2, Z - 0.02, 0.8, sel ? 0xFFFFE070 : DIM);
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
            p.frontText(v, u + cw - 0.4 - PanelDraw.width(v, 1.2), s - 1.7, Z - 0.02, 1.2, color);
        }
        // command line, as on the real software: the mode, then the command
        bar(p, S1_U0, S1_U1, CMD_S - 1.7, CMD_S + 0.3, 0x0B0F14);
        String cmd = (e.patchMode ? "PATCH: " : "LIVE: ") + e.commandLine() + "_";
        p.frontText(cmd, S1_U0 + 0.5, CMD_S - 0.05, Z - 0.02, 1.3, TXT);
        p.frontText(e.message, S1_U0 + 0.5, MSG_S - 0.1, Z - 0.02, 0.85, e.message.startsWith("Error") ? 0xFFFF6060 : DIM);
        double w = (S1_U1 - S1_U0) / SOFTKEYS.length;
        for (int i = 0; i < SOFTKEYS.length; i++) {
            double u0 = S1_U0 + i * w + 0.25;
            String k = SOFTKEYS[i];
            boolean on = k.equals("PATCH") && e.patchMode || k.equals("HILITE") && e.highlight || k.equals("LOWLT") && e.lowlight;
            bar(p, u0, u0 + w - 0.5, SOFT_S0, SOFT_S1, on ? 0x8A5A20 : 0x263445);
            String l = keyLabel(k);
            p.frontText(l, cw(l, 0.9, u0, u0 + w - 0.5), SOFT_S1 - 0.25, Z - 0.03, 0.9, TXT);
        }
    }

    /** Playback status display: active/pending cue with fade progress, cue list, fader status. */
    private static void psd(PanelDraw p, DeskEngine e) {
        bar(p, S2_U0, S2_U1, TITLE_S - 1.4, GLASS_S1, 0x1C2733);
        p.frontText("Playback Status", S2_U0 + 0.5, TITLE_S + 0.05, Z - 0.02, 1.1, CYAN);
        String cur = e.current >= 0 ? DeskEngine.cueName(e.current) : "-";
        Integer next = e.current < 0 ? (e.cues.isEmpty() ? null : e.cues.firstKey()) : e.cues.higherKey(e.current);
        p.frontText("Active Cue " + cur, S2_U0 + 0.5, 23.2, Z - 0.02, 1.3, 0xFF6CFF8E);
        p.frontText("Pending " + (next == null ? "-" : DeskEngine.cueName(next)), S2_U0 + 26, 23.2, Z - 0.02, 1.3, 0xFFFFD54A);
        double pct = e.fading() ? e.fadeElapsed / Math.max(1, e.fadeTicks) : (e.current >= 0 ? 1 : 0);
        bar(p, S2_U0 + 0.5, S2_U1 - 0.5, 21.3, 21.8, 0x1A1E24);
        bar(p, S2_U0 + 0.5, S2_U0 + 0.5 + (S2_U1 - S2_U0 - 1) * pct, 21.25, 21.85, e.fadePaused ? 0xE0A21E : 0x2FBF5A);
        // column header
        double[] col = {S2_U0 + 1.5, S2_U0 + 11, S2_U0 + 19, S2_U0 + 28, S2_U0 + 36};
        String[] head = {"Cue", "Up", "Down", "Chans", "Status"};
        for (int i = 0; i < head.length; i++) {
            p.frontText(head[i], col[i], CUE_TOP + 1.3, Z - 0.02, 0.85, DIM);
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
                p.frontText(cells[i], col[i], s - 0.2, Z - 0.02, 1.0, color);
            }
        }
        if (vis.isEmpty()) {
            p.frontText("No cues. Record Cue 1 Enter", S2_U0 + 1.5, CUE_TOP - 0.2, Z - 0.02, 1.0, DIM);
        }
        String st = "Master " + e.master + "%   Rate " + e.rate + "%   GM " + e.grandMaster + "%" + (e.blackout ? "   B.O." : "");
        bar(p, S2_U0, S2_U1, SOFT_S0, SOFT_S1, 0x0B0F14);
        p.frontText(st, S2_U0 + 0.5, SOFT_S1 - 0.25, Z - 0.02, 0.9, TXT);
    }
}
