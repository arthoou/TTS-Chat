package com.ttschat.tts;

import com.ttschat.tts.TtsPresets.VoiceLanguage;

/** Shared by command registration, saved settings, menu previews and client synthesis. */
public enum VoiceProvider {
    TTSTOOL("ttstool", "TTSTool"),
    SPEECHSTER("speechster", "SpeechSter");

    public final String id;
    public final String label;

    VoiceProvider(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public static VoiceProvider byId(String id) {
        for (VoiceProvider provider : values()) {
            if (provider.id.equals(id)) {
                return provider;
            }
        }
        return null;
    }

    public boolean accepts(int mode) {
        return mode >= 1 && mode <= TtsPresets.MODE_MASCULINE_2;
    }

    public boolean canPlay(int mode) {
        return accepts(mode) || (this == TTSTOOL && (mode == TtsPresets.MODE_DUCK_FEMININE || mode == TtsPresets.MODE_DUCK_MASCULINE));
    }

    public String speaker(VoiceLanguage language, int mode) {
        return switch (this) {
            case TTSTOOL -> {
                String voice = TtsPresets.resolveVoiceName(language, mode);
                yield voice.substring(voice.lastIndexOf('(') + 1, voice.lastIndexOf(')')).split("-")[0];
            }
            case SPEECHSTER -> SpeechSterVoice.get(language, mode).name();
        };
    }
}
