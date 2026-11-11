package net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions;

import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;

public interface RenderChunkExtension {

    FluidState getFluidState(BlockPos blockPos);

}
