package net.cozystudios.cozystudioscore.fluidlogging.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Config {

    public static final String CONFIG_FILE_NAME = "cozystudioscore-fluidlogging.json";
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final BlockPredicateList fluidloggableBlocks =
            new BlockPredicateList(ConfigDefaults::fluidloggableBlocks);
    private static final BlockPredicateList fluidPermeableBlocks =
            new BlockPredicateList(ConfigDefaults::fluidPermeableBlocks);
    private static final BlockPredicateList shapeIndependentFluidPermeableBlocks =
            new BlockPredicateList(ConfigDefaults::shapeIndependentFluidPermeableBlocks);

    private static boolean fluidPermeabilityEnabled = ConfigDefaults.FLUID_PERMEABILITY_ENABLED;

    public static boolean isFluidloggable(BlockState block) {
        return fluidloggableBlocks.contains(block);
    }

    public static boolean isFluidPermeabilityEnabled() {
        return fluidPermeabilityEnabled;
    }

    public static boolean isFluidPermeable(BlockState block) {
        return fluidPermeableBlocks.contains(block);
    }

    public static boolean isShapeIndependentFluidPermeable(BlockState block) {
        return shapeIndependentFluidPermeableBlocks.contains(block);
    }

    public static void compile() {
        fluidloggableBlocks.compile();
        fluidPermeableBlocks.compile();
        shapeIndependentFluidPermeableBlocks.compile();
    }

    public static void applyUiToggle(boolean enablePermeability) {
        if (fluidPermeabilityEnabled == enablePermeability) return;
        fluidPermeabilityEnabled = enablePermeability;
        save();
        compile();
    }

    public static boolean isPermeabilityEnabledRaw() {
        return fluidPermeabilityEnabled;
    }

    private static File getConfigFile() {
        return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME).toFile();
    }

    public static void save() {
        File file = getConfigFile();

        JsonObject obj = new JsonObject();
        obj.addProperty("fluid_permeability_enabled", fluidPermeabilityEnabled);
        obj.add("fluidloggable_blocks", fluidloggableBlocks.toJson());
        obj.add("fluid_permeable_blocks", fluidPermeableBlocks.toJson());
        obj.add("shape_independent_fluid_permeable_blocks", shapeIndependentFluidPermeableBlocks.toJson());

        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(obj, writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save config " + CONFIG_FILE_NAME, e);
        }
    }

    public static void load() {
        File file = getConfigFile();
        if (!file.exists()) {
            save();
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            JsonObject obj = GSON.fromJson(reader, JsonObject.class);

            if (obj.has("fluid_permeability_enabled"))
                fluidPermeabilityEnabled = obj.get("fluid_permeability_enabled").getAsBoolean();

            if (obj.has("fluidloggable_blocks") && obj.get("fluidloggable_blocks").isJsonObject())
                fluidloggableBlocks.fromJson(obj.getAsJsonObject("fluidloggable_blocks"));

            if (obj.has("fluid_permeable_blocks") && obj.get("fluid_permeable_blocks").isJsonObject())
                fluidPermeableBlocks.fromJson(obj.getAsJsonObject("fluid_permeable_blocks"));

            if (obj.has("shape_independent_fluid_permeable_blocks")
                    && obj.get("shape_independent_fluid_permeable_blocks").isJsonObject())
                shapeIndependentFluidPermeableBlocks.fromJson(
                        obj.getAsJsonObject("shape_independent_fluid_permeable_blocks"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config " + CONFIG_FILE_NAME, e);
        }
    }
}
