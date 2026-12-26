package cn.kycraft.lattice.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;

/**
 * Forge 1.20.1 backport of Minecraft 1.21's {@code LevelRenderer#renderFace}.
 */
public final class FaceRenderer {
    private FaceRenderer() {}

    /**
     * Emits one colored, normal-bearing quad for a box face into {@code consumer}.
     *
     * @param pose pose supplying the transform and normal matrix
     * @param consumer destination vertex consumer
     * @param face face direction
     * @param x0 minimum box corner X
     * @param y0 minimum box corner Y
     * @param z0 minimum box corner Z
     * @param x1 maximum box corner X
     * @param y1 maximum box corner Y
     * @param z1 maximum box corner Z
     * @param red red component
     * @param green green component
     * @param blue blue component
     * @param alpha alpha component
     */
    public static void renderFace(PoseStack.Pose pose, VertexConsumer consumer, Direction face,
                                  float x0, float y0, float z0, float x1, float y1, float z1,
                                  float red, float green, float blue, float alpha) {
        float nx = face.getStepX();
        float ny = face.getStepY();
        float nz = face.getStepZ();
        switch (face) {
            case DOWN -> {
                vertex(pose, consumer, x0, y0, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x0, y0, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y0, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y0, z1, nx, ny, nz, red, green, blue, alpha);
            }
            case UP -> {
                vertex(pose, consumer, x0, y1, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x0, y1, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y1, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y1, z0, nx, ny, nz, red, green, blue, alpha);
            }
            case NORTH -> {
                vertex(pose, consumer, x0, y1, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y1, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y0, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x0, y0, z0, nx, ny, nz, red, green, blue, alpha);
            }
            case SOUTH -> {
                vertex(pose, consumer, x0, y0, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y0, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y1, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x0, y1, z1, nx, ny, nz, red, green, blue, alpha);
            }
            case WEST -> {
                vertex(pose, consumer, x0, y0, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x0, y1, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x0, y1, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x0, y0, z1, nx, ny, nz, red, green, blue, alpha);
            }
            case EAST -> {
                vertex(pose, consumer, x1, y0, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y1, z1, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y1, z0, nx, ny, nz, red, green, blue, alpha);
                vertex(pose, consumer, x1, y0, z0, nx, ny, nz, red, green, blue, alpha);
            }
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z,
                               float nx, float ny, float nz, float r, float g, float b, float a) {
        consumer.vertex(pose.pose(), x, y, z).color(r, g, b, a).normal(pose.normal(), nx, ny, nz).endVertex();
    }
}
