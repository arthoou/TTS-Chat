package com.ttschat.client.tts;

import com.google.gson.JsonParser;
import com.ttschat.tts.TtsPresets.VoiceLanguage;
import com.ttschat.tts.TtsService;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Set;

/** Optional self-hosted LanguageTool. No public API, redirects or server-selected endpoints. */
final class LocalGrammar {
    private static final Set<String> ISSUE_TYPES = Set.of("grammar", "misspelling", "typographical");
    private static final boolean ENABLED = "1".equals(System.getenv("TTSCHAT_LANGUAGETOOL"));
    private static final HttpClient HTTP = ENABLED ? HttpClient.newBuilder()
        .connectTimeout(Duration.ofMillis(300)).build() : null;

    private LocalGrammar() {}

    static String check(String text, VoiceLanguage language, Set<String> players) {
        if (!ENABLED) {
            return text;
        }
        String code = switch (language) {
            case SPANISH, FRENCH, ITALIAN, DUTCH -> language.locale.substring(0, 2);
            default -> language.locale;
        };
        String body = "language=" + code + "&text=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:8081/v2/check"))
            .timeout(Duration.ofMillis(1500))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        try {
            var response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return apply(text, response.body(), players);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException ignored) {
            // Local rules are still useful when the server is absent or returns an invalid result.
        }
        return text;
    }

    static String apply(String text, String response, Set<String> players) {
        var protectedSpans = SpeechText.protectedSpans(text, players);
        var matches = JsonParser.parseString(response).getAsJsonObject().getAsJsonArray("matches");
        StringBuilder result = new StringBuilder();
        int cursor = 0;
        for (var element : matches) {
            var match = element.getAsJsonObject();
            int start = match.get("offset").getAsInt();
            int length = match.get("length").getAsInt();
            if (start < cursor || length <= 0 || start > text.length() - length) {
                continue;
            }
            int end = start + length;
            String type = match.getAsJsonObject("rule").get("issueType").getAsString();
            var suggestions = match.getAsJsonArray("replacements");
            if (!ISSUE_TYPES.contains(type)
                || suggestions.size() != 1 || !protectedSpans.get(start, end).isEmpty()) {
                continue;
            }
            String replacement = suggestions.get(0).getAsJsonObject().get("value").getAsString();
            if (!replacement.isBlank() && replacement.length() <= length + 32) {
                result.append(text, cursor, start).append(replacement);
                cursor = end;
            }
        }
        result.append(text, cursor, text.length());
        return result.length() <= TtsService.MAX_LENGTH ? result.toString() : text;
    }
}
