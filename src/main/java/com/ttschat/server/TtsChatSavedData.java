package com.ttschat.server;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Per-player TTS mode and language. Own storage file. */
public final class TtsChatSavedData extends SavedData {
    private static final String DATA_NAME = "ttschat_state";
    private static final Factory<TtsChatSavedData> FACTORY = new Factory<>(TtsChatSavedData::new, TtsChatSavedData::load);

    private final Map<UUID, Integer> voiceModes = new HashMap<>();
    private final Map<UUID, String> voiceLanguages = new HashMap<>();

    public static TtsChatSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public static TtsChatSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        TtsChatSavedData data = new TtsChatSavedData();
        CompoundTag modes = tag.getCompound("VoiceModes");
        for (String key : modes.getAllKeys()) {
            try {
                data.voiceModes.put(UUID.fromString(key), modes.getInt(key));
            } catch (IllegalArgumentException ignored) {
                // drop malformed entries instead of failing the whole load
            }
        }

        CompoundTag languages = tag.getCompound("VoiceLanguages");
        for (String key : languages.getAllKeys()) {
            try {
                data.voiceLanguages.put(UUID.fromString(key), languages.getString(key));
            } catch (IllegalArgumentException ignored) {
                // same as above
            }
        }
        return data;
    }

    public void setVoiceMode(UUID playerId, int mode) {
        if (mode <= 0) {
            voiceModes.remove(playerId);
        } else {
            voiceModes.put(playerId, mode);
        }
        setDirty();
    }

    public int getVoiceMode(UUID playerId) {
        return voiceModes.getOrDefault(playerId, 0);
    }

    public boolean isTtsPlayer(UUID playerId) {
        return getVoiceMode(playerId) > 0;
    }

    public void setVoiceLanguage(UUID playerId, TtsChatPresetResolver.VoiceLanguage language) {
        if (language == null) {
            voiceLanguages.remove(playerId);
        } else {
            voiceLanguages.put(playerId, language.name());
        }
        setDirty();
    }

    public TtsChatPresetResolver.VoiceLanguage getVoiceLanguage(UUID playerId) {
        String stored = voiceLanguages.get(playerId);
        if (stored == null) {
            return null;
        }

        try {
            return TtsChatPresetResolver.VoiceLanguage.valueOf(stored);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag modes = new CompoundTag();
        voiceModes.forEach((id, mode) -> modes.putInt(id.toString(), mode));
        tag.put("VoiceModes", modes);

        CompoundTag languages = new CompoundTag();
        voiceLanguages.forEach((id, language) -> languages.putString(id.toString(), language));
        tag.put("VoiceLanguages", languages);
        return tag;
    }
}
