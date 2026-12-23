package com.ttschat.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

public final class TtsChatVoiceClient {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "ttschat-voice");
            thread.setDaemon(true);
            return thread;
        }
    });
    private static final AtomicBoolean failureShown = new AtomicBoolean();

    private TtsChatVoiceClient() {
    }

    public static void speak(String text, String voiceName, String pitch) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isBlank()) {
            return;
        }

        EXECUTOR.execute(() -> synthesizeAndPlay(trimmed, voiceName == null ? "" : voiceName.trim(), pitch == null ? "" : pitch.trim()));
    }

    /**
     * Everything happens inside the game: the cloud voice is fetched and decoded to PCM, then
     * either handed to the voice chat (it goes out as your own voice) or played on the default
     * sound output when there is no voice chat to speak through.
     */
    private static void synthesizeAndPlay(String text, String voiceName, String pitch) {
        try {
            byte[] pcm = CloudTts.synthesize(text, voiceName, pitch);
            if (TtsChatVoiceChat.isReady()) {
                TtsChatVoiceChat.enqueue(pcm);
                if (TtsChatVoiceChat.wantsLocalMonitor()) {
                    LocalPlayback.play(pcm);
                }
            } else {
                LocalPlayback.play(pcm);
            }
            failureShown.set(false);
        } catch (IOException | RuntimeException exception) {
            if (failureShown.compareAndSet(false, true)) {
                showClientMessage(Component.translatable("message.ttschat.voice_failed")
                    .withStyle(ChatFormatting.RED));
            }
        }
    }

    private static void showClientMessage(Component message) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(message, false);
            }
        });
    }
}
