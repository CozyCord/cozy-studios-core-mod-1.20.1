package net.cozystudios.cozystudioscore.fluidlogging.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class BlockPredicateList {

    private final Supplier<List<String>> defaultBlocks;

    private List<String> blocks;
    private boolean blacklist = false;

    private final HashSet<Block> compiledBlocks = new HashSet<>();

    public BlockPredicateList(Supplier<List<String>> defaultBlocks) {
        this.defaultBlocks = defaultBlocks;
        setBlocks(defaultBlocks.get());
    }

    public void setBlocks(List<String> blocks) {
        this.blocks = blocks;
        compile();
    }

    public List<String> getBlocks() {
        return this.blocks;
    }

    public void compile() {
        this.compiledBlocks.clear();

        for (String id : this.blocks) {
            if (!id.startsWith("#"))
                compileSingleBlock(id);
            else
                compileBlockTag(id.substring(1));
        }
    }

    private void compileSingleBlock(String id) {
        Identifier location = Identifier.tryParse(id);
        if (location == null)
            return;

        Optional<Block> blockOpt = Registries.BLOCK.getOrEmpty(location);
        if (blockOpt.isEmpty())
            return;

        this.compiledBlocks.add(blockOpt.get());
    }

    private void compileBlockTag(String id) {
        Identifier location = Identifier.tryParse(id);
        if (location == null)
            return;

        TagKey<Block> blockTag = TagKey.of(RegistryKeys.BLOCK, location);

        Iterable<RegistryEntry<Block>> blockHolders = Registries.BLOCK.iterateEntries(blockTag);
        for (RegistryEntry<Block> blockHolder : blockHolders)
            this.compiledBlocks.add(blockHolder.value());
    }

    public boolean contains(BlockState blockState) {
        Block block = blockState.getBlock();

        if (block instanceof FluidBlock || blockState.isAir())
            return false;

        return this.compiledBlocks.contains(block) ^ this.blacklist;
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("blacklist", this.blacklist);
        obj.add("blocks", Config.GSON.toJsonTree(this.blocks));
        return obj;
    }

    public void fromJson(JsonObject obj) {
        if (obj.has("blocks")) {
            JsonElement element = obj.get("blocks");
            List<String> blocks = Config.GSON.fromJson(element, new TypeToken<List<String>>() {}.getType());
            setBlocks(blocks);
        }

        if (obj.has("blacklist"))
            this.blacklist = obj.get("blacklist").getAsBoolean();
    }

    @SuppressWarnings("unused")
    private List<String> defaultBlocks() {
        return this.defaultBlocks.get();
    }
}
