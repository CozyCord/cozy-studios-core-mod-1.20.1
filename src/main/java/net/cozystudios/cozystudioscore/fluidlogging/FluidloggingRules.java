package net.cozystudios.cozystudioscore.fluidlogging;

import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.FluidFillable;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.block.Block;

public final class FluidloggingRules {

    public static final TagKey<Block> FLOW_BLOCKING = TagKey.of(
            RegistryKeys.BLOCK,
            new Identifier("cozystudioscore", "flow_blocking")
    );

    private FluidloggingRules() {}

    public static boolean isLoggableFluid(Fluid fluid) {
        return fluid.isIn(FluidTags.WATER) || fluid.isIn(FluidTags.LAVA);
    }

    public static boolean isFlowBlocking(BlockState state) {
        return state.isIn(FLOW_BLOCKING);
    }

    public static boolean hasIntrinsicWater(BlockState state) {
        return state.getBlock() instanceof FluidFillable
                && !(state.getBlock() instanceof FluidBlock)
                && state.getFluidState().isIn(FluidTags.WATER);
    }

    public static boolean acceptsFlow(BlockState state) {
        if (isFlowBlocking(state)) return false;
        return state.getBlock() instanceof FluidFillable || Fluidlogging.isFluidPermeable(state);
    }
}
