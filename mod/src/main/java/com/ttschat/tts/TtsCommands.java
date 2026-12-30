package com.ttschat.tts;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.ttschat.mc.Mc;
import com.ttschat.mc.Texts;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerPlayer;

/** /tts opens the menu. Direct selection: /tts <provider> <language> <gender> <variant>. */
public final class TtsCommands {
    private TtsCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root = Commands.literal("tts")
            .executes(context -> run(context, TtsService::openMenu))
            .then(Commands.literal("off").executes(context -> run(context, TtsService::disable)));
        for (VoiceProvider provider : VoiceProvider.values()) {
            root.then(Commands.literal(provider.id)
                .then(Commands.argument("language", StringArgumentType.string())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(TtsPresets.suggestionLanguages(), builder))
                    .then(branch(provider, "feminine", 3))
                    .then(branch(provider, "masculine", 2))));
        }
        dispatcher.register(root);
    }

    private static int run(CommandContext<CommandSourceStack> context, java.util.function.Consumer<ServerPlayer> action) {
        ServerPlayer player = Mc.player(context.getSource());
        if (player == null) {
            Mc.reply(context.getSource(), Texts.literal("Only players can use /tts.").withStyle(ChatFormatting.RED));
            return 0;
        }
        action.accept(player);
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> branch(VoiceProvider provider, String gender, int maxVariant) {
        return Commands.literal(gender)
            .then(Commands.argument("variant", IntegerArgumentType.integer(1, maxVariant))
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(TtsPresets.suggestionVariants(maxVariant), builder))
                .executes(context -> {
                    int mode = TtsPresets.modeFromSelection(gender, IntegerArgumentType.getInteger(context, "variant"));
                    TtsPresets.VoiceLanguage language = TtsPresets.languageFromInput(StringArgumentType.getString(context, "language"));
                    if (mode < 0) {
                        Mc.reply(context.getSource(), Texts.translatable("tts.invalid_voice").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    if (language == null) {
                        Mc.reply(context.getSource(), Texts.translatable("tts.invalid_language").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    return run(context, player -> TtsService.select(player, provider, language.ordinal(), mode));
                }));
    }
}
