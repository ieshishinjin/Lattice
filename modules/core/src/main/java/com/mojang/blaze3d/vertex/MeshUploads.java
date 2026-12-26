package com.mojang.blaze3d.vertex;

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
        ByteBuffer data = mesh.vertexBuffer();
        ByteBuffer vertexBytes = data == null ? ByteBuffer.allocate(0) : data.slice();
        BufferBuilder.SortState sortState = null;
        BufferBuilder.RenderedBuffer rendered = new RenderedBufferCarrier(vertexBytes).new RenderedBuffer(0,
                new BufferBuilder.DrawState(state.format(), state.vertexCount(), state.indexCount(),
                        state.mode(), state.indexType(), false, true));
        return rendered;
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

    private static final class RenderedBufferCarrier extends BufferBuilder {
        private final ByteBuffer data;

        RenderedBufferCarrier(ByteBuffer data) {
            super(1);
            this.data = data;
        }

        @Override
        ByteBuffer bufferSlice(int start, int end) {
            ByteBuffer slice = data.slice();
            slice.position(start);
            slice.limit(end);
            return slice.slice();
        }

        @Override
        public BufferBuilder.RenderedBuffer end() {
            return null;
        }

        void releaseRenderedBuffer() {
            // Nothing to release for synthetic mesh uploads.
        }
    }
}
