package cn.kycraft.lattice.mixins.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 1.20.1 accessors for {@code BufferBuilder} internals (the field set differs from 1.21).
 */
@Mixin(BufferBuilder.class)
public interface AccessorBufferBuilder {
    @Accessor("format")
    VertexFormat getVertexFormat();

    @Accessor("vertices")
    int getVertices();

    @Accessor("vertices")
    void setVertices(int vertices);
}
