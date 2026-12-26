package cn.kycraft.lattice.rendering.buffer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import cn.kycraft.lattice.rendering.StencilUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StencilMultiBuffer implements MultiBufferSource {
    public static final RenderType STENCIL = RenderType.create(
            "stencil_mask",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                    .createCompositeState(false)
    );

    protected static record Batch(
        Map<RenderType, BufferBuilder.RenderedBuffer> buffers
    ) implements AutoCloseable {
        public void draw() {
            Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
            if(buffers.containsKey(STENCIL)) {
                StencilUtils.prepareStencil();

                drawBuffer(STENCIL, buffers.get(STENCIL));
                StencilUtils.renderStencil();

                Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
            }

            for (Map.Entry<RenderType, BufferBuilder.RenderedBuffer> renderTypeMeshDataEntry : buffers.entrySet()) {
                if(renderTypeMeshDataEntry.getKey() == STENCIL) {
                    continue;
                }

                drawBuffer(renderTypeMeshDataEntry.getKey(), renderTypeMeshDataEntry.getValue());
            }

            if(buffers.containsKey(STENCIL)) {
                StencilUtils.resetStencil();
            }
        }

        private static void drawBuffer(RenderType type, BufferBuilder.RenderedBuffer buffer) {
            if (buffer == null) return;
            type.setupRenderState();
            try {
                BufferUploader.draw(buffer);
            } finally {
                type.clearRenderState();
            }
        }

        @Override
        public void close() {
            for (BufferBuilder.RenderedBuffer value : buffers.values()) {
                if (value != null) value.release();
            }
        }
    }

    List<Batch> batches = new ArrayList<>();

    Map<RenderType, BufferBuilder> buffers = new HashMap<>();

    @Override
    public @NotNull VertexConsumer getBuffer(@NotNull RenderType renderType) {
        return buffers.computeIfAbsent(renderType, (r) -> {
            BufferBuilder builder = new BufferBuilder(Math.max(256, r.bufferSize()));
            builder.begin(r.mode(), r.format());
            return builder;
        });
    }

    public void endBatch() {
        Map<RenderType, BufferBuilder.RenderedBuffer> meshDataMap = new HashMap<>();
        for (Map.Entry<RenderType, BufferBuilder> entry : buffers.entrySet()) {
            RenderType renderType = entry.getKey();
            BufferBuilder bufferBuilder = entry.getValue();
            BufferBuilder.RenderedBuffer meshData = bufferBuilder.endOrDiscardIfEmpty();
            if (meshData != null) meshDataMap.put(renderType, meshData);
        }
        this.buffers.clear();
        batches.add(new Batch(meshDataMap));
    }

    public void render() {
        for (Batch batch : this.batches) {
            batch.draw();
        }
    }

    public void discard() {
        for (Batch batch : this.batches) {
            batch.close();
        }
        batches.clear();
    }
}
