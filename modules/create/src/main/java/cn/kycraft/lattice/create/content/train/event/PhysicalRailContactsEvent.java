package cn.kycraft.lattice.create.content.train.event;

import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.graph.TrackGraph;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.eventbus.api.Event;


/** Fired on the server after the railway tick clears derived segment state. */
public final class PhysicalRailContactsEvent extends Event {
    @FunctionalInterface
    public interface Visitor {
        void accept(RailContactOwner owner, TrackGraph graph, TravellingPoint point);
    }

    private final MinecraftServer server;

    public PhysicalRailContactsEvent(MinecraftServer server) {
        this.server = server;
    }

    public static boolean providesContactsFor(Train train) {
        // LoConautics / Simurail integrations are 1.21.1-only and not ported.
        return false;
    }

    public void forEachContact(Visitor visitor) {
        // LoConautics / Simurail integrations are 1.21.1-only and not ported.
    }
}
