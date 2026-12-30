# TTS Chat

Text to speech for chat. Type a message and it is spoken through your voice chat, as your own voice.

- Chat messages from players with a TTS voice selected are spoken on their client. The voice is fetched and
  decoded on the client. Each provider needs no helper app or virtual cable.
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

Choose `ttstool` or `speechster`, then the language, gender and variant. Both work online without an account, API key or additional voice software.

Supported voice languages are `english`, `spanish`, `portuguese`, `polish`, `french`, `german`, `italian`, `dutch`.

For example, `/tts ttstool portuguese masculine 2` uses the second masculine Portuguese preset. The menu shows the actual speaker for each variant. The provider is saved per player in the world. Legacy TTSTool choices are preserved. Players who used eSpeak NG or Google Cloud in 1.1.0 must choose a new provider.

**Update both the server and each TTS client to 1.2.0 together.** The packet format changed. Players without TTS Chat can still join.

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

Run the shared tests with `./gradlew -Psu.targets=1.21.1-neoforge test`. Set `TTSCHAT_TEST_ONLINE=1` to include live speech requests to both providers. The optional Minecraft integration test `tools/client-run.sh 1.21.1-neoforge` uses SpeechSter.

## Voices and privacy

- **[TTSTool](https://ttstool.com/faq.html)** uses the original voice presets.
- **[SpeechSter](https://freeapi.pro/speech)** advertises free access without usage quotas. The mod offers five presets per language. Some reuse a speaker with a pitch adjustment, shown as a signed number. For Brazilian Portuguese use `/tts speechster portuguese feminine 1` (Francisca) or `/tts speechster portuguese masculine 1` (Antonio). Variant 2 uses European Portuguese (Raquel or Duarte).

There is no usage counter in the mod. Individual chat messages are limited to 1,000 characters. The client sends the prepared text only to the chosen speech provider. Online services can change, become unavailable or limit requests. Use `/tts` to switch if needed. Update the server and clients together to 1.2.0.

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

## License

All rights reserved. JLayer (LGPL 2.1, `lib/`) is bundled unmodified in the mod jars to decode MP3 (see
THIRD_PARTY_NOTICES.md).
