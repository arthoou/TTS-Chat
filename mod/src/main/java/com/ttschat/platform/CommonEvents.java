package com.ttschat.platform;

import com.mojang.brigadier.CommandDispatcher;
import com.ttschat.tts.TtsCommands;
import com.ttschat.tts.TtsService;
import com.ttschat.tts.TtsStore;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Loader-independent event handlers. Each loader's glue forwards its own events (or mixin
 * hooks) here; nothing in this class touches a loader API.
 */
public final class CommonEvents {
    private CommonEvents() {
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        TtsCommands.register(dispatcher);
    }

    public static void serverStarting(MinecraftServer server) {
        TtsStore.load(server);
        if (System.getenv("TTSCHAT_SMOKE") != null) {
            // Boot test (CI and development): checks the command is registered, then stops.
            new Thread(() -> {
                try {
                    Thread.sleep(8000L);
                } catch (InterruptedException ignored) {
                    return;
                }
                boolean ok = server.getCommands().getDispatcher().getRoot().getChild("tts") != null;
                System.out.println(ok ? "TTSCHAT SMOKE OK" : "TTSCHAT SMOKE FAILED: /tts is not registered");
                server.halt(false);
            }, "ttschat-smoke").start();
        }
    }

    public static void serverStopped(MinecraftServer server) {
        TtsStore.unload();
    }

    /** A chat line. @return true to cancel it: it was taken as speech */
    public static boolean chat(ServerPlayer player, String rawText) {
        return TtsService.speak(player, rawText);
    }
}
