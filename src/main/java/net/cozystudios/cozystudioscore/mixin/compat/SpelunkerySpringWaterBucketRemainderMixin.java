package net.cozystudios.cozystudioscore.mixin.compat;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class SpelunkerySpringWaterBucketRemainderMixin {

    private static final Identifier SPRING_WATER_BUCKET_ID =
            new Identifier("spelunkery", "spring_water_bucket");

    @Inject(method = "hasRecipeRemainder", at = @At("HEAD"), cancellable = true)
    private void cozy$springWaterBucketHasRemainder(CallbackInfoReturnable<Boolean> cir) {
        Item self = (Item) (Object) this;
        if (SPRING_WATER_BUCKET_ID.equals(Registries.ITEM.getId(self))) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getRecipeRemainder", at = @At("HEAD"), cancellable = true)
    private void cozy$springWaterBucketRemainder(CallbackInfoReturnable<Item> cir) {
        Item self = (Item) (Object) this;
        if (SPRING_WATER_BUCKET_ID.equals(Registries.ITEM.getId(self))) {
            cir.setReturnValue(Items.BUCKET);
        }
    }
}
