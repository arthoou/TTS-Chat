package com.ttschat.command;

import com.ttschat.network.TtsChatNetwork;
import com.ttschat.server.TtsChatPresetResolver;
import com.ttschat.server.TtsChatSavedData;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /tts alone opens the setup menu on the client (the choice comes back as a
 * packet). /tts off and /tts <gender> <variant> <language> do the same
 * thing straight from chat.
 */
public final class TtsChatCommands {
    private TtsChatCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tts")
            .requires(source -> source.getEntity() instanceof ServerPlayer)
            .executes(TtsChatCommands::openMenu)
            .then(Commands.literal("off").executes(TtsChatCommands::turnOff))
            .then(buildVoiceSelectionBranch("feminine", 3))
            .then(buildVoiceSelectionBranch("masculine", 2)));
    }

    private static int openMenu(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        TtsChatSavedData data = TtsChatSavedData.get(player.server);
        TtsChatPresetResolver.VoiceLanguage language = data.getVoiceLanguage(player.getUUID());
        TtsChatNetwork.openMenu(player, data.getVoiceMode(player.getUUID()), language == null ? -1 : language.ordinal());
        return 1;
    }

    private static int turnOff(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        TtsChatSavedData.get(player.server).setVoiceMode(player.getUUID(), 0);
        context.getSource().sendSuccess(() -> Component.translatable("command.ttschat.voice.disabled"), false);
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildVoiceSelectionBranch(String gender, int maxVariant) {
        return Commands.literal(gender)
            .then(Commands.argument("variant", IntegerArgumentType.integer(1, maxVariant))
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(TtsChatPresetResolver.suggestionVariants(maxVariant), builder))
                .then(Commands.argument("language", StringArgumentType.string())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(TtsChatPresetResolver.suggestionLanguages(), builder))
                    .executes(context -> setVoice(
                        context,
                        TtsChatPresetResolver.modeFromSelection(gender, IntegerArgumentType.getInteger(context, "variant")),
                        StringArgumentType.getString(context, "language")))));
    }

    private static int setVoice(CommandContext<CommandSourceStack> context, int mode, String languageInput) throws CommandSyntaxException {
        if (mode < 0) {
            context.getSource().sendFailure(Component.translatable("command.ttschat.voice.invalid_voice"));
            return 0;
        }

        TtsChatPresetResolver.VoiceLanguage language = TtsChatPresetResolver.languageFromInput(languageInput);
        if (language == null) {
            context.getSource().sendFailure(Component.translatable("command.ttschat.voice.invalid_language"));
            return 0;
        }

        ServerPlayer player = context.getSource().getPlayerOrException();
        TtsChatSavedData data = TtsChatSavedData.get(player.server);
        data.setVoiceMode(player.getUUID(), mode);
        data.setVoiceLanguage(player.getUUID(), language);
        context.getSource().sendSuccess(() -> Component.translatable(
            "command.ttschat.voice.enabled_selection",
            TtsChatPresetResolver.selectionComponent(mode, language)
        ), false);
        return 1;
    }
}
