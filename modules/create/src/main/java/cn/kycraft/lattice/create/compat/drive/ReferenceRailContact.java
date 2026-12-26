package cn.kycraft.lattice.create.compat.drive;

import cn.kycraft.lattice.create.compat.createconsist.CarriageIdentity;
import cn.kycraft.lattice.create.content.train.device.TrainDeviceLocation;
import cn.kycraft.lattice.create.content.train.security.TrainInputEvents;
import cn.kycraft.lattice.rendering.compat.Compat;

import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.graph.TrackGraph;

import java.util.Optional;

/**
 * A transient acquisition cursor. Vehicle devices receive the sampled value, never a track graph.
 */
public record ReferenceRailContact(TrackGraph graph, TravellingPoint point) {
    static Optional<ReferenceRailContact> of(TrackGraph graph, TravellingPoint point) {
        return graph == null || point == null || point.edge == null
                ? Optional.empty()
                : Optional.of(new ReferenceRailContact(graph, point));
    }

    public static Optional<ReferenceRailContact> find(
            Train train,
            TrainDeviceLocation location,
            String backend,
            TrainInputEvents.MotionFrame frame,
            boolean forward) {
        if (train == null
                || !train.id.equals(location.trainId())
                || frame == null
                || !location.carriageId()
                        .equals(forward ? frame.forwardCarriageId() : frame.reverseCarriageId()))
            return Optional.empty();
        if (train.carriages.isEmpty()) return Optional.empty();
        var end = forward ? Compat.first(train.carriages) : Compat.last(train.carriages);
        if (!location.carriageId().equals(((CarriageIdentity) end).lattice$carriageId()))
            return Optional.empty();
        if (train.derailed || !("CREATE".equals(backend) || "LATTICE".equals(backend)))
            return Optional.empty();
        var bogey =
                forward || end.bogeys.getSecond() == null
                        ? end.bogeys.getFirst()
                        : end.bogeys.getSecond();
        return bogey == null
                ? Optional.empty()
                : of(train.graph, forward ? bogey.leading() : bogey.trailing());
    }
}
