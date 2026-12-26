package cn.kycraft.lattice.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;

/** Forge 1.20.1 replacement for NeoForge's {@code SpriteContentsConstructor}. */
@FunctionalInterface
public interface SpriteContentsConstructor {
    /** Builds sprite contents from a location, frame size and image. */
    SpriteContents create(ResourceLocation name, FrameSize frameSize, NativeImage image);

    /** Returns the standard constructor backed by Forge 1.20.1's {@link SpriteContents} constructor. */
    static SpriteContentsConstructor standard() {
        return (name, frameSize, image) -> new SpriteContents(name, frameSize, image, AnimationMetadataSection.EMPTY);
    }
}
