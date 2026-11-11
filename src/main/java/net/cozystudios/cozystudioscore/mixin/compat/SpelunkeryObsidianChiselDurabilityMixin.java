package net.cozystudios.cozystudioscore.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Item.class)
public class SpelunkeryObsidianChiselDurabilityMixin {

    private static final Identifier OBSIDIAN_HAMMER_AND_CHISEL_ID =
            new Identifier("spelunkery", "obsidian_hammer_and_chisel");

    @ModifyReturnValue(method = "getMaxDamage", at = @At("RETURN"))
    private int cozy$doubleObsidianChiselDurability(int original) {
        Item self = (Item) (Object) this;
        if (OBSIDIAN_HAMMER_AND_CHISEL_ID.equals(Registries.ITEM.getId(self))) {
            return original * 2;
        }
        return original;
    }
}
