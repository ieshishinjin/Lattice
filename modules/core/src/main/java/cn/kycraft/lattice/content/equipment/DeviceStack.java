package cn.kycraft.lattice.content.equipment;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.UUID;

/** One removable device. Its UUID and durable state travel with the actual item stack. */
public final class DeviceStack {
    private DeviceStack() {}

    /**
     * Reads the device UUID, assigning one in the item's NBT on first access.
     *
     * @param stack physical device item to read or initialize
     * @return its persistent device identity
     */
    public static UUID identity(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.hasUUID("DeviceId")) {
            tag.putUUID("DeviceId", UUID.randomUUID());
        }
        return tag.getUUID("DeviceId");
    }

    /**
     * Replaces the device identity while retaining the stack's other NBT.
     *
     * @param stack item to update
     * @param id new physical device identity
     * @throws NullPointerException if the identity is null
     */
    public static void identity(ItemStack stack, UUID id) {
        stack.getOrCreateTag().putUUID("DeviceId", Objects.requireNonNull(id));
    }

    /**
     * Reads a detached copy of the device's durable state.
     *
     * @param stack device item to read
     * @return the copied state, or an empty compound when no state is stored
     */
    public static CompoundTag state(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? new CompoundTag() : tag.getCompound("State").copy();
    }

    /**
     * Ensures the item has an identity and stores a copy of its state alongside the rest of its NBT.
     *
     * @param stack device item to update
     * @param state durable device state to copy
     */
    public static void state(ItemStack stack, CompoundTag state) {
        identity(stack);
        stack.getOrCreateTag().put("State", state.copy());
    }
}
