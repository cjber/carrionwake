package dev.carrionwake;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class Carrionwake implements ModInitializer {
    public static final String MOD_ID = "carrionwake";
    public static final EntityType<CorpseEntity> CORPSE = FabricEntityTypeBuilder
            .<CorpseEntity>create(SpawnGroup.MISC, CorpseEntity::new)
            .dimensions(EntityDimensions.fixed(1.25F, 0.65F))
            .trackRangeBlocks(128)
            .build();
    public static final EntityType<FeralEntity> FERAL = FabricEntityTypeBuilder
            .<FeralEntity>create(SpawnGroup.MONSTER, FeralEntity::new)
            .dimensions(EntityDimensions.changing(0.6F, 1.95F))
            .trackRangeChunks(8)
            .build();

    private static volatile CarrionConfig config = CarrionConfig.defaults();

    public static CarrionConfig config() {
        return config;
    }

    static void setConfig(CarrionConfig newConfig) {
        newConfig.normalize();
        config = newConfig;
    }

    static void resetConfig() {
        config = CarrionConfig.defaults();
    }

    @Override
    public void onInitialize() {
        config = ConfigLoader.loadOrCreate(
                FabricLoader.getInstance().getConfigDir().resolve(ConfigLoader.FILE_NAME));
        Registry.register(Registries.ENTITY_TYPE, new Identifier(MOD_ID, "corpse"), CORPSE);
        Registry.register(Registries.ENTITY_TYPE, new Identifier(MOD_ID, "feral_zombie"), FERAL);
        FabricDefaultAttributeRegistry.register(FERAL, ZombieEntity.createZombieAttributes());
    }
}
