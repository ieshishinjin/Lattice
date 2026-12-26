package cn.kycraft.lattice.compat.network;

import net.minecraft.resources.ResourceLocation;

/** Forge 1.20.1 facade for NeoForge's channel availability helper. */
public final class NetworkRegistry {
    private NetworkRegistry() {}

    /**
     * Reports whether the remote side of a connection can receive Lattice payloads.
     *
     * @param connectionOwner a Connection or a 1.20.1 packet listener owning one
     * @param id payload channel id
     * @return {@code true} when the remote side accepts the channel
     */
    public static boolean hasChannel(Object connectionOwner, ResourceLocation id) {
        return PayloadChannel.hasChannel(connectionOwner, id);
    }
}
