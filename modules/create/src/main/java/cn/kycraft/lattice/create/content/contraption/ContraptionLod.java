package cn.kycraft.lattice.create.content.contraption;

import cn.kycraft.lattice.Lattice;
import cn.kycraft.lattice.create.CreateConfig;
import cn.kycraft.lattice.create.client.rendering.ContraptionLodClient;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.TickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Optional wire and lifetime hooks, with Create-specific classes loaded only when Create is present. */
@Mod.EventBusSubscriber(modid = "lattice")
public final class ContraptionLod {
    public static final float RANGE = 512f;
    public static final int UPDATE_TICKS = 4;

    private ContraptionLod() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        if (!ModList.get().isLoaded("create")) return;
        event.registrar("1").optional()
                .playToClient(ContraptionLodPayload.TYPE, ContraptionLodPayload.CODEC,
                        (payload, context) -> ContraptionLodClient.apply(context.player().level(), payload))
                .playToClient(ContraptionLodPayload.Coarse.TYPE, ContraptionLodPayload.Coarse.CODEC,
                        (coarse, context) -> ContraptionLodClient.apply(context.player().level(), coarse.payload()))
                .playToClient(ContraptionLodPayload.Legacy.TYPE, ContraptionLodPayload.Legacy.CODEC,
                        (legacy, context) -> ContraptionLodClient.apply(context.player().level(), legacy.payload()));
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && ModList.get().isLoaded("create")) {
            ContraptionLodServer.joined(level, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void left(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && ModList.get().isLoaded("create")) {
            ContraptionLodServer.left(level, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && ModList.get().isLoaded("create")) {
            ContraptionLodServer.forgetPlayer(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && ModList.get().isLoaded("create")) {
            ContraptionLodServer.forgetPlayer(player);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) { if (event.phase != TickEvent.Phase.END) return;
        if (event.getLevel() instanceof ServerLevel level && ModList.get().isLoaded("create")
                && level.getGameTime() % UPDATE_TICKS == 0) {
            ContraptionLodServer.tick(level, CreateConfig.isContraptionLodEnabled());
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level && ModList.get().isLoaded("create")) {
            ContraptionLodServer.unload(level);
        }
    }
}
