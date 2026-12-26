package cn.kycraft.lattice.compat.client;

/**
 * Forge 1.20.1 backport of Minecraft 1.21's {@code DeltaTracker}.
 *
 * <p>In 1.21 render events and render pipelines carry a {@code DeltaTracker} instead of a plain
 * partial tick float. The port keeps the same call shape by wrapping the 1.20.1 frame delta.</p>
 */
public final class DeltaTracker {
    /** Tracker with a zero delta. */
    public static final DeltaTracker ZERO = new DeltaTracker(0.0F);

    private final float partialTick;

    /**
     * Creates a tracker for the given partial tick.
     *
     * @param partialTick frame partial tick in {@code [0, 1]}
     */
    public DeltaTracker(float partialTick) {
        this.partialTick = partialTick;
    }

    /** Returns a tracker for the given partial tick. */
    public static DeltaTracker of(float partialTick) {
        return partialTick == 0.0F ? ZERO : new DeltaTracker(partialTick);
    }

    /**
     * Returns the game-time partial tick.
     *
     * @param ignorePause whether pause should be ignored; kept for API parity
     * @return the wrapped partial tick
     */
    public float getGameTimeDeltaPartialTick(boolean ignorePause) {
        return partialTick;
    }

    /** Returns the game-time delta in ticks. */
    public float getGameTimeDeltaTicks() {
        return 1.0F;
    }

    /** Returns the real-time delta in ticks. */
    public float getRealtimeDeltaTicks() {
        return partialTick;
    }
}
