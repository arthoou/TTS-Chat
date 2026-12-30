package com.ttschat.tts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ttschat.TtsChat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Each player's TTS voice, kept in the world folder (ttschat-players.json). */
public final class TtsStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type TYPE = new TypeToken<Map<String, Entry>>() { }.getType();

    private static Map<UUID, Entry> players = new HashMap<>();
    private static Path file;

    private TtsStore() {
    }

    public static final class Entry {
        // Missing in worlds saved before provider selection.
        public String provider = VoiceProvider.TTSTOOL.id;
        public int mode;
        public String language = "ENGLISH";
    }

    public static synchronized void load(MinecraftServer server) {
        players = new HashMap<>();
        file = server.getWorldPath(LevelResource.ROOT).resolve("ttschat-players.json");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Map<String, Entry> raw = GSON.fromJson(reader, TYPE);
            if (raw != null) {
                raw.forEach((key, value) -> {
                    try {
                        if (value != null && value.mode > 0 && value.mode <= TtsPresets.MAX_MODE
                            && VoiceProvider.byId(value.provider) != null
                            && (value.mode <= TtsPresets.MODE_MASCULINE_2 || value.provider.equals(VoiceProvider.TTSTOOL.id))) {
                            players.put(UUID.fromString(key), value);
                        }
                    } catch (IllegalArgumentException ignored) {
                        // skip a damaged key
                    }
                });
            }
        } catch (IOException | RuntimeException e) {
            TtsChat.LOGGER.warn("Could not read {}", file, e);
        }
    }

    public static synchronized void unload() {
        players = new HashMap<>();
        file = null;
    }

    public static synchronized Entry get(UUID id) {
        Entry entry = players.get(id);
        if (entry == null) {
            entry = new Entry();
        }
        return entry;
    }

    public static synchronized void set(UUID id, VoiceProvider provider, String language, int mode) {
        if (mode <= 0) {
            players.remove(id);
        } else {
            Entry entry = new Entry();
            entry.provider = provider.id;
            entry.mode = mode;
            entry.language = language;
            players.put(id, entry);
        }
        save();
    }

    private static void save() {
        if (file == null) {
            return;
        }
        Map<String, Entry> raw = new HashMap<>();
        players.forEach((key, value) -> raw.put(key.toString(), value));
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(raw, TYPE, writer);
        } catch (IOException e) {
            TtsChat.LOGGER.warn("Could not save {}", file, e);
        }
    }
}
