package com.ttschat.client.tts;

import com.ttschat.tts.TtsPresets.VoiceLanguage;

/** Words with a predictable spoken form. Homographs such as "esta"/"está" need phrase context. */
final class ChatVocabulary {
    private ChatVocabulary() {}

    static String words(VoiceLanguage language) {
        return switch (language) {
            case PORTUGUESE -> """
                oi olá oie sim não são agora aí então assim você vocês também amanhã hoje ontem depois antes ainda
                muito pouco bastante mais demais menos bem bom boa noite dia tarde tudo gente mano amigo amiga
                espera nossa obrigado obrigada valeu beleza desculpa desculpe parabéns aniversário feliz verdade
                certeza saudade saudades tranquilo tranquila legal melhor pior incrível rápido devagar próximo
                próxima fácil difícil possível impossível importante necessário atenção cuidado perigo socorro
                ajuda ajudar preciso precisa precisamos consegue consigo conseguir mesmo mesma ninguém alguém
                alguma algum nada coisa coisas junto juntos vamos bora comigo contigo quando quanto onde aqui perto
                longe dentro fora cadê volta voltar chegando cheguei indo quero queria querem fazer fazendo feito
                fiz errado errada erros gramática gramáticas gramatical gramaticais gírias acentuação correção corrigir português inglês
                espanhol idioma idiomas mensagem mensagens escrever falando ouvir microfone áudio conexão problema
                funciona funcionando travando internet servidor entrar sair jogar jogando jogador jogadores esperar
                encontrar construir construindo procurar pegar levar mandar enviar trazer quebrar abrir fechar
                dormir acordar correr morrer morrendo morreu perdi perder inventário mochila crafting bancada
                equipamento ferramentas armadura espada picareta machado escudo capacete diamante diamantes
                esmeralda esmeraldas carvão ferro ouro madeira pedra obsidiana minério minérios mineração minerar
                caverna montanha árvore árvores água lava baú baús pão comida poção poções coração corações chão
                portão fogueira tocha tochas aldeão aldeões zumbi zumbis esqueleto aranha dragão monstro monstros
                explosão construção fortaleza castelo fazenda plantação floresta aldeia vila portal ponte mapa
                coordenadas posição direção distância localização proteção região caminho segurança emergência
                galera salve amizade tchau divertido favor entendi entender porque estou estávamos experiência
                cabeça visão criação tradução açúcar música câmera vídeo número último óculos polícia saída relógio
                silêncio café história memória notícia horário página infância exercício criança computador armário
                razão manhã saúde conseguem queremos podemos existem automático automática automaticamente
                interpretador interpretar problemas mundo pessoal gostar gostei gosto desculpas desculpem
                """;
            case ENGLISH -> """
                hi hello hey yes no okay please thanks thank sorry welcome friend friends everybody anybody nobody
                somebody really right already definitely because coming going trying waiting tomorrow yesterday
                tonight together getting building looking enough something nothing everything where what when which
                there their these those here again never always sometimes probably help need someone quickly
                careful watch behind meeting understand message messages language accident accidentally equipment
                inventory crafting diamond diamonds emerald pickaxe sword shield armor village villager skeleton
                zombie coordinates mountain water portal fortress server players connection microphone speaking
                speech playing mining underground
                """;
            case SPANISH -> """
                hola buenas gracias perdón también mañana después todavía aquí allí rápido fácil difícil atención
                próximo conexión corazón árboles carbón poción pociones dragón protección dirección región posición
                ubicación construcción español inglés micrófono nunca siempre ahora antes conmigo necesito ayuda
                podemos vamos estamos esperando quiero amigos jugando jugadores mensaje servidor inventario
                diamante diamantes espada herramienta armadura aldea aldeano esqueleto montaña coordenadas peligro
                cuidado comida puente
                """;
            case FRENCH -> """
                salut bonjour bonsoir coucou merci désolé désolée bientôt déjà très après voilà aussi toujours
                maintenant encore pourquoi comment beaucoup vraiment ensemble demain aujourd'hui attention possible
                problème besoin chercher attendre arrive maison quelqu'un personne jouer joueur serveur français
                message connexion équipement inventaire épée forêt château village pioche diamant diamants émeraude
                squelette montagne nourriture coordonnées protection
                """;
            case GERMAN -> """
                hallo danke bitte schön zurück später jetzt gleich wirklich vielleicht natürlich plötzlich können
                müssen Nachricht Freunde zusammen warten Hilfe Entschuldigung morgen gestern heute spielen Spieler
                Server Internet Sprache Verbindung Gebäude gefährlich Vorsicht Inventar Ausrüstung Rüstung Schwert
                Spitzhacke Diamant Diamanten Höhle Bäume Brücke Festung Dorf Dorfbewohner Wasser Skelett
                Koordinaten Richtung draußen überhaupt
                """;
            case ITALIAN -> """
                ciao grazie prego scusa buongiorno buonasera perché però già più così città lunedì domani adesso
                sempre ancora insieme veramente qualcuno nessuno aiutare favore bisogno attenzione possibile
                difficile italiano messaggio connessione giocare giocatore giocatori server inventario armatura
                piccone diamante diamanti villaggio scheletro montagna coordinate
                """;
            case POLISH -> """
                cześć dzięki dziękuję proszę przepraszam wracam później jeszcze teraz dzisiaj jutro wczoraj dobrze
                dlaczego gdzie jesteś jesteśmy mogę możesz będzie będę ktoś coś chodź szybko razem potrzebuję
                pomocy wiadomość serwer gracze diament diamenty miecz kilof zbroja wioska jaskinia współrzędne
                pochodnia szkielet drewno potwór niebezpieczeństwo
                """;
            case DUTCH -> """
                hallo bedankt dankjewel alsjeblieft alstublieft natuurlijk misschien gewoon inderdaad waarom
                vandaag morgen gisteren samen meteen terug even komen wachten iemand niemand kunnen hebben bericht
                verbinding spelen spelers server ideeën geïnteresseerd coördinaten inventaris diamant diamanten
                zwaard houweel dorp dorpeling skelet voorzichtig gevaarlijk
                """;
        };
    }
}
