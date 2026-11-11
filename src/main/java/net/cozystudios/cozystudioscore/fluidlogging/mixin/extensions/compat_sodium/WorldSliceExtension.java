package net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions.compat_sodium;

import net.minecraft.fluid.FluidState;

public interface WorldSliceExtension {

    FluidState cozy$getFluidState(int x, int y, int z);

}
