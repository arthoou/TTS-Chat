package com.ttschat.client;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

/**
 * Hand-off between the TTS client and a voice chat mod.
 *
 * This class deliberately knows nothing about any voice chat API, so it is safe
 * to load whether or not one is installed. A voice chat integration (see
 * {@code com.ttschat.client.svc}) registers a readiness check and drains frames;
 * when none is registered, {@link #isReady()} stays false and the TTS plays
 * through the local bridge exactly as before.
 */
public final class TtsChatVoiceChat {
    /** Simple Voice Chat microphone frame: 20 ms of 48 kHz mono. */
    public static final int FRAME_SAMPLES = 960;
    /** Never queue more than a minute of speech. */
    private static final int MAX_FRAMES = 3000;

    private static final ConcurrentLinkedQueue<short[]> FRAMES = new ConcurrentLinkedQueue<>();
    private static final AtomicInteger SIZE = new AtomicInteger();
    private static final List<BooleanSupplier> READINESS = new CopyOnWriteArrayList<>();
    private static volatile boolean localMonitor;

    private TtsChatVoiceChat() {
    }

    /** Registers a voice chat integration. Ready when any registered one is. */
    public static void setReadiness(BooleanSupplier supplier) {
        if (supplier != null && !READINESS.contains(supplier)) {
            READINESS.add(supplier);
        }
    }

    /** True when speech can be sent through a connected, unmuted voice chat. */
    public static boolean isReady() {
        for (BooleanSupplier supplier : READINESS) {
            try {
                if (supplier.getAsBoolean()) {
                    return true;
                }
            } catch (RuntimeException | LinkageError ignored) {
                // a broken integration just counts as not ready
            }
        }
        return false;
    }

    /**
     * Voice chats that do not play your own voice back (Plasmo Voice) ask for a local
     * copy; Simple Voice Chat plays its own, so it leaves this off.
     */
    public static void setLocalMonitor(boolean value) {
        localMonitor = value;
    }

    public static boolean wantsLocalMonitor() {
        return localMonitor;
    }

    /** Splits s16le mono PCM into frames and queues them. */
    public static void enqueue(byte[] pcm) {
        int samples = pcm.length / 2;
        for (int offset = 0; offset < samples; offset += FRAME_SAMPLES) {
            if (SIZE.get() >= MAX_FRAMES) {
                return;
            }

            short[] frame = new short[FRAME_SAMPLES];
            int count = Math.min(FRAME_SAMPLES, samples - offset);
            for (int i = 0; i < count; i++) {
                int index = (offset + i) * 2;
                frame[i] = (short) ((pcm[index] & 0xFF) | (pcm[index + 1] << 8));
            }
            FRAMES.add(frame);
            SIZE.incrementAndGet();
        }
    }

    /** Next frame to send, or null when nothing is being spoken. */
    public static short[] poll() {
        short[] frame = FRAMES.poll();
        if (frame != null) {
            SIZE.decrementAndGet();
        }
        return frame;
    }

    public static void clear() {
        FRAMES.clear();
        SIZE.set(0);
    }
}
