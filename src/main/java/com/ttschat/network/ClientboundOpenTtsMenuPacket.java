package com.ttschat.network;

import com.ttschat.TtsChat;
import com.ttschat.client.screen.TtsChatMenuScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Opens the /tts menu, pre-filled with the player's current voice (mode 0 = off, language -1 = none). */
public record ClientboundOpenTtsMenuPacket(int mode, int language) implements CustomPacketPayload {
    public static final Type<ClientboundOpenTtsMenuPacket> TYPE = new Type<>(TtsChat.id("open_menu"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundOpenTtsMenuPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ClientboundOpenTtsMenuPacket::mode,
        ByteBufCodecs.VAR_INT, ClientboundOpenTtsMenuPacket::language,
        ClientboundOpenTtsMenuPacket::new
    );

    @Override
    public Type<ClientboundOpenTtsMenuPacket> type() {
        return TYPE;
    }

    public static void handle(ClientboundOpenTtsMenuPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> TtsChatMenuScreen.open(packet.mode(), packet.language()));
    }
}
