package dev.carrionwake;

import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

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
        this.tag = TagKey.create(Registries.ENTITY_TYPE,
                Ids.of("rises_as/" + name().toLowerCase(Locale.ROOT)));
    }

    public float modelHeight() {
        return modelHeight;
    }

    public TagKey<EntityType<?>> tag() {
        return tag;
    }

    public static boolean isType(EntityType<?> type, TagKey<EntityType<?>> tag) {
        //? if >=26.1 {
        /*return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(tag);
        *///?} else {
        return type.is(tag);
        //?}
    }

    public static FeralFamily of(EntityType<?> species) {
        if (species != null) {
            for (FeralFamily family : values()) {
                if (isType(species, family.tag)) {
                    return family;
                }
            }
        }
        return HOUND;
    }
}
