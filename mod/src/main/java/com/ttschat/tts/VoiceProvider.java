package com.ttschat.tts;

import com.ttschat.tts.TtsPresets.VoiceLanguage;

/** Shared by command registration, saved settings, menu previews and client synthesis. */
public enum VoiceProvider {
    TTSTOOL("ttstool", "TTSTool"),
    ESPEAK("espeak", "eSpeak NG"),
    GOOGLE("google", "Google Cloud");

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

    public String speaker(VoiceLanguage language, int mode) {
        return switch (this) {
            case TTSTOOL -> {
                String voice = TtsPresets.resolveVoiceName(language, mode);
                yield voice.substring(voice.lastIndexOf('(') + 1, voice.lastIndexOf(')')).split("-")[0];
            }
            case ESPEAK -> switch (mode) {
                case 1 -> "f1";
                case 2 -> "f2";
                case 3 -> "f3";
                case 4 -> "m1";
                case 5 -> "m2";
                default -> throw new IllegalArgumentException("Invalid eSpeak voice");
            };
            case GOOGLE -> switch (mode) {
                case 1 -> "Kore";
                case 2 -> "Aoede";
                case 3 -> "Zephyr";
                case 4 -> "Charon";
                case 5 -> "Puck";
                default -> throw new IllegalArgumentException("Invalid Google voice");
            };
        };
    }
}
