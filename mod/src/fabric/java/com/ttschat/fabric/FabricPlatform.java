package com.ttschat.fabric;

import com.ttschat.platform.Platform;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

/** Fabric side of {@link Platform}. */
public final class FabricPlatform implements Platform {
    @Override
    public String loader() {
        return "fabric";
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public boolean canSend(ServerPlayer player) {
        return FabricNetwork.canSend(player);
    }

    @Override
    public void send(ServerPlayer player, byte[] message) {
        FabricNetwork.send(player, message);
    }

    @Override
    public boolean canSendToServer() {
        return FabricClient.canSendToServer();
    }

    @Override
    public void sendToServer(byte[] message) {
        FabricClient.sendToServer(message);
    }
}
