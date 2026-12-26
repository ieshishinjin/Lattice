package cn.kycraft.lattice.rendering.output.mc.stream;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;

/**
 * Only entity state is routed through the real connection's handlers. No UI, player control or
 * world-switch packets.
 *
 * <p>Forge 1.20.1 has no {@code GameProtocols} codec registry, so allowed entity packets are
 * framed with a small type tag and written with their own {@code write}/{@code (FriendlyByteBuf)}
 * methods.</p>
 */
final class CameraEntityPackets {
    private static final int ADD_ENTITY = 1;
    private static final int ADD_EXPERIENCE_ORB = 2;
    private static final int REMOVE_ENTITIES = 3;
    private static final int TELEPORT_ENTITY = 4;
    private static final int SET_ENTITY_DATA = 5;
    private static final int SET_ENTITY_MOTION = 6;
    private static final int SET_EQUIPMENT = 7;
    private static final int UPDATE_ATTRIBUTES = 8;
    private static final int ROTATE_HEAD = 9;
    private static final int SET_PASSENGERS = 10;
    private static final int SET_ENTITY_LINK = 11;

    private CameraEntityPackets() {}

    static boolean allowed(Packet<?> packet) {
        return typeOf(packet) != 0;
    }

    private static int typeOf(Packet<?> packet) {
        if (packet instanceof ClientboundAddEntityPacket) return ADD_ENTITY;
        if (packet instanceof ClientboundAddExperienceOrbPacket) return ADD_EXPERIENCE_ORB;
        if (packet instanceof ClientboundRemoveEntitiesPacket) return REMOVE_ENTITIES;
        if (packet instanceof ClientboundTeleportEntityPacket) return TELEPORT_ENTITY;
        if (packet instanceof ClientboundSetEntityDataPacket) return SET_ENTITY_DATA;
        if (packet instanceof ClientboundSetEntityMotionPacket) return SET_ENTITY_MOTION;
        if (packet instanceof ClientboundSetEquipmentPacket) return SET_EQUIPMENT;
        if (packet instanceof ClientboundUpdateAttributesPacket) return UPDATE_ATTRIBUTES;
        if (packet instanceof ClientboundRotateHeadPacket) return ROTATE_HEAD;
        if (packet instanceof ClientboundSetPassengersPacket) return SET_PASSENGERS;
        if (packet instanceof ClientboundSetEntityLinkPacket) return SET_ENTITY_LINK;
        return 0;
    }

    /**
     * Writes an allowed entity packet with its type tag.
     *
     * @throws IllegalArgumentException for packets outside the camera allow list
     */
    @SuppressWarnings("unchecked")
    static void encode(Packet<? super ClientGamePacketListener> packet, FriendlyByteBuf buffer) {
        int type = typeOf(packet);
        if (type == 0) throw new IllegalArgumentException("Unexpected camera entity packet");
        buffer.writeVarInt(type);
        ((Packet<ClientGamePacketListener>) packet).write(buffer);
    }

    /**
     * Reads a tagged entity packet.
     *
     * @throws IllegalArgumentException for unknown tags
     */
    static Packet<? super ClientGamePacketListener> decode(FriendlyByteBuf buffer) {
        int type = buffer.readVarInt();
        switch (type) {
            case ADD_ENTITY: return new ClientboundAddEntityPacket(buffer);
            case ADD_EXPERIENCE_ORB: return new ClientboundAddExperienceOrbPacket(buffer);
            case REMOVE_ENTITIES: return new ClientboundRemoveEntitiesPacket(buffer);
            case TELEPORT_ENTITY: return new ClientboundTeleportEntityPacket(buffer);
            case SET_ENTITY_DATA: return new ClientboundSetEntityDataPacket(buffer);
            case SET_ENTITY_MOTION: return new ClientboundSetEntityMotionPacket(buffer);
            case SET_EQUIPMENT: return new ClientboundSetEquipmentPacket(buffer);
            case UPDATE_ATTRIBUTES: return new ClientboundUpdateAttributesPacket(buffer);
            case ROTATE_HEAD: return new ClientboundRotateHeadPacket(buffer);
            case SET_PASSENGERS: return new ClientboundSetPassengersPacket(buffer);
            case SET_ENTITY_LINK: return new ClientboundSetEntityLinkPacket(buffer);
            default: throw new IllegalArgumentException("Unexpected camera entity packet type " + type);
        }
    }
}
