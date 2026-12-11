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

import java.util.concurrent.CompletableFuture;

public class RegionArgument {
    public static final DynamicCommandExceptionType INVALID_REGION = new DynamicCommandExceptionType(o -> Component.literal("Invalid region id: " + o));

    public static class Supplier implements ArgumentTypeSupplier<CommandSourceStack, Region, String> {
        public ArgumentType<String> get() {
            return StringArgument.string();
        }

        public SuggestionProvider<CommandSourceStack> getSuggestionProvider() {
            return SuggestionProviders.serverOnly(new RegionArgument.SuggestionsProvider());
        }
    }

    public static class TypeConverter implements ArgumentTypeConverter<CommandSourceStack, String, Region> {
        public Region convert(CommandContext<CommandSourceStack> commandContext, String argString) throws CommandSyntaxException {
            StringReader reader = new StringReader(argString);

            if (!reader.canRead()) {
                reader.skip();
            }

            while (reader.canRead()) {
                reader.skip();
            }

            if (RegionManager.REGIONS != null) {
                boolean regionExists = RegionManager.REGIONS.id_to_minmax.containsKey(argString);
                if (!regionExists) {
                    throw INVALID_REGION.createWithContext(reader, argString);
                }
            }

            return new Region(argString);
        }
    }

    public static final class SuggestionsProvider implements ServerOnlyCustomSuggestion {

        @Override
        public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
            if (RegionManager.REGIONS != null) {
                for (String region : RegionManager.REGIONS.id_to_minmax.keySet()) {
                    builder.suggest(region);
                }
            }

            return builder.buildFuture();
        }

    }
}
