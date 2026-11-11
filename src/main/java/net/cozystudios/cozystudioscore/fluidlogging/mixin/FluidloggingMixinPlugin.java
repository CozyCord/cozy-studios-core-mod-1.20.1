package net.cozystudios.cozystudioscore.fluidlogging.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class FluidloggingMixinPlugin implements IMixinConfigPlugin {

    private static final boolean SODIUM_LOADED = FabricLoader.getInstance().isModLoaded("sodium");
    private static final boolean LITHIUM_LOADED = FabricLoader.getInstance().isModLoaded("lithium");
    private static final boolean MODERNFIX_LOADED = FabricLoader.getInstance().isModLoaded("modernfix");

    private static final String BASE = "net.cozystudios.cozystudioscore.fluidlogging.mixin.classes";
    private static final String REBUILD_TASK_MIXIN = BASE + ".RebuildTaskMixin";

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!SODIUM_LOADED && mixinClassName.startsWith(BASE + ".fabric.compat_sodium"))
            return false;
        if (!LITHIUM_LOADED && mixinClassName.startsWith(BASE + ".fabric.compat_lithium"))
            return false;
        if (MODERNFIX_LOADED && mixinClassName.equals(REBUILD_TASK_MIXIN))
            return false;
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
