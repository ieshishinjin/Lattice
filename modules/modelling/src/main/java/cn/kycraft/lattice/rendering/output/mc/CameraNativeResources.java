package cn.kycraft.lattice.rendering.output.mc;

import cn.kycraft.lattice.mixins.modelling.*;
import cn.kycraft.lattice.rendering.models.mc.compat.iris.IrisCompat;
import net.minecraft.client.renderer.*;

final class CameraNativeResources {
    /**
     * Releases camera-owned sky buffers and Iris camera buffers when a camera session ends.
     *
     * <p>Forge 1.20.1 render buffers are plain {@code BufferBuilder} instances owned by the shared
     * {@code RenderBuffers}; only the camera's own sky buffers are closed here.</p>
     */
    static void close(LevelRenderer renderer, RenderBuffers buffers) {
        if (renderer != null) {
            var sky = (WorldViewSkyBuffersAccessor) renderer;
            for (var buffer : new com.mojang.blaze3d.vertex.VertexBuffer[]{sky.lattice$stars(), sky.lattice$sky(), sky.lattice$dark(), sky.lattice$clouds()})
                if (buffer != null) buffer.close();
        }
        if (buffers != null) {
            IrisCompat.closeCameraBuffers(buffers.bufferSource());
            IrisCompat.closeCameraBuffers(buffers.crumblingBufferSource());
            IrisCompat.closeCameraBuffers(((WorldViewOutlineBuffersAccessor) buffers.outlineBufferSource()).lattice$outline());
        }
    }
}
