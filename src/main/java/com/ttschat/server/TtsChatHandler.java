package com.ttschat.server;

import com.ttschat.network.TtsChatNetwork;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.ServerChatEvent;

/** Turns a TTS player's chat message into speech instead of a chat line. */
public final class TtsChatHandler {
    private static final int MAX_LENGTH = 1000;

    private TtsChatHandler() {
    }

    public static void onServerChat(ServerChatEvent event) {
        TtsChatSavedData data = TtsChatSavedData.get(event.getPlayer().server);
        if (!data.isTtsPlayer(event.getPlayer().getUUID())) {
            return;
        }

        event.setCanceled(true);

        String text = event.getRawText().trim();
        if (text.isBlank()) {
            return;
        }

        if (text.length() > MAX_LENGTH) {
            event.getPlayer().sendSystemMessage(Component.translatable("command.ttschat.voice.too_long"));
            return;
        }

        int mode = data.getVoiceMode(event.getPlayer().getUUID());
        TtsChatPresetResolver.VoiceLanguage language = data.getVoiceLanguage(event.getPlayer().getUUID());
        if (language == null) {
            language = TtsChatPresetResolver.VoiceLanguage.ENGLISH;
        }
        String voiceName = TtsChatPresetResolver.resolveVoiceName(language, mode);
        String pitch = TtsChatPresetResolver.resolvePitch(mode);
        TtsChatNetwork.playTts(event.getPlayer(), text, voiceName, pitch);
    }
}
