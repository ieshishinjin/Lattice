package cn.kycraft.lattice.compat.network;

import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

/**
 * Forge 1.20.1 port of the Minecraft 1.21 / NeoForge custom packet payload contract.
 *
 * <p>Forge 1.20.1 registers network messages through {@code SimpleChannel}, which indexes handlers
 * by message class. The payload class is therefore carried by {@link Type}, which is created
 * together with the static {@code TYPE} constant of each payload.</p>
 */
public interface CustomPacketPayload {
    /** Returns the registered type of this payload. */
    Type<? extends CustomPacketPayload> type();

    /**
     * Registered identity of a payload: its channel id and its message class.
     *
     * @param <T> payload type
     */
    final class Type<T extends CustomPacketPayload> {
        private final ResourceLocation id;
        private final Class<T> payloadClass;

        /**
         * Creates a payload type.
         *
         * @param id channel id
         * @param payloadClass runtime class of the payload message
         */
        public Type(ResourceLocation id, Class<T> payloadClass) {
            this.id = Objects.requireNonNull(id, "id");
            this.payloadClass = Objects.requireNonNull(payloadClass, "payloadClass");
        }

        /** Returns the channel id. */
        public ResourceLocation id() {
            return id;
        }

        /** Returns the runtime class of the payload message. */
        public Class<T> payloadClass() {
            return payloadClass;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Type<?> type && id.equals(type.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return id.toString();
        }
    }
}
