package dev.carrionwake.neoforge;

import dev.carrionwake.CarrionClientPlatform;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class NeoForgeClientPlatform implements CarrionClientPlatform {
    final Map<Supplier<? extends EntityType<? extends Entity>>, EntityRendererProvider<?>> renderers = new LinkedHashMap<>();
    final Map<ModelLayerLocation, Supplier<LayerDefinition>> layers = new LinkedHashMap<>();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends Entity> void registerRenderer(Supplier<? extends EntityType<? extends T>> type,
                                                    EntityRendererProvider<T> provider) {
        renderers.put((Supplier) type, provider);
    }

    @Override
    public void registerModelLayer(ModelLayerLocation location, Supplier<LayerDefinition> definition) {
        layers.put(location, definition);
    }
}
