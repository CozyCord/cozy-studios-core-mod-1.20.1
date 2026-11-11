package net.cozystudios.cozystudioscore.compat.watercompat.mixin;

import net.cozystudios.cozystudioscore.compat.watercompat.WaterCompat;
import net.minecraft.block.SeaPickleBlock;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SeaPickleBlock.class)
public class SeaPickleBlockMixin {

    @Redirect(
            method = "getPlacementState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;getFluid()Lnet/minecraft/fluid/Fluid;")
    )
    private Fluid cozy$widenPlacementFluid(FluidState state) {
        return WaterCompat.spoofTaggedAsWater(state);
    }
}
