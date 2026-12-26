package cn.kycraft.lattice.rendering.output.mc.stream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.TickEvent;
/** Forwards server tick, logout, and stopping events to camera chunk subscriptions. */
@Mod.EventBusSubscriber(modid = "lattice") public final class CameraChunkServerEvents {
    /** Creates the event subscriber holder. */
    public CameraChunkServerEvents() {
    }

    /**
     * Handles the server tick event.
     *
     * @param event server tick event
     */
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) { if (event.phase != TickEvent.Phase.END) return; CameraChunkServer.tick(event.getServer()); }
    /**
     * Handles a player logout event.
     *
     * @param event player logout event
     */
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) CameraChunkServer.removePlayer(p.getUUID());
    }
    /**
     * Handles server shutdown.
     *
     * @param event server stopping event
     */
    @SubscribeEvent public static void stop(ServerStoppingEvent event) { CameraChunkServer.stop(event.getServer()); }
}
