package cn.kycraft.lattice.compat;

import net.minecraftforge.eventbus.api.Event;

/**
 * Forge 1.20.1 replacement for NeoForge's {@code RenderFrameEvent}.
 *
 * <p>Forge 1.20.1 has no frame-level client event. {@code RenderFrameDispatcherMixin} posts
 * {@link Pre} at the start of {@code GameRenderer#render} and {@link Post} when it returns, so
 * subscribers keep the same pre/post frame semantics they had on NeoForge.</p>
 */
public abstract class RenderFrameEvent extends Event {
    private final float partialTick;

    protected RenderFrameEvent(float partialTick) {
        this.partialTick = partialTick;
    }

    /**
     * Returns the interpolation fraction of the rendered frame.
     *
     * @return the partial tick passed to {@code GameRenderer#render}
     */
    public float getPartialTick() {
        return partialTick;
    }

    /** Fired before a frame is rendered. */
    public static final class Pre extends RenderFrameEvent {
        public Pre(float partialTick) {
            super(partialTick);
        }
    }

    /** Fired after a frame has been rendered. */
    public static final class Post extends RenderFrameEvent {
        public Post(float partialTick) {
            super(partialTick);
        }
    }
}
