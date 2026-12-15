package dev.carrionwake;

import net.fabricmc.api.ModInitializer;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class Carrionwake implements ModInitializer {
    public static final EntityType<CorpseEntity> CORPSE = EntityType.Builder
            .<CorpseEntity>create(CorpseEntity::new, SpawnGroup.MISC)
            .setDimensions(1.25F, 0.65F)
            .maxTrackingRange(8)
            .build("carrionwake:corpse");

    @Override
    public void onInitialize() {
        Registry.register(Registries.ENTITY_TYPE, new Identifier("carrionwake", "corpse"), CORPSE);
    }
}
