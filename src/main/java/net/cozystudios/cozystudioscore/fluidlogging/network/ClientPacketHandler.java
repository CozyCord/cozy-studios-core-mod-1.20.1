package net.cozystudios.cozystudioscore.fluidlogging.network;

import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions.ClientLevelExtension;
import net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions.LevelExtension;
import net.minecraft.block.Block;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;

public class ClientPacketHandler {

    public static void handleFluidUpdate(BlockPos pos, FluidState state) {
        ClientWorld level = net.minecraft.client.MinecraftClient.getInstance().world;

        ((LevelExtension) level).setFluid(
                pos, state,
                Block.NOTIFY_NEIGHBORS | Block.NOTIFY_LISTENERS | Block.FORCE_STATE
        );
    }

    public static void handleSectionFluidsUpdate(ChunkSectionPos sectionPos, short[] positions, FluidState[] states) {
        ClientWorld level = net.minecraft.client.MinecraftClient.getInstance().world;

        BlockPos.Mutable mutPos = new BlockPos.Mutable();
        for (int i = 0; i < positions.length; i++) {
            short pos = positions[i];
            mutPos.set(sectionPos.unpackBlockX(pos), sectionPos.unpackBlockY(pos), sectionPos.unpackBlockZ(pos));

            ((LevelExtension) level).setFluid(
                    mutPos, states[i],
                    Block.NOTIFY_NEIGHBORS | Block.NOTIFY_LISTENERS | Block.FORCE_STATE
            );
        }
    }
}
