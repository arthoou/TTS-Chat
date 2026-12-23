package com.ttschat.client;

import com.ttschat.client.tts.TtsMenuScreen;
import com.ttschat.client.tts.VoiceClient;
import com.ttschat.network.Payloads;

/** Client-side payload handlers. Only ever called on the client, on the main thread. */
public final class ClientPayloads {
    private ClientPayloads() {
    }

    static void handle(Payloads.Message message) {
        if (message instanceof Payloads.TtsSpeak payload) {
            ClientSmoke.speakReceived();
            VoiceClient.speak(payload.text(), payload.voice(), payload.pitch());
        } else if (message instanceof Payloads.TtsMenu payload) {
            ClientSmoke.menuRequested();
            TtsMenuScreen.open(payload.mode(), payload.language());
        }
    }
}
