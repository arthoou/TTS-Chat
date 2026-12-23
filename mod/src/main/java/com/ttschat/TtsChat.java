package com.ttschat;

import com.mojang.logging.LogUtils;
import com.ttschat.mc.Ids;
import com.ttschat.platform.Platform;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * TTS Chat: type in chat and be heard in voice chat. This class only wires things up; each
 * loader's entry point calls {@link #init} with its {@link Platform}.
 */
public final class TtsChat {
    public static final String MOD_ID = "ttschat";
    public static final Logger LOGGER = LogUtils.getLogger();

    private TtsChat() {
    }

    public static void init(Platform platform) {
        Platform.install(platform);
        LOGGER.info("TTS Chat loaded on {}", platform.loader());
    }

    public static ResourceLocation id(String path) {
        return Ids.mod(path);
    }
}
