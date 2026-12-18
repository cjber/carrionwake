package dev.carrionwake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Every species a {@code rises_as} tag names has its own skin and glowing eyes layer, and no skin is left over. */
class FeralSkinTexturesTest {
    private static final Path RESOURCES = Path.of("src/main/resources");
    private static final Path TAGS = RESOURCES.resolve("data/carrionwake/tags/entity_types/rises_as");
    private static final Path SKINS = RESOURCES.resolve("assets/carrionwake/textures/entity/feral");

    @Test
    void everyRisenSpeciesHasItsOwnSkinAndEyes() throws IOException {
        Set<String> species = risenSpecies();
        assertTrue(species.size() >= 20, "rises_as tags name " + species);
        for (String name : species) {
            BufferedImage skin = ImageIO.read(SKINS.resolve(name + ".png").toFile());
            BufferedImage eyes = ImageIO.read(SKINS.resolve(name + "_eyes.png").toFile());
            assertTrue(skin != null && eyes != null, name + " needs a skin and an eyes layer");
            assertEquals(skin.getWidth(), eyes.getWidth(), name + " eyes width");
            assertEquals(skin.getHeight(), eyes.getHeight(), name + " eyes height");
        }
    }

    @Test
    void everySkinBelongsToARisenSpecies() throws IOException {
        Set<String> species = risenSpecies();
        try (Stream<Path> files = Files.list(SKINS)) {
            files.map(file -> file.getFileName().toString().replace("_eyes.png", "").replace(".png", ""))
                    .forEach(name -> assertTrue(species.contains(name), name + " is in no rises_as tag"));
        }
    }

    private static Set<String> risenSpecies() throws IOException {
        Set<String> species = new TreeSet<>();
        try (Stream<Path> tags = Files.list(TAGS)) {
            for (Path tag : tags.toList()) {
                try (Reader reader = Files.newBufferedReader(tag)) {
                    for (JsonElement value : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("values")) {
                        species.add(value.getAsString().replace("minecraft:", ""));
                    }
                }
            }
        }
        return species;
    }
}
