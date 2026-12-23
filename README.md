# TTS Chat

Text to speech for chat, for NeoForge 1.21.1. Type a message and it is spoken through your voice chat.

- Chat messages from players with a TTS voice selected are spoken on their client. The voice is fetched and
  decoded inside the game: there is no helper app and no virtual cable.
- With [Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat) installed, the voice is merged into
  your microphone stream: other players hear it as your own voice, you hear it on the voice chat speaker, and
  mods that listen to the microphone receive it too, so it is compatible with NEXEL (live transcription and translation)
  as long as you use Simple Voice Chat.
- With [Plasmo Voice](https://modrinth.com/mod/plasmo-voice) it replaces the microphone frames the same way
  (voice activation, or the push-to-talk key held) and plays a local copy so you hear yourself.
- Without a voice chat it plays on the default sound output.
- Both voice chats are optional (compile-only dependencies).

## Building

Requires JDK 21.

```
./gradlew build
```

The jar lands in `build/libs/`.

## License

All rights reserved. JLayer (LGPL 2.1, `lib/`) is bundled unmodified in the mod jar to decode MP3.
