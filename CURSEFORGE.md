# CurseForge page: TTS Chat

> "TTS Chat" is a suggested name; check it is free on CurseForge before using it. Alternatives: "Voice Chat TTS", "Simple TTS", "Chat to Speech".

## Summary (max 250 characters)

Text to speech for your chat. Type a message and it is spoken through Simple Voice Chat or Plasmo Voice as your own voice. 8 languages, many voices, simple /tts command. Works with NEXEL on Simple Voice Chat. No cable or extra app needed.

## Description

# TTS Chat - Text to Speech for Voice Chat

**Type in chat, be heard in voice chat.** TTS Chat turns your chat messages into speech and sends them through your
voice chat as if you had said them yourself. Great for players without a microphone, shy players, roleplay servers
and anyone who just wants a funny voice.

Works with **Simple Voice Chat** and **Plasmo Voice** (both optional).

## Features
- Your chat messages are **spoken instead of shown in chat**.
- **8 languages:** English, Spanish, Portuguese, Polish, French, German, Italian and Dutch.
- **Several voices per language**, feminine and masculine, picked with a command or an in-game menu.
- Other players hear it as your own voice, in proximity or in your group, exactly like normal speech.
- **Compatible with NEXEL** (live transcription and translation), as long as you use **Simple Voice Chat**: NEXEL
  receives the TTS like your own voice, so it is transcribed and translated for the other players too.
- No virtual cable, no extra program, nothing to configure: the microphone and speaker are the ones you already use
  in your voice chat.
- Without a voice chat mod, the voice simply plays on your default sound output.

## How to use
Pick a voice with a command, or just type `/tts` to open the menu:

| Command | What it does |
| --- | --- |
| `/tts` | Opens the voice menu |
| `/tts feminine <1-3> <language>` | Feminine voice, variant 1 to 3 |
| `/tts masculine <1-2> <language>` | Masculine voice, variant 1 or 2 |
| `/tts off` | Back to normal chat |

Languages: `english`, `spanish`, `portuguese`, `polish`, `french`, `german`, `italian`, `dutch`.

Examples:
```
/tts feminine 1 english
/tts masculine 2 portuguese
/tts feminine 3 spanish
/tts off
```
Once a voice is on, just type in chat. Messages can be up to 1000 characters.

## Voice chat notes
- **NEXEL:** compatible only through Simple Voice Chat. With Plasmo Voice, NEXEL does not receive the TTS audio.
- **Simple Voice Chat:** the TTS is merged into your microphone, so it goes out even if you are not holding
  push-to-talk. You also hear your own TTS on the speaker you chose in Simple Voice Chat. If you mute the microphone,
  the TTS plays locally instead.
- **Plasmo Voice:** the TTS goes out like your microphone, so use voice activation or hold your push-to-talk key. A copy
  plays on your default output so you hear yourself.

## Supported versions
One jar per Minecraft version and loader:

| Minecraft | Fabric | Forge | NeoForge |
| --- | --- | --- | --- |
| 1.18.2 | yes | yes | (does not exist) |
| 1.20.1 | | yes | |
| 1.21.1 | yes | yes | yes |
| 1.21.11 | yes | yes | |
| 26.2 | yes | | yes |

## Requirements
- Fabric API on Fabric.
- Install it on the **server and on every player's client** (the client speaks the message).
- Simple Voice Chat or Plasmo Voice (optional).

## Internet and privacy
The voices come from the **TTSTool online service (ttstool.com)**. The text of the messages you type while TTS is on is
sent to that service to generate the audio, so an internet connection is needed. Do not use TTS for anything you would
not want sent to a third party. This mod is not affiliated with TTSTool, Simple Voice Chat or Plasmo Voice. If the
service is unavailable the TTS cannot play.

## Credits
Made by arthou. Uses JLayer (LGPL 2.1) to decode MP3 audio, bundled unmodified.
Source code: https://github.com/arthoou/TTS-Chat

---

## Logo ideas (512x512, readable at 64x64)

1. **Speech-bubble block (recommended):** a chunky Minecraft-style speech bubble with a pixel sound wave inside it
   (three vertical bars of different heights), in the colors your mod already uses (gold and dark brown), on a
   transparent background. Reads as "chat + voice" at a glance.
2. **Chat box with speaker:** the "T T S" letters as pixel blocks, with a small speaker icon and two sound arcs coming
   out of the right side.
3. **Mouth block:** a grass or stone block with a pixel mouth and a speech bubble coming out of it. Funnier, but harder
   to read when small.

Keep it simple: one main shape, at most three colors, thick outline, no tiny text. Make your own art and do not
reuse Mojang textures or someone else's drawing.
