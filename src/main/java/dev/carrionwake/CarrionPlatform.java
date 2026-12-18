package dev.carrionwake;

import java.nio.file.Path;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;

/** The small surface each mod loader implements for the shared game code. */
public interface CarrionPlatform {
    Path configDir();

    <T extends Entity> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder);

    void registerAttribute(EntityType<? extends LivingEntity> type, AttributeSupplier attributes);

    <T extends Item> T registerItem(String name, T item);

    void addIngredients(Item... items);

    void addFood(Item... items);
}
