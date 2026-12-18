package dev.carrionwake.fabric;

import dev.carrionwake.CarrionPlatform;
import dev.carrionwake.Carrionwake;
import java.nio.file.Path;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public final class FabricPlatform implements CarrionPlatform {
    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public <T extends Entity> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder) {
        ResourceLocation id = new ResourceLocation(Carrionwake.MOD_ID, name);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(name));
    }

    @Override
    public void registerAttribute(EntityType<? extends LivingEntity> type, AttributeSupplier attributes) {
        FabricDefaultAttributeRegistry.register(type, attributes);
    }

    @Override
    public <T extends Item> T registerItem(String name, T item) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(Carrionwake.MOD_ID, name), item);
    }

    @Override
    public void addIngredients(Item... items) {
        ItemGroupEvents.modifyEntriesEvent(tab("ingredients")).register(entries -> {
            for (Item item : items) {
                entries.accept(item);
            }
        });
    }

    @Override
    public void addFood(Item... items) {
        ItemGroupEvents.modifyEntriesEvent(tab("food_and_drinks")).register(entries -> {
            for (Item item : items) {
                entries.accept(item);
            }
        });
    }

    private static ResourceKey<CreativeModeTab> tab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("minecraft", path));
    }
}
