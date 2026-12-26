package cn.kycraft.lattice.compat.network;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

/**
 * Forge 1.20.1 replacement for NeoForge's payload registration event. Lattice posts it on the mod
 * event bus during mod construction and listeners call {@link #registrar(String)}.
 */
public final class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    /** Returns a registrar for one registered payload version. */
    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar(version);
    }
}
