package dev.tonyd365.stagedesk.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.tonyd365.stagedesk.StageDesk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Draws boxes and text in a desk's panel frame (u right, depth away, h up; 1/16 block units). */
public final class PanelDraw {

    public static final ResourceLocation WHITE = StageDesk.id("textures/misc/white.png");
    public static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;

    private final PoseStack pose;
    private final MultiBufferSource buffers;

    private PanelDraw(PoseStack pose, MultiBufferSource buffers) {
        this.pose = pose;
        this.buffers = buffers;
    }

    public static PanelDraw begin(PoseStack pose, MultiBufferSource buffers, Direction facing) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, 0, -0.5);
        return new PanelDraw(pose, buffers);
    }

    /** Enters the frame of a tilted plane: its bottom edge at (depth d0, h0), leaning back {@code deg}; inside, h runs up the plane. */
    public void tilt(double d0, double h0, double deg) {
        pose.pushPose();
        pose.translate(0, h0 / 16, d0 / 16);
        pose.mulPose(Axis.XP.rotationDegrees((float) deg));
    }

    /** Moves what follows {@code du} across (u); undo with {@link #untilt()}. */
    public void shift(double du) {
        pose.pushPose();
        pose.translate(-du / 16, 0, 0);
    }

    /** What follows is moved by (du, dd, dh) and scaled by k about the origin; undo with {@link #untilt()}. */
    public void frame(double du, double dd, double dh, double k) {
        pose.pushPose();
        pose.translate(-du / 16, dh / 16, dd / 16);
        pose.translate(1, 0, 0);
        pose.scale((float) k, (float) k, (float) k);
        pose.translate(-1, 0, 0);
    }

    public void untilt() {
        pose.popPose();
    }

    public void end() {
        pose.popPose();
    }

    public void box(double u0, double u1, double d0, double d1, double h0, double h1, int rgb, int light) {
        if (muted) {
            return;
        }
        float x0 = (float) ((16 - u1) / 16), x1 = (float) ((16 - u0) / 16);
        float y0 = (float) (h0 / 16), y1 = (float) (h1 / 16);
        float z0 = (float) (d0 / 16), z1 = (float) (d1 / 16);
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        quad(vc, m, n, light, r, g, b, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(vc, m, n, light, r * 8 / 10, g * 8 / 10, b * 8 / 10, 0, 0, -1, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0);
        quad(vc, m, n, light, r * 7 / 10, g * 7 / 10, b * 7 / 10, 0, 0, 1, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1);
        quad(vc, m, n, light, r * 7 / 10, g * 7 / 10, b * 7 / 10, 1, 0, 0, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0);
        quad(vc, m, n, light, r * 7 / 10, g * 7 / 10, b * 7 / 10, -1, 0, 0, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1);
    }

    /** One flat face looking at the operator (for screen content: a fifth of a box's faces). */
    public void face(double u0, double u1, double h0, double h1, double depth, int rgb, int light) {
        if (muted) {
            return;
        }
        float x0 = (float) ((16 - u1) / 16), x1 = (float) ((16 - u0) / 16);
        float y0 = (float) (h0 / 16), y1 = (float) (h1 / 16), z = (float) (depth / 16);
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        quad(vc, pose.last().pose(), pose.last().normal(), light, r, g, b, 0, 0, -1, x1, y1, z, x1, y0, z, x0, y0, z, x0, y1, z);
    }

    /** Nothing is drawn while set: the desk and what its displays show are kept apart, each skipping the other. */
    static boolean muted;

    /** Whether text is drawn (skipped from far away). */
    public static boolean drawText = true;

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n, int light, int r, int g, int b, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        v(vc, m, n, light, r, g, b, nx, ny, nz, ax, ay, az, 0, 0);
        v(vc, m, n, light, r, g, b, nx, ny, nz, bx, by, bz, 0, 1);
        v(vc, m, n, light, r, g, b, nx, ny, nz, cx, cy, cz, 1, 1);
        v(vc, m, n, light, r, g, b, nx, ny, nz, dx, dy, dz, 1, 0);
    }

    private static void v(VertexConsumer vc, Matrix4f m, Matrix3f n, int light, int r, int g, int b, float nx, float ny, float nz,
                          float x, float y, float z, float u, float vv) {
        vc.vertex(m, x, y, z).color(r, g, b, 255).uv(u, vv).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(n, nx, ny, nz).endVertex();
    }

    /** Width of {@code text} in model units at {@code size} (model units per 8 px line). */
    public static double width(String text, double size) {
        return Minecraft.getInstance().font.width(text) * size / 8.0;
    }

    /** Text on a vertical face looking at the operator; (u, h) is its top-left corner. */
    public void frontText(String text, double u, double h, double depth, double size, int argb) {
        if (!drawText || muted) {
            return;
        }
        pose.pushPose();
        pose.translate((16 - u) / 16, h / 16, depth / 16 - 0.003);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        draw(text, size, argb);
    }

    /** Text lying on a top face, readable by the operator; (u, depth) is its far-left corner. */
    public void topText(String text, double u, double depth, double h, double size, int argb) {
        if (!drawText || muted) {
            return;
        }
        pose.pushPose();
        pose.translate((16 - u) / 16, h / 16 + 0.002, depth / 16);
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.mulPose(Axis.YP.rotationDegrees(180));
        draw(text, size, argb);
    }

    private void draw(String text, double size, int argb) {
        float k = (float) (size / 8.0 / 16.0);
        pose.scale(k, -k, k);
        Minecraft.getInstance().font.drawInBatch(text, 0, 0, argb, false, pose.last().pose(), buffers,
                Font.DisplayMode.POLYGON_OFFSET, 0, FULL_BRIGHT);
        pose.popPose();
    }
}
