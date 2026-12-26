package cn.kycraft.lattice.core.saved;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.DataFixer;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import cn.kycraft.lattice.compat.saved.SavedDataFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ScopedNbtSavedData<T extends SavedData> extends CustomSavedData {
    private final Path path;
    private final SavedDataFactory<T> factory;
    private final HolderLookup.Provider provider;

    DimensionDataStorage dimensionDataStorage;
    private Set<String> pendingRemove = new HashSet<>();

    public ScopedNbtSavedData(
            String basePath,
            SavedDataFactory<T> factory,
            Path path,
            HolderLookup.Provider provider,
            DataFixer fixer
    ) {
        this.path = path.resolve(basePath);
        if(!this.path.toFile().exists()) {
            if(!this.path.toFile().mkdirs())
                throw new IllegalStateException("Cannot mkdir for NBT Saved Data: " + basePath);
        }
        this.factory = factory;
        this.provider = provider;
        this.dimensionDataStorage = new DimensionDataStorage(this.path.toFile(), fixer);
    }
    @Override
    public void save(Path path, HolderLookup.Provider provider) {
        if (!pendingRemove.isEmpty()) {
            pendingRemove.removeIf(this::deleteSavedFile);
        }
        this.dimensionDataStorage.save();
    }

    private boolean deleteSavedFile(String name) {
        try {
            Files.deleteIfExists(path.resolve(name + ".dat"));
            return true;
        } catch (IOException failure) {
            LogUtils.getLogger().error("Could not delete saved data {}", name, failure);
            return false;
        }
    }

    /** Looks up an existing document without creating an unknown ID. */
    public T get(java.util.UUID id) {
        return get(id.toString());
    }

    public T get(String key) {
        if(this.pendingRemove.contains(key))
            return null;
        return this.dimensionDataStorage.get(this.factory.loader(provider), key);
    }

    public T computeIfAbsent(String key) {
        if(this.pendingRemove.contains(key)) {
            this.pendingRemove.remove(key);
            T data = this.factory.constructor().get();
            this.dimensionDataStorage.set(key, data);
            return data;
        }
        return this.dimensionDataStorage.computeIfAbsent(this.factory.loader(provider), this.factory.constructor(), key);
    }

    public List<String> getAllSavedNames() {
        File[] files = this.path.toFile().listFiles();
        if(files == null) return List.of();
        ArrayList<String> list = new ArrayList<>();
        for (File file : files) {
            if (file.isFile() && file.getName().endsWith(".dat")) {
                String fileName = file.getName();
                String baseName = fileName.substring(0, fileName.length() - 4);
                if (!pendingRemove.contains(baseName)) list.add(baseName);
            }
        }
        return list;
    }

    public void remove(String data) {
        //noinspection DataFlowIssue
        this.dimensionDataStorage.set(data, null);
        this.pendingRemove.add(data);
    }
}
