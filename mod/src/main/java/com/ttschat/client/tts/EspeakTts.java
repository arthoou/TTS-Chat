package com.ttschat.client.tts;

import com.ttschat.tts.VoiceProvider;
import com.ttschat.tts.TtsPresets.VoiceLanguage;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

final class EspeakTts {
    private EspeakTts() {
    }

    static byte[] synthesize(String text, VoiceLanguage language, int mode) throws IOException {
        String voice = language.espeakVoice + "+" + VoiceProvider.ESPEAK.speaker(language, mode);
        // Only fixed arguments reach the executable. Chat is plain UTF-8 on stdin, never a shell command.
        Process process = new ProcessBuilder("espeak-ng", "--stdin", "--stdout", "-b", "1", "-v", voice)
            .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        var timeout = CompletableFuture.delayedExecutor(15, TimeUnit.SECONDS);
        var watchdog = CompletableFuture.runAsync(process::destroyForcibly, timeout);
        try {
            try (var stdin = process.getOutputStream()) {
                stdin.write(text.getBytes(StandardCharsets.UTF_8));
            }
            // The streaming WAV header has a placeholder length. Read to EOF with a hard cap.
            try (var input = new BufferedInputStream(process.getInputStream());
                 var wav = AudioSystem.getAudioInputStream(input)) {
                AudioFormat format = wav.getFormat();
                if (!AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding()) || format.getChannels() != 1
                    || format.getSampleSizeInBits() != 16 || format.isBigEndian() || format.getSampleRate() < 8000) {
                    throw new IOException("Unsupported eSpeak NG audio format");
                }
                int limit = 16 * 1024 * 1024;
                byte[] samples = wav.readNBytes(limit);
                if (samples.length == 0 || samples.length == limit || process.waitFor() != 0) {
                    throw new IOException("Invalid eSpeak NG audio");
                }
                return Pcm.resample(samples, (int) format.getSampleRate());
            }
        } catch (UnsupportedAudioFileException e) {
            throw new IOException("Invalid eSpeak NG WAV", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted during eSpeak NG synthesis", e);
        } finally {
            watchdog.cancel(false);
            process.destroyForcibly();
        }
    }
}
