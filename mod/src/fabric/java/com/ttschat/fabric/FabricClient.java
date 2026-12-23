package com.ttschat.fabric;

import com.ttschat.client.ClientNetwork;
import com.ttschat.client.TtsClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//#if MC<1.20.5
//$$ import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
//$$ import net.minecraft.network.FriendlyByteBuf;
//#endif

/** Fabric client glue. Only loaded on a physical client. */
public final class FabricClient {
    private FabricClient() {
    }

    static void init() {
        TtsClient.init();
        //#if MC>=1.20.5
        ClientPlayNetworking.registerGlobalReceiver(FabricNetwork.TtsPayload.TYPE, (payload, context) -> ClientNetwork.receive(payload.data()));
        //#else
        //$$ ClientPlayNetworking.registerGlobalReceiver(FabricNetwork.ID, (client, handler, buf, sender) -> ClientNetwork.receive(FabricNetwork.readAll(buf)));
        //#endif
    }

    static boolean canSendToServer() {
        //#if MC>=1.20.5
        return ClientPlayNetworking.canSend(FabricNetwork.TtsPayload.TYPE);
        //#else
        //$$ return ClientPlayNetworking.canSend(FabricNetwork.ID);
        //#endif
    }

    static void sendToServer(byte[] bytes) {
        //#if MC>=1.20.5
        ClientPlayNetworking.send(new FabricNetwork.TtsPayload(bytes));
        //#else
        //$$ FriendlyByteBuf buf = PacketByteBufs.create();
        //$$ buf.writeBytes(bytes);
        //$$ ClientPlayNetworking.send(FabricNetwork.ID, buf);
        //#endif
    }
}
