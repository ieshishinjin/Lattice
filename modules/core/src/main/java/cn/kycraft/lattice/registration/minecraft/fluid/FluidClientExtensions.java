package cn.kycraft.lattice.registration.minecraft.fluid;

import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Forge 1.20.1 bridge for fluid client extensions registered through {@code FluidTypeReg}.
 *
 * <p>Forge 1.20.1 has no {@code RegisterClientExtensionsEvent}; extensions are supplied through
 * {@link FluidType#initializeClient}. This registry stores the extensions created by
 * {@code FluidTypeReg} so the {@code FluidTypeClientExtensionsMixin} can hand them to Forge when
 * {@code initializeClient} runs.</p>
 */
public final class FluidClientExtensions {
    private static final Map<FluidType, IClientFluidTypeExtensions> EXTENSIONS = new ConcurrentHashMap<>();

    private FluidClientExtensions() {}

    /**
     * Stores the client extensions for one fluid type.
     *
     * @param type the registered fluid type
     * @param extensions the still / flowing sprite, tint and fog configuration
     */
    public static void register(FluidType type, IClientFluidTypeExtensions extensions) {
        EXTENSIONS.put(type, extensions);
    }

    /**
     * Looks up the client extensions associated with a fluid type.
     *
     * @param type the fluid type queried by Forge
     * @return the registered extensions, or {@code null} when none were configured
     */
    public static IClientFluidTypeExtensions get(FluidType type) {
        return EXTENSIONS.get(type);
    }
}
