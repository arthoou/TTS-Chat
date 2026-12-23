package com.ttschat.fabric;

import com.ttschat.platform.CommonEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
//#if MC>=1.19
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.chat.PlayerChatMessage;
//#else
//$$ import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
//#endif

/**
 * Forwards Fabric API events to {@link CommonEvents}. Chat before 1.19, when Fabric API had
 * no message event, comes from {@code mixin.ChatMixin}.
 */
public final class FabricEvents {
    private FabricEvents() {
    }

    static void register() {
        //#if MC>=1.19
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> CommonEvents.registerCommands(dispatcher));
        //#else
        //$$ CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> CommonEvents.registerCommands(dispatcher));
        //#endif
        ServerLifecycleEvents.SERVER_STARTING.register(CommonEvents::serverStarting);
        ServerLifecycleEvents.SERVER_STOPPED.register(CommonEvents::serverStopped);
        //#if MC>=1.19
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> !CommonEvents.chat(sender, rawText(message)));
        //#endif
    }

    //#if MC>=1.19
    private static String rawText(PlayerChatMessage message) {
        //#if MC>=1.19.3
        return message.signedContent();
        //#else
        //$$ return message.signedContent().plain();
        //#endif
    }
    //#endif
}
