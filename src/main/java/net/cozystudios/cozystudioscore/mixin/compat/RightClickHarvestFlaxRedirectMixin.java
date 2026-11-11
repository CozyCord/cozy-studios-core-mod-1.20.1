package net.cozystudios.cozystudioscore.mixin.compat;

import net.cozystudios.cozystudioscore.CozyStudiosCore;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

@Pseudo
@Mixin(targets = "io.github.jamalam360.rightclickharvest.RightClickHarvest", remap = false)
public class RightClickHarvestFlaxRedirectMixin {

    private static final ThreadLocal<Boolean> cozy$reentering = ThreadLocal.withInitial(() -> false);
    private static volatile Method cozy$onBlockUseMethod;
    private static volatile boolean cozy$reflectionFailed;

    @Inject(method = "onBlockUse", at = @At("HEAD"), cancellable = true, require = 0)
    private static void cozy$redirectFlaxUpperToLower(PlayerEntity player, World world, Hand hand,
                                                      BlockHitResult hit, boolean radius,
                                                      CallbackInfoReturnable<ActionResult> cir) {
        if (cozy$reentering.get() || cozy$reflectionFailed) return;

        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        var id = Registries.BLOCK.getId(state.getBlock());
        if (!"supplementaries".equals(id.getNamespace()) || !"flax".equals(id.getPath())) return;
        if (!state.contains(Properties.DOUBLE_BLOCK_HALF)) return;
        if (state.get(Properties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.UPPER) return;

        BlockPos lowerPos = pos.down();
        BlockState lowerState = world.getBlockState(lowerPos);
        if (lowerState.getBlock() != state.getBlock()) return;
        if (lowerState.get(Properties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER) return;

        try {
            Method m = cozy$onBlockUseMethod;
            if (m == null) {
                Class<?> cls = Class.forName("io.github.jamalam360.rightclickharvest.RightClickHarvest");
                m = cls.getDeclaredMethod("onBlockUse", PlayerEntity.class, World.class, Hand.class,
                        BlockHitResult.class, boolean.class);
                cozy$onBlockUseMethod = m;
            }
            BlockHitResult redirected = new BlockHitResult(
                    hit.getPos(), hit.getSide(), lowerPos, hit.isInsideBlock());
            cozy$reentering.set(true);
            try {
                ActionResult result = (ActionResult) m.invoke(null, player, world, hand, redirected, radius);
                cir.setReturnValue(result);
            } finally {
                cozy$reentering.set(false);
            }
        } catch (Throwable t) {
            cozy$reflectionFailed = true;
            CozyStudiosCore.LOGGER.error("[FlaxRedirect] reflection failed, disabling redirect: {}", t.toString());
        }
    }
}
