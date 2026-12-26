package cn.kycraft.lattice.compat;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

/**
 * Forge 1.20.1 replacement for NeoForge's {@code GlStateBackup}.
 *
 * <p>NeoForge adds {@code RenderSystem.backupGlState}/{@code restoreGlState}; Forge 1.20.1 has no
 * equivalent. This class captures the subset of OpenGL state the rendering pipelines change
 * (blend, depth test, depth mask, cull face, color mask, scissor test) and restores it.</p>
 */
public final class GlStateBackup {
    private boolean captured;
    private boolean blend;
    private int blendSrcRgb;
    private int blendDstRgb;
    private int blendSrcAlpha;
    private int blendDstAlpha;
    private boolean depthTest;
    private int depthFunc;
    private boolean depthMask;
    private boolean cull;
    private int cullMode;
    private final boolean[] colorMask = new boolean[4];
    private boolean scissor;

    /** Captures the current OpenGL state; call before changing render state. */
    public void capture() {
        blend = GL11.glIsEnabled(GL11.GL_BLEND);
        blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        blendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        blendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        cullMode = GL11.glGetInteger(GL11.GL_CULL_FACE_MODE);
        for (int i = 0; i < 4; i++) colorMask[i] = GL11.glGetBoolean(GL11.GL_COLOR_WRITEMASK + i);
        scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        captured = true;
    }

    /** Restores the state captured by {@link #capture()}; does nothing if nothing was captured. */
    public void restore() {
        if (!captured) return;
        if (blend) GL11.glEnable(GL11.GL_BLEND); else GL11.glDisable(GL11.GL_BLEND);
        GL14.glBlendFuncSeparate(blendSrcRgb, blendDstRgb, blendSrcAlpha, blendDstAlpha);
        if (depthTest) GL11.glEnable(GL11.GL_DEPTH_TEST); else GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthFunc(depthFunc);
        GL11.glDepthMask(depthMask);
        if (cull) GL11.glEnable(GL11.GL_CULL_FACE); else GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glCullFace(cullMode);
        GL11.glColorMask(colorMask[0], colorMask[1], colorMask[2], colorMask[3]);
        if (scissor) GL11.glEnable(GL11.GL_SCISSOR_TEST); else GL11.glDisable(GL11.GL_SCISSOR_TEST);
        captured = false;
    }
}
