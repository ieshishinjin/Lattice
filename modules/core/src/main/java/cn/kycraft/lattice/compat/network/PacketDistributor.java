package cn.kycraft.lattice.compat.network;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Forge 1.20.1 facade for NeoForge's PacketDistributor payload send helpers. */
public final class PacketDistributor {
    private PacketDistributor() {}

    /** Sends a payload to the server. */
    public static void sendToServer(CustomPacketPayload payload) {
        PayloadChannel.sendToServer(payload);
    }

    /** Sends a payload to one player. */
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PayloadChannel.sendToPlayer(player, payload);
    }

    /** Sends a payload to every player on the current server. */
    public static void sendToAllPlayers(CustomPacketPayload payload) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PayloadChannel.sendToPlayer(player, payload);
        }
    }

    /** Sends a payload to every player tracking the entity. */
    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
        if (entity == null) return;
        PayloadChannel.channel().send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> entity), payload);
    }

    /** Sends a payload to every player tracking the entity and, when it is a player, to the entity itself. */
    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
        if (entity == null) return;
        PayloadChannel.channel().send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), payload);
    }

    /** Sends a payload to every player tracking the chunk in the given level. */
    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload) {
        if (level == null || pos == null || !level.hasChunk(pos.x, pos.z)) return;
        net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunk(pos.x, pos.z);
        PayloadChannel.channel().send(net.minecraftforge.network.PacketDistributor.TRACKING_CHUNK.with(() -> chunk), payload);
    }

    /** Sends a payload to players within {@code radius} of the position, optionally excluding one player. */
    public static void sendToPlayersNear(ServerLevel level, ServerPlayer excluded, double x, double y, double z,
                                         double radius, CustomPacketPayload payload) {
        if (level == null) return;
        var point = new net.minecraftforge.network.PacketDistributor.TargetPoint(excluded, x, y, z, radius, level.dimension());
        PayloadChannel.channel().send(net.minecraftforge.network.PacketDistributor.NEAR.with(() -> point), payload);
    }
}
