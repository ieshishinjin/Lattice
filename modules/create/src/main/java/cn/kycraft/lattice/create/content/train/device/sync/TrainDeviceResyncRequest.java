package cn.kycraft.lattice.create.content.train.device.sync;


import cn.kycraft.lattice.compat.network.ByteBufCodecs;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import cn.kycraft.lattice.compat.network.StreamCodec;
import cn.kycraft.lattice.compat.network.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import cn.kycraft.lattice.compat.network.IPayloadContext;

import java.util.UUID;

/** The client has lost the baseline for one subscribed device. */
public record TrainDeviceResyncRequest(UUID trainId, ResourceLocation systemId) implements CustomPacketPayload {
    public static final Type<TrainDeviceResyncRequest> TYPE =
            new Type<>(new ResourceLocation("lattice", "train_device_resync"), TrainDeviceResyncRequest.class);
    public static final StreamCodec<FriendlyByteBuf, TrainDeviceResyncRequest> CODEC = StreamCodec.composite(
            ByteBufCodecs.UUID, TrainDeviceResyncRequest::trainId,
            ByteBufCodecs.RESOURCE_LOCATION, TrainDeviceResyncRequest::systemId,
            TrainDeviceResyncRequest::new);

    public static void handle(TrainDeviceResyncRequest request, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> TrainDeviceSyncManager.get().requestFull(player, request));
        }
    }

    @Override
    public Type<TrainDeviceResyncRequest> type() {
        return TYPE;
    }
}
