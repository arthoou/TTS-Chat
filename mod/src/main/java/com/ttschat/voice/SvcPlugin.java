package com.ttschat.voice;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;

/**
 * Simple Voice Chat plugin: the TTS goes into the microphone stream (see {@link SvcClientEvents}).
 * Only ever loaded by Simple Voice Chat itself, so TTS Chat still runs without it.
 */
@ForgeVoicechatPlugin
public final class SvcPlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return "ttschat";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        // Never fatal: an older voice chat without these events simply keeps the TTS local.
        try {
            SvcClientEvents.register(registration);
        } catch (Throwable ignored) {
            // no client integration; TTS stays local
        }
    }
}
