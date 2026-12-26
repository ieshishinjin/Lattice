package cn.kycraft.lattice.compat.component;

import cn.kycraft.lattice.Lattice;
import cn.kycraft.lattice.LatticeApplication;
import io.micronaut.context.annotation.Context;
import cn.kycraft.lattice.compat.registry.CompatRegistry;
import cn.kycraft.lattice.registration.minecraft.registry.RegistryReg;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Registry for the port's 1.21-style item data component types.
 *
 * <p>Minecraft 1.20.1 has no {@code Registries.DATA_COMPONENT_TYPE}; the port creates a dedicated
 * Forge registry through {@code NewRegistryEvent} so {@code DataComponentReg} entries register
 * alongside the other Lattice registries.</p>
 */
@Context()
public final class DataComponentRegistry {
    /** Registry key for Lattice item data component types. */
    public static final ResourceKey<Registry<DataComponentType<?>>> KEY =
            ResourceKey.createRegistryKey(new ResourceLocation(Lattice.MODID, "data_component_type"));

    /** Registry view bound to the Forge registry created on {@code NewRegistryEvent}. */
    public static final CompatRegistry<DataComponentType<?>> REGISTRY = CompatRegistry.create(KEY);

    /** Registration node that creates the registry during the new-registry stage. */
    public static final RegistryReg<DataComponentType<?>> REGISTRY_REG = new RegistryReg<>(REGISTRY)
            .setParent(LatticeApplication.REGISTRY);

    /** Instantiates the bean so the static registry chain is registered at startup. */
    public DataComponentRegistry() {}
}
