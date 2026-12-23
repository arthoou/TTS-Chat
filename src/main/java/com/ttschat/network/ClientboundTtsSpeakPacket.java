package com.ttschat.network;

import com.ttschat.TtsChat;
import com.ttschat.client.TtsChatVoiceClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundTtsSpeakPacket(String text, String voiceName, String pitch) implements CustomPacketPayload {
    public static final Type<ClientboundTtsSpeakPacket> TYPE = new Type<>(TtsChat.id("tts_speak"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundTtsSpeakPacket> STREAM_CODEC = StreamCodec.of(
        (buffer, packet) -> {
            buffer.writeUtf(packet.text());
            buffer.writeUtf(packet.voiceName());
            buffer.writeUtf(packet.pitch());
        },
        buffer -> new ClientboundTtsSpeakPacket(buffer.readUtf(), buffer.readUtf(), buffer.readUtf())
    );

    @Override
    public Type<ClientboundTtsSpeakPacket> type() {
        return TYPE;
    }

    public static void handle(ClientboundTtsSpeakPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> TtsChatVoiceClient.speak(packet.text(), packet.voiceName(), packet.pitch()));
    }
}
