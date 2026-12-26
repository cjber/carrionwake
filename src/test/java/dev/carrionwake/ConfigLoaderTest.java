package dev.carrionwake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigLoaderTest {
    @Test
    void defaultsRoundTripThroughJson() {
        CarrionConfig defaults = CarrionConfig.defaults();
        CarrionConfig parsed = ConfigLoader.parse(ConfigLoader.toJson(defaults));
        assertEquals(defaults.harvestSeconds, parsed.harvestSeconds);
        assertEquals(defaults.feralZombieSpeed, parsed.feralZombieSpeed);
        assertEquals(defaults.babyAnimalsLeaveCorpses, parsed.babyAnimalsLeaveCorpses);
        assertEquals(defaults.tamedAnimalsLeaveCorpses, parsed.tamedAnimalsLeaveCorpses);
        assertEquals(defaults.feralsHuntAnimals, parsed.feralsHuntAnimals);
        assertEquals(defaults.blightedSeconds, parsed.blightedSeconds);
    }

    @Test
    void parseAcceptsPartialJsonWithDefaults() {
        CarrionConfig config = ConfigLoader.parse("{\"harvestSeconds\": 10}");
        assertEquals(10, config.harvestSeconds);
        assertEquals(CarrionConfig.DEFAULT_FERAL_ZOMBIE_SPEED, config.feralZombieSpeed);
        assertTrue(config.babyAnimalsLeaveCorpses);
        assertFalse(config.tamedAnimalsLeaveCorpses);
    }

    @Test
    void parseClampsOutOfRangeValues() {
        CarrionConfig config = ConfigLoader.parse(
                "{\"harvestSeconds\": 9999, \"feralZombieSpeed\": 9.0, \"blightedSeconds\": 9999}");
        assertEquals(600, config.harvestSeconds);
        assertEquals(600, config.blightedSeconds);
        assertEquals(0.6, config.feralZombieSpeed);

        CarrionConfig low = ConfigLoader.parse(
                "{\"harvestSeconds\": 0, \"feralZombieSpeed\": -1.0, \"blightedSeconds\": 0}");
        assertEquals(1, low.harvestSeconds);
        assertEquals(1, low.blightedSeconds);
        assertEquals(0.1, low.feralZombieSpeed);

        CarrionConfig nan = ConfigLoader.parse("{\"feralZombieSpeed\": \"NaN\"}");
        assertEquals(CarrionConfig.DEFAULT_FERAL_ZOMBIE_SPEED, nan.feralZombieSpeed);
    }

    @Test
    void rejectsEmptyJson() {
        assertThrows(JsonParseException.class, () -> ConfigLoader.parse("null"));
    }

    @Test
    void createsMissingConfigWithDefaults(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("config").resolve(ConfigLoader.FILE_NAME);
        CarrionConfig loaded = ConfigLoader.loadOrCreate(file);
        assertTrue(Files.exists(file));
        assertEquals(CarrionConfig.DEFAULT_HARVEST_SECONDS, loaded.harvestSeconds);
        assertEquals(CarrionConfig.DEFAULT_FERAL_ZOMBIE_SPEED, loaded.feralZombieSpeed);
        assertTrue(loaded.babyAnimalsLeaveCorpses);
        assertFalse(loaded.tamedAnimalsLeaveCorpses);
    }

    @Test
    void readsExistingConfig(@TempDir Path dir) throws IOException {
        Path file = dir.resolve(ConfigLoader.FILE_NAME);
        String content = "{\n"
                + "  \"harvestSeconds\": 12,\n"
                + "  \"tamedAnimalsLeaveCorpses\": true,\n"
                + "  \"unknownSection\": {\"nested\": [1, 2, 3]}\n"
                + "}";
        Files.writeString(file, content, StandardCharsets.UTF_8);
        CarrionConfig loaded = ConfigLoader.loadOrCreate(file);
        assertEquals(12, loaded.harvestSeconds);
        assertTrue(loaded.tamedAnimalsLeaveCorpses);
        assertTrue(loaded.fireCooksCorpses);
        assertTrue(loaded.showCountdown);
        assertTrue(loaded.feralsHuntAnimals);
        assertEquals(CarrionConfig.DEFAULT_BLIGHTED_SECONDS, loaded.blightedSeconds);
        assertEquals(content, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void textInNumberFieldFallsBackToDefaults(@TempDir Path dir) throws IOException {
        Path file = dir.resolve(ConfigLoader.FILE_NAME);
        String content = "{\"harvestSeconds\": 12, \"feralZombieSpeed\": \"fast\"}";
        Files.writeString(file, content, StandardCharsets.UTF_8);
        CarrionConfig loaded = ConfigLoader.loadOrCreate(file);
        assertEquals(CarrionConfig.DEFAULT_HARVEST_SECONDS, loaded.harvestSeconds);
        assertEquals(CarrionConfig.DEFAULT_FERAL_ZOMBIE_SPEED, loaded.feralZombieSpeed);
        assertEquals(content, Files.readString(file, StandardCharsets.UTF_8));

        String valid = "{\"harvestSeconds\": 12, \"feralZombieSpeed\": 0.45}";
        Files.writeString(file, valid, StandardCharsets.UTF_8);
        CarrionConfig reloaded = ConfigLoader.loadOrCreate(file);
        assertEquals(12, reloaded.harvestSeconds);
        assertEquals(0.45, reloaded.feralZombieSpeed);
    }

    @Test
    void malformedConfigFallsBackToDefaults(@TempDir Path dir) throws IOException {
        Path file = dir.resolve(ConfigLoader.FILE_NAME);
        String content = "not json";
        Files.writeString(file, content, StandardCharsets.UTF_8);
        CarrionConfig loaded = ConfigLoader.loadOrCreate(file);
        assertEquals(CarrionConfig.DEFAULT_HARVEST_SECONDS, loaded.harvestSeconds);
        assertEquals(CarrionConfig.DEFAULT_FERAL_ZOMBIE_SPEED, loaded.feralZombieSpeed);
        assertEquals(content, Files.readString(file, StandardCharsets.UTF_8));
    }
}
