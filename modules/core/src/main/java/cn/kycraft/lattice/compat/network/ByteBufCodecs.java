package cn.kycraft.lattice.compat.network;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** Forge 1.20.1 replacements for Minecraft 1.21's {@code ByteBufCodecs} constants. */
public final class ByteBufCodecs {
    public static final StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of((b, v) -> friendly(b).writeVarInt(v), b -> friendly(b).readVarInt());
    public static final StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of((b, v) -> friendly(b).writeVarLong(v), b -> friendly(b).readVarLong());
    public static final StreamCodec<ByteBuf, String> STRING_UTF8 = StreamCodec.of((b, v) -> friendly(b).writeUtf(v), b -> friendly(b).readUtf());
    public static final StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of((b, v) -> friendly(b).writeBoolean(v), b -> friendly(b).readBoolean());
    public static final StreamCodec<ByteBuf, Byte> BYTE = StreamCodec.of((b, v) -> b.writeByte(v), ByteBuf::readByte);
    public static final StreamCodec<ByteBuf, Integer> INT = StreamCodec.of((b, v) -> b.writeInt(v), ByteBuf::readInt);
    public static final StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of((b, v) -> b.writeFloat(v), ByteBuf::readFloat);
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = StreamCodec.of((b, v) -> friendly(b).writeNbt(v), b -> friendly(b).readNbt());
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND = COMPOUND_TAG;
    public static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION = StreamCodec.of((b, v) -> friendly(b).writeResourceLocation(v), b -> friendly(b).readResourceLocation());
    public static final StreamCodec<ByteBuf, BlockPos> BLOCK_POS = StreamCodec.of((b, v) -> friendly(b).writeBlockPos(v), b -> friendly(b).readBlockPos());
    public static final StreamCodec<ByteBuf, UUID> UUID = StreamCodec.of((b, v) -> friendly(b).writeUUID(v), b -> friendly(b).readUUID());

    private static FriendlyByteBuf friendly(ByteBuf buf) {
        if (buf instanceof FriendlyByteBuf friendly) return friendly;
        throw new IllegalArgumentException("Expected FriendlyByteBuf, got " + buf.getClass().getName());
    }

    /** Creates a UTF-8 string codec with a maximum encoded length. */
    public static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
        return StreamCodec.of((b, v) -> friendly(b).writeUtf(v, maxLength), b -> friendly(b).readUtf(maxLength));
    }

    /** Creates a codec backed by a DFU {@link Codec}, serialized as an unnamed NBT value. */
    public static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> codec) {
        return StreamCodec.of((b, v) -> {
            net.minecraft.nbt.Tag tag = codec.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, v)
                    .getOrThrow(message -> new IllegalArgumentException("Failed to encode " + v + ": " + message));
            CompoundTag wrapper = new CompoundTag();
            wrapper.put("v", tag);
            friendly(b).writeNbt(wrapper);
        }, b -> {
            CompoundTag wrapper = friendly(b).readNbt();
            if (wrapper == null || !wrapper.contains("v")) {
                throw new IllegalArgumentException("Missing encoded NBT value");
            }
            net.minecraft.nbt.Tag tag = wrapper.get("v");
            return codec.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag)
                    .getOrThrow(message -> new IllegalArgumentException("Failed to decode NBT value: " + message));
        });
    }

    private ByteBufCodecs() {}

    /** Writes a collection count with an upper bound check. */
    public static void writeCount(ByteBuf buf, int count, int max) {
        if (count > max) throw new IllegalArgumentException("Count " + count + " exceeds maximum " + max);
        writeVarInt(buf, count);
    }

    /** Reads a collection count with an upper bound check. */
    public static int readCount(ByteBuf buf, int max) {
        int count = readVarInt(buf);
        if (count > max) throw new io.netty.handler.codec.DecoderException("Count " + count + " exceeds maximum " + max);
        return count;
    }

    private static void writeVarInt(ByteBuf buf, int value) {
        while ((value & ~0x7F) != 0) {
            buf.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        buf.writeByte(value);
    }

    private static int readVarInt(ByteBuf buf) {
        int value = 0;
        int shift = 0;
        while (true) {
            int b = buf.readByte();
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return value;
            shift += 7;
            if (shift >= 35) throw new io.netty.handler.codec.DecoderException("VarInt too big");
        }
    }

    /** Returns a list operation applying the element codec to each entry with a length prefix. */
    public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return list(81);
    }

    /** Returns a list operation with an explicit maximum size. */
    public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
        return codec -> new StreamCodec<B, List<V>>() {
            @Override public List<V> decode(B buf) {
                int count = readCount(buf, maxSize);
                List<V> out = new ArrayList<>(Math.min(count, 65536));
                for (int i = 0; i < count; i++) out.add(codec.decode(buf));
                return out;
            }
            @Override public void encode(B buf, List<V> list) {
                writeCount(buf, list.size(), maxSize);
                for (V value : list) codec.encode(buf, value);
            }
        };
    }

    /** Returns a codec for registry holders referenced by their registry name. */
    public static <T> StreamCodec<ByteBuf, Holder<T>> holderRegistry(ResourceKey<? extends Registry<T>> registryKey) {
        return StreamCodec.of((buf, holder) -> {
            Registry<T> registry = registry(registryKey);
            friendly(buf).writeResourceLocation(registry.getKey(holder.value()));
        }, buf -> {
            Registry<T> registry = registry(registryKey);
            ResourceLocation name = friendly(buf).readResourceLocation();
            return registry.getHolderOrThrow(ResourceKey.create(registryKey, name));
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry<T> registry(ResourceKey<? extends Registry<T>> registryKey) {
        return (Registry<T>) net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(registryKey.location());
    }
}
