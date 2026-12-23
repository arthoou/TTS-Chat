package com.ttschat.platform;

import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

/**
 * What each loader provides to the shared code. The loader's entry point
 * installs its implementation with {@link #install} before anything else runs.
 */
public interface Platform {
    /** "fabric", "forge" or "neoforge". */
    String loader();

    Path configDir();

    boolean isModLoaded(String modId);

    /** True on a physical client (singleplayer or a client connected to a server). */
    boolean isClient();

    // ---------------------------------------------------------------- network

    /** Whether the player's client announced TTS Chat'sss channel. */
    boolean canSend(ServerPlayer player);

    /** Sends one message on TTS Chat'sss channel. Only call when {@link #canSend} is true. */
    void send(ServerPlayer player, byte[] message);

    /** Client side: whether the server has TTS Chat'sss channel. */
    boolean canSendToServer();

    /** Client side: sends one message to the server. */
    void sendToServer(byte[] message);

    // ------------------------------------------------------------------ access

    final class Holder {
        private static Platform instance;

        private Holder() {
        }
    }

    static void install(Platform platform) {
        Holder.instance = platform;
    }

    static Platform get() {
        Platform platform = Holder.instance;
        if (platform == null) {
            throw new IllegalStateException("TTS Chat platform not installed");
        }
        return platform;
    }
}
