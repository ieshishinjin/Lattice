package cn.kycraft.lattice.rendering.output.mc.stream;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
/** Forwards client ticks to entities in isolated camera levels. */
@Mod.EventBusSubscriber(modid = "lattice", value = Dist.CLIENT) public final class CameraWorldClientEvents {
    /** Creates the client event subscriber holder. */
    public CameraWorldClientEvents() {
    }

    /**
     * Ticks camera entities after the client tick.
     *
     * @param event client tick event
     */
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) { if (event.phase != TickEvent.Phase.END) return; CameraChunkClient.tickEntities(); }
}
