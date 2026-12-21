package dev.carrionwake.fabric;

import dev.carrionwake.CarrionPlatform;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
*///?} else {
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//?}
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
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, EntitySpec<T> spec,
            Consumer<EntityType<T>> onRegistered) {
        ResourceLocation id = dev.carrionwake.Ids.of(name);
        //? if >=1.21.11 {
        /*EntityType<T> type = spec.builder().build(ResourceKey.create(Registries.ENTITY_TYPE, id));
        *///?} else if >=1.21.1 {
        /*// Fabric accepts a null vanilla data fixer ID while keeping the entity saveable.
        EntityType<T> type = spec.builder().build(null);
        *///?} else {
        EntityType<T> type = net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder
                .create(spec.category(), spec.factory())
                .dimensions(net.minecraft.world.entity.EntityDimensions.scalable(spec.width(), spec.height()))
                .trackRangeChunks(spec.trackingChunks())
                .build();
        //?}
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type);
        onRegistered.accept(type);
        return () -> type;
    }

    @Override
    public void registerAttribute(EntityType<? extends LivingEntity> type, AttributeSupplier attributes) {
        FabricDefaultAttributeRegistry.register(type, attributes);
    }

    @Override
    public <T extends Item> void registerItem(String name, Supplier<T> supplier,
            Consumer<T> onRegistered) {
        T item = supplier.get();
        Registry.register(BuiltInRegistries.ITEM, dev.carrionwake.Ids.of(name), item);
        onRegistered.accept(item);
    }

    @Override
    public void addIngredients(List<Supplier<? extends Item>> items) {
        //? if >=26.1 {
        /*CreativeModeTabEvents.modifyOutputEvent(tab("ingredients")).register(output -> {
            for (Supplier<? extends Item> item : items) {
                output.accept(item.get());
            }
        });
        *///?} else {
        ItemGroupEvents.modifyEntriesEvent(tab("ingredients")).register(entries -> {
            for (Supplier<? extends Item> item : items) {
                entries.accept(item.get());
            }
        });
        //?}
    }

    @Override
    public void addFood(List<Supplier<? extends Item>> items) {
        //? if >=26.1 {
        /*CreativeModeTabEvents.modifyOutputEvent(tab("food_and_drinks")).register(output -> {
            for (Supplier<? extends Item> item : items) {
                output.accept(item.get());
            }
        });
        *///?} else {
        ItemGroupEvents.modifyEntriesEvent(tab("food_and_drinks")).register(entries -> {
            for (Supplier<? extends Item> item : items) {
                entries.accept(item.get());
            }
        });
        //?}
    }

    private static ResourceKey<CreativeModeTab> tab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, dev.carrionwake.Ids.of("minecraft", path));
    }
}
