package com.ttschat.client.tts;

import com.ttschat.client.ClientSmoke;
import com.ttschat.mc.Texts;
import com.ttschat.tts.TtsPresets;
import com.ttschat.tts.TtsPresets.VoiceLanguage;
import com.ttschat.tts.VoiceProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public final class VoiceClient {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "ttschat-voice");
            thread.setDaemon(true);
            return thread;
        }
    });
    private static VoiceProvider failedProvider;

    private VoiceClient() {
    }

    public static void speak(String text, VoiceProvider provider, VoiceLanguage language, int mode) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isBlank()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        var connection = minecraft.getConnection();
        if (connection == null) {
            return;
        }
        // Read Minecraft state on the main thread before handing the snapshot to the worker.
        Set<String> players = new HashSet<>();
        for (var player : connection.getOnlinePlayers()) {
            //#if MC>=1.21.9
            players.add(player.getProfile().name().toLowerCase(Locale.ROOT));
            //#else
            //$$ players.add(player.getProfile().getName().toLowerCase(Locale.ROOT));
            //#endif
        }
        EXECUTOR.execute(() -> synthesizeAndPlay(trimmed, provider, language, mode, players));
    }

    private static void synthesizeAndPlay(String text, VoiceProvider provider, VoiceLanguage language,
                                          int mode, Set<String> players) {
        try {
            String spoken = SpeechText.prepare(text, language, players);
            byte[] pcm = switch (provider) {
                case TTSTOOL -> CloudTts.synthesize(spoken, TtsPresets.resolveVoiceName(language, mode), TtsPresets.resolvePitch(mode));
                case SPEECHSTER -> SpeechSterTts.synthesize(spoken, language, mode);
            };
            ClientSmoke.synthesized(pcm.length + " bytes, voice chat ready=" + VoiceChatFeed.isReady());
            if (VoiceChatFeed.isReady()) {
                VoiceChatFeed.enqueue(pcm);
                if (VoiceChatFeed.wantsLocalMonitor()) {
                    LocalPlayback.play(pcm);
                }
            } else {
                LocalPlayback.play(pcm);
            }
            failedProvider = null;
        } catch (IOException | RuntimeException exception) {
            ClientSmoke.log("synth/playback problem: " + exception);
            if (failedProvider != provider) {
                failedProvider = provider;
                showClientMessage(Texts.translatable("tts.failed." + provider.id)
                    .withStyle(ChatFormatting.RED));
            }
        }
    }

    private static void showClientMessage(Component message) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (minecraft.player != null) {
                //#if MC>=26.1
                minecraft.player.sendSystemMessage(message);
                //#else
                //$$ minecraft.player.displayClientMessage(message, false);
                //#endif
            }
        });
    }
}
