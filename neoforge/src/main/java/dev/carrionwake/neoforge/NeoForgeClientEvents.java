package dev.carrionwake.neoforge;

import dev.carrionwake.Carrionwake;
import dev.carrionwake.CarrionwakeClient;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Carrionwake.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
@SuppressWarnings("removal")
public final class NeoForgeClientEvents {
    private static final NeoForgeClientPlatform PLATFORM = new NeoForgeClientPlatform();
    private static boolean initialized;

    private NeoForgeClientEvents() {
    }

    private static synchronized void ensureInitialized() {
        if (!initialized) {
            initialized = true;
            CarrionwakeClient.init(PLATFORM);
        }
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ensureInitialized();
        for (Map.Entry<EntityType<? extends Entity>, EntityRendererProvider<?>> entry
                : PLATFORM.renderers.entrySet()) {
            event.registerEntityRenderer((EntityType) entry.getKey(), entry.getValue());
        }
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ensureInitialized();
        for (Map.Entry<ModelLayerLocation, Supplier<LayerDefinition>> entry : PLATFORM.layers.entrySet()) {
            event.registerLayerDefinition(entry.getKey(), entry.getValue());
        }
    }
}
