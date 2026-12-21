package dev.carrionwake;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;

/** The small surface each mod loader implements for the shared game code. */
public interface CarrionPlatform {
    Path configDir();

    record EntitySpec<T extends Entity>(EntityType.EntityFactory<T> factory, MobCategory category,
            float width, float height, int trackingChunks) {
        public EntityType.Builder<T> builder() {
            return EntityType.Builder.of(factory, category).sized(width, height).clientTrackingRange(trackingChunks);
        }
    }

    /** Registers the type and returns a reference that resolves once the loader has registered it. */
    <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, EntitySpec<T> spec,
            Consumer<EntityType<T>> onRegistered);

    void registerAttribute(EntityType<? extends LivingEntity> type, AttributeSupplier attributes);

    <T extends Item> void registerItem(String name, Supplier<T> supplier, Consumer<T> onRegistered);

    void addIngredients(List<Supplier<? extends Item>> items);

    void addFood(List<Supplier<? extends Item>> items);
}
