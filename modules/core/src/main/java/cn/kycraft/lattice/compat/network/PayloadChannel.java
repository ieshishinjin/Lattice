package cn.kycraft.lattice.compat.network;

import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Owns the single Forge 1.20.1 SimpleChannel carrying every Lattice payload. */
public final class PayloadChannel {
    private static final ResourceLocation NAME = new ResourceLocation("lattice", "main");
    private static SimpleChannel channel;
    private static int nextId;

    private PayloadChannel() {}

    public static synchronized SimpleChannel channel() {
        if (channel == null) {
            channel = NetworkRegistry.newSimpleChannel(NAME, () -> "1",
                    NetworkRegistry.acceptMissingOr("1"), NetworkRegistry.acceptMissingOr("1"));
        }
        return channel;
    }

    static synchronized int nextId() { return nextId++; }

    /** Reports whether the remote side of the connection can receive Lattice payloads. */
    public static boolean hasChannel(Connection connection, ResourceLocation id) {
        return connection != null && channel().isRemotePresent(connection);
    }

    /** Sends a payload to the server. */
    public static void sendToServer(CustomPacketPayload payload) {
        channel().sendToServer(payload);
    }

    /** Sends a payload to one player. */
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        channel().send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), payload);
    }
}
