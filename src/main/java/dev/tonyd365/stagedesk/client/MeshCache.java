package dev.tonyd365.stagedesk.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The desk drawn once and kept: every vertex (in the desk's own space) by render type, replayed each
 * frame with the current pose. The desk is only drawn again when what it shows changes, so a frame
 * costs no layout or text work.
 */
final class MeshCache implements MultiBufferSource {

    /** Vertices of one render type: x y z, colour, u v, overlay, light, normal x y z (11 values each). */
    static class Mesh implements VertexConsumer {
        final List<float[]> v = new ArrayList<>();
        float[] cur = new float[11];
        boolean overlay, normal;
        int dr = -1, dg, db, da;

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            cur = new float[11];
            cur[0] = (float) x;
            cur[1] = (float) y;
            cur[2] = (float) z;
            cur[3] = Float.intBitsToFloat(0xFFFFFFFF);
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            cur[3] = Float.intBitsToFloat((a << 24) | (r << 16) | (g << 8) | b);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float vv) {
            cur[4] = u;
            cur[5] = vv;
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int vv) {
            overlay = true;
            cur[6] = Float.intBitsToFloat((vv << 16) | (u & 0xFFFF));
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int vv) {
            cur[7] = Float.intBitsToFloat((vv << 16) | (u & 0xFFFF));
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            normal = true;
            cur[8] = x;
            cur[9] = y;
            cur[10] = z;
            return this;
        }

        @Override
        public void endVertex() {
            v.add(cur);
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }

    /** Sodium's text path writes raw vertices and needs its writer interface; that subclass loads only with Sodium. */
    private static final boolean SODIUM = (dev.architectury.platform.Platform.isModLoaded("sodium")
            || dev.architectury.platform.Platform.isModLoaded("embeddium")) && sodiumApi();

    private static boolean sodiumApi() {
        try {
            Class.forName("net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter", false, MeshCache.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private final Map<RenderType, Mesh> meshes = new LinkedHashMap<>();
    /** What the cached drawing shows; drawn again when it changes. */
    Object key;

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        //? if >=1.20 {
        return meshes.computeIfAbsent(type, t -> SODIUM ? SodiumMesh.create() : new Mesh());
        //?} else
        /*return meshes.computeIfAbsent(type, t -> new Mesh());*/
    }

    void clear() {
        meshes.clear();
    }

    /** Sends the kept vertices to the real buffers, placed by the current pose. */
    void replay(PoseStack pose, MultiBufferSource out) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        for (var en : meshes.entrySet()) {
            Mesh mesh = en.getValue();
            VertexConsumer vc = out.getBuffer(en.getKey());
            for (float[] a : mesh.v) {
                int c = Float.floatToRawIntBits(a[3]);
                vc.vertex(m, a[0], a[1], a[2]).color((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255).uv(a[4], a[5]);
                if (mesh.overlay) {
                    int o = Float.floatToRawIntBits(a[6]);
                    vc.overlayCoords(o & 0xFFFF, o >>> 16);
                }
                int l = Float.floatToRawIntBits(a[7]);
                vc.uv2(l & 0xFFFF, l >>> 16);
                if (mesh.normal) {
                    vc.normal(n, a[8], a[9], a[10]);
                }
                vc.endVertex();
            }
        }
    }
}
