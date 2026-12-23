package com.ttschat.neoforge;

import com.ttschat.TtsChat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/** NeoForge entry point. */
@Mod(TtsChat.MOD_ID)
public final class NeoForgeMod {
    public NeoForgeMod(IEventBus modBus, ModContainer container) {
        TtsChat.init(new NeoForgePlatform());
        modBus.addListener(NeoForgeNetwork::register);
        NeoForgeEvents.register();
        if (NeoForgePlatform.physicalClient()) {
            NeoForgeClient.init(modBus);
        }
    }
}
