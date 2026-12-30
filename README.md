# TTS Chat

Text to speech for chat. Type a message and it is spoken through your voice chat, as your own voice.

- Chat messages from players with a TTS voice selected are spoken on their client. The voice is fetched and
  decoded on the client. The default provider needs no helper app or virtual cable.
- With [Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat) installed, the voice is merged into
  your microphone stream: other players hear it as your own voice, you hear it on the voice chat speaker, and
  mods that listen to the microphone receive it too, so it is compatible with NEXEL (live transcription and
  translation) as long as you use Simple Voice Chat.
- With [Plasmo Voice](https://modrinth.com/mod/plasmo-voice) it replaces the microphone frames the same way
  (voice activation, or the push-to-talk key held) and plays a local copy so you hear yourself.
- Without a voice chat it plays on the default sound output.
- Both voice chats are optional (compile-only dependencies).

## Commands

| Command | What it does |
| --- | --- |
| `/tts` | Opens the voice menu |
| `/tts <provider> <language> feminine <1-3>` | Feminine voice, variant 1 to 3 |
| `/tts <provider> <language> masculine <1-2>` | Masculine voice, variant 1 or 2 |
| `/tts off` | Back to normal chat |

Providers are `ttstool`, `espeak` and `google`. Choose the provider, language, gender and variant in that order.

Supported voice languages are `english`, `spanish`, `portuguese`, `polish`, `french`, `german`, `italian`, `dutch`.

For example, `/tts ttstool portuguese masculine 2` uses the second masculine Portuguese preset. The menu shows the actual speaker for each variant. The provider is saved per player in the world. Existing choices use TTSTool.

**Update both the server and each TTS client to 1.1.0 together.** The packet format changed. Players without TTS Chat can still join.

## Supported versions

One jar per game version and loader (`TTSChat-<version>-<loader>.jar`), all from the same code:

| Minecraft | Fabric | Forge | NeoForge |
| --- | --- | --- | --- |
| 1.18.2 | yes | yes | (does not exist) |
| 1.20.1 | | yes | |
| 1.21.1 | yes | yes | yes |
| 1.21.11 | yes | yes | |
| 26.2 | yes | | yes |

Install it on the server and on the clients of the players who use TTS (the client speaks the message).

## Building

Requires JDK 21 (JDK 17 for the 1.18.2 targets and JDK 25 for 26.2; Gradle picks the right one).

```
./gradlew -Psu.targets=1.21.1-neoforge build          # one target, jar in dist/
./gradlew -Psu.targets=1.18.2-fabric,1.21.1-forge build
./gradlew -p modern build                              # 26.2 targets (Fabric and NeoForge)
```

Sources are shared: `mod/src/main` holds the code for every version, `mod/src/<loader>` the loader glue, and
`mod/swaps.txt` plus the `//#if MC>=...` comments adapt it to each Minecraft version (see
`buildSrc/src/main/java/su/gradle/Preprocessor.java`). The 26.x targets live in `modern/` because their Loom plugin
cannot share a build with the Architectury Loom used by the older ones.

Boot test of a dedicated server: `TTSCHAT_SMOKE=1 ./gradlew -Psu.targets=<target> :<target>:runServer`
prints `TTSCHAT SMOKE OK` once `/tts` is registered and then stops.

To run the shared tests including all 40 local voice presets, install eSpeak NG and run
`TTSCHAT_TEST_ESPEAK=1 ./gradlew -Psu.targets=1.21.1-neoforge test`.
The optional Minecraft integration test `tools/client-run.sh 1.21.1-neoforge` also uses eSpeak NG.

## Voices and privacy

- **TTSTool** sends the prepared text to the online TTSTool service. No API key is needed.
- **eSpeak NG** synthesizes speech locally. Install [eSpeak NG](https://github.com/espeak-ng/espeak-ng) on the client and make sure the launcher can run `espeak-ng` from its PATH. No voice service receives your text.
- **Google Cloud** sends the prepared text to [Cloud Text-to-Speech](https://docs.cloud.google.com/text-to-speech/docs/chirp3-hd) using Chirp 3 HD voices. Enable the API and billing, restrict an API key to that API, and set `TTSCHAT_GOOGLE_API_KEY` in the launcher's environment before starting Minecraft. The client asks for permission on the first request per connection. Only approve trusted servers, since requests can incur charges. Never put the key in chat or the world settings.

Speech stays with the selected provider. If it fails, use `/tts` to pick another one. Update both sides to 1.1.0 for the new protocol.

## Text corrections

The client corrects the spoken line locally in the selected voice language. It expands slang, restores common accents and checks agreement across short phrases. The spelling index handles swapped, missing and repeated letters. It skips ties between candidate words, links, handles, online player names and numeric identifiers. The built-in rules cover common cases and can miss context.

| Chat | Speech |
| --- | --- |
| `pq vcs n consegue entrar?` | por que vocês não conseguem entrar? |
| `a gnt ja fomos la` | a gente já foi lá |
| `obrigdao, amanhaaa` | obrigado, amanhã |
| `eae mn, me da um tp ai pfv` | e aí mano, me dá um teleporte aí por favor |
| `brb, u is at teh base` | be right back, you are at the base |

To maintain a language, put chat abbreviations and fixed phrases in `ChatRules`, agreement patterns in `ChatGrammar` and unambiguous spelling targets in `ChatVocabulary`. Add a regression case in `VoiceTest` for each ambiguous change.

For broader checking, run a [local LanguageTool server](https://dev.languagetool.org/http-server) on the client and set `TTSCHAT_LANGUAGETOOL=1` before launching Minecraft. Only the loopback endpoint `http://127.0.0.1:8081/v2/check` is used. The mod accepts unambiguous grammar, spelling and typography suggestions. If the server times out or is unavailable, the built-in corrections still work.

## License

All rights reserved. JLayer (LGPL 2.1, `lib/`) is bundled unmodified in the mod jars to decode MP3 (see
THIRD_PARTY_NOTICES.md).
