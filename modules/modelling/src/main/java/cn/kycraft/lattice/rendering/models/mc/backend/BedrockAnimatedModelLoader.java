package cn.kycraft.lattice.rendering.models.mc.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Function;

/**
 * Forge 1.20.1 loader for the legacy {@code lattice:bedrock_animated} model JSON format used by
 * KuaYue overhead-line models. It converts the referenced Bedrock {@code .geo.json} cubes into
 * vanilla elements and delegates baking to {@link BlockModel}.
 */
public final class BedrockAnimatedModelLoader implements IGeometryLoader<BedrockAnimatedModelLoader.Geometry> {
    public static final BedrockAnimatedModelLoader INSTANCE = new BedrockAnimatedModelLoader();

    private BedrockAnimatedModelLoader() {
    }

    @Override
    public Geometry read(JsonObject json, com.google.gson.JsonDeserializationContext context) throws JsonParseException {
        String modelPath = json.has("model") ? json.get("model").getAsString() : null;
        String texture = json.has("texture") ? json.get("texture").getAsString() : "minecraft:block/white_concrete";
        if (modelPath == null) {
            throw new JsonParseException("lattice:bedrock_animated requires a 'model' key");
        }
        ResourceLocation modelLocation = new ResourceLocation(modelPath);
        ResourceLocation geoLocation = new ResourceLocation(
                modelLocation.getNamespace(), "models/" + modelLocation.getPath() + ".geo.json");
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(geoLocation);
        if (resource.isEmpty()) {
            throw new JsonParseException("Missing Bedrock geometry file: " + geoLocation);
        }
        JsonObject geo;
        try (BufferedReader reader = resource.get().openAsReader()) {
            geo = JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException | RuntimeException failure) {
            if (failure instanceof JsonParseException parse) throw parse;
            throw new JsonParseException("Unable to read Bedrock geometry " + geoLocation, failure);
        }

        JsonObject vanilla = convertToVanillaModel(geo, texture, json);
        BlockModel baked = BlockModel.fromString(vanilla.toString());
        return new Geometry(baked);
    }

    private static JsonObject convertToVanillaModel(JsonObject geo, String texture, JsonObject outer) {
        JsonArray geometries = geo.getAsJsonArray("minecraft:geometry");
        if (geometries == null || geometries.isEmpty()) {
            throw new JsonParseException("Bedrock geometry has no minecraft:geometry array");
        }
        JsonObject geometry = geometries.get(0).getAsJsonObject();
        JsonObject description = geometry.getAsJsonObject("description");
        float textureWidth = description != null && description.has("texture_width")
                ? description.get("texture_width").getAsFloat() : 16f;
        float textureHeight = description != null && description.has("texture_height")
                ? description.get("texture_height").getAsFloat() : 16f;

        JsonArray elements = new JsonArray();
        for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
            JsonObject bone = boneElement.getAsJsonObject();
            float[] boneRotation = readRotation(bone);
            float[] bonePivot = readVec3(bone.get("pivot"));
            JsonArray cubes = bone.getAsJsonArray("cubes");
            if (cubes == null) continue;
            for (JsonElement cubeElement : cubes) {
                JsonObject cube = cubeElement.getAsJsonObject();
                JsonObject element = convertCube(cube, textureWidth, textureHeight, boneRotation, bonePivot);
                if (element != null) elements.add(element);
            }
        }

        JsonObject model = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", texture);
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        model.add("elements", elements);
        for (String key : List.of("render_type", "gui_light", "ambientocclusion", "display")) {
            if (outer.has(key)) model.add(key, outer.get(key));
        }
        return model;
    }

    private static JsonObject convertCube(JsonObject cube, float textureWidth, float textureHeight,
                                          float[] boneRotation, float[] bonePivot) {
        float[] origin = readVec3(cube.get("origin"));
        float[] size = readVec3(cube.get("size"));
        float[] rotation = readRotation(cube);
        float[] pivot = readVec3(cube.get("pivot"));
        if (rotation == null) {
            rotation = boneRotation;
            pivot = bonePivot;
        }
        JsonObject uvObject = cube.has("uv") && cube.get("uv").isJsonObject()
                ? cube.getAsJsonObject("uv") : null;
        if (uvObject == null) return null;

        JsonObject element = new JsonObject();
        JsonArray from = new JsonArray();
        JsonArray to = new JsonArray();
        for (int i = 0; i < 3; i++) {
            from.add(origin[i]);
            to.add(origin[i] + size[i]);
        }
        element.add("from", from);
        element.add("to", to);

        if (rotation != null) {
            int axisIndex = Math.abs(rotation[0]) >= Math.abs(rotation[1])
                    ? (Math.abs(rotation[0]) >= Math.abs(rotation[2]) ? 0 : 2)
                    : (Math.abs(rotation[1]) >= Math.abs(rotation[2]) ? 1 : 2);
            if (Math.abs(rotation[axisIndex]) > 0.0001f) {
                JsonObject rotationObject = new JsonObject();
                JsonArray originArray = new JsonArray();
                float[] rotOrigin = pivot != null ? pivot : new float[]{0, 0, 0};
                for (int i = 0; i < 3; i++) originArray.add(rotOrigin[i]);
                rotationObject.add("origin", originArray);
                rotationObject.addProperty("axis", axisIndex == 0 ? "x" : axisIndex == 1 ? "y" : "z");
                rotationObject.addProperty("angle", rotation[axisIndex]);
                rotationObject.addProperty("rescale", false);
                element.add("rotation", rotationObject);
            }
        }

        JsonObject faces = new JsonObject();
        for (Direction direction : Direction.values()) {
            String key = direction.getName().toLowerCase(Locale.ROOT);
            if (!uvObject.has(key) || !uvObject.get(key).isJsonObject()) continue;
            JsonObject faceUv = uvObject.getAsJsonObject(key);
            float[] uv = readVec3(faceUv.get("uv"));
            float[] uvSize = readVec3(faceUv.get("uv_size"));
            if (uv == null || uvSize == null) continue;
            float x1 = uv[0] / textureWidth * 16f;
            float y1 = uv[1] / textureHeight * 16f;
            float x2 = (uv[0] + uvSize[0]) / textureWidth * 16f;
            float y2 = (uv[1] + uvSize[1]) / textureHeight * 16f;
            if (Math.abs(x2 - x1) < 0.0001f || Math.abs(y2 - y1) < 0.0001f) continue;
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#texture");
            face.addProperty("cullface", key);
            JsonArray uvArray = new JsonArray();
            uvArray.add(x1);
            uvArray.add(y1);
            uvArray.add(x2);
            uvArray.add(y2);
            face.add("uv", uvArray);
            faces.add(key, face);
        }
        if (faces.size() == 0) return null;
        element.add("faces", faces);
        return element;
    }

    private static float[] readRotation(JsonObject object) {
        if (object == null || !object.has("rotation")) return null;
        return readVec3(object.get("rotation"));
    }

    private static float[] readVec3(JsonElement element) {
        if (element == null || !element.isJsonArray()) return null;
        JsonArray array = element.getAsJsonArray();
        if (array.size() < 3) return null;
        return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
    }

    /** Unbaked geometry delegating to a vanilla block model built from the converted elements. */
    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        private final BlockModel model;

        Geometry(BlockModel model) {
            this.model = model;
        }

        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
                               Function<Material, TextureAtlasSprite> spriteGetter,
                               ModelState state, ItemOverrides overrides, ResourceLocation modelLocation) {
            return model.bake(baker, spriteGetter, state, modelLocation);
        }

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter,
                                   IGeometryBakingContext context) {
            model.resolveParents(modelGetter);
        }
    }
}
