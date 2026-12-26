package cn.kycraft.lattice.rendering.models.mc.scene;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Sink for geometry outside a capture pass's supported vertex formats. */
public enum DiscardedVertices implements VertexConsumer {
    /** Singleton vertex consumer that discards every submitted vertex attribute. */
    INSTANCE;

    @Override public VertexConsumer vertex(double x, double y, double z) { return this; }
    @Override public VertexConsumer color(int red, int green, int blue, int alpha) { return this; }
    @Override public VertexConsumer uv(float u, float v) { return this; }
    @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
    @Override public VertexConsumer uv2(int u, int v) { return this; }
    @Override public VertexConsumer normal(float normalX, float normalY, float normalZ) { return this; }
    @Override public void endVertex() {}
    @Override public void defaultColor(int red, int green, int blue, int alpha) {}
    @Override public void unsetDefaultColor() {}
}
