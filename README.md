# TTS Chat

Text to speech for chat. Type a message and it is spoken through your voice chat, as your own voice.

- Chat messages from players with a TTS voice selected are spoken on their client. The voice is fetched and
  decoded inside the game: there is no helper app and no virtual cable.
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
| `/tts feminine <1-3> <language>` | Feminine voice, variant 1 to 3 |
| `/tts masculine <1-2> <language>` | Masculine voice, variant 1 or 2 |
| `/tts off` | Back to normal chat |

Languages: `english`, `spanish`, `portuguese`, `polish`, `french`, `german`, `italian`, `dutch`.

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

## Voices and privacy

The voices come from the TTSTool online service (ttstool.com). The text typed while TTS is on is sent to that
service to generate the audio. This project is not affiliated with it.

## License

All rights reserved. JLayer (LGPL 2.1, `lib/`) is bundled unmodified in the mod jars to decode MP3 (see
THIRD_PARTY_NOTICES.md).
