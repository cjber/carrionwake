package dev.carrionwake.neoforge;

import dev.carrionwake.CarrionPlatform;
import dev.carrionwake.Carrionwake;
import dev.carrionwake.Ids;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NeoForgePlatform implements CarrionPlatform {
    private final DeferredRegister<EntityType<?>> entityTypes =
            DeferredRegister.create(Registries.ENTITY_TYPE, Carrionwake.MOD_ID);
    private final DeferredRegister<Item> items =
            DeferredRegister.create(Registries.ITEM, Carrionwake.MOD_ID);
    private static final Map<EntityType<?>, net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, ? extends EntityType<?>>> HOLDERS = new HashMap<>();
    private final Map<EntityType<? extends LivingEntity>, AttributeSupplier> attributes = new HashMap<>();
    private final List<Supplier<? extends Item>> ingredients = new ArrayList<>();
    private final List<Supplier<? extends Item>> food = new ArrayList<>();

    public NeoForgePlatform(IEventBus modBus) {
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
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends Entity> void registerEntity(String name, EntityType.Builder<T> builder,
            Consumer<EntityType<T>> onRegistered) {
        net.neoforged.neoforge.registries.DeferredHolder[] holderRef =
                new net.neoforged.neoforge.registries.DeferredHolder[1];
        holderRef[0] = entityTypes.register(name, () -> {
            //? if >=1.21.11 {
            /*EntityType<T> type = builder.build(net.minecraft.resources.ResourceKey.create(
                    Registries.ENTITY_TYPE, dev.carrionwake.Ids.of(name)));
            *///?} else {
            EntityType<T> type = builder.build(Carrionwake.MOD_ID + ":" + name);
            //?}
            HOLDERS.put(type, holderRef[0]);
            onRegistered.accept(type);
            return type;
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, ? extends EntityType<?>> holder(
            EntityType<?> type) {
        return HOLDERS.get(type);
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
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.of("minecraft", path));
    }
}
