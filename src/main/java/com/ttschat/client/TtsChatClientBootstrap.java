package com.ttschat.client;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class TtsChatClientBootstrap {
    private static boolean initialized;

    private TtsChatClientBootstrap() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        initialized = true;
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> TtsChatVoiceChat.clear());

        // Plasmo Voice has no plugin discovery for us: its addon is loaded by hand, and only
        // when the mod is there. Simple Voice Chat finds its plugin on its own.
        if (ModList.get().isLoaded("plasmovoice")) {
            try {
                com.ttschat.client.plasmo.TtsChatPlasmoAddon.init();
            } catch (Throwable ignored) {
                // an incompatible Plasmo Voice just leaves the TTS local
            }
        }
    }
}
