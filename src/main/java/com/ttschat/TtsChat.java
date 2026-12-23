package com.ttschat;

import com.ttschat.client.TtsChatClientBootstrap;
import com.ttschat.command.TtsChatCommands;
import com.ttschat.network.TtsChatNetwork;
import com.ttschat.server.TtsChatHandler;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.NeoForge;

/** TTS Chat: text to speech for chat, spoken through the voice chat. */
@Mod(TtsChat.MOD_ID)
public final class TtsChat {
    public static final String MOD_ID = "ttschat";

    public TtsChat(IEventBus modBus) {
        modBus.addListener(TtsChatNetwork::register);
        NeoForge.EVENT_BUS.addListener(TtsChatCommands::register);
        // HIGHEST: chat formatters (other chat mods, bubbles, ...) cancel the event and
        // re-broadcast their own line at NORMAL, and a cancelled event never reaches
        // a NORMAL listener registered after them. TTS has to claim the message first.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, TtsChatHandler::onServerChat);

        if (FMLLoader.getDist() == Dist.CLIENT) {
            TtsChatClientBootstrap.init();
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
