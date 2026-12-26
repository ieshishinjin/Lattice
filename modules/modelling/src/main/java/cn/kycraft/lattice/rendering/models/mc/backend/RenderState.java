package cn.kycraft.lattice.rendering.models.mc.backend;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import cn.kycraft.lattice.Lattice;
import cn.kycraft.lattice.core.rendering.BufferBuilderSupplier;
import cn.kycraft.lattice.rendering.models.mc.Constants;
import cn.kycraft.lattice.rendering.models.mc.backend.data_type.LatticeShaderInstance;
import cn.kycraft.lattice.rendering.models.mc.backend.data_type.LatticeTextureStateShard;
import cn.kycraft.lattice.rendering.models.mc.source.texture.CombinedTextureManager;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Supplier;

public class RenderState {

    public static final VertexFormat UML_VERTEX_FORMAT;
    /** Compatibility aliases retained for callers that used the old single pass. */
    public static RenderType RENDER_TYPE;
    public static RenderType IRIS_COMPAT_RENDER_TYPE;
    public static RenderType GLOBAL_BATCH_RENDER_TYPE;
    public static RenderType OPAQUE_RENDER_TYPE;
    public static RenderType CUTOUT_RENDER_TYPE;
    public static RenderType TRANSLUCENT_RENDER_TYPE;
    public static RenderType IRIS_OPAQUE_RENDER_TYPE;
    public static RenderType IRIS_CUTOUT_RENDER_TYPE;
    public static RenderType IRIS_TRANSLUCENT_RENDER_TYPE;
    /** Iris-only additive emission overlay for bbmodel emissive textures. */
    public static RenderType IRIS_EMISSIVE_RENDER_TYPE;
    public static RenderType GLOBAL_OPAQUE_RENDER_TYPE;
    public static RenderType GLOBAL_CUTOUT_RENDER_TYPE;
    public static RenderType GLOBAL_TRANSLUCENT_RENDER_TYPE;
    /** Geometry states used by the two-pass weighted-blended OIT path. */
    public static RenderType OIT_ACCUMULATION_RENDER_TYPE;
    public static RenderType OIT_REVEALAGE_RENDER_TYPE;
    /** Iris-shaded geometry variants. Their framebuffer/blend state is
     * reasserted after Iris applies the shader pack program. */
    public static RenderType IRIS_OIT_ACCUMULATION_RENDER_TYPE;
    public static RenderType IRIS_OIT_REVEALAGE_RENDER_TYPE;
    public static final RenderStateShard.EmptyTextureStateShard UML_TEXTURE_STATE;
    public static final RenderStateShard.EmptyTextureStateShard UML_EMISSIVE_TEXTURE_STATE;
    /** Additive emission overlay uses source-alpha/one; Iris spider-eyes programs force the same blend. */
    public static final RenderStateShard.TransparencyStateShard EMISSIVE_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "lattice_emissive",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                                GlStateManager.DestFactor.ONE);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    }
            );
    /** The OIT target is bound by OitTarget; this state must not rebind MAIN_TARGET. */
    public static final RenderStateShard.OutputStateShard OIT_TARGET =
            new RenderStateShard.OutputStateShard("lattice_oit_target", () -> {}, () -> {});
    /** Accumulation receives premultiplied color and weight, so both terms add directly. */
    public static final RenderStateShard.TransparencyStateShard OIT_ACCUMULATION_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "lattice_oit_accumulation",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE,
                                GlStateManager.DestFactor.ONE);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    }
            );
    /** Destination transmittance: R_dst *= (1 - alpha_src). */
    public static final RenderStateShard.TransparencyStateShard OIT_REVEALAGE_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "lattice_oit_revealage",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO,
                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    }
            );
    public static final ResourceLocation DEFAULT_TRANSPARENCY = ResourceLocation.tryBuild(Lattice.MODID, "textures/atlas/default_transparency.png");

    public static final VertexFormatElement TANGENT;
    public static final VertexFormatElement ALPHA_CUTOFF;
    public static final VertexFormatElement BONE_INDICES;
    public static final VertexFormatElement BONE_WEIGHTS;
    public static final VertexFormatElement BONE_BINDING_TYPE;

    public static final VertexFormatElement SDEF_R0, SDEF_R1, SDEF_C;
    public static final VertexFormatElement TEXTURE_UV, TEXTURE_BOUNDS;

    public static final ResourceLocation KSG_LAYER_0 = ResourceLocation.tryBuild(Lattice.MODID, "textures/atlas/layer_0.png");
    public static final ResourceLocation KSG_LAYER_1 = ResourceLocation.tryBuild(Lattice.MODID, "textures/atlas/layer_1.png");
    public static final ResourceLocation KSG_LAYER_2 = ResourceLocation.tryBuild(Lattice.MODID, "textures/atlas/layer_2.png");
    public static final ResourceLocation KSG_NORMAL_MAP = ResourceLocation.tryBuild(Lattice.MODID, "textures/atlas/normals.png");
    public static final ResourceLocation KSG_METALLIC_MAP = ResourceLocation.tryBuild(Lattice.MODID, "textures/atlas/metallic.png");
    public static final ResourceLocation KSG_EMISSIVE_MAP = ResourceLocation.tryBuild(Lattice.MODID, "textures/atlas/emissive.png");
    public static final ResourceLocation KSG_RENDER_TYPE = ResourceLocation.tryBuild(Lattice.MODID, "basic_render_type");
    public static final ResourceLocation KSG_IRIS_RENDER_TYPE = ResourceLocation.tryBuild(Lattice.MODID, "iris_render_type");

    public static RenderStateShard.ShaderStateShard UML_SHADER;
    public static RenderStateShard.ShaderStateShard GLOBAL_BATCH_SHADER;
    public static ShaderInstance UML_SHADER_INSTANCE;
    public static ShaderInstance GLOBAL_BATCH_SHADER_INSTANCE;
    public static ShaderInstance OIT_COMPOSITE_SHADER_INSTANCE;
    private static final AnimationMetadataSection SPRITE_METADATA;



    static {
        Objects.requireNonNull(KSG_LAYER_0);
        Objects.requireNonNull(KSG_LAYER_1);
        Objects.requireNonNull(KSG_LAYER_2);
        Objects.requireNonNull(KSG_NORMAL_MAP);
        Objects.requireNonNull(KSG_METALLIC_MAP);
        Objects.requireNonNull(KSG_RENDER_TYPE);
        Objects.requireNonNull(KSG_IRIS_RENDER_TYPE);
        Objects.requireNonNull(KSG_EMISSIVE_MAP);
        Objects.requireNonNull(DEFAULT_TRANSPARENCY);

        SPRITE_METADATA = new AnimationMetadataSection(ImmutableList.of(new AnimationFrame(0, -1)), 16, 16, 1, false);

        TANGENT = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
        ALPHA_CUTOFF = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 1);
        BONE_INDICES = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
        BONE_WEIGHTS = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
        BONE_BINDING_TYPE = new VertexFormatElement(0, VertexFormatElement.Type.INT, VertexFormatElement.Usage.GENERIC, 1);
        SDEF_R0 = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 3);

        SDEF_R1 = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 3);

        SDEF_C = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 3);

        TEXTURE_UV = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 2);

        TEXTURE_BOUNDS = new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);

        UML_VERTEX_FORMAT = new VertexFormat(ImmutableMap.<String, VertexFormatElement>builder()
                .put("Position", DefaultVertexFormat.ELEMENT_POSITION)
                .put("Color", DefaultVertexFormat.ELEMENT_COLOR)
                .put("UV0", DefaultVertexFormat.ELEMENT_UV0)
                .put("UV1", DefaultVertexFormat.ELEMENT_UV1)
                .put("UV2", DefaultVertexFormat.ELEMENT_UV2)
                .put("Tangent", TANGENT)
                .put("BoneBindingType", BONE_BINDING_TYPE)
                .put("BoneIndices", BONE_INDICES)
                .put("BoneWeights", BONE_WEIGHTS)
                .put("sdefR0", SDEF_R0)
                .put("sdefR1", SDEF_R1)
                .put("sdefC", SDEF_C)
                .put("TextureUV", TEXTURE_UV)
                .put("TextureBounds", TEXTURE_BOUNDS)
                .put("AlphaCutoff", ALPHA_CUTOFF)
                // Keep the 3-byte Normal last so the attributes above retain
                // 4-byte-aligned offsets.
                .put("Normal", DefaultVertexFormat.ELEMENT_NORMAL)
                .build());

        UML_TEXTURE_STATE = new LatticeTextureStateShard(() -> Constants.TEXTURE_BASIC);
        UML_EMISSIVE_TEXTURE_STATE = new LatticeTextureStateShard(() -> Constants.TEXTURE_BASIC, true);

        UML_SHADER =  new RenderStateShard.ShaderStateShard(() -> UML_SHADER_INSTANCE);
        GLOBAL_BATCH_SHADER = new RenderStateShard.ShaderStateShard(() -> GLOBAL_BATCH_SHADER_INSTANCE);
    }

    public static SpriteContents createDefaultSprite(ResourceLocation rl, Supplier<NativeImage> imageSup) {
        NativeImage image = imageSup.get();
        return new SpriteContents(rl, new FrameSize(image.getWidth(), image.getHeight()), image, SPRITE_METADATA);
    }

    public static NativeImage getNormalMapDefaultImage(int width, int height) {
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelRGBA(x, y, 0xFFFF7F7F);  // (127, 127, 255, 255) = 0xFFFF7F7F
            }
        }
        return image;
    }

    public static NativeImage getSpecularMapDefaultImage(int width, int height) {
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelRGBA(x, y, 0x00000A0A);  // (10, 10, 0, 0) = 0x00000A0A
            }
        }
        return image;
    }

    public static NativeImage getTransparencyDefaultImage(int width, int height) {
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelRGBA(x, y, 0x00000000);  // (0, 0, 0, 0) = 0x00000000
            }
        }
        return image;
    }

    public static SpriteContents createTransparencyDefaultSprite() {
        return createDefaultSprite(DEFAULT_TRANSPARENCY, () -> getTransparencyDefaultImage(16, 16));
    }

    public static RenderType getRenderType() {
        return getRenderType(ModelRenderPass.TRANSLUCENT);
    }

    public static RenderType getRenderType(boolean iris) {
        return getRenderType(iris, ModelRenderPass.TRANSLUCENT);
    }

    public static RenderType getRenderType(ModelRenderPass pass) {
        return getRenderType(BackendInstance.isIrisEnabled(), pass);
    }

    public static RenderType getRenderType(boolean iris, ModelRenderPass pass) {
        if (iris) {
            return switch (pass) {
                case OPAQUE -> IRIS_OPAQUE_RENDER_TYPE;
                case MASK -> IRIS_CUTOUT_RENDER_TYPE;
                case TRANSLUCENT -> IRIS_TRANSLUCENT_RENDER_TYPE;
            };
        }
        return switch (pass) {
            case OPAQUE -> OPAQUE_RENDER_TYPE;
            case MASK -> CUTOUT_RENDER_TYPE;
            case TRANSLUCENT -> TRANSLUCENT_RENDER_TYPE;
        };
    }

    /** Only known native passes can skip UV1/UV2. Custom render types may read either attribute. */
    static boolean usesUniformLighting(RenderType type) {
        if (type == null || !(UML_SHADER_INSTANCE instanceof LatticeShaderInstance shader)
                || !shader.isUniformLighting()) return false;
        return type == OPAQUE_RENDER_TYPE || type == CUTOUT_RENDER_TYPE || type == TRANSLUCENT_RENDER_TYPE
                || type == OIT_ACCUMULATION_RENDER_TYPE || type == OIT_REVEALAGE_RENDER_TYPE;
    }

    /** Iris-only additive emissive overlay render type; null before render buffers are registered. */
    public static RenderType getIrisEmissiveRenderType() {
        return IRIS_EMISSIVE_RENDER_TYPE;
    }

    public static RenderType getGlobalBatchRenderType(ModelRenderPass pass) {
        return switch (pass) {
            case OPAQUE -> GLOBAL_OPAQUE_RENDER_TYPE;
            case MASK -> GLOBAL_CUTOUT_RENDER_TYPE;
            case TRANSLUCENT -> GLOBAL_TRANSLUCENT_RENDER_TYPE;
        };
    }

    public static RenderType getOitRenderType(int oitMode) {
        return getOitRenderType(oitMode, false);
    }

    public static RenderType getOitRenderType(int oitMode, boolean iris) {
        return switch (oitMode) {
            case 1 -> iris ? IRIS_OIT_ACCUMULATION_RENDER_TYPE : OIT_ACCUMULATION_RENDER_TYPE;
            case 2 -> iris ? IRIS_OIT_REVEALAGE_RENDER_TYPE : OIT_REVEALAGE_RENDER_TYPE;
            default -> throw new IllegalArgumentException("Unknown OIT geometry mode: " + oitMode);
        };
    }
}
