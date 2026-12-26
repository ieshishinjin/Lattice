package cn.kycraft.lattice.mixins.client;

import cn.kycraft.lattice.compat.RenderFrameEvent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Posts the Forge-port {@link RenderFrameEvent} around each rendered frame.
 *
 * <p>Forge 1.20.1 does not provide a frame-level client event comparable to NeoForge's
 * {@code RenderFrameEvent}; this mixin restores the same pre/post frame dispatch points.</p>
 */
@Mixin(GameRenderer.class)
public abstract class RenderFrameDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void lattice$beforeFrame(float partialTick, long nanoTime, boolean renderLevel, CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new RenderFrameEvent.Pre(partialTick));
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void lattice$afterFrame(float partialTick, long nanoTime, boolean renderLevel, CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new RenderFrameEvent.Post(partialTick));
    }
}
