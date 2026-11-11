package net.cozystudios.cozystudioscore.compat.brewery;

import com.google.common.collect.ImmutableSet;
import net.cozystudios.cozystudioscore.CozyStudiosCore;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.poi.PointOfInterestType;

public class BrewmasterCompat {
    public static final String BREWERY_MOD_ID = "brewery";
    public static final String FARM_AND_CHARM_MOD_ID = "farm_and_charm";

    public static final Identifier POI_ID = new Identifier(CozyStudiosCore.MOD_ID, "brewmaster_poi");
    public static final Identifier PROFESSION_ID = new Identifier(BREWERY_MOD_ID, "brewer");

    public static final RegistryKey<PointOfInterestType> POI_KEY =
            RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, POI_ID);

    public static PointOfInterestType BREWMASTER_POI;
    public static VillagerProfession BREWMASTER;

    public static void register() {
        if (!FabricLoader.getInstance().isModLoaded(BREWERY_MOD_ID)) {
            return;
        }

        Block barCounter = Registries.BLOCK.get(new Identifier(BREWERY_MOD_ID, "bar_counter"));
        if (barCounter == Registries.BLOCK.get(new Identifier("minecraft", "air"))) {
            CozyStudiosCore.LOGGER.warn("Brewery is loaded but brewery:bar_counter was not found; skipping Brewmaster compat.");
            return;
        }

        BREWMASTER_POI = PointOfInterestHelper.register(POI_ID, 1, 1, barCounter);

        BREWMASTER = Registry.register(
                Registries.VILLAGER_PROFESSION,
                PROFESSION_ID,
                new VillagerProfession(
                        "brewmaster",
                        entry -> entry.matchesKey(POI_KEY),
                        entry -> entry.matchesKey(POI_KEY),
                        ImmutableSet.of(),
                        ImmutableSet.of(),
                        SoundEvents.ENTITY_VILLAGER_WORK_FARMER
                )
        );

        registerTrades();
    }

    private static Identifier brewery(String path) {
        return new Identifier(BREWERY_MOD_ID, path);
    }

    private static Identifier fac(String path) {
        return new Identifier(FARM_AND_CHARM_MOD_ID, path);
    }

    private static void registerTrades() {
        TradeOfferHelper.registerVillagerOffers(BREWMASTER, 1, factories -> {
            factories.add(new EmeraldToItemOffer(brewery("hops_seeds"), 2, 3, 16, 2));
            factories.add(new EmeraldToItemOffer(fac("barley_seeds"), 2, 3, 16, 2));
            factories.add(new EmeraldToItemOffer(fac("oat_seeds"), 2, 3, 16, 2));
            factories.add(new EmeraldToItemOffer(fac("kernels"), 2, 3, 16, 2));
        });

        TradeOfferHelper.registerVillagerOffers(BREWMASTER, 2, factories -> {
            factories.add(new EmeraldToItemOffer(brewery("hops"), 4, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(fac("barley"), 4, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(fac("oat"), 4, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(fac("corn"), 4, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(fac("yeast"), 3, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(brewery("dried_barley"), 3, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(brewery("dried_wheat"), 3, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(brewery("dried_oat"), 3, 2, 12, 10));
            factories.add(new EmeraldToItemOffer(brewery("dried_corn"), 3, 2, 12, 10));
        });

        TradeOfferHelper.registerVillagerOffers(BREWMASTER, 3, factories -> {
            factories.add(new EmeraldToItemOffer(brewery("pork_knuckle"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("pretzel"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("dumplings"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("sausage"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("gingerbread"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("mashed_potatoes"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("fried_chicken"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("half_chicken"), 7, 1, 10, 20));
            factories.add(new EmeraldToItemOffer(brewery("potato_salad"), 7, 1, 10, 20));
        });

        TradeOfferHelper.registerVillagerOffers(BREWMASTER, 4, factories -> {
            factories.add(new EmeraldToItemOffer(brewery("beer_barley"), 4, 1, 8, 30));
            factories.add(new EmeraldToItemOffer(brewery("beer_wheat"), 4, 1, 8, 30));
            factories.add(new EmeraldToItemOffer(brewery("beer_oat"), 4, 1, 8, 30));
            factories.add(new EmeraldToItemOffer(brewery("beer_hops"), 5, 1, 8, 30));
            factories.add(new EmeraldToItemOffer(brewery("beer_nettle"), 5, 1, 8, 30));
            factories.add(new EmeraldToItemOffer(brewery("beer_haley"), 6, 1, 6, 30));
        });

        TradeOfferHelper.registerVillagerOffers(BREWMASTER, 5, factories -> {
            factories.add(new EmeraldToItemOffer(brewery("brewfest_hat"), 10, 1, 3, 30));
            factories.add(new EmeraldToItemOffer(brewery("brewfest_hat_red"), 10, 1, 3, 30));
            factories.add(new EmeraldToItemOffer(brewery("brewfest_regalia"), 10, 1, 3, 30));
            factories.add(new EmeraldToItemOffer(brewery("brewfest_dress"), 10, 1, 3, 30));
            factories.add(new EmeraldToItemOffer(brewery("brewfest_blouse"), 10, 1, 3, 30));
            factories.add(new EmeraldToItemOffer(brewery("brewfest_trousers"), 10, 1, 3, 30));
            factories.add(new EmeraldToItemOffer(brewery("brewfest_boots"), 10, 1, 3, 30));
            factories.add(new EmeraldToItemOffer(brewery("brewfest_shoes"), 10, 1, 3, 30));
        });
    }

    private record EmeraldToItemOffer(
            Identifier sellId, int price, int sellCount, int maxUses, int experience
    ) implements TradeOffers.Factory {
        @Override
        public TradeOffer create(Entity entity, Random random) {
            Item sell = Registries.ITEM.get(this.sellId);
            if (sell == Items.AIR) return null;
            return new TradeOffer(
                    new ItemStack(Items.EMERALD, this.price),
                    new ItemStack(sell, this.sellCount),
                    this.maxUses,
                    this.experience,
                    0.05f
            );
        }
    }
}
