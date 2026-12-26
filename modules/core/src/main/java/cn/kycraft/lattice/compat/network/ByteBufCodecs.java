package cn.kycraft.lattice.compat.network;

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
    public static final StreamCodec<FriendlyByteBuf, Integer> VAR_INT = StreamCodec.of((b, v) -> b.writeVarInt(v), FriendlyByteBuf::readVarInt);
    public static final StreamCodec<FriendlyByteBuf, Long> VAR_LONG = StreamCodec.of((b, v) -> b.writeVarLong(v), FriendlyByteBuf::readVarLong);
    public static final StreamCodec<FriendlyByteBuf, String> STRING_UTF8 = StreamCodec.of((b, v) -> b.writeUtf(v), FriendlyByteBuf::readUtf);
    public static final StreamCodec<FriendlyByteBuf, Boolean> BOOL = StreamCodec.of((b, v) -> b.writeBoolean(v), FriendlyByteBuf::readBoolean);
    public static final StreamCodec<FriendlyByteBuf, Integer> INT = StreamCodec.of((b, v) -> b.writeInt(v), FriendlyByteBuf::readInt);
    public static final StreamCodec<FriendlyByteBuf, Float> FLOAT = StreamCodec.of((b, v) -> b.writeFloat(v), FriendlyByteBuf::readFloat);
    public static final StreamCodec<FriendlyByteBuf, CompoundTag> COMPOUND_TAG = StreamCodec.of((b, v) -> b.writeNbt(v), FriendlyByteBuf::readNbt);
    public static final StreamCodec<FriendlyByteBuf, CompoundTag> COMPOUND = COMPOUND_TAG;
    public static final StreamCodec<FriendlyByteBuf, ResourceLocation> RESOURCE_LOCATION = StreamCodec.of((b, v) -> b.writeResourceLocation(v), FriendlyByteBuf::readResourceLocation);
    public static final StreamCodec<FriendlyByteBuf, BlockPos> BLOCK_POS = StreamCodec.of((b, v) -> b.writeBlockPos(v), FriendlyByteBuf::readBlockPos);
    public static final StreamCodec<FriendlyByteBuf, UUID> UUID = StreamCodec.of((b, v) -> b.writeUUID(v), FriendlyByteBuf::readUUID);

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
    public static <T> StreamCodec<FriendlyByteBuf, Holder<T>> holderRegistry(ResourceKey<? extends Registry<T>> registryKey) {
        return StreamCodec.of((buf, holder) -> {
            Registry<T> registry = registry(registryKey);
            buf.writeResourceLocation(registry.getKey(holder.value()));
        }, buf -> {
            Registry<T> registry = registry(registryKey);
            ResourceLocation name = buf.readResourceLocation();
            return registry.getHolderOrThrow(ResourceKey.create(registryKey, name));
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry<T> registry(ResourceKey<? extends Registry<T>> registryKey) {
        return (Registry<T>) net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(registryKey.location());
    }
}
