package com.ttschat.neoforge;

import com.ttschat.client.ClientNetwork;
import com.ttschat.client.TtsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.bus.api.IEventBus;
//#if MC<1.20.6
//$$ import net.neoforged.neoforge.network.PacketDistributor;
//#endif
//#if MC>=1.21.6
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
//#endif

/** NeoForge client glue. Only loaded on a physical client. */
public final class NeoForgeClient {
    private NeoForgeClient() {
    }

    static void init(IEventBus modBus) {
        TtsClient.init();
        //#if MC>=1.21.6
        modBus.addListener((RegisterClientPayloadHandlersEvent event) -> event.register(NeoForgeNetwork.TtsPayload.TYPE,
            (payload, context) -> receive(payload.data())));
        //#endif
    }

    static void receive(byte[] bytes) {
        ClientNetwork.receive(bytes);
    }

    static boolean canSendToServer() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        //#if MC>=1.20.6
        return connection != null && connection.hasChannel(NeoForgeNetwork.TtsPayload.TYPE);
        //#else
        //$$ return connection != null && connection.isConnected(NeoForgeNetwork.TtsPayload.ID);
        //#endif
    }

    static void sendToServer(byte[] bytes) {
        //#if MC>=1.20.6
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.send(new NeoForgeNetwork.TtsPayload(bytes));
        }
        //#else
        //$$ PacketDistributor.SERVER.noArg().send(new NeoForgeNetwork.TtsPayload(bytes));
        //#endif
    }
}
