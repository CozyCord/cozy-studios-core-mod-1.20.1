package net.cozystudios.cozystudioscore.compat.watercompat.mixin;

import net.cozystudios.cozystudioscore.compat.watercompat.WaterCompat;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.github.leonard1504.blocks.FlowerLilypad")
public class FetziFlowerLilypadMixin {

    @Redirect(
            method = "method_9695",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;getFluid()Lnet/minecraft/fluid/Fluid;", ordinal = 0)
    )
    private Fluid cozy$widenFluid(FluidState state) {
        return WaterCompat.spoofTaggedAsWater(state);
    }
}
