package cn.kycraft.lattice.mixins.modelling;

import cn.kycraft.lattice.rendering.models.mc.dynamic.collision.MinecraftModelCollisions;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
import java.util.function.Predicate;

@Mixin(Level.class)
abstract class ModelCollisionLevelMixin {
    public List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB area) {
        List<VoxelShape> vanilla = vanillaEntityCollisions((Level) (Object) this, entity, area);
        return MinecraftModelCollisions.append((Level) (Object) this, entity, area, vanilla);
    }

    private static List<VoxelShape> vanillaEntityCollisions(
            Level level, @Nullable Entity entity, AABB area
    ) {
        if (area.getSize() < 1.0E-7) {
            return List.of();
        }
        Predicate<Entity> predicate = entity == null
                ? EntitySelector.CAN_BE_COLLIDED_WITH
                : EntitySelector.NO_SPECTATORS.and(e -> entity.canCollideWith(e));
        List<Entity> candidates = level.getEntities(entity, area.inflate(1.0E-7), predicate);
        if (candidates.isEmpty()) {
            return List.of();
        }
        ImmutableList.Builder<VoxelShape> builder = ImmutableList.builderWithExpectedSize(candidates.size());
        for (Entity candidate : candidates) {
            builder.add(Shapes.create(candidate.getBoundingBox()));
        }
        return builder.build();
    }
}
