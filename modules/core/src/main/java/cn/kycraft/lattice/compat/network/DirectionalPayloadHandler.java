package cn.kycraft.lattice.compat.network;

/** Pairs a client-bound handler with a server-bound handler for bidirectional payloads. */
public final class DirectionalPayloadHandler<T extends CustomPacketPayload> {
    private final IPayloadHandler<T> clientHandler;
    private final IPayloadHandler<T> serverHandler;

    public DirectionalPayloadHandler(IPayloadHandler<T> clientHandler, IPayloadHandler<T> serverHandler) {
        this.clientHandler = clientHandler;
        this.serverHandler = serverHandler;
    }

    public IPayloadHandler<T> clientHandler() { return clientHandler; }
    public IPayloadHandler<T> serverHandler() { return serverHandler; }
}
