package cn.kycraft.lattice.compat.resource;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackSource;

import java.util.Optional;

/**
 * Forge 1.20.1 backport of Minecraft 1.21's {@code PackLocationInfo}.
 *
 * <p>1.20.1 identifies packs by a plain string id; Lattice's scoped resource pipeline also carries
 * a display title, source and optional known-pack reference. This value object keeps that data
 * available to 1.20.1 pack implementations.</p>
 */
public final class PackLocationInfo {
    private final String id;
    private final Component title;
    private final PackSource source;
    private final Optional<?> knownPackInfo;

    /**
     * Creates pack location info.
     *
     * @param id pack id
     * @param title display title
     * @param source pack source
     * @param knownPackInfo optional known-pack reference (unused on 1.20.1)
     */
    public PackLocationInfo(String id, Component title, PackSource source, Optional<?> knownPackInfo) {
        this.id = id;
        this.title = title;
        this.source = source;
        this.knownPackInfo = knownPackInfo;
    }

    /** Returns the pack id. */
    public String id() {
        return id;
    }

    /** Returns the display title. */
    public Component title() {
        return title;
    }

    /** Returns the pack source. */
    public PackSource source() {
        return source;
    }

    /** Returns the optional known-pack reference. */
    public Optional<?> knownPackInfo() {
        return knownPackInfo;
    }
}
