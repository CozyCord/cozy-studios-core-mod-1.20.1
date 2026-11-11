package net.cozystudios.cozystudioscore.fluidlogging.commands.arguments;

import net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions.LevelExtension;
import java.util.Set;
import net.minecraft.fluid.FluidState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;

public class FluidInput {

    private final FluidState state;
    private final Set<Property<?>> properties;

    public FluidInput(FluidState state, Set<Property<?>> set) {
        this.state = state;
        this.properties = set;
    }

    public FluidState getState() {
        return this.state;
    }

    public Set<Property<?>> getDefinedProperties() {
        return this.properties;
    }

    public boolean place(ServerWorld serverLevel, BlockPos blockPos, int flags) {
        return ((LevelExtension) serverLevel).setFluid(blockPos, this.state, flags);
    }
}
