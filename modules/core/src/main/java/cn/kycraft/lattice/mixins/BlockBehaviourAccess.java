package cn.kycraft.lattice.mixins;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.20.1 accessor for the block properties stored on {@code BlockBehaviour}. */
@Mixin(BlockBehaviour.class)
public interface BlockBehaviourAccess {
    @Accessor("properties")
    BlockBehaviour.Properties lattice$properties();
}
