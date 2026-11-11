package net.cozystudios.cozystudioscore.fluidlogging;

import net.cozystudios.cozystudioscore.CozyStudiosCore;
import net.cozystudios.cozystudioscore.fluidlogging.config.Config;
import net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions.LevelExtension;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.FluidFillable;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

public class Fluidlogging {

    public static final String MOD_ID = CozyStudiosCore.MOD_ID;

    public static final int UPDATE_SCHEDULE_FLUID_TICK = 0x80;

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    public static int getFluidId(@Nullable FluidState fluidState) {
        if (fluidState == null) {
            return 0;
        }
        int i = Fluid.STATE_IDS.getRawId(fluidState);
        return i == -1 ? 0 : i;
    }

    public static boolean canPlaceFluid(BlockView blockGetter, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        if (blockState.getBlock() instanceof FluidFillable container) {
            if (container.canFillWithFluid(blockGetter, blockPos, blockState, fluid)) return true;
            if (FluidloggingRules.hasIntrinsicWater(blockState) && fluid.isIn(FluidTags.WATER)) return true;
        }
        return Config.isFluidloggable(blockState);
    }

    public static boolean isFluidloggable(BlockState blockState) {
        if (blockState.getBlock() instanceof FluidFillable)
            return true;
        return Config.isFluidloggable(blockState);
    }

    public static boolean isFluidPermeable(BlockState blockState) {
        if (!Config.isFluidPermeabilityEnabled())
            return false;
        return Config.isFluidPermeable(blockState) || Config.isShapeIndependentFluidPermeable(blockState);
    }

    public static boolean isShapeIndependentFluidPermeable(BlockState blockState) {
        if (!Config.isFluidPermeabilityEnabled())
            return false;
        return Config.isShapeIndependentFluidPermeable(blockState);
    }

    @ApiStatus.Internal
    public static class Internal {

        public static void initialize() {
            Config.load();
        }

        public static boolean hasDifferentLightEmission(FluidState prevFluidState, FluidState newFluidState) {
            return prevFluidState.getBlockState().getLuminance() != newFluidState.getBlockState().getLuminance();
        }

        public static BlockState handleBlockRemoval(World instance, BlockPos blockPos, int flags, int maxUpdateDepth) {
            FluidState fluidState = instance.getFluidState(blockPos);

            ((LevelExtension) instance).setFluid(
                    blockPos,
                    Fluids.EMPTY.getDefaultState(),
                    flags,
                    maxUpdateDepth
            );

            int replacementFluidLevel = MathHelper.clamp(8 - fluidState.getLevel(), 0, 8);
            return fluidState.getBlockState()
                    .withIfExists(FluidBlock.LEVEL, replacementFluidLevel);
        }
    }
}
