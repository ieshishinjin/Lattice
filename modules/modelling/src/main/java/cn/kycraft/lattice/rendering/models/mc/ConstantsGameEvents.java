package cn.kycraft.lattice.rendering.models.mc;

import cn.kycraft.lattice.rendering.effect.WorldRenderPipelineDispatcher;
import cn.kycraft.lattice.rendering.effect.debug.EffectDiagnosticsScreen;
import cn.kycraft.lattice.rendering.effect.debug.ShaderParameterCommands;
import cn.kycraft.lattice.rendering.effect.shader.RenderShaderRegistry;
import cn.kycraft.lattice.rendering.effect.shader.ShaderPreparationScheduler;
import cn.kycraft.lattice.rendering.models.mc.source.texture.bake.PbrBakeCoordinator;
import cn.kycraft.lattice.rendering.models.mc.source.texture.bake.PbrBakeState;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

/** Game-bus client events for Lattice rendering (commands and render-level dispatch). */
@Mod.EventBusSubscriber(modid = "lattice", value = Dist.CLIENT)
public final class ConstantsGameEvents {
    private ConstantsGameEvents() {
    }

    /**
     * Registers Lattice client commands for effects, shaders, physics, and PBR.
     *
     * @param event client command registration event
     */
    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("lattice_effects")
                .executes(context -> {
                    Minecraft.getInstance().execute(EffectDiagnosticsScreen::open);
                    return 1;
                })
                .then(Commands.literal("preload").executes(context -> {
                    int queued = RenderShaderRegistry.preloadPending();
                    context.getSource().sendSuccess(
                            () -> Component.literal("Queued " + queued + " Lattice shaders for preload"),
                            false
                    );
                    return queued;
                }))
                .then(Commands.literal("workers")
                        .then(Commands.argument("count", IntegerArgumentType.integer(0))
                                .executes(context -> {
                                    int requested = IntegerArgumentType.getInteger(context, "count");
                                    ShaderPreparationScheduler.configureWorkers(requested);
                                    int workers = ShaderPreparationScheduler.workerCount();
                                    context.getSource().sendSuccess(
                                            () -> Component.literal("Shader preparation workers: " + workers
                                                    + (requested == 0 ? " (automatic)" : " (requested "
                                                    + requested + ")")),
                                            false
                                    );
                                    return workers;
                                })))
                .then(ShaderParameterCommands.command()));
        event.getDispatcher().register(
                cn.kycraft.lattice.rendering.models.mc.dynamic.physics.PhysicsCommands.physicsCommand());
        event.getDispatcher().register(
                cn.kycraft.lattice.rendering.models.mc.dynamic.physics.PhysicsCommands.ragdollCommand());
        event.getDispatcher().register(Commands.literal("lattice_pbr")
                .then(Commands.literal("status").executes(context -> {
                    Map<String, PbrBakeState> states = PbrBakeCoordinator.getInstance().states();
                    long ready = states.values().stream().filter(state -> state == PbrBakeState.READY).count();
                    long failed = states.values().stream().filter(state -> state == PbrBakeState.FAILED).count();
                    PbrBakeCoordinator.PbrBakeStats stats = PbrBakeCoordinator.getInstance().stats();
                    context.getSource().sendSuccess(() -> Component.literal(
                            "Lattice PBR: " + ready + " ready, " + failed + " failed, " + states.size()
                                    + " total; GPU=" + stats.gpuBakes() + ", CPU=" + stats.cpuBakes()
                                    + ", disk-cache=" + stats.cacheHits() + ", memory-cache=" + stats.memoryHits()
                                    + ", failed=" + stats.failures() + ", requests=" + stats.requests()
                                    + "; key=" + formatPbrMillis(stats.cacheKeyNanos())
                                    + ", read=" + formatPbrMillis(stats.diskReadNanos())
                                    + ", GPU-time=" + formatPbrMillis(stats.gpuBakeNanos())
                                    + ", CPU-time=" + formatPbrMillis(stats.cpuBakeNanos())
                                    + ", write=" + formatPbrMillis(stats.diskWriteNanos())
                    ), false);
                    return 1;
                }))
                .then(Commands.literal("rebake").executes(context -> {
                    try {
                        PbrBakeCoordinator.getInstance().clearCache();
                    } catch (IOException exception) {
                        context.getSource().sendFailure(Component.literal(
                                "Failed to clear Lattice PBR cache: " + exception.getMessage()
                        ));
                        return 0;
                    }
                    context.getSource().sendSuccess(() -> Component.literal(
                            "Lattice PBR cache cleared; reloading resources"
                    ), false);
                    Minecraft.getInstance().execute(() -> Minecraft.getInstance().reloadResourcePacks());
                    return 1;
                }))
                .then(Commands.literal("reload_config").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                            "Reloading Lattice PBR conversion config and resources"
                    ), false);
                    Minecraft.getInstance().execute(() -> Minecraft.getInstance().reloadResourcePacks());
                    return 1;
                })));
    }

    private static String formatPbrMillis(long nanos) {
        return String.format(Locale.ROOT, "%.1fms", nanos / 1_000_000.0);
    }

    /**
     * Dispatches the world render pipeline at each render-level stage.
     *
     * @param event render-level stage event
     */
    @SubscribeEvent
    public static void renderLevel(RenderLevelStageEvent event) {
        WorldRenderPipelineDispatcher.dispatch(event);
    }

}
