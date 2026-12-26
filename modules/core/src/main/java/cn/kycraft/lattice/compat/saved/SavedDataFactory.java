package cn.kycraft.lattice.compat.saved;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Forge 1.20.1 replacement for Minecraft 1.21's {@code SavedData.Factory}.
 *
 * <p>1.20.1's {@code DimensionDataStorage} takes a constructor supplier and a
 * {@code Function<CompoundTag, T>} loader instead of a factory object. This holder pairs the
 * supplier with a 1.21-style {@code BiFunction<CompoundTag, HolderLookup.Provider, T>}
 * deserializer so Lattice's saved-data classes keep one load path.</p>
 *
 * @param <T> saved-data type
 */
public final class SavedDataFactory<T extends SavedData> {
    private final Supplier<T> constructor;
    private final BiFunction<CompoundTag, HolderLookup.Provider, T> deserializer;

    /**
     * Creates a saved-data factory.
     *
     * @param constructor creates an empty instance when no saved file exists
     * @param deserializer loads an instance from NBT; the provider may be {@code null} when the
     *                     Forge 1.20.1 storage API cannot supply one
     */
    public SavedDataFactory(Supplier<T> constructor,
                            BiFunction<CompoundTag, HolderLookup.Provider, T> deserializer) {
        this.constructor = constructor;
        this.deserializer = deserializer;
    }

    /** Returns the empty-instance constructor. */
    public Supplier<T> constructor() {
        return constructor;
    }

    /**
     * Loads an instance from NBT with the given registry lookup provider.
     *
     * @param tag saved-data tag
     * @param provider registry lookup provider, or {@code null}
     * @return the deserialized instance
     */
    public T load(CompoundTag tag, HolderLookup.Provider provider) {
        return deserializer.apply(tag, provider);
    }

    /**
     * Returns a 1.20.1 storage-compatible loader using the supplied provider.
     *
     * @param provider registry lookup provider, or {@code null}
     * @return loader function for {@code DimensionDataStorage}
     */
    public Function<CompoundTag, T> loader(HolderLookup.Provider provider) {
        return tag -> deserializer.apply(tag, provider);
    }
}
