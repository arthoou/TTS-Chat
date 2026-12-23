package com.ttschat.network;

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
    public static final int TTS_SPEAK = 1;
    public static final int TTS_MENU = 2;
    public static final int TTS_SELECT = 3;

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

    public record TtsSpeak(String text, String voice, String pitch) implements Message {
        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(text);
            buf.writeUtf(voice);
            buf.writeUtf(pitch);
        }

        public static TtsSpeak read(FriendlyByteBuf buf) {
            return new TtsSpeak(buf.readUtf(), buf.readUtf(), buf.readUtf());
        }

        @Override
        public int id() {
            return TTS_SPEAK;
        }
    }

    public record TtsMenu(int mode, int language) implements Message {
        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(mode);
            buf.writeVarInt(language);
        }

        public static TtsMenu read(FriendlyByteBuf buf) {
            return new TtsMenu(buf.readVarInt(), buf.readVarInt());
        }

        @Override
        public int id() {
            return TTS_MENU;
        }
    }

    // =========================================================== to server

    public record TtsSelect(int mode, int language) implements Message {
        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(mode);
            buf.writeVarInt(language);
        }

        public static TtsSelect read(FriendlyByteBuf buf) {
            return new TtsSelect(buf.readVarInt(), buf.readVarInt());
        }

        @Override
        public int id() {
            return TTS_SELECT;
        }
    }
}
