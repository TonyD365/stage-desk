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

/** Draws the whole SD-1 (all eight blocks) from its front-left block. */
public class DeskRenderer implements BlockEntityRenderer<DeskBlockEntity> {

    private static final int BODY = 0x2A2D33, DECK_C = 0x1B1D21, TRIM = 0xFF8A2A, GLASS = 0x070B12, FB = PanelDraw.FULL_BRIGHT;

    @Override
    public boolean shouldRenderOffScreen(DeskBlockEntity be) {
        return true;
    }

    @Override
    public void render(DeskBlockEntity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        DeskEngine e = be.engine;
        PanelDraw p = PanelDraw.begin(pose, buf, be.getBlockState().getValue(DeskBlock.FACING));
        // body: deck (front row) and screen bridge (back row)
        p.box(0, 64, 0, 16, 0, DECK - 0.4, BODY, light);
        p.box(0.3, 63.7, 0.3, 15.7, DECK - 0.4, DECK, DECK_C, light);
        p.box(0, 64, 0, 0.6, DECK - 0.5, DECK + 0.1, TRIM, light);
        p.box(0, 64, 16, 32, 0, 16, BODY, light);
        p.box(0, 64, 31.2, 32, 15.6, 16.2, TRIM, light);
        p.topText("StageDesk SD-1", 49, 24.5, 16, 1.3, 0xFFFF8A2A);

        // submaster faders with bump buttons
        for (int i = 0; i < DeskEngine.SUBS; i++) {
            double c = faderU(i);
            fader(p, c, e.subBump[i] ? 100 : e.subLevel[i], 0xD8DCE2, light);
            boolean loaded = false;
            for (byte b : e.subContent[i]) {
                loaded |= b != 0;
            }
            int bump = e.subBump[i] ? 0xFFD54A : loaded ? 0x6A5A2A : 0x3A3D44;
            p.box(c - 1, c + 1, 1.5, 3.5, DECK, DECK + 0.5, bump, e.subBump[i] ? FB : light);
            p.topText("S" + (i + 1), c - PanelDraw.width("S" + (i + 1), 0.6) / 2, 15.4, DECK, 0.6, 0xFFB0B6C0);
        }
        // playback: master fader, GO, STOP/BACK
        fader(p, MASTER_U, e.master, 0xFF8A2A, light);
        p.topText("PB", MASTER_U - PanelDraw.width("PB", 0.6) / 2, 15.4, DECK, 0.6, 0xFFFFB070);
        p.box(GO_U0, GO_U1, GO_D0, GO_D1, DECK, DECK + 0.7, 0x2FBF5A, FB);
        p.topText("GO", (GO_U0 + GO_U1) / 2 - PanelDraw.width("GO", 1.3) / 2, GO_D1 - 1.2, DECK + 0.7, 1.3, 0xFF0B2A12);
        p.box(GO_U0, GO_U1, BACK_D0, BACK_D1, DECK, DECK + 0.6, 0xE0A21E, light);
        p.topText("STOP", (GO_U0 + GO_U1) / 2 - PanelDraw.width("STOP", 0.7) / 2, BACK_D1 - 0.8, DECK + 0.6, 0.7, 0xFF2A1A00);
        p.topText("BACK", (GO_U0 + GO_U1) / 2 - PanelDraw.width("BACK", 0.7) / 2, BACK_D1 - 1.9, DECK + 0.6, 0.7, 0xFF2A1A00);

        // keypad
        for (int r = 0; r < KEYS.length; r++) {
            for (int c = 0; c < 5; c++) {
                String k = KEYS[r][c];
                double u0 = KEY_U0 + c * KEY_W + 0.2, u1 = u0 + KEY_W - 0.4;
                if (k.equals("ENTER")) {
                    if (c > 2) {
                        continue;
                    }
                    u1 = KEY_U0 + 5 * KEY_W - 0.2;
                }
                double d1 = KEY_D_TOP - r * KEY_ROW_D - 0.2, d0 = d1 - KEY_ROW_D + 0.4;
                boolean num = Character.isDigit(k.charAt(0)) || k.equals(".");
                int col = num ? 0x4A4E57 : k.equals("ENTER") ? 0x2C6E9E : k.equals("REC") ? 0xA23434 : 0x2F3238;
                p.box(u0, u1, d0, d1, DECK, DECK + 0.45, col, light);
                String l = keyLabel(k);
                double s = l.length() > 4 ? 0.45 : l.length() > 3 ? 0.55 : 0.75;
                p.topText(l, (u0 + u1) / 2 - PanelDraw.width(l, s) / 2, (d0 + d1) / 2 + s / 2, DECK + 0.45, s, 0xFFE8ECF2);
            }
        }

        // screens
        for (double[] s : new double[][] {{S1_U0, S1_U1}, {S2_U0, S2_U1}}) {
            p.box(s[0] - 0.4, s[1] + 0.4, SCREEN_D - 0.3, SCREEN_D, SCREEN_H0 - 0.4, SCREEN_H1 + 0.4, 0x15171B, light);
            p.box(s[0], s[1], SCREEN_D - 0.35, SCREEN_D - 0.3, SCREEN_H0, SCREEN_H1, GLASS, FB);
        }
        double fd = SCREEN_D - 0.36;
        liveScreen(p, e, fd);
        cueScreen(p, e, fd);
        p.end();
    }

