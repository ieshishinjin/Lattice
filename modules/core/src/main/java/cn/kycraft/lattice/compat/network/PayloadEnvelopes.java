package cn.kycraft.lattice.compat.network;

/** Forge 1.20.1 wire envelopes: one message class per direction carrying a payload id and bytes. */
public final class PayloadEnvelopes {
    private PayloadEnvelopes() {}

    public static final class ClientToServer {
        public final String payloadId;
        public final byte[] data;

        public ClientToServer(String payloadId, byte[] data) {
            this.payloadId = payloadId;
            this.data = data;
        }
    }

    public static final class ServerToClient {
        public final String payloadId;
        public final byte[] data;

        public ServerToClient(String payloadId, byte[] data) {
            this.payloadId = payloadId;
            this.data = data;
        }
    }
}
