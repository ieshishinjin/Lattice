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

    /** Returns a reversed copy of {@code list}, like {@code List.reversed()} on Java 21. */
    public static <T> java.util.List<T> reversed(java.util.List<T> list) {
        java.util.ArrayList<T> copy = new java.util.ArrayList<>(list);
        java.util.Collections.reverse(copy);
        return copy;
    }

    /** Returns a reversed copy of {@code map}, like {@code SequencedMap.reversed()} on Java 21. */
    public static <K, V> java.util.Map<K, V> reversed(java.util.Map<K, V> map) {
        java.util.ArrayList<java.util.Map.Entry<K, V>> entries = new java.util.ArrayList<>(map.entrySet());
        java.util.Collections.reverse(entries);
        java.util.LinkedHashMap<K, V> copy = new java.util.LinkedHashMap<>();
        for (java.util.Map.Entry<K, V> entry : entries) copy.put(entry.getKey(), entry.getValue());
        return copy;
    }

    /** Returns the first element of any iterable collection. */
    public static <T> T first(java.lang.Iterable<T> iterable) {
        java.util.Iterator<T> iterator = iterable.iterator();
        if (!iterator.hasNext()) throw new java.util.NoSuchElementException("Collection is empty");
        return iterator.next();
    }

    /** Returns the last element of any iterable collection. */
    public static <T> T last(java.lang.Iterable<T> iterable) {
        T last = null;
        boolean any = false;
        for (T value : iterable) {
            last = value;
            any = true;
        }
        if (!any) throw new java.util.NoSuchElementException("Collection is empty");
        return last;
    }

    /** Removes and returns the last element of {@code list}, like {@code List.removeLast()} on Java 21. */
    public static <T> T removeLast(java.util.List<T> list) {
        if (list.isEmpty()) throw new java.util.NoSuchElementException("List is empty");
        return list.remove(list.size() - 1);
    }

    /** Removes and returns the first element of {@code list}, like {@code List.removeFirst()} on Java 21. */
    public static <T> T removeFirst(java.util.List<T> list) {
        if (list.isEmpty()) throw new java.util.NoSuchElementException("List is empty");
        return list.remove(0);
    }

    /** Inserts {@code value} at the front of {@code list}, like {@code List.addFirst(E)} on Java 21. */
    public static <T> void addFirst(java.util.List<T> list, T value) {
        list.add(0, value);
    }

    /**
     * DFU 6 equivalent of DFU 8's {@code Codec.listOf(int minSize, int maxSize)}.
     * Validates the decoded list size against the inclusive [min, max] bounds.
     */
    public static <T> com.mojang.serialization.Codec<java.util.List<T>> listOfRange(
            com.mojang.serialization.Codec<T> element, int min, int max) {
        java.util.function.Function<java.util.List<T>, com.mojang.serialization.DataResult<java.util.List<T>>> check =
                list -> list.size() < min || list.size() > max
                        ? com.mojang.serialization.DataResult.error(
                                () -> "List size " + list.size() + " is not in range [" + min + ", " + max + "]")
                        : com.mojang.serialization.DataResult.success(list);
        return element.listOf().flatXmap(check, check);
    }

    /** DFU 6 equivalent of DFU 8's {@code Codec.validate(Function)}. */
    public static <T> com.mojang.serialization.Codec<T> validate(
            com.mojang.serialization.Codec<T> codec,
            java.util.function.Function<T, com.mojang.serialization.DataResult<T>> checker) {
        return codec.flatXmap(checker, value -> com.mojang.serialization.DataResult.success(value));
    }

    /** DFU 6 equivalent of DFU 8's no-arg {@code DataResult.getOrThrow()}. */
    public static <T> T getOrThrow(com.mojang.serialization.DataResult<T> result) {
        java.util.concurrent.atomic.AtomicReference<String> failure = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.Optional<T> value = result.resultOrPartial(failure::set);
        if (value.isPresent()) {
            return value.get();
        }
        String message = failure.get();
        throw new IllegalArgumentException(message != null ? message : "DataResult did not contain a value: " + result);
    }

    /** Forge 1.20.1 equivalent of 1.21's {@code Player.canInteractWithBlock(BlockPos, padding)}. */
    public static boolean canInteract(net.minecraft.world.entity.player.Player player,
                                      net.minecraft.core.BlockPos pos, double padding) {
        if (player == null || pos == null) return false;
        if (!player.level().isLoaded(pos)) return false;
        double reach = player.getBlockReach() + padding;
        return player.getEyePosition().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= reach * reach;
    }
}
