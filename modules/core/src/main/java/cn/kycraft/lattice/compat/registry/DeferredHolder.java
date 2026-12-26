package cn.kycraft.lattice.compat.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Forge 1.20.1 replacement for NeoForge's {@code DeferredHolder}.
 *
 * <p>NeoForge's holder is created during the registry events and resolves its value only after the
 * registry is frozen. The Forge 1.20.1 port keeps the same contract: the holder is constructed from
 * a registry key and an id, and every {@link Holder} query resolves the delegate lazily from the
 * active Forge registry (falling back to the vanilla registry manager for registries Forge does
 * not wrap).</p>
 *
 * @param <R> registry element type
 * @param <T> concrete element type exposed by this holder
 */
public class DeferredHolder<R, T extends R> implements Holder<T> {
    private final ResourceKey<? extends Registry<R>> registryKey;
    private final ResourceLocation id;
    private Holder<T> delegate;

    private DeferredHolder(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation id) {
        this.registryKey = registryKey;
        this.id = id;
    }

    /**
     * Creates a deferred holder for an entry that will be registered under the given id.
     *
     * @param registryKey key of the target registry
     * @param id id the entry is registered under
     * @param <R> registry element type
     * @return a lazy holder for the eventual registry entry
     */
    public static <R> DeferredHolder<R, R> create(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation id) {
        return new DeferredHolder<>(registryKey, id);
    }

    /** Returns the registry key this holder points into. */
    public ResourceKey<? extends Registry<R>> getRegistryKey() {
        return registryKey;
    }

    /** Returns the id this holder points at. */
    public ResourceLocation getId() {
        return id;
    }

    /** Returns the entry's resource key. */
    public ResourceKey<R> getKey() {
        return ResourceKey.create(registryKey, id);
    }

    @SuppressWarnings("unchecked")
    private Holder<T> resolve() {
        Holder<T> current = delegate;
        if (current != null) return current;
        Holder<T> resolved = lookup();
        if (resolved != null) {
            delegate = resolved;
            return resolved;
        }
        throw new IllegalStateException("Registry entry not present: " + getKey().location());
    }

    @SuppressWarnings("unchecked")
    private Holder<T> lookup() {
        try {
            ForgeRegistry<R> forgeRegistry = RegistryManager.ACTIVE.getRegistry(registryKey);
            if (forgeRegistry != null) {
                Optional<Holder.Reference<R>> found = forgeRegistry.getDelegate(id);
                if (found.isPresent()) return (Holder<T>) found.get();
            }
        } catch (RuntimeException ignored) {
            // Fall through to the vanilla registry lookup below.
        }
        Registry<?> vanilla = BuiltInRegistries.REGISTRY.get(registryKey.location());
        if (vanilla != null) {
            @SuppressWarnings("rawtypes")
            Registry rawRegistry = vanilla;
            ResourceKey<?> key = getKey();
            Optional<? extends Holder.Reference<?>> found = rawRegistry.getHolder((ResourceKey) key);
            if (found.isPresent()) return (Holder<T>) found.get();
        }
        return null;
    }

    @Override
    public T value() {
        return resolve().value();
    }

    @Override
    public boolean isBound() {
        try {
            return resolve().isBound();
        } catch (IllegalStateException missing) {
            return false;
        }
    }

    @Override
    public boolean is(ResourceLocation location) {
        return id.equals(location);
    }

    @Override
    public boolean is(ResourceKey<T> key) {
        return getKey().equals(key);
    }

    @Override
    public boolean is(Predicate<ResourceKey<T>> predicate) {
        return predicate.test(castKey(getKey()));
    }

    @Override
    public boolean is(TagKey<T> tag) {
        return resolve().is(tag);
    }

    @Override
    public Stream<TagKey<T>> tags() {
        return resolve().tags();
    }

    @Override
    public com.mojang.datafixers.util.Either<ResourceKey<T>, T> unwrap() {
        return resolve().unwrap();
    }

    @Override
    public Optional<ResourceKey<T>> unwrapKey() {
        return Optional.of(castKey(getKey()));
    }

    @SuppressWarnings("unchecked")
    private static <R, T extends R> ResourceKey<T> castKey(ResourceKey<R> key) {
        return (ResourceKey<T>) (ResourceKey<?>) key;
    }

    @Override
    public Kind kind() {
        return Kind.REFERENCE;
    }

    @Override
    public boolean canSerializeIn(HolderOwner<T> owner) {
        return resolve().canSerializeIn(owner);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object instanceof DeferredHolder<?, ?> other)
            return registryKey.location().equals(other.registryKey.location()) && id.equals(other.id);
        return false;
    }

    @Override
    public int hashCode() {
        return 31 * registryKey.location().hashCode() + id.hashCode();
    }

    @Override
    public String toString() {
        return "DeferredHolder{" + getKey().location() + "}";
    }
}
