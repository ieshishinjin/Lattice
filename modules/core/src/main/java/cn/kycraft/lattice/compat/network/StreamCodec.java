package cn.kycraft.lattice.compat.network;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Forge 1.20.1 port of Minecraft 1.21's {@code StreamCodec}: a symmetric encoder/decoder over a
 * network buffer. Only the combinators used by Lattice are provided.
 *
 * @param <B> buffer type
 * @param <V> value type
 */
public interface StreamCodec<B, V> {
    /** Decodes a value from the buffer. */
    V decode(B buf);

    /** Encodes a value into the buffer. */
    void encode(B buf, V value);

    /** Creates a codec from an encoder that receives the buffer first and a decoder. */
    static <B, V> StreamCodec<B, V> of(BiConsumer<B, V> encoder, Function<B, V> decoder) {
        return new StreamCodec<B, V>() {
            @Override public V decode(B buf) { return decoder.apply(buf); }
            @Override public void encode(B buf, V value) { encoder.accept(buf, value); }
        };
    }

    /** Creates a codec from a member-style encoder that receives the value first and a decoder. */
    static <B, V> StreamCodec<B, V> ofMember(BiConsumer<V, B> encoder, Function<B, V> decoder) {
        return of((buf, value) -> encoder.accept(value, buf), decoder);
    }

    /** Creates a codec that always decodes {@code value} and writes nothing. */
    static <B, V> StreamCodec<B, V> unit(V value) {
        return new StreamCodec<B, V>() {
            @Override public V decode(B buf) { return value; }
            @Override public void encode(B buf, V ignored) {}
        };
    }

    /** Maps the decoded value and the encoded value through the supplied converters. */
    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        StreamCodec<B, V> self = this;
        return new StreamCodec<B, O>() {
            @Override public O decode(B buf) { return to.apply(self.decode(buf)); }
            @Override public void encode(B buf, O value) { self.encode(buf, from.apply(value)); }
        };
    }

    /** Applies a codec operation such as a list wrapper; mirrors {@code StreamCodec#apply}. */
    default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) {
        return operation.apply(this);
    }

    /** A transform that wraps an inner value codec into a codec for a container value. */
    interface CodecOperation<B, V, O> {
        StreamCodec<B, O> apply(StreamCodec<B, V> codec);
    }

    interface F3<A, B, C, R> { R apply(A a, B b, C c); }
    interface F4<A, B, C, D, R> { R apply(A a, B b, C c, D d); }
    interface F5<A, B, C, D, E, R> { R apply(A a, B b, C c, D d, E e); }
    interface F6<A, B, C, D, E, F, R> { R apply(A a, B b, C c, D d, E e, F f); }

    /** Single-value composite: maps the encoded value to a wrapper and back. */
    static <B, V, C> StreamCodec<B, C> composite(StreamCodec<? super B, V> codec, Function<C, V> getter,
                                                 Function<V, C> factory) {
        return new StreamCodec<B, C>() {
            @Override public C decode(B buf) { return factory.apply(codec.decode(buf)); }
            @Override public void encode(B buf, C value) { codec.encode(buf, getter.apply(value)); }
        };
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1,
                                                       StreamCodec<? super B, T2> c2, Function<C, T2> g2,
                                                       BiFunction<T1, T2, C> factory) {
        return new StreamCodec<B, C>() {
            @Override public C decode(B buf) { return factory.apply(c1.decode(buf), c2.decode(buf)); }
            @Override public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1,
                                                           StreamCodec<? super B, T2> c2, Function<C, T2> g2,
                                                           StreamCodec<? super B, T3> c3, Function<C, T3> g3,
                                                           F3<T1, T2, T3, C> factory) {
        return new StreamCodec<B, C>() {
            @Override public C decode(B buf) { return factory.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf)); }
            @Override public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value)); c2.encode(buf, g2.apply(value)); c3.encode(buf, g3.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1,
                                                               StreamCodec<? super B, T2> c2, Function<C, T2> g2,
                                                               StreamCodec<? super B, T3> c3, Function<C, T3> g3,
                                                               StreamCodec<? super B, T4> c4, Function<C, T4> g4,
                                                               F4<T1, T2, T3, T4, C> factory) {
        return new StreamCodec<B, C>() {
            @Override public C decode(B buf) {
                return factory.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf), c4.decode(buf));
            }
            @Override public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value)); c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value)); c4.encode(buf, g4.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1,
                                                                   StreamCodec<? super B, T2> c2, Function<C, T2> g2,
                                                                   StreamCodec<? super B, T3> c3, Function<C, T3> g3,
                                                                   StreamCodec<? super B, T4> c4, Function<C, T4> g4,
                                                                   StreamCodec<? super B, T5> c5, Function<C, T5> g5,
                                                                   F5<T1, T2, T3, T4, T5, C> factory) {
        return new StreamCodec<B, C>() {
            @Override public C decode(B buf) {
                return factory.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf), c4.decode(buf), c5.decode(buf));
            }
            @Override public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value)); c2.encode(buf, g2.apply(value)); c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value)); c5.encode(buf, g5.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1,
                                                                       StreamCodec<? super B, T2> c2, Function<C, T2> g2,
                                                                       StreamCodec<? super B, T3> c3, Function<C, T3> g3,
                                                                       StreamCodec<? super B, T4> c4, Function<C, T4> g4,
                                                                       StreamCodec<? super B, T5> c5, Function<C, T5> g5,
                                                                       StreamCodec<? super B, T6> c6, Function<C, T6> g6,
                                                                       F6<T1, T2, T3, T4, T5, T6, C> factory) {
        return new StreamCodec<B, C>() {
            @Override public C decode(B buf) {
                return factory.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf), c4.decode(buf), c5.decode(buf), c6.decode(buf));
            }
            @Override public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value)); c2.encode(buf, g2.apply(value)); c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value)); c5.encode(buf, g5.apply(value)); c6.encode(buf, g6.apply(value));
            }
        };
    }
}
