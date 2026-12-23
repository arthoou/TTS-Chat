package com.ttschat.neoforge;

import com.ttschat.TtsChat;
import com.ttschat.network.TtsNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
//#if MC>=1.20.6
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
//#if MC<1.21.6
//$$ import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
//#endif
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//$$ import net.neoforged.neoforge.network.PacketDistributor;
//$$ import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
//$$ import net.neoforged.neoforge.network.registration.IPayloadRegistrar;
//#endif

/** TTS Chat's channel on NeoForge: one optional payload that carries the message bytes. */
public final class NeoForgeNetwork {
    private NeoForgeNetwork() {
    }

    static byte[] readAll(FriendlyByteBuf buf) {
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        return bytes;
    }

    //#if MC>=1.20.6
    public record TtsPayload(byte[] data) implements CustomPacketPayload {
        public static final Type<TtsPayload> TYPE = new Type<>(TtsChat.id(TtsNetwork.CHANNEL_PATH));
        public static final StreamCodec<FriendlyByteBuf, TtsPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeBytes(payload.data()), buf -> new TtsPayload(readAll(buf)));

        @Override
        public Type<TtsPayload> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(TtsNetwork.PROTOCOL).optional();
        //#if MC>=1.21.6
        // The client handler is registered by NeoForgeClient (RegisterClientPayloadHandlersEvent).
        registrar.playBidirectional(TtsPayload.TYPE, TtsPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                TtsNetwork.receive(player, payload.data());
            }
        });
        //#else
        //$$ registrar.playBidirectional(TtsPayload.TYPE, TtsPayload.CODEC, new DirectionalPayloadHandler<>(
        //$$     (payload, context) -> NeoForgeClient.receive(payload.data()),
        //$$     (payload, context) -> {
        //$$         if (context.player() instanceof ServerPlayer player) {
        //$$             TtsNetwork.receive(player, payload.data());
        //$$         }
        //$$     }));
        //#endif
    }

    static boolean canSend(ServerPlayer player) {
        return player.connection.hasChannel(TtsPayload.TYPE);
    }

    static void send(ServerPlayer player, byte[] bytes) {
        player.connection.send(new TtsPayload(bytes));
    }
    //#else
    //$$ public record TtsPayload(byte[] data) implements CustomPacketPayload {
    //$$     public static final ResourceLocation ID = TtsChat.id(TtsNetwork.CHANNEL_PATH);
    //$$
    //$$     static TtsPayload read(FriendlyByteBuf buf) {
    //$$         return new TtsPayload(readAll(buf));
    //$$     }
    //$$
    //$$     @Override
    //$$     public void write(FriendlyByteBuf buf) {
    //$$         buf.writeBytes(data);
    //$$     }
    //$$
    //$$     @Override
    //$$     public ResourceLocation id() {
    //$$         return ID;
    //$$     }
    //$$ }
    //$$
    //$$ static void register(RegisterPayloadHandlerEvent event) {
    //$$     IPayloadRegistrar registrar = event.registrar(TtsChat.MOD_ID).versioned(TtsNetwork.PROTOCOL).optional();
    //$$     registrar.play(TtsPayload.ID, TtsPayload::read, handler -> handler
    //$$         .client((payload, context) -> NeoForgeClient.receive(payload.data()))
    //$$         .server((payload, context) -> context.player().ifPresent(player -> {
    //$$             if (player instanceof ServerPlayer serverPlayer) {
    //$$                 TtsNetwork.receive(serverPlayer, payload.data());
    //$$             }
    //$$         })));
    //$$ }
    //$$
    //$$ static boolean canSend(ServerPlayer player) {
    //$$     return player.connection.isConnected(TtsPayload.ID);
    //$$ }
    //$$
    //$$ static void send(ServerPlayer player, byte[] bytes) {
    //$$     PacketDistributor.PLAYER.with(player).send(new TtsPayload(bytes));
    //$$ }
    //#endif
}
