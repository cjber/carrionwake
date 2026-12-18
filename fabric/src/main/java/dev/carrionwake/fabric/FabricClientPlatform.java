package dev.carrionwake.fabric;

import dev.carrionwake.CarrionClientPlatform;
import java.util.function.Supplier;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?}
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

@SuppressWarnings("deprecation")
public final class FabricClientPlatform implements CarrionClientPlatform {
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends Entity> void registerRenderer(java.util.function.Supplier<? extends EntityType<? extends T>> typeRef,
                                                    EntityRendererProvider<T> provider) {
        EntityType<? extends T> type = typeRef.get();
        //? if >=26.1 {
        /*ResourceKey key = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, EntityType.getKey(type));
        Registry.register((net.minecraft.core.WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER,
                key, provider);
        *///?} else {
        EntityRendererRegistry.register(type, provider);
        //?}
    }

    @Override
    public void registerModelLayer(ModelLayerLocation location, Supplier<LayerDefinition> definition) {
        //? if >=26.1 {
        /*ModelLayerRegistry.registerModelLayer(location, definition::get);
        *///?} else {
        EntityModelLayerRegistry.registerModelLayer(location, definition::get);
        //?}
    }
}
