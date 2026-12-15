package dev.carrionwake;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class Carrionwake implements ModInitializer {
    public static final EntityType<CorpseEntity> CORPSE = FabricEntityTypeBuilder
            .<CorpseEntity>create(SpawnGroup.MISC, CorpseEntity::new)
            .dimensions(EntityDimensions.fixed(1.25F, 0.65F))
            .trackRangeBlocks(128)
            .build();

    @Override
    public void onInitialize() {
        Registry.register(Registries.ENTITY_TYPE, new Identifier("carrionwake", "corpse"), CORPSE);
    }
}
