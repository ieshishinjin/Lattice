package cn.kycraft.lattice.mixins;

import net.minecraft.server.packs.FilePackResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.zip.ZipFile;

@Mixin(FilePackResources.class)
public interface FilePackResourcesMixin {
    @Invoker("getOrCreateZipFile")
    ZipFile invokeGetOrCreateZipFile();
}
