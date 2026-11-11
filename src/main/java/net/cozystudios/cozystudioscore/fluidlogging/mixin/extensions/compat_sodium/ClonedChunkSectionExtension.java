package net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions.compat_sodium;

import it.unimi.dsi.fastutil.ints.Int2ReferenceMap;
import net.minecraft.fluid.FluidState;

public interface ClonedChunkSectionExtension {

    Int2ReferenceMap<FluidState> getFluidlogged$fluidData();

}
