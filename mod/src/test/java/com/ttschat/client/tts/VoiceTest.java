package com.ttschat.client.tts;

import com.google.gson.Gson;
import com.mojang.brigadier.CommandDispatcher;
import com.ttschat.network.Payloads;
import com.ttschat.network.TtsNetwork;
import com.ttschat.tts.TtsCommands;
import com.ttschat.tts.TtsPresets;
import com.ttschat.tts.TtsPresets.VoiceLanguage;
import com.ttschat.tts.TtsStore;
import com.ttschat.tts.VoiceProvider;
import io.netty.buffer.Unpooled;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class VoiceTest {
    private static void check(VoiceLanguage language, String input, String expected) {
        assertEquals(expected, SpeechText.prepare(input, language, Set.of()));
    }

    @Test
    void correctsChatInSelectedLanguage() {
        check(VoiceLanguage.PORTUGUESE, "E ai, vcs ta no bau? pfv", "E aí, vocês estão no baú? por favor");
        check(VoiceLanguage.PORTUGUESE, "vc nao ta aqui? kkkkk", "você não tá aqui? ha ha ha");
        check(VoiceLanguage.PORTUGUESE, "a gente vamos la amanha", "a gente vai lá amanhã");
        check(VoiceLanguage.PORTUGUESE, "pq vc n veio hj?", "por que você não veio hoje?");
        check(VoiceLanguage.ENGLISH, "brb, u is at teh base", "be right back, you are at the base");
        check(VoiceLanguage.SPANISH, "como estas? grx", "cómo estás? gracias");
        check(VoiceLanguage.FRENCH, "slt, ca vas? stp", "salut, ça va? s'il te plaît");
        check(VoiceLanguage.POLISH, "czesc, ja jest tu, dzieki", "cześć, ja jestem tu, dzięki");
        check(VoiceLanguage.GERMAN, "ich ist zurueck, thx", "ich bin zurück, danke");
        check(VoiceLanguage.ITALIAN, "grz, perche tu sono qui?", "grazie, perché tu sei qui?");
        check(VoiceLanguage.DUTCH, "ik hebt ff ideeen", "ik heb even ideeën");
        check(VoiceLanguage.ENGLISH, "vc nao to", "vc nao to");
    }

    @Test
    void recoversTyposMissingLettersAndEmphasis() {
        check(VoiceLanguage.PORTUGUESE, "naaaao! obrigdao, amanhaaa", "não! obrigado, amanhã");
        check(VoiceLanguage.PORTUGUESE, "vcoe achou o diamnte no inventario?", "você achou o diamante no inventário?");
        check(VoiceLanguage.PORTUGUESE, "interpetacdor de erros gramaticas e girais pfv",
            "interpretador de erros gramaticais e gírias por favor");
        check(VoiceLanguage.PORTUGUESE, "as gramaticas sao diferentes", "as gramáticas são diferentes");
        check(VoiceLanguage.PORTUGUESE, "peraí eu fisse rado", "espera aí eu fiz errado");
        check(VoiceLanguage.PORTUGUESE, "eae mn, me da um tp ai pfv", "e aí mano, me dá um teleporte aí por favor");
        check(VoiceLanguage.PORTUGUESE, "masi girias e acentuacao pfv", "mais gírias e acentuação por favor");
        check(VoiceLanguage.PORTUGUESE, "to no sevridor, cadê a picaretta?", "tô no servidor, cadê a picareta?");
        check(VoiceLanguage.ENGLISH, "thnaks, tomorow", "thanks, tomorrow");
        check(VoiceLanguage.SPANISH, "amigos, cuidaod", "amigos, cuidado");
        check(VoiceLanguage.FRENCH, "bonjuor, equipement", "bonjour, équipement");
        check(VoiceLanguage.POLISH, "przeprszam, wiadomosc", "przepraszam, wiadomość");
        check(VoiceLanguage.GERMAN, "wir hat ein Schwert", "wir haben ein Schwert");
        check(VoiceLanguage.ITALIAN, "buongirono, perche?", "buongiorno, perché?");
        check(VoiceLanguage.DUTCH, "bednakt, coordinaten", "bedankt, coördinaten");
    }

    @Test
    void understandsNegationQuestionsAndAgreement() {
        check(VoiceLanguage.PORTUGUESE, "pq vcs n consegue entrar? pq o servidor caiu.",
            "por que vocês não conseguem entrar? porque o servidor caiu.");
        check(VoiceLanguage.PORTUGUESE, "mas pq?", "mas por quê?");
        check(VoiceLanguage.PORTUGUESE, "porque vcs n pode vim?", "por que vocês não podem vir?");
        check(VoiceLanguage.PORTUGUESE, "eu fui pq precisava", "eu fui porque precisava");
        check(VoiceLanguage.PORTUGUESE, "a gnt ja fomos la, vcs tbm vai?",
            "a gente já foi lá, vocês também vão?");
        check(VoiceLanguage.PORTUGUESE, "vcs n ta com os item? ksksks", "vocês não estão com os itens? ha ha ha");
        check(VoiceLanguage.PORTUGUESE, "me da os bloco pra mim fazer a casa",
            "me dá os blocos pra eu fazer a casa");
        check(VoiceLanguage.PORTUGUESE, "agnt vamos, dps te mando as coords",
            "a gente vai, depois te mando as coordenadas");
        check(VoiceLanguage.SPANISH, "¿xq ellos no puede entrar?", "¿por qué ellos no pueden entrar?");
        check(VoiceLanguage.ENGLISH, "they still has a pickaxe", "they still have a pickaxe");
        check(VoiceLanguage.DUTCH, "wij is er", "wij zijn er");
        check(VoiceLanguage.FRENCH, "tu ne peut pas", "tu ne peux pas");
        check(VoiceLanguage.ITALIAN, "io non ha tempo", "io non ho tempo");
        check(VoiceLanguage.POLISH, "ja nie chce", "ja nie chcę");
    }

    @Test
    void avoidsGuessingNamesAndAmbiguousSubstitutions() {
        String names = "Vcoe e Obrigdao, @masi tudo bem? -123 65 99";
        assertEquals(names, SpeechText.prepare(names, VoiceLanguage.PORTUGUESE, Set.of("vcoe", "obrigdao")));
        check(VoiceLanguage.PORTUGUESE, "esta casa e aquela, N 12, FPS_01, xYzZy", "esta casa e aquela, N 12, FPS_01, xYzZy");
        check(VoiceLanguage.PORTUGUESE, "casa, casas, casa01, Minecraft, RedStone, Nether", "casa, casas, casa01, Minecraft, RedStone, Nether");
        assertNull(new ChatSpelling("cantos santos").correct("canto", java.util.Map.of()));
        // "cartas" can be obtained by dropping one letter from either candidate.
        assertNull(new ChatSpelling("caretas cartoas").correct("cartas", java.util.Map.of()));
    }

    @Test
    void preservesPlayerNamesLinksAndCoordinates() {
        String input = "Vlw @vc vc_1 vc2 -32 70 +94 /vc https://vc.net/nao?q=tb #vc código@vc.com \u0060vc\u0060 👾";
        assertEquals(input, SpeechText.prepare(input, VoiceLanguage.PORTUGUESE, Set.of("vlw")));
        check(VoiceLanguage.PORTUGUESE, "  vc    na\u0303o  ", "você não");
        String longLine = "pfv ".repeat(250).strip();
        check(VoiceLanguage.PORTUGUESE, longLine, longLine);
    }

    @Test
    void skipsProtectedOverlappingAndAmbiguousGrammarSuggestions() {
        String json = """
            {"matches":[
            {"offset":0,"length":3,"rule":{"issueType":"misspelling"},"replacements":[{"value":"Bad"}]},
            {"offset":4,"length":2,"rule":{"issueType":"grammar"},"replacements":[{"value":"was"}]},
            {"offset":4,"length":1,"rule":{"issueType":"grammar"},"replacements":[{"value":"!"}]},
            {"offset":7,"length":2,"rule":{"issueType":"grammar"},"replacements":[{"value":"a"},{"value":"b"}]},
            {"offset":10,"length":2,"rule":{"issueType":"misspelling"},"replacements":[{"value":"ban"}]},
            {"offset":29,"length":4,"rule":{"issueType":"grammar"},"replacements":[{"value":"home"}]}
            ]}
            """;
        assertEquals("Bob was at vc.net", LocalGrammar.apply("Bob is at vc.net", json, Set.of("bob")));
    }

    @Test
    void commandsOfferProviderThenLanguageThenGenderThenVariant() {
        var dispatcher = new CommandDispatcher<CommandSourceStack>();
        TtsCommands.register(dispatcher);
        var root = dispatcher.getRoot().getChild("tts");
        assertNotNull(root.getCommand());
        assertNotNull(root.getChild("off").getCommand());
        for (var provider : VoiceProvider.values()) {
            var language = root.getChild(provider.id).getChild("language");
            for (String gender : new String[]{"feminine", "masculine"}) {
                var variant = language.getChild(gender).getChild("variant");
                assertNotNull(variant.getCommand());
                String command = "tts " + provider.id + " pt-br " + gender + " ";
                assertFalse(dispatcher.parse(command + "1", null).getReader().canRead());
                assertTrue(dispatcher.parse(command + (gender.equals("feminine") ? "4" : "3"), null).getReader().canRead());
            }
        }
        assertNull(VoiceProvider.byId("unknown"));
        assertNull(VoiceLanguage.fromOrdinal(-1));
        assertEquals(VoiceLanguage.PORTUGUESE, TtsPresets.languageFromInput("pt-br"));
    }

    @Test
    void settingsMigrateAndRemainIndependent() {
        var old = new Gson().fromJson("{\"mode\":4,\"language\":\"PORTUGUESE\"}", TtsStore.Entry.class);
        assertEquals("ttstool", old.provider);
        var player = UUID.randomUUID();
        TtsStore.set(player, VoiceProvider.ESPEAK, "DUTCH", 4);
        assertEquals("espeak", TtsStore.get(player).provider);
        assertEquals(0, TtsStore.get(UUID.randomUUID()).mode);
        TtsStore.set(player, VoiceProvider.TTSTOOL, "ENGLISH", 0);
        assertEquals(0, TtsStore.get(player).mode);
    }

    @Test
    void packetsRoundTripAndDoNotCrossDirections() {
        for (var message : new Payloads.Message[]{
            new Payloads.TtsSelect("google", 2, 4), new Payloads.TtsSelect("espeak", -1, 0),
            new Payloads.TtsMenu("ttstool", 6, 5), new Payloads.TtsSpeak("olá!", "espeak", 2, 1)
        }) {
            var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(TtsNetwork.encode(message)));
            try {
                int id = buf.readVarInt();
                if (message instanceof Payloads.TtsSelect) {
                    assertNull(Payloads.readClientbound(id, buf));
                    assertEquals(message, Payloads.readServerbound(id, buf));
                } else {
                    assertNull(Payloads.readServerbound(id, buf));
                    assertEquals(message, Payloads.readClientbound(id, buf));
                }
                assertFalse(buf.isReadable());
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void allPresetsResolveAndGoogleReceivesPlainText() {
        String text = "Olá, \"amigo\" <&>";
        for (var language : VoiceLanguage.values()) {
            for (int mode = 1; mode <= 5; mode++) {
                for (var provider : VoiceProvider.values()) {
                    assertFalse(provider.speaker(language, mode).isBlank());
                }
                var payload = GoogleTts.payload(text, language, mode);
                assertEquals(text, payload.getAsJsonObject("input").get("text").getAsString());
                assertEquals("MP3", payload.getAsJsonObject("audioConfig").get("audioEncoding").getAsString());
                assertTrue(payload.getAsJsonObject("voice").get("name").getAsString().startsWith(language.locale + "-Chirp3-HD-"));
            }
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "TTSCHAT_TEST_ESPEAK", matches = "1")
    void realEspeakProducesMonoPcmForEveryVoice() throws IOException {
        for (var language : VoiceLanguage.values()) {
            for (int mode = 1; mode <= 5; mode++) {
                byte[] pcm = EspeakTts.synthesize("Olá, teste!", language, mode);
                assertTrue(pcm.length > 9600 && pcm.length % 2 == 0);
                int peak = 0;
                for (byte sample : pcm) {
                    peak = Math.max(peak, Math.abs(sample));
                }
                assertTrue(peak > 0);
            }
        }
    }
}
