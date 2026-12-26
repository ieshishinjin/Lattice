package cn.kycraft.lattice.compat.resource;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

/**
 * Pack resource source with no files that exposes host-generated pack metadata.
 *
 * <p>Replaces NeoForge's {@code EmptyPackResources} for the Forge 1.20.1 port: the pack has no
 * resource files, only the {@code pack} metadata section supplied at construction.</p>
 */
public final class EmptyPackResources implements PackResources {
    private final String packId;
    private final PackMetadataSection metadata;

    /**
     * Creates an empty pack resource source.
     *
     * @param packId pack id
     * @param metadata metadata returned for the {@code pack} section
     */
    public EmptyPackResources(String packId, PackMetadataSection metadata) {
        this.packId = packId;
        this.metadata = metadata;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... elements) {
        return null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {}

    @Override
    public Set<String> getNamespaces(PackType type) {
        return Set.of();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @Nullable T getMetadataSection(MetadataSectionSerializer<T> serializer) throws IOException {
        if (serializer.getMetadataSectionName().equals("pack")) return (T) metadata;
        return null;
    }

    @Override
    public String packId() {
        return packId;
    }

    @Override
    public void close() {}
}
