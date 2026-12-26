package cn.kycraft.lattice.rendering.compat;

/**
 * Java 17 replacements for numeric helpers that were added to {@link Math} in later JDKs.
 *
 * <p>The rendering core targets Java 17 for the Forge 1.20.1 port, where {@code Math.clamp} and
 * {@code Math.ceilDiv} are unavailable. The overload set mirrors {@code java.lang.Math} so that
 * existing call sites keep their overload resolution.
 */
public final class Compat {
    private Compat() {}

    /** Returns {@code value} clamped to the range {@code [min, max]}. */
    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Returns {@code value} clamped to the range {@code [min, max]}. */
    public static long clamp(long value, long min, long max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Returns {@code value} clamped to the range {@code [min, max]}. */
    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Returns {@code value} clamped to the range {@code [min, max]}. */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Returns the smallest {@code (x / y)} that is greater than or equal to the exact quotient. */
    public static int ceilDiv(int x, int y) {
        return -Math.floorDiv(-x, y);
    }

    /** Returns the smallest {@code (x / y)} that is greater than or equal to the exact quotient. */
    public static long ceilDiv(long x, long y) {
        return -Math.floorDiv(-x, y);
    }

    /** Returns the first element of {@code list}, like {@code List.getFirst()} on Java 21. */
    public static <T> T first(java.util.List<T> list) {
        if (list == null || list.isEmpty()) throw new java.util.NoSuchElementException("List is empty");
        return list.get(0);
    }

    /** Returns the last element of {@code list}, like {@code List.getLast()} on Java 21. */
    public static <T> T last(java.util.List<T> list) {
        if (list == null || list.isEmpty()) throw new java.util.NoSuchElementException("List is empty");
        return list.get(list.size() - 1);
    }
}
