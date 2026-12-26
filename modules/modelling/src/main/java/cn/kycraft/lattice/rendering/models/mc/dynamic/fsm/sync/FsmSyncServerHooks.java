package cn.kycraft.lattice.rendering.models.mc.dynamic.fsm.sync;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Wires {@link FsmSyncServer#removePlayer} to player logout so the per-{@code (key, player)}
 * dedup table does not grow unboundedly on long-running servers. A plain {@code @Mod.EventBusSubscriber(modid = "lattice")}
 * static listener (same pattern as {@code UIBackend}); deliberately NOT a Micronaut {@code @Context}
 * bean — this class needs no DI and a private constructor would break eager bean instantiation.
 */
@Mod.EventBusSubscriber(modid = "lattice")
public final class FsmSyncServerHooks {

    private FsmSyncServerHooks() {
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            FsmSyncServer.GLOBAL.removePlayer(serverPlayer);
        }
    }
}
