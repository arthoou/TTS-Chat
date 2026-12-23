package com.ttschat.client.plasmo;

import com.ttschat.client.TtsChatVoiceChat;
import com.google.inject.Inject;
import su.plo.voice.api.addon.AddonInitializer;
import su.plo.voice.api.addon.AddonLoaderScope;
import su.plo.voice.api.addon.annotation.Addon;
import su.plo.voice.api.client.PlasmoVoiceClient;
import su.plo.voice.api.client.event.audio.capture.AudioCaptureEvent;
import su.plo.voice.api.event.EventSubscribe;

/**
 * Plasmo Voice integration: the TTS replaces the microphone samples.
 *
 * {@link AudioCaptureEvent} carries every 20 ms microphone frame before it goes through the
 * activations and the encoder, so writing the TTS into those samples sends it like your own
 * voice. It needs voice activation, or the push-to-talk key held, like anything you say.
 * Only ever loaded when Plasmo Voice is installed. The Simple Voice Chat integration is
 * separate and untouched.
 */
@Addon(
    id = "pv-ttschat",
    name = "TTS Chat",
    version = "1.0.0",
    authors = {"arthou"},
    scope = AddonLoaderScope.CLIENT
)
public final class TtsChatPlasmoAddon implements AddonInitializer {
    /** The capture thread stops delivering frames while the microphone is muted or closed. */
    private static final long FRESH_NANOS = 400_000_000L;

    private static volatile long lastFrameNanos;
    private static volatile boolean connected;

    @Inject
    private PlasmoVoiceClient voiceClient;

    public static void init() {
        PlasmoVoiceClient.getAddonsLoader().load(new TtsChatPlasmoAddon());
    }

    @Override
    public void onAddonInitialize() {
        TtsChatVoiceChat.setLocalMonitor(true);
        TtsChatVoiceChat.setReadiness(TtsChatPlasmoAddon::isReady);
        connected = true;
    }

    @EventSubscribe
    public void onCapture(AudioCaptureEvent event) {
        lastFrameNanos = System.nanoTime();

        if (event.getCapture().isServerMuted()) {
            TtsChatVoiceChat.clear();
            return;
        }

        short[] frame = TtsChatVoiceChat.poll();
        if (frame == null) {
            return;
        }

        short[] samples = event.getSamples();
        int count = Math.min(samples.length, frame.length);
        System.arraycopy(frame, 0, samples, 0, count);
        for (int i = count; i < samples.length; i++) {
            samples[i] = 0;
        }
    }

    private static boolean isReady() {
        return connected && System.nanoTime() - lastFrameNanos < FRESH_NANOS;
    }
}
