package cn.kycraft.lattice.compat.blaze3d;

import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

/**
 * Forge 1.20.1 backport of Minecraft 1.21's {@code ByteBufferBuilder}.
 *
 * <p>The class owns a native memory block and hands out aligned slices through
 * {@link #reserve(int)}. It is used by Lattice's render backends to build vertex and index data
 * for upload. The port keeps the 1.21 surface subset used by that code.</p>
 */
public class ByteBufferBuilder implements AutoCloseable {
    private static final int DEFAULT_ALIGNMENT = 8;

    long pointer;
    int capacity;
    int writeOffset;

    /**
     * Allocates a native buffer with the given initial capacity.
     *
     * @param capacity initial capacity in bytes
     */
    public ByteBufferBuilder(int capacity) {
        this.capacity = Math.max(16, capacity);
        this.pointer = MemoryUtil.nmemAlloc(this.capacity);
    }

    /**
     * Reserves a contiguous region aligned to 8 bytes and returns its native address.
     *
     * @param bytes requested size in bytes
     * @return native address of the reserved region
     */
    public long reserve(int bytes) {
        int aligned = (writeOffset + DEFAULT_ALIGNMENT - 1) & ~(DEFAULT_ALIGNMENT - 1);
        ensureCapacity(aligned + bytes);
        long address = pointer + aligned;
        writeOffset = aligned + bytes;
        return address;
    }

    private void ensureCapacity(int required) {
        if (required <= capacity) return;
        int grown = Math.max(required, capacity + (capacity >> 1));
        long replacement = MemoryUtil.nmemRealloc(pointer, grown);
        if (replacement == 0) throw new OutOfMemoryError("Cannot grow ByteBufferBuilder to " + grown);
        pointer = replacement;
        capacity = grown;
    }

    /** Returns the native address of the buffer start. */
    public long pointer() {
        return pointer;
    }

    /** Returns the number of unallocated bytes left in the buffer. */
    public int remaining() {
        return capacity - writeOffset;
    }

    /** Resets the write cursor to the start of the buffer. */
    public void clear() {
        writeOffset = 0;
    }

    /**
     * Produces a result view over the currently written region.
     *
     * @return a result over the written bytes, or {@code null} when nothing was written
     */
    public Result build() {
        if (writeOffset == 0) return null;
        return new Result(pointer, writeOffset);
    }

    @Override
    public void close() {
        if (pointer != 0) {
            MemoryUtil.nmemFree(pointer);
            pointer = 0;
        }
        capacity = 0;
        writeOffset = 0;
    }

    /** Port accessor for the native address. */
    public long lattice$getPointer() {
        return pointer;
    }

    /** Port accessor for the capacity. */
    public int lattice$getCapacity() {
        return capacity;
    }

    /** Port accessor used when raw bytes were written directly to the reserved address. */
    public void lattice$setWriteOffset(int writeOffset) {
        this.writeOffset = writeOffset;
    }

    /**
     * A slice of a {@link ByteBufferBuilder} handed to {@code MeshData}.
     */
    public static final class Result implements AutoCloseable {
        private final long pointer;
        private final int size;

        Result(long pointer, int size) {
            this.pointer = pointer;
            this.size = size;
        }

        /** Returns a direct buffer view over the result bytes. */
        public ByteBuffer byteBuffer() {
            return MemoryUtil.memByteBuffer(pointer, size);
        }

        /** Returns the size of the result in bytes. */
        public int size() {
            return size;
        }

        /** Returns the native address of the result bytes. */
        public long pointer() {
            return pointer;
        }

        @Override
        public void close() {
            // The owning ByteBufferBuilder frees the memory block.
        }
    }
}
