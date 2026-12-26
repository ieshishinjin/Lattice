package cn.kycraft.lattice.create.compat.drive;

import cn.kycraft.lattice.create.content.train.device.CarriageDeviceManager;
import cn.kycraft.lattice.create.content.train.device.TrainDeviceLocation;
import cn.kycraft.lattice.create.content.train.device.TrainDeviceManager;
import cn.kycraft.lattice.structure.Pair;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;

/**
 * Forge 1.20.1 stub of the 1.21 Sable/Loconautics/Simurail native-body bridge.
 *
 * <p>Those companion mods have no 1.20.1 builds, so no external carriers exist on this baseline.
 * The API is retained so Create-only devices compile and behave as if no external body is present.</p>
 */
public final class ExternalTrainCarriers {
    private ExternalTrainCarriers() {}

    /** A native vehicle may carry end fittings without a cabinet or a railway bogey. */
    public interface Attachment {}

    public static final class Carrier {
        private Carrier() {}

        public TrainDeviceManager manager() { return null; }
        public Carriage carriage() { return null; }
        public ServerLevel level() { return null; }
        public UUID bodyId() { return null; }
        public Vec3 worldPosition(BlockPos storagePos) { return Vec3.atCenterOf(storagePos); }
        public BlockPos origin() { return BlockPos.ZERO; }
        public TrainDeviceLocation location(BlockPos local) { return null; }
        public List<BlockEntity> blockEntities() { return List.of(); }
        public Optional<Vec3> forward() { return Optional.empty(); }
        public double speed() { return Double.NaN; }
    }

    public record BodyHit(UUID id, Vec3 worldPosition, CarriageDeviceManager devices) {}

    public static BodyHit inspect(ServerLevel level, BlockPos storagePos) {
        return null;
    }

    public static List<Carrier> carriers(TrainDeviceManager manager) {
        return List.of();
    }

    public static List<BlockEntity> blocks(TrainDeviceManager manager, net.minecraft.world.level.Level level) {
        return List.of();
    }

    public static Pair<TrainDeviceManager, TrainDeviceLocation> ownership(BlockEntity block) {
        return null;
    }

    public static Pair<TrainDeviceManager, TrainDeviceLocation> ownership(net.minecraft.world.entity.Entity entity) {
        return null;
    }

    public static TrainDeviceManager find(MinecraftServer server, UUID trainId) {
        return null;
    }

    public static boolean referenceGroupUnique(TrainDeviceLocation location, Object group) {
        return false;
    }

    public static OptionalDouble speed(TrainDeviceLocation location) {
        return OptionalDouble.empty();
    }

    public static String axisKey(TrainDeviceLocation location) {
        return null;
    }

    public static Optional<Vec3> localLongitudinal(TrainDeviceLocation location) {
        return Optional.empty();
    }

    public static Optional<List<UUID>> referenceCarriages(TrainDeviceLocation location) {
        return Optional.empty();
    }

    public static int referenceSense(TrainDeviceLocation location, Object group) {
        return 0;
    }

    public static void writeState(Object body, Object data) {}
}
