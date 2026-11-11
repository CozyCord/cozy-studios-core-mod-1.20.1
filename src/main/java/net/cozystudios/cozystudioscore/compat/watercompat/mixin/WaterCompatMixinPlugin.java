package net.cozystudios.cozystudioscore.compat.watercompat.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class WaterCompatMixinPlugin implements IMixinConfigPlugin {

    private static final FabricLoader LOADER = FabricLoader.getInstance();

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String simple = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        return switch (simple) {
            case "ClutterGiantLilyPadBlockMixin" -> LOADER.isModLoaded("clutter");
            case "FetziFlowerLilypadMixin"       -> LOADER.isModLoaded("fetzisasiandeco");
            case "RuFloweringLilyBlockMixin"     -> LOADER.isModLoaded("regions_unexplored");
            case "RuGiantLilyBlockMixin"         -> LOADER.isModLoaded("regions_unexplored");
            case "NsLotusFlowerBlockMixin"       -> LOADER.isModLoaded("natures_spirit");
            case "NsLotusStemBlockMixin"         -> LOADER.isModLoaded("natures_spirit");
            default -> true;
        };
    }
}
