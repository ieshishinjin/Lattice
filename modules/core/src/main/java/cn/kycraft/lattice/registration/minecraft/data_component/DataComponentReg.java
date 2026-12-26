package cn.kycraft.lattice.registration.minecraft.data_component;

import cn.kycraft.lattice.compat.component.DataComponentRegistry;
import cn.kycraft.lattice.compat.component.DataComponentType;
import cn.kycraft.lattice.registration.minecraft.common.MinecraftDeferRegistryReg;
import net.minecraft.resources.ResourceLocation;

import java.util.function.UnaryOperator;

/**
 * Registers a 1.21-style item data component type in the port's data component registry.
 *
 * @param <T> component value type
 */
public class DataComponentReg<T> extends MinecraftDeferRegistryReg<DataComponentReg<T>, DataComponentType<?>, DataComponentType<T>> {
    private final UnaryOperator<DataComponentType.Builder<T>> builder;

    public DataComponentReg(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        super(name, DataComponentRegistry.KEY);
        this.builder = builder;
    }

    @Override
    protected DataComponentType<T> createObject(ResourceLocation id) {
        return builder.apply(DataComponentType.builder()).build().withId(id);
    }
}
