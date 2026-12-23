package com.ttschat.network;

import com.ttschat.TtsChat;
import com.ttschat.server.TtsChatPresetResolver;
import com.ttschat.server.TtsChatSavedData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Choice made in the /tts menu. Mode 0 turns the voice off. */
public record ServerboundTtsSelectPacket(int mode, int language) implements CustomPacketPayload {
    public static final Type<ServerboundTtsSelectPacket> TYPE = new Type<>(TtsChat.id("select_voice"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundTtsSelectPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ServerboundTtsSelectPacket::mode,
        ByteBufCodecs.VAR_INT, ServerboundTtsSelectPacket::language,
        ServerboundTtsSelectPacket::new
    );

    @Override
    public Type<ServerboundTtsSelectPacket> type() {
        return TYPE;
    }

    public static void handle(ServerboundTtsSelectPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            TtsChatSavedData data = TtsChatSavedData.get(player.server);
            if (packet.mode() <= 0) {
                data.setVoiceMode(player.getUUID(), 0);
                player.sendSystemMessage(Component.translatable("command.ttschat.voice.disabled"));
                return;
            }

            // Only the voices the menu offers; duck modes stay out of reach of a crafted packet.
            TtsChatPresetResolver.VoiceLanguage[] languages = TtsChatPresetResolver.VoiceLanguage.values();
            if (packet.mode() > TtsChatPresetResolver.MODE_MASCULINE_2
                || packet.language() < 0 || packet.language() >= languages.length) {
                return;
            }

            TtsChatPresetResolver.VoiceLanguage language = languages[packet.language()];
            data.setVoiceMode(player.getUUID(), packet.mode());
            data.setVoiceLanguage(player.getUUID(), language);
            player.sendSystemMessage(Component.translatable(
                "command.ttschat.voice.enabled_selection",
                TtsChatPresetResolver.selectionComponent(packet.mode(), language)));
        });
    }
}
