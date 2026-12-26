package cn.kycraft.lattice.compat.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Owns the single Forge 1.20.1 SimpleChannel carrying every Lattice payload. */
public final class PayloadChannel {
    private static final Logger LOGGER = LoggerFactory.getLogger("Lattice/Network");
    private static final ResourceLocation NAME = new ResourceLocation("lattice", "main");
    private static SimpleChannel channel;
    private static int nextId;

    private static final Map<String, Endpoint> CLIENT_TO_SERVER = new ConcurrentHashMap<>();
    private static final Map<String, Endpoint> SERVER_TO_CLIENT = new ConcurrentHashMap<>();

    @SuppressWarnings("rawtypes")
    private record Endpoint(StreamCodec codec, IPayloadHandler handler) {}

    private PayloadChannel() {}

    public static synchronized SimpleChannel channel() {
        if (channel == null) {
            SimpleChannel created = NetworkRegistry.newSimpleChannel(NAME, () -> "1",
                    NetworkRegistry.acceptMissingOr("1"), NetworkRegistry.acceptMissingOr("1"));
            created.messageBuilder(PayloadEnvelopes.ClientToServer.class, 0, NetworkDirection.PLAY_TO_SERVER)
                    .encoder((message, buffer) -> {
                        buffer.writeUtf(message.payloadId);
                        buffer.writeByteArray(message.data);
                    })
                    .decoder(buffer -> new PayloadEnvelopes.ClientToServer(buffer.readUtf(), buffer.readByteArray()))
                    .consumerMainThread((message, supplier) -> {
                        NetworkEvent.Context context = supplier.get();
                        context.setPacketHandled(true);
                        dispatch(CLIENT_TO_SERVER, message.payloadId, message.data, context, false);
                    })
                    .add();
            created.messageBuilder(PayloadEnvelopes.ServerToClient.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                    .encoder((message, buffer) -> {
                        buffer.writeUtf(message.payloadId);
                        buffer.writeByteArray(message.data);
                    })
                    .decoder(buffer -> new PayloadEnvelopes.ServerToClient(buffer.readUtf(), buffer.readByteArray()))
                    .consumerMainThread((message, supplier) -> {
                        NetworkEvent.Context context = supplier.get();
                        context.setPacketHandled(true);
                        dispatch(SERVER_TO_CLIENT, message.payloadId, message.data, context, true);
                    })
                    .add();
            channel = created;
        }
        return channel;
    }

    @SuppressWarnings("unchecked")
    private static void dispatch(Map<String, Endpoint> endpoints, String payloadId, byte[] data,
                                 NetworkEvent.Context context, boolean clientbound) {
        Endpoint endpoint = endpoints.get(payloadId);
        if (endpoint == null) {
            LOGGER.warn("Received unregistered payload {} ({})", payloadId, clientbound ? "S2C" : "C2S");
            return;
        }
        try {
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
            CustomPacketPayload payload = (CustomPacketPayload) endpoint.codec().decode(buffer);
            endpoint.handler().handle(payload, new IPayloadContext(context, clientbound));
        } catch (RuntimeException failure) {
            LOGGER.error("Failed to handle payload {}", payloadId, failure);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends CustomPacketPayload> void registerServerbound(
            String payloadId, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        CLIENT_TO_SERVER.put(payloadId, new Endpoint(codec, handler));
    }

    @SuppressWarnings("unchecked")
    public static <T extends CustomPacketPayload> void registerClientbound(
            String payloadId, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        SERVER_TO_CLIENT.put(payloadId, new Endpoint(codec, handler));
    }

    static synchronized int nextId() { return nextId++; }

    private static PayloadEnvelopes.ServerToClient encodeServerbound(CustomPacketPayload payload) {
        Endpoint endpoint = SERVER_TO_CLIENT.get(payload.type().id().toString());
        if (endpoint == null) {
            throw new IllegalStateException("No clientbound payload registered for " + payload.type().id());
        }
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        endpoint.codec().encode(buffer, payload);
        byte[] data = new byte[buffer.readableBytes()];
        buffer.readBytes(data);
        return new PayloadEnvelopes.ServerToClient(payload.type().id().toString(), data);
    }

    private static PayloadEnvelopes.ClientToServer encodeClientbound(CustomPacketPayload payload) {
        Endpoint endpoint = CLIENT_TO_SERVER.get(payload.type().id().toString());
        if (endpoint == null) {
            throw new IllegalStateException("No serverbound payload registered for " + payload.type().id());
        }
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        endpoint.codec().encode(buffer, payload);
        byte[] data = new byte[buffer.readableBytes()];
        buffer.readBytes(data);
        return new PayloadEnvelopes.ClientToServer(payload.type().id().toString(), data);
    }

    private static PayloadEnvelopes.ServerToClient toClientEnvelope(CustomPacketPayload payload) {
        return encodeServerbound(payload);
    }

    private static PayloadEnvelopes.ClientToServer toServerEnvelope(CustomPacketPayload payload) {
        return encodeClientbound(payload);
    }

    /**
     * Reports whether the remote side of the connection can receive Lattice payloads.
     */
    public static boolean hasChannel(Object connectionOwner, ResourceLocation id) {
        Connection connection = resolveConnection(connectionOwner);
        return connection != null && channel().isRemotePresent(connection);
    }

    private static Connection resolveConnection(Object owner) {
        if (owner instanceof Connection connection) return connection;
        if (owner instanceof net.minecraft.client.multiplayer.ClientPacketListener client) return client.getConnection();
        if (owner instanceof net.minecraft.server.network.ServerGamePacketListenerImpl server) return server.connection;
        if (owner instanceof ServerPlayer player) return player.connection.connection;
        return null;
    }

    /** Sends a payload to the server. */
    public static void sendToServer(CustomPacketPayload payload) {
        channel().sendToServer(toServerEnvelope(payload));
    }

    /** Sends a payload to one player. */
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        channel().send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), toClientEnvelope(payload));
    }

    /** Sends a payload to an arbitrary Forge packet target. */
    public static void send(net.minecraftforge.network.PacketDistributor.PacketTarget target, CustomPacketPayload payload) {
        channel().send(target, toClientEnvelope(payload));
    }
}
