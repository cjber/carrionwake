package dev.carrionwake;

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

    static void setConfig(CarrionConfig newConfig) {
        newConfig.normalize();
        config = newConfig;
    }

    static void resetConfig() {
        config = CarrionConfig.defaults();
    }

    public static CarrionPlatform platform() {
        return platform;
    }

    public static void init(CarrionPlatform loaderPlatform) {
        platform = loaderPlatform;
        config = ConfigLoader.loadOrCreate(platform.configDir().resolve(ConfigLoader.FILE_NAME));

        CORPSE = platform.registerEntity("corpse", EntityType.Builder
                .of(CorpseEntity::new, MobCategory.MISC)
                .sized(1.25F, 0.65F)
                .clientTrackingRange(128));
        FERAL = platform.registerEntity("feral_zombie", EntityType.Builder
                .of(FeralEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(8));
        platform.registerAttribute(FERAL, Zombie.createAttributes().build());
        CARRION_MARROW = platform.registerItem("carrion_marrow", new Item(new Item.Properties()));
        GRAVE_SALT = platform.registerItem("grave_salt", new Item(new Item.Properties()));
        //? if >=1.21.11 {
        /*BONE_BROTH = platform.registerItem("bone_broth", new Item(new Item.Properties().stacksTo(1)
                .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build(),
                        net.minecraft.world.item.component.Consumable.builder()
                                .onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
                                        new MobEffectInstance(MobEffects.REGENERATION, 200)))
                                .build())
                .usingConvertsTo(net.minecraft.world.item.Items.BOWL)));
        *///?} elif >=1.21 {
        /*BONE_BROTH = platform.registerItem("bone_broth", new Item(new Item.Properties().stacksTo(1).food(
                new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                        .effect(new MobEffectInstance(MobEffects.REGENERATION, 200), 1.0F)
                        .usingConvertsTo(net.minecraft.world.item.Items.BOWL).build())));
        *///?} else {
        BONE_BROTH = platform.registerItem("bone_broth", new net.minecraft.world.item.BowlFoodItem(
                new Item.Properties().stacksTo(1).food(
                        new FoodProperties.Builder().nutrition(6).saturationMod(0.6F)
                                .effect(new MobEffectInstance(MobEffects.REGENERATION, 200), 1.0F).build())));
        //?}
        platform.addIngredients(CARRION_MARROW, GRAVE_SALT);
        platform.addFood(BONE_BROTH);
    }
}
