package net.cozystudios.cozystudioscore.fluidlogging.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.command.ServerCommandSource;

public class FluidStateArgument implements ArgumentType<FluidInput> {
    private static final Collection<String> EXAMPLES = Arrays.asList("water", "minecraft:water", "water[foo=bar]");
    private final RegistryWrapper<Fluid> fluids;

    public FluidStateArgument(CommandRegistryAccess commandBuildContext) {
        this.fluids = commandBuildContext.createWrapper(RegistryKeys.FLUID);
    }

    public static FluidStateArgument fluid(CommandRegistryAccess commandBuildContext) {
        return new FluidStateArgument(commandBuildContext);
    }

    @Override
    public FluidInput parse(StringReader stringReader) throws CommandSyntaxException {
        FluidStateParser.FluidResult result = FluidStateParser.parseForFluid(this.fluids, stringReader);
        return new FluidInput(result.fluidState(), result.properties().keySet());
    }

    public static FluidInput getFluid(CommandContext<ServerCommandSource> commandContext, String string) {
        return commandContext.getArgument(string, FluidInput.class);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return FluidStateParser.fillSuggestions(this.fluids, suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
