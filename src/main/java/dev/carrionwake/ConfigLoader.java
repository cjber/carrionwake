package dev.carrionwake;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigLoader {
    public static final String FILE_NAME = "carrionwake.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private ConfigLoader() {
    }

    public static CarrionConfig parse(String json) {
        CarrionConfig config = GSON.fromJson(json, CarrionConfig.class);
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
