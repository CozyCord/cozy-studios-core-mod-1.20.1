package net.cozystudios.cozystudioscore.compat.watercompat;

import net.cozystudios.cozystudioscore.CozyStudiosCore;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class ClutterGiantLilyPadPlacer {

    private static final int SEARCH_RADIUS = 3;

    private static boolean enabled = false;
    private static Item giantLilyPadItem;
    private static Block giantLilyPadBlock;
    private static EnumProperty directionsProperty;
    private static Enum dirSW, dirNW, dirSE, dirNE;

    private ClutterGiantLilyPadPlacer() {}

    public static void register() {
        if (!FabricLoader.getInstance().isModLoaded("clutter")) return;
        if (!initReflection()) {
            CozyStudiosCore.LOGGER.warn("ClutterGiantLilyPadPlacer: reflection failed — Clutter class layout changed?");
            return;
        }
        enabled = true;
        UseBlockCallback.EVENT.register(ClutterGiantLilyPadPlacer::handle);
    }

    private static boolean initReflection() {
        try {
            Class<?> itemClass = Class.forName("net.emilsg.clutter.item.custom.GiantLilyPadItem");
            Class<?> modItems = Class.forName("net.emilsg.clutter.item.ModItems");
            Field itemField = modItems.getField("GIANT_LILY_PAD");
            Object raw = itemField.get(null);
            if (raw instanceof Item) {
                giantLilyPadItem = (Item) raw;
            } else {
                giantLilyPadItem = findItemInstance(modItems, itemClass);
                if (giantLilyPadItem == null) return false;
            }

            Class<?> blockClass = Class.forName("net.emilsg.clutter.block.custom.plants.GiantLilyPadBlock");
            Class<?> modBlocks = Class.forName("net.emilsg.clutter.block.ModBlocks");
            Field blockField = modBlocks.getField("GIANT_LILY_PAD");
            giantLilyPadBlock = (Block) blockField.get(null);

            Field propField = blockClass.getField("LILY_PAD_DIRECTIONS");
            directionsProperty = (EnumProperty) propField.get(null);

            Class<?> enumClass = Class.forName("net.emilsg.clutter.block.custom.plants.GiantLilyPadBlock$LilyPadDirections");
            Method valueOf = enumClass.getMethod("valueOf", String.class);
            dirSW = (Enum) valueOf.invoke(null, "SOUTH_WEST");
            dirNW = (Enum) valueOf.invoke(null, "NORTH_WEST");
            dirSE = (Enum) valueOf.invoke(null, "SOUTH_EAST");
            dirNE = (Enum) valueOf.invoke(null, "NORTH_EAST");
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static Item findItemInstance(Class<?> container, Class<?> itemClass) {
        for (Field f : container.getFields()) {
            try {
                Object v = f.get(null);
                if (itemClass.isInstance(v)) return (Item) v;
            } catch (ReflectiveOperationException ignored) {}
        }
        return null;
    }

    private static ActionResult handle(PlayerEntity player, World world, net.minecraft.util.Hand hand, net.minecraft.util.hit.BlockHitResult hit) {
        if (!enabled) return ActionResult.PASS;
        ItemStack stack = player.getStackInHand(hand);
        if (stack.getItem() != giantLilyPadItem) return ActionResult.PASS;

        BlockPos clickedPos = hit.getBlockPos();

        BlockPos waterRef;
        if (world.getFluidState(clickedPos).isIn(WaterCompat.LILY_PAD_PLACEABLE)) {
            waterRef = clickedPos;
        } else {
            waterRef = findNearestTaggedWater(world, clickedPos);
            if (waterRef == null) return ActionResult.PASS;
        }

        BlockPos anchor = findFittingAnchor(world, waterRef);
        if (anchor == null) return ActionResult.FAIL;

        if (!world.isClient) {
            BlockState defaultState = giantLilyPadBlock.getDefaultState();
            BlockPos padAnchor = anchor.up();
            world.setBlockState(padAnchor, withDir(defaultState, dirSW), Block.NOTIFY_ALL);
            world.setBlockState(padAnchor.north(), withDir(defaultState, dirNW), Block.NOTIFY_ALL);
            world.setBlockState(padAnchor.east(), withDir(defaultState, dirSE), Block.NOTIFY_ALL);
            world.setBlockState(padAnchor.north().east(), withDir(defaultState, dirNE), Block.NOTIFY_ALL);

            if (!player.getAbilities().creativeMode) stack.decrement(1);
            player.incrementStat(Stats.USED.getOrCreateStat(giantLilyPadItem));
            world.playSound(null, clickedPos, SoundEvents.BLOCK_LILY_PAD_PLACE, SoundCategory.BLOCKS, 1.0f, 1.0f);
        }
        return ActionResult.SUCCESS;
    }

    @SuppressWarnings("unchecked")
    private static BlockState withDir(BlockState state, Enum direction) {
        return state.with(directionsProperty, (Comparable) direction);
    }

    private static boolean fitsAt(World world, BlockPos waterAnchor) {
        BlockPos[] waters = { waterAnchor, waterAnchor.north(), waterAnchor.east(), waterAnchor.north().east() };
        for (BlockPos w : waters) {
            if (!world.getFluidState(w).isIn(WaterCompat.LILY_PAD_PLACEABLE)) return false;
            BlockState above = world.getBlockState(w.up());
            if (!above.isAir() || !above.isReplaceable()) return false;
        }
        return true;
    }

    private static BlockPos findFittingAnchor(World world, BlockPos waterRef) {
        BlockPos[] candidates = {
                waterRef,
                waterRef.south(),
                waterRef.west(),
                waterRef.south().west()
        };
        for (BlockPos anchor : candidates) {
            if (fitsAt(world, anchor)) return anchor;
        }
        for (int r = 1; r <= SEARCH_RADIUS; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    BlockPos alt = waterRef.add(dx, 0, dz);
                    if (!world.getFluidState(alt).isIn(WaterCompat.LILY_PAD_PLACEABLE)) continue;
                    BlockPos[] altCandidates = {
                            alt, alt.south(), alt.west(), alt.south().west()
                    };
                    for (BlockPos anchor : altCandidates) {
                        if (fitsAt(world, anchor)) return anchor;
                    }
                }
            }
        }
        return null;
    }

    private static BlockPos findNearestTaggedWater(World world, BlockPos center) {
        for (int r = 0; r <= SEARCH_RADIUS; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    for (int dy = 0; dy >= -1; dy--) {
                        BlockPos candidate = center.add(dx, dy, dz);
                        if (world.getFluidState(candidate).isIn(WaterCompat.LILY_PAD_PLACEABLE)) {
                            return candidate;
                        }
                    }
                }
            }
        }
        return null;
    }
}
