package cn.kycraft.lattice.content.document;

import com.mojang.serialization.Codec;
import io.micronaut.context.annotation.Context;
import cn.kycraft.lattice.Lattice;
import cn.kycraft.lattice.LatticeApplication;
import cn.kycraft.lattice.content.device.DeviceRegistries;
import cn.kycraft.lattice.content.device.DeviceType;
import cn.kycraft.lattice.core.codec.LatticeCodec;
import cn.kycraft.lattice.registration.minecraft.data_component.DataComponentReg;
import cn.kycraft.lattice.registration.minecraft.registry.RegistryReg;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import cn.kycraft.lattice.compat.network.ByteBufCodecs;
import cn.kycraft.lattice.compat.network.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import cn.kycraft.lattice.compat.registry.CompatRegistry;

import java.util.HashMap;
import java.util.Map;

@Context()
public class DocumentComponentRegistries {
    public static ResourceKey<Registry<DocumentComponentType<?>>> DOCUMENT_COMPONENT_KEY = ResourceKey.createRegistryKey(new ResourceLocation(Lattice.MODID, "document_component_type"));
    public static CompatRegistry<DocumentComponentType<?>> DOCUMENT_COMPONENT_REGISTRY = CompatRegistry.create(DOCUMENT_COMPONENT_KEY);

    public static final Codec<Map<Holder<DocumentComponentType<?>>, Object>> DOCUMENT_COMPONENT_PERSISTENT =
            Codec.of(DocumentComponentRegistries::encodeDocumentComponents,
                    DocumentComponentRegistries::decodeDocumentComponents);

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> com.mojang.serialization.DataResult<T> encodeDocumentComponents(
            Map<Holder<DocumentComponentType<?>>, Object> value,
            com.mojang.serialization.DynamicOps<T> ops,
            T prefix) {
        Codec<Holder<DocumentComponentType<?>>> keys = DOCUMENT_COMPONENT_REGISTRY.holderByNameCodec();
        java.util.List<com.mojang.datafixers.util.Pair<T, T>> entries = new java.util.ArrayList<>();
        for (var entry : value.entrySet()) {
            var keyResult = keys.encodeStart(ops, entry.getKey());
            if (keyResult.error().isPresent())
                return com.mojang.serialization.DataResult.error(() -> "Invalid document component key: " + entry.getKey());
            Codec raw = entry.getKey().value().codec();
            var valueResult = raw.encodeStart(ops, entry.getValue());
            if (valueResult.error().isPresent())
                return com.mojang.serialization.DataResult.error(() -> "Invalid document component value: " + entry.getKey());
            entries.add(com.mojang.datafixers.util.Pair.of(keyResult.result().get(), (T) valueResult.result().get()));
        }
        return com.mojang.serialization.DataResult.success(ops.createMap(entries.stream()));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> com.mojang.serialization.DataResult<com.mojang.datafixers.util.Pair<Map<Holder<DocumentComponentType<?>>, Object>, T>> decodeDocumentComponents(
            com.mojang.serialization.DynamicOps<T> ops, T input) {
        var mapValues = ops.getMapValues(input);
        if (mapValues.error().isPresent())
            return com.mojang.serialization.DataResult.error(() -> "Expected a map of document components");
        Codec<Holder<DocumentComponentType<?>>> keys = DOCUMENT_COMPONENT_REGISTRY.holderByNameCodec();
        Map<Holder<DocumentComponentType<?>>, Object> result = new HashMap<>();
        var iterator = mapValues.result().get().iterator();
        while (iterator.hasNext()) {
            var pair = iterator.next();
            var key = keys.parse(ops, pair.getFirst());
            if (key.error().isPresent())
                return com.mojang.serialization.DataResult.error(() -> "Unknown document component type");
            Holder<DocumentComponentType<?>> holder = key.result().get();
            Codec raw = holder.value().codec();
            var decoded = raw.parse(ops, pair.getSecond());
            if (decoded.error().isPresent())
                return com.mojang.serialization.DataResult.error(() -> "Invalid document component value: " + holder);
            result.put(holder, decoded.result().get());
        }
        return com.mojang.serialization.DataResult.success(com.mojang.datafixers.util.Pair.of(result, input));
    }

    public static final StreamCodec<? super FriendlyByteBuf, Map<Holder<DocumentComponentType<?>>, Object>>
            DOCUMENT_COMPONENT_BYTE_BUF = LatticeCodec.mapFunc(
                    HashMap::new,
                    ByteBufCodecs.holderRegistry(DOCUMENT_COMPONENT_KEY),
                    (Holder<DocumentComponentType<?>> h)->h.value().networkCodec(),
                    Integer.MAX_VALUE,
                    true);

    public static final RegistryReg<DocumentComponentType<?>> DOCUMENT_COMPONENT_REGISTRY_REG = new RegistryReg<>(DOCUMENT_COMPONENT_REGISTRY)
            .setParent(LatticeApplication.REGISTRY);

    public static DataComponentReg<Map<Holder<DocumentComponentType<?>>, Object>> DOCUMENT_COMPONENT = new DataComponentReg<Map<Holder<DocumentComponentType<?>>, Object>>("document_components", builder->builder.networkSynchronized(DocumentComponentRegistries.DOCUMENT_COMPONENT_BYTE_BUF)
            .persistent(DocumentComponentRegistries.DOCUMENT_COMPONENT_PERSISTENT))
            .setParent(LatticeApplication.REGISTRY);
}
