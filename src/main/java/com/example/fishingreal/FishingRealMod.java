package com.example.fishingreal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class FishingRealMod implements ModInitializer {
    public static final String MOD_ID = "fishingreal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("fishingreal.json");

    private static Map<String, String> itemToEntityMap = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        loadConfig();
        LOGGER.info("Fishing Real загружен! Активных связок: {}", itemToEntityMap.size());
    }

    private void loadConfig() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                Type type = new TypeToken<Map<String, String>>() {}.getType();
                Map<String, String> loaded = GSON.fromJson(json, type);
                if (loaded != null) {
                    itemToEntityMap = loaded;
                    return;
                }
            } catch (IOException e) {
                LOGGER.error("Не удалось прочитать конфиг fishingreal.json, используются значения по умолчанию", e);
            }
        }

        itemToEntityMap.put("minecraft:cod", "minecraft:cod");
        itemToEntityMap.put("minecraft:salmon", "minecraft:salmon");
        itemToEntityMap.put("minecraft:pufferfish", "minecraft:pufferfish");
        itemToEntityMap.put("minecraft:tropical_fish", "minecraft:tropical_fish");

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(itemToEntityMap));
        } catch (IOException e) {
            LOGGER.error("Не удалось сохранить конфиг fishingreal.json", e);
        }
    }

    public static Optional<EntityType<?>> getEntityForItem(Item item) {
        Identifier itemId = Registries.ITEM.getId(item);
        String entityIdStr = itemToEntityMap.get(itemId.toString());
        if (entityIdStr == null) {
            return Optional.empty();
        }

        Identifier entityId = Identifier.tryParse(entityIdStr);
        if (entityId == null || !Registries.ENTITY_TYPE.containsId(entityId)) {
            return Optional.empty();
        }

        return Optional.of(Registries.ENTITY_TYPE.get(entityId));
    }
}
