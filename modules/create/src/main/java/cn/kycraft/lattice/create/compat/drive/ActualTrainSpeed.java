package cn.kycraft.lattice.create.compat.drive;

import com.simibubi.create.content.trains.entity.Train;

import cn.kycraft.lattice.create.content.train.device.TrainDeviceLocation;
import cn.kycraft.lattice.create.content.train.circuit.TrainCircuitSystem;
import cn.kycraft.lattice.create.content.train.security.TrainInputEvents;
import cn.kycraft.lattice.create.compat.createconsist.CarriageIdentity;
import cn.kycraft.lattice.rendering.compat.Compat;
import net.minecraft.world.phys.Vec3;

import java.util.OptionalDouble;
import java.util.Optional;
import java.util.UUID;

/**
 * Acquisition boundary for actual longitudinal motion and the selected physical cab reference.
 *
 * <p>Forge 1.20.1 has no Loconautics/Simurail/Sable companions, so only Create's native train
 * motion is sampled here.</p>
 */
public final class ActualTrainSpeed {
    private ActualTrainSpeed() {}

    public static double createMetersPerSecond(double blocksPerTick) {
        return blocksPerTick * 20;
    }

    /** Direction comparison in the vehicle's own placement frame; zero is an invalid side cab. */
    public static int placementDirection(Vec3 facing, Vec3 longitudinal) {
        if (!Double.isFinite(facing.lengthSqr()) || !Double.isFinite(longitudinal.lengthSqr())
                || facing.lengthSqr() < 1e-12 || longitudinal.lengthSqr() < 1e-12) return 0;
        double alignment = facing.normalize().dot(longitudinal.normalize());
        return Math.abs(alignment) < .9 ? 0 : alignment > 0 ? 1 : -1;
    }

    public static Optional<TrainInputEvents.Speed> input(
            Train train, TrainDeviceLocation location, String backend,
            Optional<TrainCircuitSystem.CabPlacement> selected,
            java.util.List<TrainCircuitSystem.CabPlacement> placements) {
        var measured = sample(train, location, backend);
        if (measured.isEmpty() || train.carriages.isEmpty()) return Optional.empty();
        if (!"CREATE".equals(backend) && !"LATTICE".equals(backend)) return Optional.empty();
        String axisKey = longitudinal(train, location, backend).map(v -> v.normalize().toString()).orElse(null);
        if (axisKey == null) return Optional.empty();
        var identities = train.carriages.stream()
                .map(c -> ((CarriageIdentity) c).lattice$carriageId()).toList();
        if (identities.stream().anyMatch(java.util.Objects::isNull)) return Optional.empty();
        var ends = Optional.of(java.util.List.of(Compat.first(identities), Compat.last(identities)));
        TrainInputEvents.MotionFrame frame = null;
        UUID frameId = UUID.nameUUIDFromBytes(
                (backend + "/" + train.id + "/" + identities + "/" + axisKey + "/" + ends.get())
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        frame = new TrainInputEvents.MotionFrame(frameId, Compat.first(ends.get()), Compat.last(ends.get()));
        TrainInputEvents.CabReference reference = null;
        var errors = new java.util.LinkedHashMap<UUID, String>();
        for (var placement : placements) {
            if (!placement.location().carriageId().equals(location.carriageId())) continue;
            var axis = longitudinal(train, placement.location(), backend);
            if (axis.isEmpty()) continue;
            int direction = placementDirection(Vec3.atLowerCornerOf(placement.facing().getNormal()), axis.get());
            if (direction == 0) errors.put(placement.id(), "控制台方向错误");
            else if (frame != null && selected.isPresent() && selected.get().id().equals(placement.id()))
                reference = new TrainInputEvents.CabReference(placement.id(), frame, direction);
        }
        return Optional.of(new TrainInputEvents.Speed(measured.getAsDouble(), frame, reference, errors));
    }

    static Optional<Vec3> longitudinal(Train train, TrainDeviceLocation location, String backend) {
        if (location.carriageIndex() >= train.carriages.size()) return Optional.empty();
        if (!"CREATE".equals(backend) && !"LATTICE".equals(backend)) return Optional.empty();
        var directions = new java.util.HashSet<net.minecraft.core.Direction>();
        train.carriages.get(location.carriageIndex()).forEachPresentEntity(entity -> {
            if (!entity.isRemoved() && entity.getContraption() != null)
                // The opposite local axis points from the leading bogey toward the trailing one.
                directions.add(entity.getInitialOrientation().getClockWise());
        });
        return directions.size() == 1
                ? Optional.of(Vec3.atLowerCornerOf(directions.iterator().next().getNormal()))
                : Optional.empty();
    }

    public static OptionalDouble sample(Train train, TrainDeviceLocation location, String backend) {
        if (train == null || !train.id.equals(location.trainId())) return OptionalDouble.empty();
        if ((backend.equals("CREATE") || backend.equals("LATTICE"))
                && (NativeTdsCarrier.owns(train)
                        || cn.kycraft.lattice.create.content.train.drive.CreateDriveAdapter
                                .isLoconauticsShadow(train))) return OptionalDouble.empty();
        return switch (backend) {
            case "CREATE", "LATTICE" ->
                    Double.isFinite(train.speed)
                            ? OptionalDouble.of(createMetersPerSecond(train.speed))
                            : OptionalDouble.empty();
            default -> OptionalDouble.empty();
        };
    }
}
