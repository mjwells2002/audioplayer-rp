package xyz.breadloaf.audioplayerroleplay.modules.RandomizedPlayback.argument;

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
import xyz.breadloaf.audioplayerroleplay.modules.RandomizedPlayback.PlaylistFile;
import xyz.breadloaf.audioplayerroleplay.modules.RandomizedPlayback.PlaylistManager;

import java.util.concurrent.CompletableFuture;

public class PlaylistArg {
    public static final DynamicCommandExceptionType INVALID_PLAYLIST = new DynamicCommandExceptionType(o -> Component.literal("Invalid playlist id: " + o));

    public static class Supplier implements ArgumentTypeSupplier<CommandSourceStack, PlaylistFile.Playlist, String> {
        public ArgumentType<String> get() {
            return StringArgument.string();
        }

        public SuggestionProvider<CommandSourceStack> getSuggestionProvider() {
            return SuggestionProviders.serverOnly(new SuggestionsProvider());
        }
    }

    public static class TypeConverter implements ArgumentTypeConverter<CommandSourceStack, String, PlaylistFile.Playlist> {
        public PlaylistFile.Playlist convert(CommandContext<CommandSourceStack> commandContext, String argString) throws CommandSyntaxException {
            StringReader reader = new StringReader(argString);

            if (PlaylistManager.PLAYLISTS != null) {
                boolean regionExists = PlaylistManager.PLAYLISTS.playlists.containsKey(argString);
                if (!regionExists) {
                    throw INVALID_PLAYLIST.createWithContext(reader, argString);
                }
            }

            return PlaylistManager.getPlaylist(argString);
        }
    }

    public static final class SuggestionsProvider implements ServerOnlyCustomSuggestion {

        @Override
        public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
            if (PlaylistManager.PLAYLISTS != null) {
                for (String playlist : PlaylistManager.PLAYLISTS.playlists.keySet()) {
                    builder.suggest(playlist);
                }
            }

            return builder.buildFuture();
        }

    }
}
