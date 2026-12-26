package cn.kycraft.lattice.create.client.sync;

import cn.kycraft.lattice.create.content.train.device.sync.TrainDeviceSyncClient;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;

public final class TrainDeviceClientEvents {
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        TrainDeviceSyncClient.clearAll();
    }
}
