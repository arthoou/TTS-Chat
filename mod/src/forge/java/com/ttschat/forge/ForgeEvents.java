package com.ttschat.forge;

import com.ttschat.platform.CommonEvents;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/** Forwards Forge game events to {@link CommonEvents}. */
public final class ForgeEvents {
    private ForgeEvents() {
    }

    static void register() {
        ForgeBus.on(RegisterCommandsEvent.class, event -> CommonEvents.registerCommands(event.getDispatcher()));
        ForgeBus.on(ServerStartingEvent.class, event -> CommonEvents.serverStarting(event.getServer()));
        ForgeBus.on(ServerStoppedEvent.class, event -> CommonEvents.serverStopped(event.getServer()));
        //#if MC>=1.20.2
        ForgeBus.cancelIf(ServerChatEvent.class, event -> CommonEvents.chat(event.getPlayer(), event.getRawText()));
        //#elif MC>=1.19
        //$$ // 1.19 to 1.20.1 fire ServerChatEvent on a worker thread: ChatBroadcastMixin handles chat on the server thread.
        //#else
        //$$ ForgeBus.cancelIf(ServerChatEvent.class, event -> CommonEvents.chat(event.getPlayer(), event.getMessage()));
        //#endif
    }
}
