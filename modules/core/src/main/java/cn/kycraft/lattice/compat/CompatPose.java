package cn.kycraft.lattice.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

/**
 * PoseStack helpers that backport the 1.21 {@code PoseStack#mulPose(Matrix4f)} overload to 1.20.1.
 */
public final class CompatPose {
    private CompatPose() {}

    /**
     * Post-multiplies the current pose matrix by {@code matrix}.
     *
     * @param stack pose stack to update
     * @param matrix transform to apply
     */
    public static void mulPose(PoseStack stack, Matrix4f matrix) {
        stack.last().pose().mul(matrix);
    }
}
