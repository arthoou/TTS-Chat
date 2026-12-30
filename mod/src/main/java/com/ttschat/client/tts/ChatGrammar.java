package com.ttschat.client.tts;

import com.ttschat.tts.TtsPresets.VoiceLanguage;

import java.util.HashMap;
import java.util.Map;

/** Builds agreement rules for adjacent pronoun/verb groups, including common intervening adverbs. */
final class ChatGrammar {
    private ChatGrammar() {}

    static Map<String, String> agreement(VoiceLanguage language, Map<String, String> phrases) {
        Map<String, String> out = new HashMap<>(phrases);
        switch (language) {
            case PORTUGUESE -> {
                String[] adverbs = {"", "não ", "já ", "também ", "ainda não ", "não me ", "sempre "};
                add(out, "vocês|eles|elas", adverbs, """
                    vai vão
                    tá estão
                    estava estavam
                    está estão
                    tao estão
                    tem têm
                    vem vêm
                    quer querem
                    pode podem
                    precisa precisam
                    consegue conseguem
                    sabe sabem
                    foi foram
                    é são
                    faz fazem
                    joga jogam
                    fica ficam
                    chegou chegaram
                    viu viram
                    """);
                add(out, "a gente", adverbs, """
                    vamos vai
                    fomos foi
                    somos é
                    estamos está
                    temos tem
                    queremos quer
                    podemos pode
                    conseguimos consegue
                    precisamos precisa
                    sabemos sabe
                    """);
                add(out, "nós", adverbs, """
                    vai vamos
                    tá estamos
                    tem temos
                    quer queremos
                    precisa precisamos
                    consegue conseguimos
                    pode podemos
                    sabe sabemos
                    foi fomos
                    joga jogamos
                    """);
                add(out, "eu", adverbs, "vai vou\nquer quero\npode posso\nprecisa preciso\nconsegue consigo\nsabe sei\nfoi fui\nfica fico");
                add(out, "você|ele|ela", adverbs, "vão vai\nestão está\nquerem quer\npodem pode\nprecisam precisa");
            }
            case ENGLISH -> {
                add(out, "you|we|they", new String[]{"", "still ", "already "}, "is are\nwas were\nhas have\ndoesn't don't");
                add(out, "he|she|it", new String[]{"", "still "}, "are is\nhave has\ndon't doesn't\nwant wants\nneed needs");
            }
            case SPANISH -> {
                add(out, "ellos|ellas|ustedes", new String[]{"", "no ", "ya "}, "tiene tienen\npuede pueden\nestá están\nquiere quieren\nva van");
                add(out, "yo", new String[]{"", "no "}, "puede puedo\nquiere quiero\ntiene tengo");
            }
            case FRENCH -> {
                add(out, "ils|elles", new String[]{"", "ne "}, "est sont\npeut peuvent\nveut veulent");
                add(out, "tu", new String[]{"", "ne "}, "est es\npeut peux\nveut veux\nfait fais");
            }
            case GERMAN -> add(out, "wir", new String[]{""}, "ist sind\nhat haben\nkann können\nwill wollen\nbraucht brauchen");
            case POLISH -> add(out, "ja", new String[]{"", "nie "}, "jest jestem\nmoże mogę\nchce chcę");
            case ITALIAN -> add(out, "io", new String[]{"", "non "}, "sei sono\nha ho\npuò posso\nvuole voglio");
            case DUTCH -> add(out, "wij|we", new String[]{""}, "is zijn\nheeft hebben\nheb hebben\nkan kunnen");
        }
        return Map.copyOf(out);
    }

    private static void add(Map<String, String> rules, String subjects, String[] adverbs, String forms) {
        for (String line : forms.strip().lines().toList()) {
            String[] pair = line.split(" ");
            for (String subject : subjects.split("\\|")) {
                for (String adverb : adverbs) {
                    String prefix = subject + " " + adverb;
                    rules.putIfAbsent(prefix + pair[0], prefix + pair[1]);
                }
            }
        }
    }
}
