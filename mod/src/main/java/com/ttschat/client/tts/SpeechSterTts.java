package com.ttschat.client.tts;

import com.google.gson.JsonObject;
import com.ttschat.tts.SpeechSterVoice;
import com.ttschat.tts.TtsPresets.VoiceLanguage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

final class SpeechSterTts {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    private SpeechSterTts() {
    }

    static byte[] synthesize(String text, VoiceLanguage language, int mode) throws IOException {
        SpeechSterVoice voice = SpeechSterVoice.get(language, mode);
        JsonObject data = new JsonObject();
        data.addProperty("voice", voice.id());
        data.addProperty("pitch", voice.pitch());
        data.addProperty("text", text);
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://freeapi.pro/api/tts"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(data.toString()))
            .timeout(Duration.ofSeconds(25))
            .header("User-Agent", "TTSChat/1.2.0 (https://github.com/arthoou/TTS-Chat)").build();
        try {
            var response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
            // Retry a transient gateway outage once. Never retry a rate limit or change providers.
            int status = response.statusCode();
            if (status == 502 || status == 503 || status == 504) {
                Thread.sleep(750);
                response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
            }
            if (response.statusCode() != 200 || !response.headers().firstValue("Content-Type")
                    .orElse("").startsWith("audio/")) {
                throw new IOException("Unexpected speech response (HTTP " + response.statusCode() + ")");
            }
            return Pcm.fromMp3(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Speech request interrupted", e);
        }
    }
}
