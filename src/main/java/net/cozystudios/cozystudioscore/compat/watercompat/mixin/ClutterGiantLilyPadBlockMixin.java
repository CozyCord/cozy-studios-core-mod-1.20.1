package net.cozystudios.cozystudioscore.compat.watercompat.mixin;

import net.cozystudios.cozystudioscore.compat.watercompat.WaterCompat;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.emilsg.clutter.block.custom.plants.GiantLilyPadBlock")
public abstract class ClutterGiantLilyPadBlockMixin {

    @Inject(method = "method_9558", at = @At("HEAD"), cancellable = true, require = 0)
    private void cozy$canPlaceAtTagged(BlockState state, WorldView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (world.getFluidState(pos.down()).isIn(WaterCompat.LILY_PAD_PLACEABLE)) {
            cir.setReturnValue(true);
        }
    }

    @Redirect(
            method = "method_9558",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;isOf(Lnet/minecraft/fluid/Fluid;)Z"),
            require = 0
    )
    private boolean cozy$isOfInCanPlaceAt(FluidState state, Fluid expected) {
        return WaterCompat.widenIsOfWater(state, expected);
    }

    @Inject(method = "isValidPlacement", at = @At("HEAD"), cancellable = true, require = 0)
    private static void cozy$isValidPlacementTagged(World world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!world.getBlockState(pos).isAir()) return;
        if (world.getFluidState(pos.down()).isIn(WaterCompat.LILY_PAD_PLACEABLE)) {
            cir.setReturnValue(true);
        }
    }

    @Redirect(
            method = "isValidPlacement",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;isOf(Lnet/minecraft/fluid/Fluid;)Z"),
            require = 0
    )
    private static boolean cozy$isOfInValidPlacement(FluidState state, Fluid expected) {
        return WaterCompat.widenIsOfWater(state, expected);
    }
}
