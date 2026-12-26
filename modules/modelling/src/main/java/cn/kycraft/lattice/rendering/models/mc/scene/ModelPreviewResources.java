package cn.kycraft.lattice.rendering.models.mc.scene;

import cn.kycraft.lattice.Lattice;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ModelEvent;

/** Native renderer caches must follow baked model/atlas replacement, including F3+T. */
@Mod.EventBusSubscriber(modid = "lattice", value = Dist.CLIENT)
public final class ModelPreviewResources {
    private static volatile long generation;
    private ModelPreviewResources() {}
    public static long generation() { return generation; }
    @SubscribeEvent public static void baked(ModelEvent.BakingCompleted event) { generation++; }
}
