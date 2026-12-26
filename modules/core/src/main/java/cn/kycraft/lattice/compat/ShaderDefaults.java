package cn.kycraft.lattice.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;

/**
 * Backports Minecraft 1.21's {@code ShaderInstance#setDefaultUniforms} to Forge 1.20.1.
 */
public final class ShaderDefaults {
    private ShaderDefaults() {}

    /**
     * Uploads the standard per-frame uniforms a 1.20.1 shader expects.
     *
     * @param shader shader to configure
     * @param mode primitive mode being drawn
     * @param modelViewMatrix model-view matrix for the draw
     * @param projectionMatrix projection matrix for the draw
     */
    public static void setDefaultUniforms(ShaderInstance shader, VertexFormat.Mode mode,
                                          Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
        shader.MODEL_VIEW_MATRIX.set(modelViewMatrix);
        shader.PROJECTION_MATRIX.set(projectionMatrix);
        Matrix4f inverted = new Matrix4f(modelViewMatrix).invert();
        shader.INVERSE_VIEW_ROTATION_MATRIX.set(inverted);
        shader.TEXTURE_MATRIX.set(new Matrix4f());
        shader.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
        shader.FOG_START.set(RenderSystem.getShaderFogStart());
        shader.FOG_END.set(RenderSystem.getShaderFogEnd());
        shader.FOG_COLOR.set(RenderSystem.getShaderFogColor());
        shader.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
        shader.LINE_WIDTH.set(RenderSystem.getShaderLineWidth());
        shader.GAME_TIME.set(RenderSystem.getShaderGameTime());
        shader.CHUNK_OFFSET.set(0.0F, 0.0F, 0.0F);
    }
}
