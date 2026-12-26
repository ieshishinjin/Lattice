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

    /**
     * Returns a detached copy of a pose's matrices (1.21 {@code PoseStack.Pose#copy()}).
     *
     * @param pose pose to copy
     * @return an independent pose holding copies of the position and normal matrices
     */
    public static PoseStack.Pose copy(PoseStack.Pose pose) {
        PoseStack copy = new PoseStack();
        copy.last().pose().set(pose.pose());
        copy.last().normal().set(pose.normal());
        return copy.last();
    }

    /**
     * Resets the pose stack to identity while keeping the stack depth unchanged.
     *
     * @param stack pose stack to reset
     */
    public static void identity(PoseStack stack) {
        stack.last().pose().identity();
        stack.last().normal().identity();
    }
}
