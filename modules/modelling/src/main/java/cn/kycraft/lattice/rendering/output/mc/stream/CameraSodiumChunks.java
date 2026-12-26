package cn.kycraft.lattice.rendering.output.mc.stream;

import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Forge 1.20.1 port stub of the Sodium light-ready packet hook.
 *
 * <p>The 1.21.1 implementation forwarded chunk status changes to Sodium's
 * {@code ChunkTrackerHolder}; Sodium 0.6 is not part of the 1.20.1 baseline, so the notifications
 * are intentionally ignored.</p>
 */
final class CameraSodiumChunks {
    private CameraSodiumChunks() {}

    static void lightReady(ClientLevel level, int x, int z) {}

    static void unloaded(ClientLevel level, int x, int z) {}
}
