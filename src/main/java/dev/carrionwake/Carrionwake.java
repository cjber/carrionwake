package dev.carrionwake;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.StewItem;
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
    /** Dropped by ferals: the marrow that kept a dead animal moving. */
    public static final Item CARRION_MARROW = new Item(new Item.Settings());
    /** Used on a corpse, it stops the corpse rising. */
    public static final Item GRAVE_SALT = new Item(new Item.Settings());
    public static final Item BONE_BROTH = new StewItem(new Item.Settings().maxCount(1).food(
            new FoodComponent.Builder().hunger(6).saturationModifier(0.6F)
                    .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200), 1.0F).build()));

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
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "carrion_marrow"), CARRION_MARROW);
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "grave_salt"), GRAVE_SALT);
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "bone_broth"), BONE_BROTH);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(CARRION_MARROW);
            entries.add(GRAVE_SALT);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> entries.add(BONE_BROTH));
    }
}
