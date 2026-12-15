package dev.tonyd365.stagedesk.client;

// Sodium 0.4 (1.19.2) has no vertex API: this class exists from 1.20 on
//? if >=1.20 {

import net.caffeinemc.mods.sodium.api.vertex.attributes.CommonVertexAttribute;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.VertexFormatDescription;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** A cache mesh that also takes Sodium's raw vertex writes (its glyph and quad paths), decoding them by the format. */
final class SodiumMesh extends MeshCache.Mesh implements VertexBufferWriter {

    /** Typed as Mesh so MeshCache never has to load this class (or Sodium's) when Sodium is absent. */
    static MeshCache.Mesh create() {
        return new SodiumMesh();
    }

    @Override
    public void push(MemoryStack stack, long ptr, int count, VertexFormatDescription f) {
        int stride = f.stride();
        for (int i = 0; i < count; i++) {
            long p = ptr + (long) i * stride;
            long a = p + f.getElementOffset(CommonVertexAttribute.POSITION);
            vertex(MemoryUtil.memGetFloat(a), MemoryUtil.memGetFloat(a + 4), MemoryUtil.memGetFloat(a + 8));
            if (f.containsElement(CommonVertexAttribute.COLOR)) {
                int c = MemoryUtil.memGetInt(p + f.getElementOffset(CommonVertexAttribute.COLOR));
                color(c & 255, (c >> 8) & 255, (c >> 16) & 255, (c >>> 24) & 255);
            }
            if (f.containsElement(CommonVertexAttribute.TEXTURE)) {
                long t = p + f.getElementOffset(CommonVertexAttribute.TEXTURE);
                uv(MemoryUtil.memGetFloat(t), MemoryUtil.memGetFloat(t + 4));
            }
            if (f.containsElement(CommonVertexAttribute.OVERLAY)) {
                int o = MemoryUtil.memGetInt(p + f.getElementOffset(CommonVertexAttribute.OVERLAY));
                overlayCoords(o & 0xFFFF, o >>> 16);
            }
            if (f.containsElement(CommonVertexAttribute.LIGHT)) {
                int l = MemoryUtil.memGetInt(p + f.getElementOffset(CommonVertexAttribute.LIGHT));
                uv2(l & 0xFFFF, l >>> 16);
            }
            if (f.containsElement(CommonVertexAttribute.NORMAL)) {
                int n = MemoryUtil.memGetInt(p + f.getElementOffset(CommonVertexAttribute.NORMAL));
                normal((byte) n / 127F, (byte) (n >> 8) / 127F, (byte) (n >> 16) / 127F);
            }
            endVertex();
        }
    }
}
//?}
