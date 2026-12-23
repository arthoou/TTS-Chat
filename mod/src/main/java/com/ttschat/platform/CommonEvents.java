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
        String smoke = System.getenv("TTSCHAT_SMOKE");
        if (smoke != null) {
            // Boot test (CI and development): checks the command is registered. With
            // TTSCHAT_SMOKE=client it then waits for a bot (tools/client-smoke) until the file
            // ttschat-smoke.done appears; otherwise it stops at once.
            new Thread(() -> {
                try {
                    Thread.sleep(8000L);
                    boolean ok = server.getCommands().getDispatcher().getRoot().getChild("tts") != null;
                    System.out.println(ok ? "TTSCHAT SMOKE OK" : "TTSCHAT SMOKE FAILED: /tts is not registered");
                    if ("client".equals(smoke) && ok) {
                        System.out.println("TTSCHAT SMOKE READY");
                        java.nio.file.Path done = java.nio.file.Path.of("ttschat-smoke.done");
                        for (int i = 0; i < 600 && !java.nio.file.Files.exists(done); i++) {
                            Thread.sleep(500L);
                        }
                    }
                } catch (InterruptedException ignored) {
                    return;
                }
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
