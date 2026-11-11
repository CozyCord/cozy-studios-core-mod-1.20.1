package net.cozystudios.cozystudioscore.mixin.compat;

import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour", remap = false)
public class CreateHarvesterBreweryHopsMixin {

    private static boolean cozy$isBreweryHops(BlockState state) {
        var id = Registries.BLOCK.getId(state.getBlock());
        if (!"brewery".equals(id.getNamespace())) return false;
        String path = id.getPath();
        return "hops_crop".equals(path) || "hops_crop_body".equals(path);
    }

    private static IntProperty cozy$findAgeProp(BlockState state) {
        for (Property<?> p : state.getProperties()) {
            if (p instanceof IntProperty ip && "age".equals(ip.getName())) {
                return ip;
            }
        }
        return null;
    }

    @Inject(method = "isValidCrop", at = @At("HEAD"), cancellable = true, require = 0)
    private void cozy$validateBreweryHops(World world, BlockPos pos, BlockState state,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (!cozy$isBreweryHops(state)) return;
        IntProperty age = cozy$findAgeProp(state);
        if (age == null) return;
        int current = state.get(age);
        int max = age.getValues().stream().max(Integer::compareTo).orElse(3);
        cir.setReturnValue(current == max);
    }

    @Inject(method = "cutCrop", at = @At("HEAD"), cancellable = true, require = 0)
    private void cozy$resetBreweryHops(World world, BlockPos pos, BlockState state,
                                       CallbackInfoReturnable<BlockState> cir) {
        if (!cozy$isBreweryHops(state)) return;
        IntProperty age = cozy$findAgeProp(state);
        if (age == null) return;
        cir.setReturnValue(state.with(age, 0));
    }
}
