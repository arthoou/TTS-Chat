package com.ttschat.neoforge;

import com.ttschat.platform.CommonEvents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Forwards NeoForge game events to {@link CommonEvents}. */
public final class NeoForgeEvents {
    private NeoForgeEvents() {
    }

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener((RegisterCommandsEvent event) -> CommonEvents.registerCommands(event.getDispatcher()));
        bus.addListener((ServerStartingEvent event) -> CommonEvents.serverStarting(event.getServer()));
        bus.addListener((ServerStoppedEvent event) -> CommonEvents.serverStopped(event.getServer()));
        // HIGHEST: chat formatters cancel the event and re-broadcast their own line at NORMAL, and a
        // cancelled event never reaches a listener registered after them. TTS has to claim the message first.
        bus.addListener(EventPriority.HIGHEST, (ServerChatEvent event) -> {
            if (CommonEvents.chat(event.getPlayer(), event.getRawText())) {
                event.setCanceled(true);
            }
        });
    }
}
