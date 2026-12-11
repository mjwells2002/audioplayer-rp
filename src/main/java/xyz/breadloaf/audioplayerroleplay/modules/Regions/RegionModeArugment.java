package xyz.breadloaf.audioplayerroleplay.modules.Regions;


import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.maxhenkel.admiral.argumenttype.ArgumentTypeConverter;
import de.maxhenkel.admiral.argumenttype.ArgumentTypeSupplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;


public class RegionModeArugment {
    public static final DynamicCommandExceptionType INVALID_REGION_MODE = new DynamicCommandExceptionType(o -> Component.literal("Invalid region mode: " + o));

    public static class Supplier implements ArgumentTypeSupplier<CommandSourceStack, RegionMode, String> {
        public ArgumentType<String> get() {
            return StringArgument.string();
        }

        public SuggestionProvider<CommandSourceStack> getSuggestionProvider() {
            return SuggestionProviders.serverOnly(new RegionModeArugment.SuggestionsProvider());
        }
    }

    public static class TypeConverter implements ArgumentTypeConverter<CommandSourceStack, String, RegionMode> {
        public RegionMode convert(CommandContext<CommandSourceStack> commandContext, String s) throws CommandSyntaxException {
            StringReader reader = new StringReader(s);
            int argBeginning = reader.getCursor();
            if (!reader.canRead()) {
                reader.skip();
            }

            while (reader.canRead() && (Character.isLetter(reader.peek()) || reader.peek() == '_')) {
                reader.skip();
            }

            String argString = reader.getString().substring(argBeginning, reader.getCursor());


            try {
                return RegionMode.valueOf(argString);
            } catch (IllegalArgumentException ignored) {
                throw INVALID_REGION_MODE.createWithContext(reader, argString);
            }
        }
    }

    public static final class SuggestionsProvider implements ServerOnlyCustomSuggestion {

        @Override
        public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
            Arrays.stream(RegionMode.values()).map(RegionMode::toString).forEach(builder::suggest);
            return builder.buildFuture();
        }

    }
}
