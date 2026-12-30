package com.ttschat.client.tts;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Index of common keyboard errors. A collision disables that correction. */
final class ChatSpelling {
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern STRETCH = Pattern.compile("(\\p{L})\\1{2,}");
    private final Map<String, String> vocabulary = new HashMap<>();
    private final Map<String, String> mistakes = new HashMap<>();

    ChatSpelling(String words) {
        for (String word : words.split("\\s+")) {
            if (word.isEmpty()) {
                continue;
            }
            String key = fold(word);
            vocabulary.merge(key, word, ChatSpelling::unique);
            if (key.length() < 4) {
                continue;
            }
            for (int i = 0; i < key.length(); i++) {
                String before = key.substring(0, i);
                String after = key.substring(i + 1);
                char letter = key.charAt(i);
                // A repeated key or swapped neighbours, e.g. "obrigdao".
                add(before + letter + letter + after, word);
                if (!after.isEmpty() && letter != after.charAt(0)) {
                    add(before + after.charAt(0) + letter + after.substring(1), word);
                }
                // Never infer endings from omissions: endings often carry tense, gender or number.
                if (key.length() >= 6 && i > 0 && i < key.length() - 1) {
                    add(before + after, word);
                }
            }
        }
    }

    private static String unique(String a, String b) {
        return a.equals(b) ? a : "";
    }

    private void add(String key, String word) {
        mistakes.merge(key, word, ChatSpelling::unique);
    }

    private static String fold(String word) {
        String lower = word.toLowerCase(Locale.ROOT).replace('ł', 'l');
        return MARKS.matcher(Normalizer.normalize(lower, Normalizer.Form.NFD)).replaceAll("");
    }

    String correct(String word, Map<String, String> slang) {
        String lower = word.toLowerCase(Locale.ROOT);
        String direct = slang.get(lower);
        if (direct != null) {
            return direct;
        }
        // Leave unrecognized acronyms, mixed-case names and properly accented words alone.
        if (word.length() < 2 || word.length() > 40 || (!word.equals(lower)
            && !word.equals(word.toUpperCase(Locale.ROOT)) && !word.substring(1).equals(lower.substring(1)))) {
            return null;
        }
        if (word.length() <= 4 && word.equals(word.toUpperCase(Locale.ROOT)) && !STRETCH.matcher(lower).find()) {
            return null;
        }
        String key = fold(lower);
        String candidate = vocabulary.get(key);
        if (candidate != null) {
            return !candidate.isEmpty() && lower.equals(key) && !candidate.equalsIgnoreCase(lower) ? candidate : null;
        }
        String shortForm = STRETCH.matcher(key).replaceAll("$1");
        if (!shortForm.equals(key)) {
            String normal = slang.getOrDefault(shortForm, vocabulary.get(shortForm));
            if (normal != null && !normal.isEmpty()) {
                return normal;
            }
            // Some words have a legitimate double letter, as in "nossaaa" or "hellooo".
            String doubled = STRETCH.matcher(key).replaceAll("$1$1");
            normal = vocabulary.get(doubled);
            if (normal != null && !normal.isEmpty()) {
                return normal;
            }
        }
        String typo = mistakes.get(key);
        if (typo == null && key.length() >= 9) {
            typo = longWord(key);
        }
        return typo == null || typo.isEmpty() ? null : typo;
    }

    // In a long word, allow one stray key as well as one omission. Keep both ends and reject ties.
    private String longWord(String key) {
        String best = null;
        for (int i = 2; i < key.length() - 2; i++) {
            String shorter = key.substring(0, i) + key.substring(i + 1);
            String candidate = vocabulary.getOrDefault(shorter, mistakes.get(shorter));
            if (candidate == null || candidate.isEmpty()) {
                continue;
            }
            String target = fold(candidate);
            if (target.length() < key.length() - 1 || !target.startsWith(key.substring(0, 2))
                || !target.endsWith(key.substring(key.length() - 2))) {
                continue;
            }
            if (best != null && !candidate.equals(best)) {
                return null;
            }
            best = candidate;
        }
        return best;
    }
}
