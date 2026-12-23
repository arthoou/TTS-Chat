package com.ttschat.client;

import com.ttschat.platform.Platform;
import com.ttschat.voice.PlasmoAddon;

/**
 * Loader-independent client hooks. Each loader's client glue calls these. TTS Chat has no
 * keys or HUD; the work happens when the server sends a message to speak.
 */
public final class TtsClient {
    private TtsClient() {
    }

    /** Called once on the physical client. */
    public static void init() {
        ClientSmoke.start();
        // Plasmo Voice has no plugin discovery for us: its addon is loaded by hand, and only
        // when the mod is there. Simple Voice Chat finds its plugin on its own.
        if (Platform.get().isModLoaded("plasmovoice")) {
            try {
                PlasmoAddon.init();
            } catch (Throwable ignored) {
                // an incompatible Plasmo Voice just leaves the TTS local
            }
        }
    }
}
