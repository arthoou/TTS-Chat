package com.ttschat.client;

import com.ttschat.client.tts.TtsMenuScreen;
import com.ttschat.client.tts.VoiceClient;
import com.ttschat.network.Payloads;
import com.ttschat.tts.TtsPresets;
import com.ttschat.tts.VoiceProvider;

/** Client-side payload handlers. Only ever called on the client, on the main thread. */
public final class ClientPayloads {
    private ClientPayloads() {
    }

    static void handle(Payloads.Message message) {
        if (message instanceof Payloads.TtsSpeak payload) {
            VoiceProvider provider = VoiceProvider.byId(payload.provider());
            var language = TtsPresets.VoiceLanguage.fromOrdinal(payload.language());
            int maxMode = provider == VoiceProvider.TTSTOOL ? TtsPresets.MAX_MODE : TtsPresets.MODE_MASCULINE_2;
            if (provider != null && language != null && payload.mode() >= 1 && payload.mode() <= maxMode) {
                ClientSmoke.speakReceived();
                VoiceClient.speak(payload.text(), provider, language, payload.mode());
            }
        } else if (message instanceof Payloads.TtsMenu payload) {
            VoiceProvider provider = VoiceProvider.byId(payload.provider());
            if (provider != null) {
                ClientSmoke.menuRequested();
                TtsMenuScreen.open(provider, payload.language(), payload.mode());
            }
        }
    }
}
