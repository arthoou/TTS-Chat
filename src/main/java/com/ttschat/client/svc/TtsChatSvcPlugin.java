package com.ttschat.client.svc;

import com.ttschat.client.TtsChatVoiceChat;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatClientApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientVoicechatConnectionEvent;
import de.maxhenkel.voicechat.api.events.ClientVoicechatInitializationEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.audiochannel.ClientAudioChannel;
import de.maxhenkel.voicechat.api.events.MergeClientSoundEvent;

import java.util.UUID;

/**
 * Simple Voice Chat integration. Only ever loaded by Simple Voice Chat itself
 * (it scans for {@link ForgeVoicechatPlugin}), so TTS Chat still runs without it.
 *
 * The TTS is merged into the microphone stream with {@link MergeClientSoundEvent}.
 * SVC fires it on every 20 ms microphone tick, even when you are not talking, and
 * the merged audio then goes through the normal pipeline: it is sent to other
 * players like your voice, and other mods that tap the microphone (NEXEL, for
 * live transcription) receive it too. Nothing here needs those mods to exist.
 */
@ForgeVoicechatPlugin
public final class TtsChatSvcPlugin implements VoicechatPlugin {
    private static volatile VoicechatClientApi client;
    private static volatile boolean connected;
    private static ClientAudioChannel selfChannel;

    @Override
    public String getPluginId() {
        return "ttschat";
    }

    @Override
    public void initialize(VoicechatApi api) {
        TtsChatVoiceChat.setReadiness(TtsChatSvcPlugin::isReady);
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(ClientVoicechatInitializationEvent.class,
            event -> client = event.getVoicechat());

        registration.registerEvent(ClientVoicechatConnectionEvent.class, event -> {
            connected = event.isConnected();
            if (!connected) {
                selfChannel = null;
                TtsChatVoiceChat.clear();
            }
        });

        registration.registerEvent(MergeClientSoundEvent.class, event -> {
            if (!isReady()) {
                // muted or disabled: nothing may leave the microphone, so drop what is queued
                TtsChatVoiceChat.clear();
                return;
            }

            short[] frame = TtsChatVoiceChat.poll();
            if (frame != null) {
                event.mergeAudio(frame);
                playToSelf(frame);
            }
        });
    }

    /**
     * You do not hear your own voice in a voice chat, so the TTS is also played
     * through Simple Voice Chat's own output: the speaker and volume you picked
     * in its settings, with the same timing as what is sent to the others.
     */
    private static void playToSelf(short[] frame) {
        VoicechatClientApi api = client;
        if (api == null) {
            return;
        }
        try {
            if (selfChannel == null) {
                selfChannel = api.createStaticAudioChannel(UUID.randomUUID());
            }
            if (selfChannel != null) {
                selfChannel.play(frame);
            }
        } catch (RuntimeException ignored) {
            // hearing yourself is best effort
        }
    }

    private static boolean isReady() {
        VoicechatClientApi api = client;
        return api != null && connected && !api.isDisabled() && !api.isMuted() && !api.isDisconnected();
    }
}
