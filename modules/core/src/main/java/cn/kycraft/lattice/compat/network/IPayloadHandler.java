package cn.kycraft.lattice.compat.network;

/** Handles one decoded payload on the side that receives it. */
@FunctionalInterface
public interface IPayloadHandler<T extends CustomPacketPayload> {
    void handle(T payload, IPayloadContext context);
}
