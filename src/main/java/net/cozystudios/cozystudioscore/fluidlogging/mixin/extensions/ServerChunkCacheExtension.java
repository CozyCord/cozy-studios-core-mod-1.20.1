package net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions;

import net.minecraft.util.math.BlockPos;

public interface ServerChunkCacheExtension {

    void fluidChanged(BlockPos blockPos);

}
