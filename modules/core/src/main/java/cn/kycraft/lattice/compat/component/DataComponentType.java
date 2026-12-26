package cn.kycraft.lattice.compat.component;

import cn.kycraft.lattice.compat.network.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Forge 1.20.1 replacement for Minecraft 1.21's {@code net.minecraft.core.component.DataComponentType}.
 *
 * <p>Items in Minecraft 1.21 carry a map of typed data components; 1.20.1 stores custom item state
 * in the stack's NBT tag. Lattice's port keeps the declarative component registration API but
 * stores values through {@link ItemComponents}, which serializes each component's value into the
 * stack tag using the persistent codec configured on this type.</p>
 *
 * @param <T> component value type
 */
public final class DataComponentType<T> {
    private ResourceLocation id;
    private final Codec<T> persistentCodec;
    private final StreamCodec<? super FriendlyByteBuf, T> networkCodec;

    private DataComponentType(Codec<T> persistentCodec, StreamCodec<? super FriendlyByteBuf, T> networkCodec) {
        this.persistentCodec = persistentCodec;
        this.networkCodec = networkCodec;
    }

    /**
     * Creates a builder for a component type.
     *
     * @param <T> component value type
     * @return a new builder
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    /** Assigns the registry id once the registration is created. */
    public DataComponentType<T> withId(ResourceLocation id) {
        this.id = id;
        return this;
    }

    /** Returns the registered component id, or {@code null} before registration. */
    public ResourceLocation id() {
        return id;
    }

    /** Returns the codec used to persist this component in item NBT. */
    public Codec<T> persistentCodec() {
        return persistentCodec;
    }

    /** Returns the codec used to synchronize this component over the network. */
    public StreamCodec<? super FriendlyByteBuf, T> networkCodec() {
        return networkCodec;
    }

    /**
     * Builder for {@link DataComponentType}; mirrors the 1.21 builder methods used by Lattice.
     *
     * @param <T> component value type
     */
    public static final class Builder<T> {
        private Codec<T> persistentCodec;
        private StreamCodec<? super FriendlyByteBuf, T> networkCodec;

        private Builder() {}

        /** Configures the persistent codec. */
        public Builder<T> persistent(Codec<T> codec) {
            this.persistentCodec = codec;
            return this;
        }

        /** Configures the network codec. */
        public Builder<T> networkSynchronized(StreamCodec<? super FriendlyByteBuf, T> codec) {
            this.networkCodec = codec;
            return this;
        }

        /** Accepts the 1.21 cache-encoding hint; persistence always encodes on demand here. */
        public Builder<T> cacheEncoding() {
            return this;
        }

        /** Builds the component type. */
        public DataComponentType<T> build() {
            return new DataComponentType<>(persistentCodec, networkCodec);
        }
    }
}
