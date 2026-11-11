package net.cozystudios.cozystudioscore.compat.watercompat.mixin;

import net.cozystudios.cozystudioscore.compat.watercompat.WaterCompat;
import net.minecraft.block.LilyPadBlock;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LilyPadBlock.class)
public class LilyPadBlockMixin {

    @Redirect(
            method = "canPlantOnTop",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;getFluid()Lnet/minecraft/fluid/Fluid;", ordinal = 0)
    )
    private Fluid cozy$widenToTaggedFluids(FluidState state) {
        return WaterCompat.spoofTaggedAsWater(state);
    }
}
