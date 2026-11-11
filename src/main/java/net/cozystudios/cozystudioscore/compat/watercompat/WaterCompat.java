package net.cozystudios.cozystudioscore.compat.watercompat;

import net.cozystudios.cozystudioscore.CozyStudiosCore;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class WaterCompat {

    public static final TagKey<Fluid> LILY_PAD_PLACEABLE = TagKey.of(
            RegistryKeys.FLUID,
            new Identifier(CozyStudiosCore.MOD_ID, "lily_pad_placeable_fluids")
    );

    private WaterCompat() {}

    public static Fluid spoofTaggedAsWater(FluidState state) {
        return state.isIn(LILY_PAD_PLACEABLE) ? Fluids.WATER : state.getFluid();
    }

    public static boolean widenIsOfWater(FluidState state, Fluid expected) {
        if (expected == Fluids.WATER && state.isIn(LILY_PAD_PLACEABLE)) {
            return true;
        }
        return state.isOf(expected);
    }
}
