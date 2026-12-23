package com.ttschat.neoforge;

import com.ttschat.platform.Platform;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

/** NeoForge side of {@link Platform}. */
public final class NeoForgePlatform implements Platform {
    static boolean physicalClient() {
        //#if MC>=1.21.9
        return FMLEnvironment.getDist() == Dist.CLIENT;
        //#else
        //$$ return FMLEnvironment.dist == Dist.CLIENT;
        //#endif
    }

    @Override
    public String loader() {
        return "neoforge";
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
        return NeoForgeNetwork.canSend(player);
    }

    @Override
    public void send(ServerPlayer player, byte[] message) {
        NeoForgeNetwork.send(player, message);
    }

    @Override
    public boolean canSendToServer() {
        return NeoForgeClient.canSendToServer();
    }

    @Override
    public void sendToServer(byte[] message) {
        NeoForgeClient.sendToServer(message);
    }
}
