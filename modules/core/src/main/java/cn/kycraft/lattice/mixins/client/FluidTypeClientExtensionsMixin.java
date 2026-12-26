package cn.kycraft.lattice.mixins.client;

import cn.kycraft.lattice.registration.minecraft.fluid.FluidClientExtensions;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Hands {@code FluidTypeReg}-configured client extensions to Forge 1.20.1.
 *
 * <p>Forge 1.20.1 resolves fluid render properties through {@code FluidType#initializeClient}.
 * The 1.21.1 build registered them through {@code RegisterClientExtensionsEvent}, so the port
 * intercepts the default implementation and supplies the stored extensions when present.</p>
 */
@Mixin(value = FluidType.class, remap = false)
public abstract class FluidTypeClientExtensionsMixin {
    @Inject(method = "initializeClient", at = @At("HEAD"), cancellable = true)
    private void lattice$initializeClient(Consumer<IClientFluidTypeExtensions> consumer, CallbackInfo ci) {
        IClientFluidTypeExtensions extensions = FluidClientExtensions.get((FluidType) (Object) this);
        if (extensions != null) {
            consumer.accept(extensions);
            ci.cancel();
        }
    }
}
