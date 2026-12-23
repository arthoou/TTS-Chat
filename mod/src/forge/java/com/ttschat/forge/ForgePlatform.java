package com.ttschat.forge;

import com.ttschat.platform.Platform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

/** Forge side of {@link Platform}. */
public final class ForgePlatform implements Platform {
    static boolean physicalClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    @Override
    public String loader() {
        return "forge";
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get() != null && ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isClient() {
        return physicalClient();
    }

    @Override
    public boolean canSend(ServerPlayer player) {
        return ForgeNetwork.canSend(player);
    }

    @Override
    public void send(ServerPlayer player, byte[] message) {
        ForgeNetwork.send(player, message);
    }

    @Override
    public boolean canSendToServer() {
        return ForgeClient.canSendToServer();
    }

    @Override
    public void sendToServer(byte[] message) {
        ForgeClient.sendToServer(message);
    }
}
