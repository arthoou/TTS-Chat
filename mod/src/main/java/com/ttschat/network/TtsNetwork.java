package com.ttschat.network;

import com.ttschat.TtsChat;
import com.ttschat.mc.Mc;
import com.ttschat.platform.Platform;
import com.ttschat.tts.TtsService;
import com.ttschat.tts.VoiceProvider;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * TTS Chat's channel and the send helpers used by the server. The channel is optional, and
 * nothing is sent to a client that did not announce it, so players without the mod connect
 * normally. Each loader moves the bytes; framing and dispatch are shared.
 */
public final class TtsNetwork {
    /** The channel id, "ttschat:main_v2". */
    public static final String CHANNEL_PATH = "main_v2";
    /** Clients reject messages from a server speaking another protocol version. */
    public static final String PROTOCOL = "2";
    /** Serverbound messages larger than this are dropped (vanilla allows 32 KiB). */
    private static final int MAX_SERVERBOUND = 32 * 1024;

    private TtsNetwork() {
    }

    /** Encodes a message: varint id, then the fields. */
    public static byte[] encode(Payloads.Message message) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeVarInt(message.id());
            message.write(buf);
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return bytes;
        } finally {
            buf.release();
        }
    }

    /** Called by the loader when a client message arrives, on any thread. */
    public static void receive(ServerPlayer player, byte[] bytes) {
        if (bytes.length == 0 || bytes.length > MAX_SERVERBOUND) {
            return;
        }
        MinecraftServer server = Mc.server(player);
        server.execute(() -> {
            Payloads.Message message;
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
            try {
                message = Payloads.readServerbound(buf.readVarInt(), buf);
            } catch (RuntimeException e) {
                TtsChat.LOGGER.warn("Dropped a malformed TTS Chat message from {}", Mc.name(player), e);
                return;
            }
            if (message == null || player.hasDisconnected()) {
                return;
            }
            if (message instanceof Payloads.TtsSelect select) {
                TtsService.select(player, VoiceProvider.byId(select.provider()), select.language(), select.mode());
            }
        });
    }

    /** Sends when the client understands TTS Chat's channel. @return whether it was sent */
    public static boolean send(ServerPlayer player, Payloads.Message message) {
        if (!hasMod(player)) {
            return false;
        }
        Platform.get().send(player, encode(message));
        return true;
    }

    public static boolean hasMod(ServerPlayer player) {
        return player.connection != null && Platform.get().canSend(player);
    }

    public static boolean speak(ServerPlayer player, String text, String provider, int language, int mode) {
        return send(player, new Payloads.TtsSpeak(text, provider, language, mode));
    }

    public static boolean openTtsMenu(ServerPlayer player, String provider, int language, int mode) {
        return send(player, new Payloads.TtsMenu(provider, language, mode));
    }
}
