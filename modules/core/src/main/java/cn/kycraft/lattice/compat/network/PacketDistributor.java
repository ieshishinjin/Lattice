package cn.kycraft.lattice.compat.network;

import net.minecraft.server.level.ServerPlayer;

/** Forge 1.20.1 facade for NeoForge's PacketDistributor payload send helpers. */
public final class PacketDistributor {
    private PacketDistributor() {}

    /** Sends a payload to the server. */
    public static void sendToServer(CustomPacketPayload payload) { PayloadChannel.sendToServer(payload); }

    /** Sends a payload to one player. */
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) { PayloadChannel.sendToPlayer(player, payload); }
}
