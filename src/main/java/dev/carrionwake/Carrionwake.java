package dev.carrionwake;

import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public final class Carrionwake {
    public static final String MOD_ID = "carrionwake";
    public static EntityType<CorpseEntity> CORPSE;
    public static EntityType<FeralEntity> FERAL;
    public static java.util.function.Supplier<EntityType<CorpseEntity>> CORPSE_REF;
    public static java.util.function.Supplier<EntityType<FeralEntity>> FERAL_REF;
    /** Dropped by ferals: the marrow that kept a dead animal moving. */
    public static Item CARRION_MARROW;
    /** Used on a corpse, it stops the corpse rising. */
    public static Item GRAVE_SALT;
    public static Item BONE_BROTH;

    private static volatile CarrionConfig config = CarrionConfig.defaults();
    private static CarrionPlatform platform;

    public static CarrionConfig config() {
        return config;
    }

    public static void setConfig(CarrionConfig newConfig) {
        newConfig.normalize();
        config = newConfig;
    }

    public static void resetConfig() {
        config = CarrionConfig.defaults();
    }

    public static CarrionPlatform platform() {
        return platform;
    }

    public static void init(CarrionPlatform loaderPlatform) {
        platform = loaderPlatform;
        config = ConfigLoader.loadOrCreate(platform.configDir().resolve(ConfigLoader.FILE_NAME));

        CORPSE_REF = platform.registerEntity("corpse", EntityType.Builder
                .of(CorpseEntity::new, MobCategory.MISC)
                .sized(1.25F, 0.65F)
                .clientTrackingRange(8), type -> CORPSE = type);
        FERAL_REF = platform.registerEntity("feral_zombie", EntityType.Builder
                .of(FeralEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(8), type -> {
                    FERAL = type;
                    platform.registerAttribute(type, Zombie.createAttributes().build());
                });
        platform.registerItem("carrion_marrow", () -> new Item(itemProperties("carrion_marrow")),
                item -> CARRION_MARROW = item);
        platform.registerItem("grave_salt", () -> new Item(itemProperties("grave_salt")),
                item -> GRAVE_SALT = item);
        platform.registerItem("bone_broth", Carrionwake::boneBroth, item -> BONE_BROTH = item);
        platform.addIngredients(List.of(() -> CARRION_MARROW, () -> GRAVE_SALT));
        platform.addFood(List.of(() -> BONE_BROTH));
    }

    private static Item.Properties itemProperties(String name) {
        Item.Properties properties = new Item.Properties();
        //? if >=1.21.11 {
        /*properties.setId(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.ITEM, Ids.of(name)));
        *///?}
        return properties;
    }

    private static Item boneBroth() {
        //? if >=1.21.11 {
        /*return new Item(itemProperties("bone_broth").stacksTo(1)
                .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build(),
                        net.minecraft.world.item.component.Consumable.builder()
                                .onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
                                        new MobEffectInstance(MobEffects.REGENERATION, 200)))
                                .build())
                .usingConvertsTo(net.minecraft.world.item.Items.BOWL));
        *///?} elif >=1.21 {
        /*return new Item(itemProperties("bone_broth").stacksTo(1).food(
                new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                        .effect(new MobEffectInstance(MobEffects.REGENERATION, 200), 1.0F)
                        .usingConvertsTo(net.minecraft.world.item.Items.BOWL).build()));
        *///?} else {
        return new net.minecraft.world.item.BowlFoodItem(
                itemProperties("bone_broth").stacksTo(1).food(
                        new FoodProperties.Builder().nutrition(6).saturationMod(0.6F)
                                .effect(new MobEffectInstance(MobEffects.REGENERATION, 200), 1.0F).build()));
        //?}
    }
}
