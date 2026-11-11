package net.cozystudios.cozystudioscore;

import me.shedaniel.autoconfig.AutoConfig;
import net.cozystudios.cozystudioscore.block.ModBlocks;
import net.cozystudios.cozystudioscore.block.entity.ModBlockEntities;
import net.cozystudios.cozystudioscore.config.GeneralConfig;
import net.cozystudios.cozystudioscore.config.KilnConfig;
import net.cozystudios.cozystudioscore.config.ModConfig;
import net.cozystudios.cozystudioscore.entity.ModEntities;
import net.cozystudios.cozystudioscore.item.ModItemGroups;
import net.cozystudios.cozystudioscore.item.ModItems;
import net.cozystudios.cozystudioscore.loot.LootTableFixes;
import net.cozystudios.cozystudioscore.loot.ModLootInjector;
import net.cozystudios.cozystudioscore.worldgen.KiwiTreeBiomeInjector;
import net.cozystudios.cozystudioscore.recipe.ConfigKilnDataPack;
import net.cozystudios.cozystudioscore.recipe.ModRecipeTypes;
import net.cozystudios.cozystudioscore.sound.ModSounds;
import net.cozystudios.cozystudioscore.world.ModTradersSpawner;
import net.cozystudios.cozystudioscore.world.TranquilLanternSpawnBlocker;
import net.cozystudios.cozystudioscore.fluidlogging.Fluidlogging;
import net.cozystudios.cozystudioscore.fluidlogging.commands.SetFluidCommand;
import net.cozystudios.cozystudioscore.fluidlogging.commands.arguments.FluidStateArgument;
import net.cozystudios.cozystudioscore.fluidlogging.config.Config;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.command.argument.serialize.ConstantArgumentSerializer;
import net.minecraft.resource.ResourceType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.lang.reflect.Field;

public class CozyStudiosCore implements ModInitializer {
    public static final String MOD_ID = "cozystudioscore";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModConfig.register();
        ModItemGroups.registerItemGroups();
        ModBlocks.registerModBlocks();
        ModItems.registerModItems();
        ModBlockEntities.registerBlockEntities();
        ModRecipeTypes.register();
        TranquilLanternSpawnBlocker.register();
        net.cozystudios.cozystudioscore.screen.ModScreenHandlers.registerScreenHandlers();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            KilnConfig config = KilnConfig.get();
            ConfigKilnDataPack.writePackForServer(server, config);
        });
        net.cozystudios.cozystudioscore.util.ModMasonTrades.registerCustomTrades();
        net.cozystudios.cozystudioscore.events.RightClickRecolorHandler.register();
        ModEntities.registerModEntities();
        net.cozystudios.cozystudioscore.util.ModRegistries.registerModStuffs();
        net.cozystudios.cozystudioscore.world.gen.ModWorldGeneration.generateModWorldGeneration();
        ModSounds.registerSounds();
        net.cozystudios.cozystudioscore.villager.ModVillagers.registerVillagers();
        ModTradersSpawner.register();
        ModLootInjector.register();
        LootTableFixes.register();
        KiwiTreeBiomeInjector.register();
        net.cozystudios.cozystudioscore.worldgen.MysticalCaveVinesBiomeInjector.register();
        net.cozystudios.cozystudioscore.compat.perfectplushies.PhomesteadSlotExtender.register();
        net.cozystudios.cozystudioscore.compat.perfectplushies.MobPlushieExtender.register();
        net.cozystudios.cozystudioscore.compat.perfectplushies.PhomesteadTraderCompat.register();
        net.cozystudios.cozystudioscore.compat.sophisticatedstorage.SophisticatedUnpackHandler.register();
        net.cozystudios.cozystudioscore.compat.candlelight.CandlelightRingTrinketHandler.register();
        net.cozystudios.cozystudioscore.compat.brewery.BrewmasterCompat.register();
        net.cozystudios.cozystudioscore.compat.watercompat.ClutterGiantLilyPadPlacer.register();
        net.cozystudios.cozystudioscore.util.MeleonEasterEgg.register();
        net.cozystudios.cozystudioscore.compat.mcaccel.McAccelLogSuppressor.init();

        Fluidlogging.Internal.initialize();
        net.cozystudios.cozystudioscore.config.ModConfig.get().fluidloggingConfig.enableFluidPermeability =
                net.cozystudios.cozystudioscore.fluidlogging.config.Config.isPermeabilityEnabledRaw();
        ArgumentTypeRegistry.registerArgumentType(
                Fluidlogging.id("fluid_state"),
                FluidStateArgument.class,
                ConstantArgumentSerializer.of(FluidStateArgument::fluid)
        );
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, env) ->
                SetFluidCommand.register(dispatcher, buildContext));
        ServerLifecycleEvents.SERVER_STARTED.register(server -> Config.compile());
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            if (success) Config.compile();
        });

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            GeneralConfig config = GeneralConfig.get();
            if (config.maxStackSizeOverride >= 16 && config.maxStackSizeOverride <= 64) {
                fixStackSizes(config.maxStackSizeOverride);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();

            var state = net.cozystudios.cozystudioscore.save.FirstJoinGiftState.get(server);
            if (state.markIfNew(player.getUuid())) {
                ItemStack gift = new ItemStack(net.cozystudios.cozystudioscore.item.ModItems.GOLDEN_LEAF);

                if (!player.getInventory().insertStack(gift)) {
                    player.dropItem(gift, false);
                }
            }
        });


        LOGGER.info("Cozy Studios Core initialized!");
    }

    private void fixStackSizes(int newMax) {
        int changed = 0;
        for (Item item : Registries.ITEM) {
            if (item.getMaxCount() == 16) {
                try {
                    Field field = null;
                    Class<?> cls = item.getClass();

                    while (cls != null && field == null) {
                        for (Field f : cls.getDeclaredFields()) {
                            if (f.getName().equals("maxCount") || f.getName().equals("field_8013")) {
                                field = f;
                                break;
                            }
                        }
                        cls = cls.getSuperclass();
                    }

                    if (field == null) {
                        throw new NoSuchFieldException("maxCount not found in hierarchy");
                    }

                    field.setAccessible(true);
                    field.set(item, newMax);
                    changed++;

                } catch (Exception e) {
                    LOGGER.error("Failed to update stack size for {}: {}",
                            Registries.ITEM.getId(item), e.toString());
                }
            }
        }
    }
}