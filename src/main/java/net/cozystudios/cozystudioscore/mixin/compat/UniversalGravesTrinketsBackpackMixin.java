package net.cozystudios.cozystudioscore.mixin.compat;

import dev.emi.trinkets.api.SlotType;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import eu.pb4.graves.GravesApi;
import eu.pb4.graves.compat.TrinketsCompat;
import eu.pb4.graves.grave.GraveInventoryMask;
import net.cozystudios.cozystudioscore.CozyStudiosCore;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Optional;

@Mixin(TrinketsCompat.class)
public class UniversalGravesTrinketsBackpackMixin {

    @Inject(method = "addToGrave", at = @At("HEAD"))
    private void cozy$handleBackpacks(ServerPlayerEntity player, GraveInventoryMask.ItemConsumer consumer, CallbackInfo ci) {
        Optional<TrinketComponent> compOpt = TrinketsApi.getTrinketComponent(player);
        if (compOpt.isEmpty()) return;
        TrinketComponent comp = compOpt.get();

        for (Map.Entry<String, Map<String, TrinketInventory>> group : comp.getInventory().entrySet()) {
            for (Map.Entry<String, TrinketInventory> slot : group.getValue().entrySet()) {
                TrinketInventory inv = slot.getValue();
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack stack = inv.getStack(i);
                    if (stack.isEmpty()) continue;
                    if (!(stack.getItem() instanceof BackpackItem)) continue;
                    if (!GravesApi.canAddItem(player, stack)) continue;

                    NbtCompound nbt = new NbtCompound();
                    SlotType slotType = inv.getSlotType();
                    nbt.putString("Group", slotType.getGroup());
                    nbt.putString("Slot", slotType.getName());
                    consumer.addItem(stack.copy(), i, nbt);
                    inv.setStack(i, ItemStack.EMPTY);
                    CozyStudiosCore.LOGGER.info("[UniversalGravesTrinketsBackpack] rescued {} from {}:{} slot {} into grave",
                            stack.getItem(), slotType.getGroup(), slotType.getName(), i);
                }
            }
        }
    }
}
