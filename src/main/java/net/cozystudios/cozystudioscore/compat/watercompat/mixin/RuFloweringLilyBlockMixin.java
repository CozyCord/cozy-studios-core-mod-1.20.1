package net.cozystudios.cozystudioscore.compat.watercompat.mixin;

import net.cozystudios.cozystudioscore.compat.watercompat.WaterCompat;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.github.uhq_games.regions_unexplored.world.level.block.plant.aquatic.FloweringLilyBlock")
public class RuFloweringLilyBlockMixin {

    @Redirect(
            method = {"method_9695", "method_9558"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;getFluid()Lnet/minecraft/fluid/Fluid;"),
            require = 0
    )
    private Fluid cozy$widenFluid(FluidState state) {
        return WaterCompat.spoofTaggedAsWater(state);
    }
}
