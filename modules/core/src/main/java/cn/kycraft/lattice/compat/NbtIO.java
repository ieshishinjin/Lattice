package cn.kycraft.lattice.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;

/**
 * Forge 1.20.1 replacements for the 1.21 overloads of {@code NbtIo.readCompressed} that accept a
 * {@link NbtAccounter} and a path or input stream.
 */
public final class NbtIO {
    private NbtIO() {}

    /**
     * Reads a gzip-compressed NBT compound from a file with the supplied byte limit.
     *
     * @param path file to read
     * @param accounter byte accounting limit
     * @return the decoded compound tag
     * @throws IOException if the file cannot be read or decoded
     */
    public static CompoundTag readCompressed(Path path, NbtAccounter accounter) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            return readCompressed(in, accounter);
        }
    }

    /**
     * Reads a gzip-compressed NBT compound from a stream with the supplied byte limit.
     *
     * @param stream compressed input stream; not closed by this method
     * @param accounter byte accounting limit
     * @return the decoded compound tag
     * @throws IOException if the stream cannot be decoded
     */
    public static CompoundTag readCompressed(InputStream stream, NbtAccounter accounter) throws IOException {
        try (DataInputStream data = new DataInputStream(new BufferedInputStream(new GZIPInputStream(stream)))) {
            return NbtIo.read(data, accounter);
        }
    }
}
