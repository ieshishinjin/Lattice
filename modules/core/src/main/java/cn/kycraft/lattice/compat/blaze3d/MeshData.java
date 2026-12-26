package cn.kycraft.lattice.compat.blaze3d;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import org.joml.Vector3f;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Forge 1.20.1 backport of Minecraft 1.21's {@code MeshData}.
 *
 * <p>Holds raw vertex bytes produced by a {@code ByteBufferBuilder} together with the draw state
 * describing how they are drawn. {@link MeshUploads} converts a {@code MeshData} into the
 * {@code BufferBuilder.RenderedBuffer} understood by the 1.20.1 renderer.</p>
 */
public final class MeshData implements AutoCloseable {
    private final ByteBufferBuilder.Result vertexBuffer;
    private final DrawState drawState;

    /**
     * Creates mesh data from its raw vertex bytes and draw state.
     *
     * @param vertexBuffer raw vertex bytes
     * @param drawState draw state for the mesh
     */
    public MeshData(ByteBufferBuilder.Result vertexBuffer, DrawState drawState) {
        this.vertexBuffer = vertexBuffer;
        this.drawState = drawState;
    }

    /** Returns the draw state of the mesh. */
    public DrawState drawState() {
        return drawState;
    }

    /** Returns a direct buffer view over the vertex bytes. */
    public ByteBuffer vertexBuffer() {
        return vertexBuffer == null ? null : vertexBuffer.byteBuffer();
    }

    /**
     * Sorts quads by the supplied vertex sorting and returns the sorting state.
     *
     * @param indices scratch buffer for the sorted index data
     * @param sorting vertex sorting used to order quads
     * @return sorting state that can rebuild the sorted index buffer
     */
    public SortState sortQuads(ByteBufferBuilder indices, VertexSorting sorting) {
        int vertexCount = drawState.vertexCount();
        int quads = drawState.mode() == VertexFormat.Mode.QUADS ? vertexCount / 4 : 0;
        Vector3f[] centers = new Vector3f[quads];
        ByteBuffer buffer = vertexBuffer();
        int stride = drawState.format().getVertexSize();
        int positionOffset = cn.kycraft.lattice.compat.VertexFormats.offset(drawState.format(), DefaultVertexFormat.ELEMENT_POSITION);
        if (buffer != null && positionOffset >= 0) {
            for (int quad = 0; quad < quads; quad++) {
                float x = 0, y = 0, z = 0;
                for (int corner = 0; corner < 4; corner++) {
                    int base = (quad * 4 + corner) * stride + positionOffset;
                    x += buffer.getFloat(base);
                    y += buffer.getFloat(base + 4);
                    z += buffer.getFloat(base + 8);
                }
                centers[quad] = new Vector3f(x * 0.25f, y * 0.25f, z * 0.25f);
            }
        } else {
            for (int quad = 0; quad < quads; quad++) centers[quad] = new Vector3f();
        }
        return new SortState(this, List.of(), sorting, centers, quads);
    }

    @Override
    public void close() {
        if (vertexBuffer != null) vertexBuffer.close();
    }

    /**
     * Draw state describing how a {@link MeshData} is submitted.
     *
     * @param format vertex format
     * @param vertexCount number of vertices
     * @param indexCount number of indices
     * @param mode primitive mode
     * @param indexType index value width
     */
    public record DrawState(VertexFormat format, int vertexCount, int indexCount,
                            VertexFormat.Mode mode, VertexFormat.IndexType indexType) {
    }

    /**
     * Immutable sorting state captured when quads of a mesh are sorted.
     *
     * <p>Mirrors the 1.21 API: {@link #buildSortedIndexBuffer(ByteBufferBuilder, VertexSorting)}
     * re-sorts the quad order for the supplied sorting and returns the index bytes.</p>
     */
    public static final class SortState {
        private final MeshData mesh;
        private final List<Vector3f> points;
        private final VertexSorting sorting;
        private final Vector3f[] centers;
        private final int quads;

        SortState(MeshData mesh, List<Vector3f> points, VertexSorting sorting, Vector3f[] centers, int quads) {
            this.mesh = mesh;
            this.points = points;
            this.sorting = sorting;
            this.centers = centers;
            this.quads = quads;
        }

        /** Returns the mesh this sorting state belongs to. */
        public MeshData mesh() {
            return mesh;
        }

        /**
         * Writes quad indices sorted by the supplied sorting into {@code indices}.
         *
         * @param indices scratch buffer receiving the index bytes
         * @param sorting vertex sorting to order the quads
         * @return a result view over the written index bytes
         */
        public ByteBufferBuilder.Result buildSortedIndexBuffer(ByteBufferBuilder indices, VertexSorting sorting) {
            int[] order;
            if (quads > 0 && centers != null) {
                Vector3f[] copy = new Vector3f[quads];
                for (int i = 0; i < quads; i++) copy[i] = new Vector3f(centers[i]);
                order = sorting.sort(copy);
            } else {
                order = new int[quads];
                for (int i = 0; i < quads; i++) order[i] = i;
            }
            VertexFormat.IndexType type = VertexFormat.IndexType.least(order.length * 4);
            int indexCount = order.length * 6;
            long address = indices.reserve(indexCount * type.bytes);
            java.nio.ByteBuffer out = org.lwjgl.system.MemoryUtil.memByteBuffer(address, indexCount * type.bytes);
            if (type == VertexFormat.IndexType.SHORT) {
                for (int quad : order) {
                    int v = quad * 4;
                    out.putShort((short) v).putShort((short) (v + 1)).putShort((short) (v + 2));
                    out.putShort((short) v).putShort((short) (v + 2)).putShort((short) (v + 3));
                }
            } else {
                for (int quad : order) {
                    int v = quad * 4;
                    out.putInt(v).putInt(v + 1).putInt(v + 2);
                    out.putInt(v).putInt(v + 2).putInt(v + 3);
                }
            }
            return indices.build();
        }
    }
}
