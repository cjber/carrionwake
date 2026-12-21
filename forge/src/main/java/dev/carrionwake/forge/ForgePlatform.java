package dev.carrionwake.forge;

import dev.carrionwake.CarrionPlatform;
import dev.carrionwake.Carrionwake;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ForgePlatform implements CarrionPlatform {
    private final DeferredRegister<EntityType<?>> entityTypes =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Carrionwake.MOD_ID);
    private final DeferredRegister<Item> items =
            DeferredRegister.create(ForgeRegistries.ITEMS, Carrionwake.MOD_ID);
    private final Map<EntityType<? extends LivingEntity>, AttributeSupplier> attributes = new HashMap<>();
    private final List<Supplier<? extends Item>> ingredients = new ArrayList<>();
    private final List<Supplier<? extends Item>> food = new ArrayList<>();

    public ForgePlatform(IEventBus modBus) {
        entityTypes.register(modBus);
        items.register(modBus);
        modBus.addListener(this::onAttributes);
        modBus.addListener(this::onCreativeTab);
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, EntitySpec<T> spec,
            Consumer<EntityType<T>> onRegistered) {
        return entityTypes.register(name, () -> {
            //? if >=1.21.11 {
            /*EntityType<T> type = spec.builder().build(net.minecraft.resources.ResourceKey.create(
                    Registries.ENTITY_TYPE, dev.carrionwake.Ids.of(name)));
            *///?} else {
            EntityType<T> type = spec.builder().build(Carrionwake.MOD_ID + ":" + name);
            //?}
            onRegistered.accept(type);
            return type;
        });
    }

    @Override
    public void registerAttribute(EntityType<? extends LivingEntity> type, AttributeSupplier supplier) {
        attributes.put(type, supplier);
    }

    @Override
    public <T extends Item> void registerItem(String name, Supplier<T> supplier,
            Consumer<T> onRegistered) {
        items.register(name, () -> {
            T item = supplier.get();
            onRegistered.accept(item);
            return item;
        });
    }

    @Override
    public void addIngredients(List<Supplier<? extends Item>> entries) {
        ingredients.addAll(entries);
    }

    @Override
    public void addFood(List<Supplier<? extends Item>> entries) {
        food.addAll(entries);
    }

    private void onAttributes(EntityAttributeCreationEvent event) {
        attributes.forEach(event::put);
    }

    private void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(tab("ingredients"))) {
            ingredients.forEach(item -> event.accept(item.get()));
        } else if (event.getTabKey().equals(tab("food_and_drinks"))) {
            food.forEach(item -> event.accept(item.get()));
        }
    }

    private static ResourceKey<CreativeModeTab> tab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, dev.carrionwake.Ids.of("minecraft", path));
    }
}
