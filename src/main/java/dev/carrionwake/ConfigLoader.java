package dev.carrionwake;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigLoader {
    public static final String FILE_NAME = "carrionwake.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Logger LOGGER = LoggerFactory.getLogger("carrionwake");

    private ConfigLoader() {
    }

    public static CarrionConfig parse(String json) {
        CarrionConfig config;
        try {
            config = GSON.fromJson(json, CarrionConfig.class);
        } catch (NumberFormatException e) {
            // Gson's double adapter throws this for text in a number field; JsonSyntaxException is parse's failure type.
            throw new JsonSyntaxException(e);
        }
        if (config == null) {
            throw new JsonParseException("Config is empty");
        }
        config.normalize();
        return config;
    }

    public static String toJson(CarrionConfig config) {
        return GSON.toJson(config) + System.lineSeparator();
    }

    public static CarrionConfig loadOrCreate(Path file) {
        try {
            if (!Files.exists(file)) {
                CarrionConfig config = CarrionConfig.defaults();
                write(file, config);
                return config;
            }
            return parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Could not load or create config file {}; defaults are in use. Reason: {}", file, e.getMessage());
            return CarrionConfig.defaults();
        }
    }

    public static void write(Path file, CarrionConfig config) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, toJson(config), StandardCharsets.UTF_8);
    }
}
