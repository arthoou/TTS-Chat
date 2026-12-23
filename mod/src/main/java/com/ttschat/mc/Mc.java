package com.ttschat.mc;

import com.mojang.authlib.GameProfile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
//#if MC<1.19
//$$ import net.minecraft.Util;
//#endif

/** Server-side game API calls that differ between Minecraft versions. */
public final class Mc {
    private Mc() {
    }

    public static ServerLevel level(ServerPlayer player) {
        //#if MC>=1.21.6
        return player.level();
        //#elif MC>=1.20
        //$$ return player.serverLevel();
        //#else
        //$$ return player.getLevel();
        //#endif
    }

    public static Level level(Entity entity) {
        //#if MC>=1.20
        return entity.level();
        //#else
        //$$ return entity.getLevel();
        //#endif
    }

    public static MinecraftServer server(ServerPlayer player) {
        return level(player).getServer();
    }

    public static String name(GameProfile profile) {
        //#if MC>=1.21.9
        return profile.name();
        //#else
        //$$ return profile.getName();
        //#endif
    }

    public static String name(net.minecraft.world.entity.player.Player player) {
        return name(player.getGameProfile());
    }

    /** Damage type id ("minecraft:fall"), used as the reason of death backups. */
    public static void send(ServerPlayer player, Component text) {
        //#if MC>=1.19
        player.sendSystemMessage(text);
        //#else
        //$$ player.sendMessage(text, Util.NIL_UUID);
        //#endif
    }

    /** The player behind a command source, or null for the console and command blocks. */
    public static ServerPlayer player(CommandSourceStack source) {
        //#if MC>=1.19
        return source.getPlayer();
        //#else
        //$$ return source.getEntity() instanceof ServerPlayer player ? player : null;
        //#endif
    }

    /** Command feedback that is not broadcast to other operators. */
    public static void reply(CommandSourceStack source, Component text) {
        //#if MC>=1.20
        source.sendSuccess(() -> text, false);
        //#else
        //$$ source.sendSuccess(text, false);
        //#endif
    }
}
