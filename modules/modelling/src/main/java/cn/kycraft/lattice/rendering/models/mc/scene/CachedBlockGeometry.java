package cn.kycraft.lattice.rendering.models.mc.scene;


import cn.kycraft.lattice.compat.blaze3d.ByteBufferBuilder;
import cn.kycraft.lattice.compat.blaze3d.MeshData;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import cn.kycraft.lattice.compat.blaze3d.MeshUploads;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Source-local static native geometry. Texture animation and all view/entity transforms remain live.
 *
 * <p>Forge 1.20.1 port: geometry is captured through a {@code BufferBuilder} and replayed either
 * from a {@code VertexBuffer} or, for translucent layers, as raw vertex bytes submitted into the
 * caller's shared sort. Quad sorting on upload and sorted index buffers from 1.21 are not available
 * in 1.20.1, so translucent layers always take the replay path.</p>
 */
public final class CachedBlockGeometry implements AutoCloseable {
    /** Sink used to capture and replay cached native geometry. */
    public interface Sink extends MultiBufferSource {
        /**
         * Reports whether translucent layers need per-frame sorting.
         *
         * @return {@code true} when translucent layers should be sorted
         */
        default boolean needsTranslucentSort() { return true; }
        /**
         * Returns an optional second consumer for a later pass.
         *
         * @return capture sink, or {@code null} when no capture is needed
         */
        default Sink capture() { return null; }
        /**
         * Replays one cached layer into the current render context.
         *
         * @param layer cached layer to draw
         * @param context render context
         */
        void drawCached(Layer layer, MinecraftModelSource.Context context);
    }
    private final List<Layer> layers;
    private CachedBlockGeometry(List<Layer> layers) { this.layers = List.copyOf(layers); }
    /**
     * Captures static native geometry produced by a renderer callback.
     *
     * @param draw callback that emits native geometry
     * @return cached geometry
     */
    public static CachedBlockGeometry build(MinecraftModelSource.Renderer draw) {
        var collectors = new LinkedHashMap<RenderType, Collector>();
        var layers = new ArrayList<Layer>();
        try {
            draw.render(new MinecraftModelSource.Context(new PoseStack(), type -> collectors.computeIfAbsent(type, Collector::new).vertices,
                    new Matrix4f(), 0, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT));
            for (var entry : collectors.entrySet()) {
                var mesh = entry.getValue().vertices.end();
                if (mesh != null && !mesh.isEmpty()) layers.add(new Layer(entry.getKey(), mesh));
                else if (mesh != null) mesh.release();
            }
            return new CachedBlockGeometry(layers);
        } catch (RuntimeException | Error failure) { layers.forEach(Layer::close); throw failure; }
    }
    /**
     * Renders all cached layers through a geometry sink.
     *
     * @param context render context with a {@link Sink} buffer source
     */
    public void render(MinecraftModelSource.Context context) {
        Sink sink = (Sink) context.buffers();
        Sink capture = sink.capture();
        for (Layer layer : layers) {
            if (capture != null) capture.drawCached(layer, context);
            if (layer.translucent != null && sink.needsTranslucentSort()) layer.replayTranslucent(context);
            else sink.drawCached(layer, context);
        }
    }
    @Override public void close() { layers.forEach(Layer::close); }
    private static final class Collector {
        final BufferBuilder vertices;
        Collector(RenderType type) {
            vertices = new BufferBuilder(Math.min(65536, Math.max(256, type.bufferSize())));
            vertices.begin(type.mode(), type.format());
        }
    }
    /** One cached render layer and its optional translucent sorting data. */
    public static final class Layer implements AutoCloseable {
        private final RenderType type;
        private VertexBuffer gpu;
        private Matrix4f sortedView;
        private ByteBuffer translucent;
        private BufferBuilder.DrawState drawState;
        private boolean closed;
        private Layer(RenderType type, BufferBuilder.RenderedBuffer mesh) {
            this.type = type;
            boolean transferred = false;
            try {
                drawState = mesh.drawState();
                var bytes = new byte[mesh.vertexBuffer().remaining()];
                mesh.vertexBuffer().get(bytes);
                translucent = ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.nativeOrder());
                transferred = true;
                mesh.release();
            } catch (RuntimeException | Error error) {
                if (!transferred) mesh.release();
                throw error;
            }
        }
        /**
         * Returns the render type captured for this layer.
         *
         * @return captured render type
         */
        public RenderType type() { return type; }
        private void replayTranslucent(MinecraftModelSource.Context context) {
            // Keep all transparent quads in the caller's shared sort, including other layers and
            // animated block entities. Only opaque geometry bypasses per-frame vertex submission.
            var target = context.buffers().getBuffer(type); var pose = context.pose().last();
            var format = drawState.format(); int stride = format.getVertexSize();
            int position = cn.kycraft.lattice.compat.VertexFormats.offset(format, DefaultVertexFormat.ELEMENT_POSITION), color = cn.kycraft.lattice.compat.VertexFormats.offset(format, DefaultVertexFormat.ELEMENT_COLOR);
            int uv = cn.kycraft.lattice.compat.VertexFormats.offset(format, DefaultVertexFormat.ELEMENT_UV0), light = cn.kycraft.lattice.compat.VertexFormats.offset(format, DefaultVertexFormat.ELEMENT_UV2);
            int normal = cn.kycraft.lattice.compat.VertexFormats.offset(format, DefaultVertexFormat.ELEMENT_NORMAL);
            for (int i=0;i<drawState.vertexCount();i++) {
                int base=i*stride;
                var vertex = target.vertex(pose.pose(), translucent.getFloat(base+position),translucent.getFloat(base+position+4),translucent.getFloat(base+position+8));
                if (color >= 0) vertex.color(translucent.get(base+color)&255,translucent.get(base+color+1)&255,translucent.get(base+color+2)&255,translucent.get(base+color+3)&255);
                if (uv >= 0) vertex.uv(translucent.getFloat(base+uv),translucent.getFloat(base+uv+4));
                if (light >= 0) vertex.uv2(translucent.getShort(base+light)&65535,translucent.getShort(base+light+2)&65535);
                if (normal >= 0) vertex.normal(pose.normal(),translucent.get(base+normal)/127f,translucent.get(base+normal+1)/127f,translucent.get(base+normal+2)/127f);
                vertex.endVertex();
            }
        }
        private void uploadUnsorted() {
            try (var storage = new cn.kycraft.lattice.compat.blaze3d.ByteBufferBuilder(translucent.remaining())) {
                long address = storage.reserve(translucent.remaining());
                org.lwjgl.system.MemoryUtil.memByteBuffer(address, translucent.remaining()).put(translucent.duplicate());
                var mesh = new cn.kycraft.lattice.compat.blaze3d.MeshData(java.util.Objects.requireNonNull(storage.build()),
                        new cn.kycraft.lattice.compat.blaze3d.MeshData.DrawState(drawState.format(), drawState.vertexCount(),
                                drawState.indexCount(), drawState.mode(), drawState.indexType()));
                VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                try {
                    buffer.bind();
                    buffer.upload(MeshUploads.toRenderedBuffer(mesh));
                    gpu = buffer;
                } finally {
                    VertexBuffer.unbind();
                    if (gpu == null) buffer.close();
                }
            }
        }
        /**
         * Reports whether a scene has retired this layer.
         *
         * @return {@code true} when this layer has been closed
         */
        public boolean isClosed() { return closed; }

        /**
         * Draws this layer with the supplied matrices.
         *
         * @param modelView model-view matrix
         * @param projection projection matrix
         */
        public void draw(Matrix4f modelView, Matrix4f projection) {
            if (closed) throw new IllegalStateException("Cached native geometry is closed");
            if (gpu == null) uploadUnsorted();
            gpu.bind();
            try {
                gpu.drawWithShader(modelView,projection,java.util.Objects.requireNonNull(RenderSystem.getShader()));
            } finally { VertexBuffer.unbind(); }
        }
        @Override public void close() {
            if (closed) return; closed=true;
            translucent = null;
            if (gpu!=null) gpu.close();
        }
    }
}
