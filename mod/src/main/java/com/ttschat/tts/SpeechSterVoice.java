package com.ttschat.tts;

import com.ttschat.tts.TtsPresets.VoiceLanguage;

import java.util.List;
import java.util.Map;

/** IDs from https://freeapi.pro/api/voices. Each row follows TtsPresets modes F1, F2, F3, M1, M2. */
public record SpeechSterVoice(String name, String id, int pitch) {
    private static final Map<VoiceLanguage, List<SpeechSterVoice>> VOICES = Map.of(
        VoiceLanguage.ENGLISH, List.of(
            new SpeechSterVoice("Aria", "voice-109", 0),
            new SpeechSterVoice("Ava", "voice-111", 0),
            new SpeechSterVoice("Jenny", "voice-119", 0),
            new SpeechSterVoice("Andrew", "voice-108", 0),
            new SpeechSterVoice("Guy", "voice-118", 0)),
        VoiceLanguage.SPANISH, List.of(
            new SpeechSterVoice("Elvira", "voice-256", 0),
            new SpeechSterVoice("Ximena", "voice-257", 0),
            new SpeechSterVoice("Dalia", "voice-264", 0),
            new SpeechSterVoice("Alvaro", "voice-255", 0),
            new SpeechSterVoice("Jorge", "voice-265", 0)),
        VoiceLanguage.PORTUGUESE, List.of(
            new SpeechSterVoice("Francisca", "voice-221", 0),
            new SpeechSterVoice("Raquel", "voice-224", 0),
            new SpeechSterVoice("Francisca +14", "voice-221", 14),
            new SpeechSterVoice("Antonio", "voice-220", 0),
            new SpeechSterVoice("Duarte", "voice-223", 0)),
        VoiceLanguage.POLISH, List.of(
            new SpeechSterVoice("Zofia", "voice-219", 0),
            new SpeechSterVoice("Zofia -12", "voice-219", -12),
            new SpeechSterVoice("Zofia +14", "voice-219", 14),
            new SpeechSterVoice("Marek", "voice-218", 0),
            new SpeechSterVoice("Marek -12", "voice-218", -12)),
        VoiceLanguage.FRENCH, List.of(
            new SpeechSterVoice("Charline", "voice-131", 0),
            new SpeechSterVoice("Sylvie", "voice-135", 0),
            new SpeechSterVoice("Ariane", "voice-137", 0),
            new SpeechSterVoice("Gerard", "voice-132", 0),
            new SpeechSterVoice("Antoine", "voice-133", 0)),
        VoiceLanguage.GERMAN, List.of(
            new SpeechSterVoice("Ingrid", "voice-148", 0),
            new SpeechSterVoice("Leni", "voice-151", 0),
            new SpeechSterVoice("Ingrid +14", "voice-148", 14),
            new SpeechSterVoice("Jonas", "voice-149", 0),
            new SpeechSterVoice("Jan", "voice-150", 0)),
        VoiceLanguage.ITALIAN, List.of(
            new SpeechSterVoice("Isabella", "voice-178", 0),
            new SpeechSterVoice("Isabella -12", "voice-178", -12),
            new SpeechSterVoice("Isabella +14", "voice-178", 14),
            new SpeechSterVoice("Diego", "voice-175", 0),
            new SpeechSterVoice("Diego -12", "voice-175", -12)),
        VoiceLanguage.DUTCH, List.of(
            new SpeechSterVoice("Fenna", "voice-76", 0),
            new SpeechSterVoice("Colette", "voice-75", 0),
            new SpeechSterVoice("Dena", "voice-74", 0),
            new SpeechSterVoice("Maarten", "voice-77", 0),
            new SpeechSterVoice("Arnaud", "voice-73", 0))
    );

    public static SpeechSterVoice get(VoiceLanguage language, int mode) {
        return VOICES.get(language).get(mode - 1);
    }
}
