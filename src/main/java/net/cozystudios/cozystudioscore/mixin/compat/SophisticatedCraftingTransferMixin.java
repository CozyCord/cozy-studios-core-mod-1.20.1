package net.cozystudios.cozystudioscore.mixin.compat;

import mezz.jei.common.transfer.TransferOperation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.Slot;
import net.p3pp3rf1y.sophisticatedcore.compat.jei.CraftingContainerRecipeTransferHandlerBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

@Mixin(value = CraftingContainerRecipeTransferHandlerBase.class, remap = false)
public class SophisticatedCraftingTransferMixin {

    @Redirect(
            method = "transferRecipe",
            at = @At(value = "INVOKE", target = "Lmezz/jei/common/transfer/RecipeTransferUtil;validateSlots(Lnet/minecraft/class_1657;Ljava/util/Collection;Ljava/util/Collection;Ljava/util/Collection;)Z"),
            require = 0
    )
    private boolean cozy$alwaysValidSlots(PlayerEntity player,
                                           Collection<TransferOperation> results,
                                           Collection<Slot> recipeSlots,
                                           Collection<Slot> inventorySlots) {
        return true;
    }
}
