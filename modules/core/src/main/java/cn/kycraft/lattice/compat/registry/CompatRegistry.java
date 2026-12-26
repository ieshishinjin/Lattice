package cn.kycraft.lattice.compat.registry;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.NewRegistryEvent;
import net.minecraftforge.registries.RegistryBuilder;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Forge 1.20.1 replacement for NeoForge's creatable {@code RegistryBuilder}.
 *
 * <p>NeoForge lets a mod build a {@code Registry<T>} eagerly via {@code RegistryBuilder#create()}.
 * Forge 1.20.1 creates custom registries during {@code NewRegistryEvent} instead, so
 * {@link #register(NewRegistryEvent)} schedules the registry and binds this view to the resulting
 * Forge registry. Accessors delegate to the bound registry.</p>
 *
 * @param <T> registry element type
 */
public class CompatRegistry<T> implements Registry<T>, HolderOwner<T> {
    private final ResourceKey<? extends Registry<T>> key;
    private final ResourceLocation defaultKey;
    private volatile IForgeRegistry<T> delegate;
    private volatile Supplier<IForgeRegistry<T>> pending;

    private CompatRegistry(ResourceKey<? extends Registry<T>> key, ResourceLocation defaultKey) {
        this.key = key;
        this.defaultKey = defaultKey;
    }

    /**
     * Creates a registry view for the given registry key.
     *
     * @param key registry key
     * @param <T> registry element type
     * @return an unbound registry view
     */
    public static <T> CompatRegistry<T> create(ResourceKey<? extends Registry<T>> key) {
        return new CompatRegistry<>(key, null);
    }

    /**
     * Creates a registry view with a default entry id.
     *
     * @param key registry key
     * @param defaultKey default entry id
     * @param <T> registry element type
     * @return an unbound registry view
     */
    public static <T> CompatRegistry<T> create(ResourceKey<? extends Registry<T>> key, ResourceLocation defaultKey) {
        return new CompatRegistry<>(key, defaultKey);
    }

    /**
     * Schedules this registry for creation on the Forge 1.20.1 new-registry event.
     *
     * @param event the mod-bus new registry event
     */
    public void register(NewRegistryEvent event) {
        if (delegate != null || pending != null) return;
        RegistryBuilder<T> builder = RegistryBuilder.<T>of().setName(key.location());
        if (defaultKey != null) builder.setDefaultKey(defaultKey);
        pending = event.create(builder, registry -> this.delegate = registry);
    }

    private IForgeRegistry<T> registry() {
        IForgeRegistry<T> current = delegate;
        if (current == null) {
            Supplier<IForgeRegistry<T>> waiting = pending;
            if (waiting != null) {
                current = waiting.get();
                if (current != null) delegate = current;
            }
        }
        if (current == null) throw new IllegalStateException("Registry is not bound yet: " + key.location());
        return current;
    }

    private ForgeRegistry<T> forgeRegistry() {
        IForgeRegistry<T> current = registry();
        if (current instanceof ForgeRegistry<T> forge) return forge;
        throw new IllegalStateException("Registry " + key.location() + " is not a ForgeRegistry");
    }

    /** Returns the Forge registry backing this view once bound, or {@code null}. */
    public IForgeRegistry<T> getForgeRegistry() {
        return delegate;
    }

    @Override
    public ResourceKey<? extends Registry<T>> key() {
        return key;
    }

    @Override
    public ResourceLocation getKey(T value) {
        return registry().getKey(value);
    }

    /**
     * Returns the id of a value, or {@code null} when the value is not registered.
     *
     * @param value registry value to look up
     * @return the id, or {@code null}
     */
    public ResourceLocation getKeyOrNull(T value) {
        return registry().getKey(value);
    }

    @Override
    public Optional<ResourceKey<T>> getResourceKey(T value) {
        return registry().getResourceKey(value);
    }

    @Override
    public int getId(T value) {
        return forgeRegistry().getID(value);
    }

    @Override
    public T byId(int id) {
        return forgeRegistry().getValue(id);
    }

    @Override
    public T get(ResourceKey<T> key) {
        return registry().getValue(key.location());
    }

    @Override
    public T get(ResourceLocation id) {
        return registry().getValue(id);
    }

    @Override
    public Lifecycle lifecycle(T object) {
        return Lifecycle.stable();
    }

    @Override
    public Lifecycle registryLifecycle() {
        return Lifecycle.stable();
    }

    @Override
    public Set<ResourceLocation> keySet() {
        return registry().getKeys();
    }

    @Override
    public Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return registry().getEntries();
    }

    @Override
    public Set<ResourceKey<T>> registryKeySet() {
        return registry().getEntries().stream().map(Map.Entry::getKey).collect(java.util.stream.Collectors.toSet());
    }

    @Override
    public Optional<Holder.Reference<T>> getRandom(RandomSource random) {
        var values = registry().getValues();
        if (values.isEmpty()) return Optional.empty();
        int index = random.nextInt(values.size());
        java.util.Iterator<T> iterator = values.iterator();
        for (int i = 0; i < index; i++) iterator.next();
        return forgeRegistry().getDelegate(iterator.next());
    }

    @Override
    public int size() {
        return registry().getValues().size();
    }

    @Override
    public boolean containsKey(ResourceLocation id) {
        return registry().containsKey(id);
    }

    @Override
    public boolean containsKey(ResourceKey<T> key) {
        return registry().containsKey(key.location());
    }

    @Override
    public Registry<T> freeze() {
        return this;
    }

    @Override
    public Holder.Reference<T> createIntrusiveHolder(T value) {
        return forgeRegistry().getDelegateOrThrow(value);
    }

    @Override
    public Optional<Holder.Reference<T>> getHolder(int id) {
        ResourceKey<T> resourceKey = forgeRegistry().getKey(id);
        return resourceKey == null ? Optional.empty() : forgeRegistry().getDelegate(resourceKey);
    }

    @Override
    public Optional<Holder.Reference<T>> getHolder(ResourceKey<T> key) {
        return forgeRegistry().getDelegate(key);
    }

    @Override
    public Holder<T> wrapAsHolder(T value) {
        return forgeRegistry().getDelegate(value).map(Holder.class::cast).orElseGet(() -> Holder.direct(value));
    }

    @Override
    public Stream<Holder.Reference<T>> holders() {
        return registry().getEntries().stream().map(entry -> forgeRegistry().getDelegate(entry.getKey())).flatMap(Optional::stream);
    }

    @Override
    public Optional<HolderSet.Named<T>> getTag(TagKey<T> tag) {
        return Optional.empty();
    }

    @Override
    public HolderSet.Named<T> getOrCreateTag(TagKey<T> tag) {
        return HolderSet.emptyNamed(this, tag);
    }

    @Override
    public Stream<Pair<TagKey<T>, HolderSet.Named<T>>> getTags() {
        return Stream.empty();
    }

    @Override
    public Stream<TagKey<T>> getTagNames() {
        return registry().tags().getTagNames();
    }

    @Override
    public void resetTags() {}

    @Override
    public void bindTags(Map<TagKey<T>, java.util.List<Holder<T>>> tagToHolders) {}

    @Override
    public HolderOwner<T> holderOwner() {
        return this;
    }

    @Override
    public HolderLookup.RegistryLookup<T> asLookup() {
        return new HolderLookup.RegistryLookup<T>() {
            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            public ResourceKey<? extends Registry<? extends T>> key() {
                return (ResourceKey) CompatRegistry.this.key;
            }

            @Override
            public Lifecycle registryLifecycle() {
                return Lifecycle.stable();
            }

            @Override
            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return CompatRegistry.this.getHolder(resourceKey);
            }

            @Override
            public Stream<Holder.Reference<T>> listElements() {
                return CompatRegistry.this.holders();
            }

            @Override
            public Stream<HolderSet.Named<T>> listTags() {
                return Stream.empty();
            }

            @Override
            public Optional<HolderSet.Named<T>> get(TagKey<T> tag) {
                return CompatRegistry.this.getTag(tag);
            }
        };
    }

    @Override
    public java.util.Iterator<T> iterator() {
        return registry().iterator();
    }
}
