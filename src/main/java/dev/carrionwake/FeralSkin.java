package dev.carrionwake;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/**
 * The look of one risen species: its family's body with that species' own parts and hand-drawn texture under
 * {@code textures/entity/feral/<species>.png}. A species with no skin of its own, such as one from another mod,
 * wears the first skin of its family.
 */
enum FeralSkin {
    COW(FeralFamily.COW, "cow"),
    MOOSHROOM(FeralFamily.COW, "mooshroom"),
    PIG(FeralFamily.PIG, "pig"),
    HOGLIN(FeralFamily.PIG, "hoglin"),
    SHEEP(FeralFamily.SHEEP, "sheep"),
    GOAT(FeralFamily.SHEEP, "goat"),
    CHICKEN(FeralFamily.FOWL, "chicken"),
    PARROT(FeralFamily.FOWL, "parrot"),
    HORSE(FeralFamily.HORSE, "horse"),
    DONKEY(FeralFamily.HORSE, "donkey"),
    MULE(FeralFamily.HORSE, "mule"),
    LLAMA(FeralFamily.HORSE, "llama"),
    TRADER_LLAMA(FeralFamily.HORSE, "trader_llama"),
    CAMEL(FeralFamily.HORSE, "camel"),
    WOLF(FeralFamily.HOUND, "wolf"),
    FOX(FeralFamily.HOUND, "fox"),
    CAT(FeralFamily.HOUND, "cat"),
    OCELOT(FeralFamily.HOUND, "ocelot"),
    RABBIT(FeralFamily.HOUND, "rabbit"),
    POLAR_BEAR(FeralFamily.BEAR, "polar_bear"),
    PANDA(FeralFamily.BEAR, "panda");

    private static final Map<ResourceLocation, FeralSkin> BY_SPECIES = new HashMap<>();
    private static final Map<FeralFamily, FeralSkin> FAMILY_DEFAULT = new HashMap<>();

    static {
        for (FeralSkin skin : values()) {
            BY_SPECIES.put(skin.species, skin);
            FAMILY_DEFAULT.putIfAbsent(skin.family, skin);
        }
    }

    private final FeralFamily family;
    private final ResourceLocation species;
    private final ResourceLocation texture;
    private final ResourceLocation eyes;
    private final ModelLayerLocation layer;

    FeralSkin(FeralFamily family, String species) {
        this.family = family;
        this.species = Ids.of("minecraft", species);
        String path = "textures/entity/feral/" + species;
        this.texture = Ids.of(path + ".png");
        this.eyes = Ids.of(path + "_eyes.png");
        this.layer = new ModelLayerLocation(Ids.of("feral_" + name().toLowerCase(Locale.ROOT)), "main");
    }

    static FeralSkin of(EntityType<?> species) {
        FeralFamily family = FeralFamily.of(species);
        FeralSkin own = species == null ? null : BY_SPECIES.get(EntityType.getKey(species));
        return own != null && own.family == family ? own : FAMILY_DEFAULT.get(family);
    }

    FeralFamily family() {
        return family;
    }

    ResourceLocation texture() {
        return texture;
    }

    ResourceLocation eyes() {
        return eyes;
    }

    ModelLayerLocation layer() {
        return layer;
    }
}
