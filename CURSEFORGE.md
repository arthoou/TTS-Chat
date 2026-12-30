# CurseForge page: TTS Chat

> "TTS Chat" is a suggested name; check it is free on CurseForge before using it. Alternatives: "Voice Chat TTS", "Simple TTS", "Chat to Speech".

## Summary (max 250 characters)

Text to speech for your chat. Type a message and it is spoken through Simple Voice Chat or Plasmo Voice as your own voice. 8 languages, many voices, simple /tts command. Works with NEXEL on Simple Voice Chat. No API key required.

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
- All voices work without a virtual cable or extra software.
- Without a voice chat mod, the voice simply plays on your default sound output.

## How to use
Pick a voice with a command, or just type `/tts` to open the menu:

| Command | What it does |
| --- | --- |
| `/tts` | Opens the voice menu |
| `/tts <provider> <language> feminine <1-3>` | Feminine voice, variant 1 to 3 |
| `/tts <provider> <language> masculine <1-2>` | Masculine voice, variant 1 or 2 |
| `/tts off` | Back to normal chat |

Choose `ttstool` or `speechster`, then the language, gender and variant. Both work online without an account, API key or additional voice software.

Supported voice languages are `english`, `spanish`, `portuguese`, `polish`, `french`, `german`, `italian`, `dutch`.

For example
```
/tts ttstool english feminine 1
/tts speechster portuguese masculine 1
/tts speechster spanish feminine 2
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
- **[TTSTool](https://ttstool.com/faq.html)** uses the original voice presets.
- **[SpeechSter](https://freeapi.pro/speech)** advertises free access without usage quotas. The mod offers five presets per language. Some reuse a speaker with a pitch adjustment, shown as a signed number. For Brazilian Portuguese use `/tts speechster portuguese feminine 1` (Francisca) or `/tts speechster portuguese masculine 1` (Antonio). Variant 2 uses European Portuguese (Raquel or Duarte).

There is no usage counter in the mod. Individual chat messages are limited to 1,000 characters. The client sends the prepared text only to the chosen speech provider. Online services can change, become unavailable or limit requests. Use `/tts` to switch if needed. Update the server and clients together to 1.2.0.

## Text corrections

The client expands chat abbreviations and fixes common spelling, accent and grammar mistakes in the selected voice language. For example, `vcs ta no bau?` becomes `vocês estão no baú?`. This runs locally before synthesis. It skips links, handles, online player names and numeric identifiers. The built-in rules cover common cases and can miss context.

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
