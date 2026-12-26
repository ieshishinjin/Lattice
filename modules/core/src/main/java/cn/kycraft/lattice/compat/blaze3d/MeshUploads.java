package cn.kycraft.lattice.compat.blaze3d;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormatElement;

import java.nio.ByteBuffer;

/**
 * Adapts {@link MeshData} to the 1.20.1 {@code BufferBuilder.RenderedBuffer} upload path.
 */
public final class MeshUploads {
    private MeshUploads() {}

    /**
     * Converts a {@link MeshData} into a 1.20.1 rendered buffer usable with
     * {@code VertexBuffer#upload(BufferBuilder.RenderedBuffer)} and {@code BufferUploader}.
     *
     * @param mesh mesh data to convert
     * @return a rendered buffer whose vertex bytes are the mesh's vertex bytes
     */
    public static BufferBuilder.RenderedBuffer toRenderedBuffer(MeshData mesh) {
        MeshData.DrawState state = mesh.drawState();
        int stride = state.format().getVertexSize();
        int vertexCount = Math.max(0, state.vertexCount());
        ByteBuffer raw = mesh.vertexBuffer();
        BufferBuilder builder = new BufferBuilder(Math.max(16, stride * Math.max(1, vertexCount) + 16));
        builder.begin(state.mode(), state.format());
        if (raw != null) {
            var elements = state.format().getElements();
            for (int v = 0; v < vertexCount; v++) {
                int base = v * stride;
                int offset = 0;
                for (VertexFormatElement element : elements) {
                    int size = element.getByteSize();
                    for (int b = 0; b < size; b++) builder.putByte(b, raw.get(base + offset + b));
                    offset += size;
                    builder.nextElement();
                }
                builder.endVertex();
            }
        }
        return builder.end();
    }

    /**
     * Uploads mesh data into a 1.20.1 vertex buffer.
     *
     * @param buffer target vertex buffer
     * @param mesh mesh data to upload
     */
    public static void upload(VertexBuffer buffer, MeshData mesh) {
        buffer.upload(toRenderedBuffer(mesh));
    }
}
