package com.ttschat.client.tts;

import com.ttschat.tts.TtsPresets.VoiceLanguage;
import com.ttschat.tts.TtsService;

import java.text.Normalizer;
import java.util.BitSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Conservative spoken forms. Apply the selected language only, never guess it from a short chat line. */
final class SpeechText {
    // Keep links, handles, commands, code, identifiers and numbers outside both correction passes.
    private static final Pattern TOKEN = Pattern.compile(
        "(?iu)(?:https?://|www\\.|[@#/]\\w|[\\w.+-]+@|[\\w-]+\\.[a-z]{2,}\\b)\\S*|\\x60[^\\x60]*\\x60"
        + "|[\\p{L}\\p{M}\\p{N}_]+(?:['’\\-][\\p{L}\\p{M}\\p{N}_]+)*");
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{M}]+(?:['’][\\p{L}\\p{M}]+)*");
    private static final Pattern LAUGHTER = Pattern.compile("(?i)k{3,}|(?:ha|ka|ks|sk){3,}k?|(?:rs){2,}");

    private static final Pattern NEGATION = Pattern.compile(
        "(?iu) (?:me|te|se|vai|vão|vou|veio|vem|vi|viu|vejo|é|eh|ta|tá|to|tô|tem|tenho|tenha|tinha|tive|sei|sabe"
        + "|sou|est[aá]|estou|da|dá|faz|faço|fui|foi|quero|quer|queria|pode|posso|podem|precisa|preciso|consegui"
        + "|consigo|consegue|conseguem|entendi|acho|gosto|gostei|era|jogo|fiz|funciona|tava|achei|lembro)\\b");

    private SpeechText() {}

    private static boolean protectedToken(String token, Set<String> players) {
        return !WORD.matcher(token).matches() || players.contains(token.toLowerCase(Locale.ROOT));
    }

    static BitSet protectedSpans(String text, Set<String> players) {
        var spans = new BitSet(text.length());
        Matcher tokens = TOKEN.matcher(text);
        while (tokens.find()) {
            if (protectedToken(tokens.group(), players)) {
                spans.set(tokens.start(), tokens.end());
            }
        }
        return spans;
    }

    static String prepare(String input, VoiceLanguage language, Set<String> players) {
        String text = Normalizer.normalize(input.strip(), Normalizer.Form.NFC).replaceAll("\\s+", " ");
        ChatRules rules = ChatRules.forLanguage(language);
        String expanded = TOKEN.matcher(text).replaceAll(match -> {
            String word = match.group();
            if (protectedToken(word, players)) {
                return Matcher.quoteReplacement(word);
            }
            String replacement = rules.spelling().correct(word, rules.words());
            if (language == VoiceLanguage.PORTUGUESE) {
                if (LAUGHTER.matcher(word).matches()) {
                    replacement = "ha ha ha";
                } else if (word.equalsIgnoreCase("n") && (text.length() == 1
                    || NEGATION.matcher(text).region(match.end(), text.length()).lookingAt())) {
                    replacement = "não";
                } else if (word.equalsIgnoreCase("pq") || word.equalsIgnoreCase("porque")) {
                    replacement = why(text, match.start(), match.end(), false);
                }
            } else if (language == VoiceLanguage.SPANISH && (word.equalsIgnoreCase("pq") || word.equalsIgnoreCase("xq"))) {
                replacement = why(text, match.start(), match.end(), true);
            }
            return Matcher.quoteReplacement(replacement == null ? word : matchCase(word, replacement));
        });

        String corrected = phrases(expanded, players, rules);
        // One correction can expose a second phrase, e.g. "pode vim" after "vocês pode".
        if (!corrected.equals(expanded)) {
            corrected = phrases(corrected, players, rules);
        }
        // Never truncate a message if expanding many abbreviations exceeded the service limit.
        return corrected.length() <= TtsService.MAX_LENGTH ? corrected : text;
    }

    private static String why(String text, int start, int end, boolean spanish) {
        int before = start - 1;
        while (before >= 0 && Character.isWhitespace(text.charAt(before))) {
            before--;
        }
        int after = end;
        while (after < text.length() && Character.isWhitespace(text.charAt(after))) {
            after++;
        }
        if (after < text.length() && text.charAt(after) == '?') {
            return spanish ? "por qué" : "por quê";
        }
        if (before < 0 || ".?!¿,:".indexOf(text.charAt(before)) >= 0) {
            for (int i = after; i < text.length(); i++) {
                if (text.charAt(i) == '?') {
                    return spanish ? "por qué" : "por que";
                }
                if (text.charAt(i) == '.' || text.charAt(i) == '!') {
                    break;
                }
            }
        }
        return "porque";
    }

    private static String phrases(String expanded, Set<String> players, ChatRules rules) {
        // Only match adjacent words. Never correct across punctuation, handles or player names.
        Matcher words = TOKEN.matcher(expanded);
        Matcher next = TOKEN.matcher(expanded);
        StringBuilder result = new StringBuilder();
        int copied = 0;
        while (words.find()) {
            if (protectedToken(words.group(), players)) {
                continue;
            }
            int start = words.start();
            int end = words.end();
            String best = null;
            int bestEnd = end;
            for (int count = 2; count <= 5 && end < expanded.length() && expanded.charAt(end) == ' '; count++) {
                next.region(end + 1, expanded.length());
                if (!next.lookingAt() || protectedToken(next.group(), players)) {
                    break;
                }
                end = next.end();
                String phrase = expanded.substring(start, end).toLowerCase(Locale.ROOT);
                String replacement = rules.phrases().get(phrase);
                if (replacement != null) {
                    best = replacement;
                    bestEnd = end;
                }
            }
            if (best != null) {
                result.append(expanded, copied, start).append(matchCase(words.group(), best));
                copied = bestEnd;
                words.region(copied, expanded.length());
            }
        }
        return result.append(expanded, copied, expanded.length()).toString();
    }

    private static String matchCase(String original, String replacement) {
        return Character.isUpperCase(original.charAt(0))
            ? Character.toUpperCase(replacement.charAt(0)) + replacement.substring(1) : replacement;
    }
}
