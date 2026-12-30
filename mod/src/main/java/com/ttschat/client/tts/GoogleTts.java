package com.ttschat.client.tts;

import com.ttschat.tts.VoiceProvider;
import com.ttschat.tts.TtsPresets.VoiceLanguage;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

final class GoogleTts {
    private static final URI ENDPOINT = URI.create("https://texttospeech.googleapis.com/v1/text:synthesize");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    private GoogleTts() {
    }

    static boolean configured() {
        String key = System.getenv("TTSCHAT_GOOGLE_API_KEY");
        return key != null && !key.isBlank();
    }

    static JsonObject payload(String text, VoiceLanguage language, int mode) {
        JsonObject input = new JsonObject();
        input.addProperty("text", text);
        JsonObject voice = new JsonObject();
        voice.addProperty("languageCode", language.locale);
        voice.addProperty("name", language.locale + "-Chirp3-HD-" + VoiceProvider.GOOGLE.speaker(language, mode));
        JsonObject audio = new JsonObject();
        audio.addProperty("audioEncoding", "MP3");
        JsonObject body = new JsonObject();
        body.add("input", input);
        body.add("voice", voice);
        body.add("audioConfig", audio);
        return body;
    }

    static byte[] synthesize(String text, VoiceLanguage language, int mode) throws IOException {
        String key = System.getenv("TTSCHAT_GOOGLE_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IOException("Missing TTSCHAT_GOOGLE_API_KEY");
        }
        HttpRequest request = HttpRequest.newBuilder(ENDPOINT)
            .header("X-Goog-Api-Key", key.trim())
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(30))
            .POST(HttpRequest.BodyPublishers.ofString(payload(text, language, mode).toString()))
            .build();
        try {
            var response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("Google Cloud TTS returned HTTP " + response.statusCode());
            }
            return decode(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Google Cloud TTS interrupted", e);
        }
    }

    static byte[] decode(String body) throws IOException {
        String audio = JsonParser.parseString(body).getAsJsonObject().get("audioContent").getAsString();
        return Pcm.fromMp3(Base64.getDecoder().decode(audio));
    }
}