    private static void fader(PanelDraw p, double c, int level, int cap, int light) {
        p.box(c - 0.25, c + 0.25, FADER_D0, FADER_D1, DECK, DECK + 0.05, 0x050506, light);
        double d = FADER_D0 + (FADER_D1 - FADER_D0) * level / 100.0;
        p.box(c - 0.9, c + 0.9, d - 0.5, d + 0.5, DECK, DECK + 1.0, cap, light);
    }

    private static void liveScreen(PanelDraw p, DeskEngine e, double fd) {
        String title = (e.patchMode ? "PATCH" : "LIVE") + "  Univ " + (e.universe + 1)
                + (e.current >= 0 ? "  Cue " + DeskEngine.cueName(e.current) : "");
        p.frontText(title, S1_U0 + 0.4, SCREEN_H1 - 0.2, fd, 0.6, e.patchMode ? 0xFFFFB070 : 0xFF7FD4FF);
        double cw = (S1_U1 - S1_U0) / GRID_COLS;
        for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
            int row = ch / GRID_COLS, col = ch % GRID_COLS;
            double u = S1_U0 + col * cw + 0.2, h = GRID_TOP - row * GRID_ROW_H - 0.1;
            boolean sel = false;
            for (int s : e.selection) {
                sel |= s == ch;
            }
            p.frontText(Integer.toString(ch + 1), u, h, fd, 0.45, sel ? 0xFFFFE070 : 0xFF6C7380);
            String v;
            int color;
            if (e.patchMode) {
                v = e.patch[ch] == 0 ? "--" : Integer.toString(e.patch[ch]);
                color = 0xFFFFB070;
            } else {
                int out = Math.round(e.output(ch));
                v = out == 0 ? "" : out >= 100 ? "FL" : Integer.toString(out);
                color = e.prog[ch] >= 0 ? 0xFFFF5A5A : e.sub(ch) > e.base(ch) ? 0xFFFFD54A : 0xFF7FB2FF;
            }
            p.frontText(v, u, h - 0.55, fd, 0.65, color);
        }
        String cmd = (e.patchMode ? "PATCH: " : "LIVE: ") + e.commandLine() + "_";
        p.frontText(cmd, S1_U0 + 0.4, 8.6, fd, 0.7, 0xFFFFFFFF);
        p.frontText(e.message, S1_U0 + 0.4, 7.7, fd, 0.5, e.message.startsWith("Error") ? 0xFFFF6060 : 0xFF9AA3B0);
    }

    private static void cueScreen(PanelDraw p, DeskEngine e, double fd) {
        String state = e.fading() ? (e.fadePaused ? "HELD " : "FADE ") + (100 * e.fadeElapsed / Math.max(1, e.fadeTicks)) + "%" : "";
        p.frontText("CUE LIST  " + state, S2_U0 + 0.4, SCREEN_H1 - 0.2, fd, 0.6, 0xFF7FD4FF);
        if (e.fading()) {
            double w = (S2_U1 - S2_U0 - 1) * e.fadeElapsed / Math.max(1, e.fadeTicks);
            p.box(S2_U0 + 0.5, S2_U0 + 0.5 + w, fd - 0.02, fd, 14.55, 14.7, 0x2FBF5A, FB);
        }
        List<Integer> vis = DeskLayout.visibleCues(e);
        for (int i = 0; i < vis.size(); i++) {
            int k = vis.get(i);
            DeskEngine.Cue c = e.cues.get(k);
            int on = 0;
            for (byte b : c.levels) {
                on += b != 0 ? 1 : 0;
            }
            boolean cur = k == e.current;
            String line = (cur ? "> " : "  ") + "Cue " + DeskEngine.cueName(k) + "   " + c.time / 10F + "s   " + on + " ch";
            p.frontText(line, S2_U0 + 0.4, CUE_TOP - i * CUE_ROW_H - 0.15, fd, 0.6, cur ? 0xFF6CFF8E : 0xFFD0D6DE);
        }
        if (vis.isEmpty()) {
            p.frontText("No cues: Record Cue 1 Enter", S2_U0 + 0.4, CUE_TOP - 0.15, fd, 0.6, 0xFF6C7380);
        }
        double w = (S2_U1 - S2_U0) / SOFTKEYS.length;
        for (int i = 0; i < SOFTKEYS.length; i++) {
            double u0 = S2_U0 + i * w + 0.2;
            boolean on = SOFTKEYS[i].equals("PATCH") && e.patchMode || SOFTKEYS[i].equals("HILITE") && e.highlight || SOFTKEYS[i].equals("LOWLT") && e.lowlight;
            p.box(u0, u0 + w - 0.4, fd - 0.02, fd, SOFT_H0, SOFT_H1, on ? 0x8A5A20 : 0x1E2A3A, FB);
            String l = SOFTKEYS[i];
            p.frontText(l, u0 + (w - 0.4) / 2 - PanelDraw.width(l, 0.55) / 2, SOFT_H1 - 0.3, fd - 0.03, 0.55, 0xFFE8ECF2);
        }
    }
}
