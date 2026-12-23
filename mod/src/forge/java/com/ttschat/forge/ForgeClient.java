package com.ttschat.forge;

import com.ttschat.client.ClientNetwork;
import com.ttschat.client.TtsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
//#if MC>=1.20.2
import net.minecraftforge.network.PacketDistributor;
//#else
//$$ import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
//#endif

/** Forge client glue. Only loaded on a physical client. */
public final class ForgeClient {
    private ForgeClient() {
    }

    static void init() {
        TtsClient.init();
    }

    static void receive(byte[] bytes) {
        ClientNetwork.receive(bytes);
    }

    static boolean canSendToServer() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null && ForgeNetwork.channel != null && ForgeNetwork.channel.isRemotePresent(connection.getConnection());
    }

    static void sendToServer(byte[] bytes) {
        //#if MC>=1.20.2
        ForgeNetwork.channel.send(ForgeNetwork.wrap(bytes), PacketDistributor.SERVER.noArg());
        //#else
        //$$ ClientPacketListener connection = Minecraft.getInstance().getConnection();
        //$$ if (connection != null) {
        //$$     connection.send(new ServerboundCustomPayloadPacket(ForgeNetwork.ID, ForgeNetwork.wrap(bytes)));
        //$$ }
        //#endif
    }
}
