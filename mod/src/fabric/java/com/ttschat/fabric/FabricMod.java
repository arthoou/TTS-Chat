package com.ttschat.fabric;

import com.ttschat.TtsChat;
import net.fabricmc.api.ModInitializer;

/** Fabric entry point (both sides). */
public final class FabricMod implements ModInitializer {
    @Override
    public void onInitialize() {
        TtsChat.init(new FabricPlatform());
        FabricNetwork.register();
        FabricEvents.register();
    }
}
