package cn.kycraft.lattice.compat.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;

/** Forge 1.20.1 facade mirroring NeoForge's {@code PayloadRegistrar} on top of Forge's SimpleChannel. */
public final class PayloadRegistrar {
    private final String version;
    private boolean optional;

    PayloadRegistrar(String version) {
        this.version = version;
    }

    /** Returns a registrar for another protocol version. */
    public PayloadRegistrar versioned(String version) {
        return new PayloadRegistrar(version);
    }

    /** Marks the payloads registered through this registrar as optional. */
    public PayloadRegistrar optional() {
        this.optional = true;
        return this;
    }

    /** Registers a server-bound play payload. */
    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type,
                                                                        StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                        IPayloadHandler<T> handler) {
        register(type, codec, handler, NetworkDirection.PLAY_TO_SERVER);
        return this;
    }

    /** Registers a client-bound play payload. */
    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type,
                                                                        StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                        IPayloadHandler<T> handler) {
        register(type, codec, handler, NetworkDirection.PLAY_TO_CLIENT);
        return this;
    }

    /** Registers a payload sent in both directions with separate handlers. */
    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type,
                                                                              StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                              DirectionalPayloadHandler<T> handlers) {
        register(type, codec, handlers.clientHandler(), NetworkDirection.PLAY_TO_CLIENT);
        register(type, codec, handlers.serverHandler(), NetworkDirection.PLAY_TO_SERVER);
        return this;
    }

    // Forge 1.20.1 has no configuration phase; the configuration/common variants register as play payloads.
    public <T extends CustomPacketPayload> PayloadRegistrar configurationToServer(CustomPacketPayload.Type<T> type,
                                                                                  StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                                  IPayloadHandler<T> handler) {
        return playToServer(type, codec, handler);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationToClient(CustomPacketPayload.Type<T> type,
                                                                                  StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                                  IPayloadHandler<T> handler) {
        return playToClient(type, codec, handler);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationBidirectional(CustomPacketPayload.Type<T> type,
                                                                                      StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                                      DirectionalPayloadHandler<T> handlers) {
        return playBidirectional(type, codec, handlers);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonToServer(CustomPacketPayload.Type<T> type,
                                                                           StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                           IPayloadHandler<T> handler) {
        return playToServer(type, codec, handler);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonToClient(CustomPacketPayload.Type<T> type,
                                                                           StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                           IPayloadHandler<T> handler) {
        return playToClient(type, codec, handler);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonBidirectional(CustomPacketPayload.Type<T> type,
                                                                               StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                               DirectionalPayloadHandler<T> handlers) {
        return playBidirectional(type, codec, handlers);
    }

    private <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type,
                                                           StreamCodec<? super FriendlyByteBuf, T> codec,
                                                           IPayloadHandler<T> handler,
                                                           NetworkDirection direction) {
        boolean clientbound = direction == NetworkDirection.PLAY_TO_CLIENT;
        SimpleChannel.MessageBuilder<T> builder = PayloadChannel.channel()
                .messageBuilder(type.payloadClass(), PayloadChannel.nextId(), direction);
        builder.encoder((message, buf) -> codec.encode(buf, message));
        builder.decoder(buf -> codec.decode(buf));
        builder.consumerMainThread((message, contextSupplier) -> {
            NetworkEvent.Context context = contextSupplier.get();
            context.setPacketHandled(true);
            handler.handle(message, new IPayloadContext(context, clientbound));
        });
        builder.add();
    }
}
