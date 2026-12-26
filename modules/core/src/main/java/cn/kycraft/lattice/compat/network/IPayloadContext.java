package cn.kycraft.lattice.compat.network;

import net.minecraft.network.Connection;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

/** Per-packet context passed to {@link IPayloadHandler} handlers on the receiving side. */
public final class IPayloadContext {
    private final NetworkEvent.Context context;
    private final boolean clientbound;

    IPayloadContext(NetworkEvent.Context context, boolean clientbound) {
        this.context = context;
        this.clientbound = clientbound;
    }

    /** Returns the player on the receiving side, or {@code null} when not available. */
    public Player player() {
        if (clientbound) {
            return net.minecraft.client.Minecraft.getInstance().player;
        }
        return context.getSender();
    }

    /** Disconnects the sender with the supplied reason, when the connection supports it. */
    public void disconnect(net.minecraft.network.chat.Component reason) {
        if (context.getNetworkManager() != null) {
            context.getNetworkManager().disconnect(reason);
        }
    }

    /** Runs work on the main game thread. */
    public void enqueueWork(Runnable task) {
        context.enqueueWork(task);
    }

    /** Returns the underlying network connection. */
    public Connection connection() {
        return context.getNetworkManager();
    }

    /**
     * Sends a reply payload back to the side that sent the current packet.
     *
     * @param payload payload to send back
     */
    public void reply(CustomPacketPayload payload) {
        if (clientbound) {
            PayloadChannel.sendToServer(payload);
        } else {
            Player sender = context.getSender();
            if (sender instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                PacketDistributor.sendToPlayer(serverPlayer, payload);
            }
        }
    }

    /**
     * Marks the current configuration task as finished. Forge 1.20.1 has no configuration phase,
     * so this is a no-op kept for API parity with the 1.21.1 build.
     */
    public void finishCurrentTask(Object type) {}
}
