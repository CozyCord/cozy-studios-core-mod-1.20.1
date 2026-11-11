package net.cozystudios.cozystudioscore.fluidlogging.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.cozystudios.cozystudioscore.fluidlogging.Fluidlogging;
import net.cozystudios.cozystudioscore.fluidlogging.commands.arguments.FluidInput;
import net.cozystudios.cozystudioscore.fluidlogging.commands.arguments.FluidStateArgument;
import net.minecraft.block.Block;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class SetFluidCommand {

    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Text.translatable("commands.setfluid.failed"));

    public static void register(CommandDispatcher<ServerCommandSource> d, CommandRegistryAccess buildContext) {
        d.register(CommandManager.literal("setfluid")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                        .then(CommandManager.argument("fluid", FluidStateArgument.fluid(buildContext))
                                .executes(SetFluidCommand::setFluid)
                        )
                )
        );
    }

    private static int setFluid(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        BlockPos pos = BlockPosArgumentType.getLoadedBlockPos(context, "pos");
        FluidInput fluid = FluidStateArgument.getFluid(context, "fluid");

        boolean success = fluid.place(context.getSource().getWorld(), pos, Block.NOTIFY_LISTENERS | Fluidlogging.UPDATE_SCHEDULE_FLUID_TICK);
        if (!success)
            throw ERROR_FAILED.create();

        source.sendFeedback(
                () -> Text.translatable("commands.setfluid.success", pos.getX(), pos.getY(), pos.getZ()),
                true
        );
        return 1;
    }

}
