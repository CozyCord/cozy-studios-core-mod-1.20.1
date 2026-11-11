package net.cozystudios.cozystudioscore.mixin.compat;

import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.illusivesoulworks.veinmining.common.veinmining.enchantment.VeinMiningEnchantment")
public class VeinMiningChiselAcceptanceMixin {

    @Inject(method = "method_8192", at = @At("HEAD"), cancellable = true, require = 0)
    private void cozy$acceptSpelunkeryChisels(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Identifier id = Registries.ITEM.getId(stack.getItem());
        if ("spelunkery".equals(id.getNamespace())
                && ("obsidian_hammer_and_chisel".equals(id.getPath())
                 || "flint_hammer_and_chisel".equals(id.getPath()))) {
            cir.setReturnValue(true);
        }
    }
}
