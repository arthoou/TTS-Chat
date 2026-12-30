package com.ttschat.tts;

import com.ttschat.mc.Mc;
import com.ttschat.mc.Texts;
import com.ttschat.network.TtsNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * What a player with a TTS voice selected types is sent to their own client, which speaks
 * it through the voice chat. The line does not reach the chat.
 */
public final class TtsService {
    public static final int MAX_LENGTH = 1000;

    private TtsService() {
    }

    public static boolean isActive(ServerPlayer player) {
        return TtsStore.get(player.getUUID()).mode > 0;
    }

    /** @return whether the line was taken as speech (the caller then cancels the chat message) */
    public static boolean speak(ServerPlayer player, String rawText) {
        if (!isActive(player)) {
            return false;
        }
        String text = rawText.trim();
        if (text.isBlank()) {
            return true;
        }
        if (text.length() > MAX_LENGTH) {
            error(player, "tts.too_long", MAX_LENGTH);
            return true;
        }
        TtsStore.Entry entry = TtsStore.get(player.getUUID());
        if (!TtsNetwork.speak(player, text, entry.provider, language(entry).ordinal(), entry.mode)) {
            error(player, "tts.client_missing");
        }
        return true;
    }

    public static TtsPresets.VoiceLanguage language(TtsStore.Entry entry) {
        try {
            return TtsPresets.VoiceLanguage.valueOf(entry.language);
        } catch (IllegalArgumentException | NullPointerException e) {
            return TtsPresets.VoiceLanguage.ENGLISH;
        }
    }

    public static void disable(ServerPlayer player) {
        TtsStore.set(player.getUUID(), VoiceProvider.TTSTOOL, "ENGLISH", 0);
        ok(player, Texts.translatable("tts.disabled"));
    }

    /** Both command and menu selections pass through the same validation. */
    public static void select(ServerPlayer player, VoiceProvider provider, int languageIndex, int mode) {
        if (provider == null) {
            return;
        }
        if (mode == 0) {
            disable(player);
            return;
        }
        var language = TtsPresets.VoiceLanguage.fromOrdinal(languageIndex);
        if (mode < 1 || mode > TtsPresets.MODE_MASCULINE_2 || language == null) {
            return;
        }
        TtsStore.set(player.getUUID(), provider, language.name(), mode);
        ok(player, Texts.translatable("tts.enabled_selection", TtsPresets.selectionComponent(provider, language, mode)));
    }

    public static void openMenu(ServerPlayer player) {
        TtsStore.Entry entry = TtsStore.get(player.getUUID());
        int language = entry.mode > 0 ? language(entry).ordinal() : -1;
        if (!TtsNetwork.openTtsMenu(player, entry.provider, language, entry.mode)) {
            error(player, "tts.client_missing");
        }
    }

    private static void ok(ServerPlayer player, Component text) {
        Mc.send(player, text);
    }

    private static void error(ServerPlayer player, String key, Object... args) {
        Mc.send(player, Texts.translatable(key, args).withStyle(ChatFormatting.RED));
    }
}
