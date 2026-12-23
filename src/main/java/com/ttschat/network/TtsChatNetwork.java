package com.ttschat.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class TtsChatNetwork {
    private static final String PROTOCOL_VERSION = "2";

    private TtsChatNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(ClientboundTtsSpeakPacket.TYPE, ClientboundTtsSpeakPacket.STREAM_CODEC, ClientboundTtsSpeakPacket::handle);
        registrar.playToClient(ClientboundOpenTtsMenuPacket.TYPE, ClientboundOpenTtsMenuPacket.STREAM_CODEC, ClientboundOpenTtsMenuPacket::handle);
        registrar.playToServer(ServerboundTtsSelectPacket.TYPE, ServerboundTtsSelectPacket.STREAM_CODEC, ServerboundTtsSelectPacket::handle);
    }

    public static void playTts(ServerPlayer player, String text, String voiceName, String pitch) {
        PacketDistributor.sendToPlayer(player, new ClientboundTtsSpeakPacket(text, voiceName, pitch));
    }

    public static void openMenu(ServerPlayer player, int mode, int language) {
        PacketDistributor.sendToPlayer(player, new ClientboundOpenTtsMenuPacket(mode, language));
    }
}
