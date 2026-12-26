package cn.kycraft.lattice.mixins.modelling;

import cn.kycraft.lattice.rendering.output.mc.MinecraftWorldViews;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import cn.kycraft.lattice.compat.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Forge 1.20.1 adaptation of the world-view hook.
 *
 * <p>1.20.1 {@code GameRenderer#render} takes a partial-tick float instead of a
 * {@code DeltaTracker}; the value is wrapped for {@code MinecraftWorldViews}.</p>
 */
@Mixin(GameRenderer.class)
abstract class WorldViewGameRendererMixin {
    @WrapMethod(method = "render")
    private void lattice$worldViews(GameRenderer renderer, float partialTick, long nanoTime, boolean renderLevel,
                                    Operation<Void> original) {
        MinecraftWorldViews.renderViewsAndMain(renderer, DeltaTracker.of(partialTick),
                () -> original.call(renderer, partialTick, nanoTime, renderLevel));
    }
}
