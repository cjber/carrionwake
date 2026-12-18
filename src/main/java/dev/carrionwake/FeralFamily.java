package dev.carrionwake;

import java.util.Locale;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

/**
 * The risen body a feral wears. Each family is chosen by the entity type tag
 * {@code carrionwake:rises_as/<family>}; an animal in no family rises as a hound. The reference height is the
 * height of the family's model, so a species is drawn at its own size.
 */
public enum FeralFamily {
    COW(1.4F),
    PIG(0.9F),
    SHEEP(1.3F),
    FOWL(0.7F),
    HORSE(1.6F),
    HOUND(0.85F),
    BEAR(1.3F);

    private final float modelHeight;
    private final TagKey<EntityType<?>> tag;

    FeralFamily(float modelHeight) {
        this.modelHeight = modelHeight;
        this.tag = TagKey.of(RegistryKeys.ENTITY_TYPE, new Identifier(Carrionwake.MOD_ID, "rises_as/" + id()));
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public float modelHeight() {
        return modelHeight;
    }

    public TagKey<EntityType<?>> tag() {
        return tag;
    }

    public static FeralFamily of(EntityType<?> species) {
        if (species != null) {
            for (FeralFamily family : values()) {
                if (species.isIn(family.tag)) {
                    return family;
                }
            }
        }
        return HOUND;
    }
}
