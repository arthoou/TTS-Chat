package com.ttschat.network;

import com.ttschat.tts.TtsService;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Every message TTS Chat sends. All travel on one optional channel as a message id
 * followed by the fields, so each loader only has to move bytes. Vanilla clients never
 * receive them.
 */
public final class Payloads {
    private Payloads() {
    }

    /** A message: its id on the channel and how it writes itself. */
    public interface Message {
        int id();

        void write(FriendlyByteBuf buf);
    }

    // Ids. Never reuse a number: old clients would misread it.
    public static final int TTS_SPEAK = 4;
    public static final int TTS_MENU = 5;
    public static final int TTS_SELECT = 6;

    /** Reads a message the server may receive; null for anything else. */
    public static Message readServerbound(int id, FriendlyByteBuf buf) {
        return id == TTS_SELECT ? TtsSelect.read(buf) : null;
    }

    /** Reads a message the client may receive; null for anything else. */
    public static Message readClientbound(int id, FriendlyByteBuf buf) {
        return switch (id) {
            case TTS_SPEAK -> TtsSpeak.read(buf);
            case TTS_MENU -> TtsMenu.read(buf);
            default -> null;
        };
    }

    // =========================================================== to client

    public record TtsSpeak(String text, String provider, int language, int mode) implements Message {
        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(text, TtsService.MAX_LENGTH);
            buf.writeUtf(provider, 16);
            buf.writeVarInt(language);
            buf.writeVarInt(mode);
        }

        public static TtsSpeak read(FriendlyByteBuf buf) {
            return new TtsSpeak(buf.readUtf(TtsService.MAX_LENGTH), buf.readUtf(16), buf.readVarInt(), buf.readVarInt());
        }

        @Override
        public int id() {
            return TTS_SPEAK;
        }
    }

    public record TtsMenu(String provider, int language, int mode) implements Message {
        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(provider, 16);
            buf.writeVarInt(language);
            buf.writeVarInt(mode);
        }

        public static TtsMenu read(FriendlyByteBuf buf) {
            return new TtsMenu(buf.readUtf(16), buf.readVarInt(), buf.readVarInt());
        }

        @Override
        public int id() {
            return TTS_MENU;
        }
    }

    // =========================================================== to server

    public record TtsSelect(String provider, int language, int mode) implements Message {
        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(provider, 16);
            buf.writeVarInt(language);
            buf.writeVarInt(mode);
        }

        public static TtsSelect read(FriendlyByteBuf buf) {
            return new TtsSelect(buf.readUtf(16), buf.readVarInt(), buf.readVarInt());
        }

        @Override
        public int id() {
            return TTS_SELECT;
        }
    }
}
