package cn.kycraft.lattice.compat.component;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Stores 1.21-style item data components in 1.20.1 item stack NBT.
 *
 * <p>Values are persisted in a {@code LatticeComponents} compound inside the stack tag, keyed by
 * component id and encoded with the component's persistent codec. Values configured on an
 * {@code Item.Properties} through {@code ItemRegConfigurations#component} are attached to the
 * item as defaults and returned by lookups when the concrete stack has no override.</p>
 */
public final class ItemComponents {
    private static final String TAG = "LatticeComponents";
    private static final ThreadLocal<IdentityHashMap<Item.Properties, Map<DataComponentType<?>, Object>>> PENDING_DEFAULTS =
            ThreadLocal.withInitial(IdentityHashMap::new);
    private static final Map<Item, Map<DataComponentType<?>, Object>> ITEM_DEFAULTS = new IdentityHashMap<>();

    private ItemComponents() {}

    /**
     * Records a component value on a properties object; applied to the created item as a default
     * by {@link #applyDefaults(Item.Properties, Item)}.
     */
    public static void setProperty(Item.Properties properties, DataComponentType<?> type, Object value) {
        PENDING_DEFAULTS.get().computeIfAbsent(properties, ignored -> new IdentityHashMap<>()).put(type, value);
    }

    /**
     * Moves component values recorded on {@code properties} onto the created item.
     *
     * @param properties the properties the item was constructed from
     * @param item the created item
     */
    public static void applyDefaults(Item.Properties properties, Item item) {
        Map<DataComponentType<?>, Object> defaults = PENDING_DEFAULTS.get().remove(properties);
        if (defaults == null || defaults.isEmpty()) return;
        synchronized (ITEM_DEFAULTS) {
            ITEM_DEFAULTS.put(item, defaults);
        }
    }

    /**
     * Returns whether the stack carries a value (or item default) for the component.
     */
    public static boolean has(ItemStack stack, DataComponentType<?> type) {
        if (type == null) return false;
        CompoundTag components = components(stack, false);
        if (components != null && type.id() != null && components.contains(type.id().toString())) return true;
        return defaultFor(stack, type) != null;
    }

    /** Supplier overload matching 1.21 call sites. */
    public static boolean has(ItemStack stack, Supplier<? extends DataComponentType<?>> type) {
        return has(stack, type.get());
    }

    /**
     * Reads a component value from the stack, falling back to the item's default.
     *
     * @return the decoded value, or {@code null} when absent
     */
    public static <T> T get(ItemStack stack, DataComponentType<T> type) {
        if (type == null) return null;
        CompoundTag components = components(stack, false);
        if (components != null && type.id() != null) {
            String key = type.id().toString();
            if (components.contains(key)) {
                Tag encoded = components.get(key);
                if (type.persistentCodec() == null || encoded == null) return null;
                return type.persistentCodec().parse(NbtOps.INSTANCE, encoded).result().orElse(null);
            }
        }
        return defaultFor(stack, type);
    }

    /** Supplier overload matching 1.21 call sites. */
    public static <T> T get(ItemStack stack, Supplier<? extends DataComponentType<T>> type) {
        return get(stack, type.get());
    }

    /** Reads a component value or returns {@code fallback} when absent. */
    public static <T> T getOrDefault(ItemStack stack, DataComponentType<T> type, T fallback) {
        T value = get(stack, type);
        return value == null ? fallback : value;
    }

    /**
     * Stores a component value in the stack's NBT tag. A {@code null} value removes the override.
     *
     * @throws IllegalStateException if the component has no persistent codec
     */
    public static <T> void set(ItemStack stack, DataComponentType<T> type, T value) {
        if (type == null) return;
        if (value == null) {
            remove(stack, type);
            return;
        }
        if (type.persistentCodec() == null) {
            throw new IllegalStateException("Component " + type.id() + " has no persistent codec");
        }
        Tag encoded = type.persistentCodec().encodeStart(NbtOps.INSTANCE, value).result().orElseThrow(
                () -> new IllegalStateException("Cannot encode component " + type.id() + " value " + value));
        CompoundTag root = stack.getTag();
        boolean createdRoot = false;
        if (root == null) {
            root = new CompoundTag();
            createdRoot = true;
        }
        CompoundTag components = root.contains(TAG, Tag.TAG_COMPOUND) ? root.getCompound(TAG) : new CompoundTag();
        components.put(type.id().toString(), encoded);
        root.put(TAG, components);
        if (createdRoot) stack.setTag(root);
    }

    /** Supplier overload matching 1.21 call sites. */
    public static <T> void set(ItemStack stack, Supplier<? extends DataComponentType<T>> type, T value) {
        set(stack, type.get(), value);
    }

    /** Removes a component override from the stack tag. */
    public static void remove(ItemStack stack, DataComponentType<?> type) {
        if (type == null || type.id() == null) return;
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(TAG, Tag.TAG_COMPOUND)) return;
        CompoundTag components = root.getCompound(TAG);
        components.remove(type.id().toString());
        if (components.isEmpty()) root.remove(TAG);
        if (root.isEmpty()) stack.setTag(null);
    }

    @SuppressWarnings("unchecked")
    private static <T> T defaultFor(ItemStack stack, DataComponentType<T> type) {
        synchronized (ITEM_DEFAULTS) {
            Map<DataComponentType<?>, Object> defaults = ITEM_DEFAULTS.get(stack.getItem());
            if (defaults == null) return null;
            return (T) defaults.get(type);
        }
    }

    private static CompoundTag components(ItemStack stack, boolean create) {
        CompoundTag root = create ? stack.getOrCreateTag() : stack.getTag();
        if (root == null) return null;
        if (!root.contains(TAG, Tag.TAG_COMPOUND)) {
            if (!create) return null;
            CompoundTag fresh = new CompoundTag();
            root.put(TAG, fresh);
            return fresh;
        }
        return root.getCompound(TAG);
    }
}
