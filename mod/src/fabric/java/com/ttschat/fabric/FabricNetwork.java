package com.ttschat.fabric;

import com.ttschat.TtsChat;
import com.ttschat.network.TtsNetwork;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
//#if MC>=1.20.5
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#else
//$$ import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
//$$ import net.minecraft.resources.ResourceLocation;
//#endif

/** TTS Chat's channel on Fabric: one optional payload that carries the message bytes. */
public final class FabricNetwork {
    private FabricNetwork() {
    }

    static byte[] readAll(FriendlyByteBuf buf) {
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        return bytes;
    }

    //#if MC>=1.20.5
    public record TtsPayload(byte[] data) implements CustomPacketPayload {
        public static final Type<TtsPayload> TYPE = new Type<>(TtsChat.id(TtsNetwork.CHANNEL_PATH));
        public static final StreamCodec<FriendlyByteBuf, TtsPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeBytes(payload.data()), buf -> new TtsPayload(readAll(buf)));

        @Override
        public Type<TtsPayload> type() {
            return TYPE;
        }
    }

    static void register() {
        PayloadTypeRegistry.playC2S().register(TtsPayload.TYPE, TtsPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TtsPayload.TYPE, TtsPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TtsPayload.TYPE, (payload, context) -> TtsNetwork.receive(context.player(), payload.data()));
    }

    static boolean canSend(ServerPlayer player) {
        return ServerPlayNetworking.canSend(player, TtsPayload.TYPE);
    }

    static void send(ServerPlayer player, byte[] bytes) {
        ServerPlayNetworking.send(player, new TtsPayload(bytes));
    }
    //#else
    //$$ static final ResourceLocation ID = TtsChat.id(TtsNetwork.CHANNEL_PATH);
    //$$
    //$$ static void register() {
    //$$     ServerPlayNetworking.registerGlobalReceiver(ID, (server, player, handler, buf, sender) -> TtsNetwork.receive(player, readAll(buf)));
    //$$ }
    //$$
    //$$ static boolean canSend(ServerPlayer player) {
    //$$     return ServerPlayNetworking.canSend(player, ID);
    //$$ }
    //$$
    //$$ static void send(ServerPlayer player, byte[] bytes) {
    //$$     FriendlyByteBuf buf = PacketByteBufs.create();
    //$$     buf.writeBytes(bytes);
    //$$     ServerPlayNetworking.send(player, ID, buf);
    //$$ }
    //#endif
}
