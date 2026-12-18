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

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = Carrionwake.MOD_ID, value = Dist.CLIENT)
*///?} else {
@EventBusSubscriber(modid = Carrionwake.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
@SuppressWarnings("removal")
//?}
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

    //? if >=26.1 {
    /*@SuppressWarnings({"unchecked", "rawtypes"})
    public static void initRenderers(net.neoforged.bus.api.IEventBus modBus) {
        ensureInitialized();
        net.neoforged.neoforge.client.registries.DependentDeferredRegister.EntityRenderers registry =
                net.neoforged.neoforge.client.registries.DependentDeferredRegister
                        .createEntityRenderers(Carrionwake.MOD_ID);
        for (Map.Entry<Supplier<? extends EntityType<? extends Entity>>, EntityRendererProvider<?>> entry
                : PLATFORM.renderers.entrySet()) {
            registry.registerRenderer(
                    (net.neoforged.neoforge.registries.DeferredHolder) entry.getKey(),
                    (EntityRendererProvider) entry.getValue());
        }
        registry.register(modBus);
    }
    *///?} else {
    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ensureInitialized();
        for (Map.Entry<Supplier<? extends EntityType<? extends Entity>>, EntityRendererProvider<?>> entry
                : PLATFORM.renderers.entrySet()) {
            event.registerEntityRenderer((EntityType) entry.getKey().get(), entry.getValue());
        }
    }
    //?}

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ensureInitialized();
        for (Map.Entry<ModelLayerLocation, Supplier<LayerDefinition>> entry : PLATFORM.layers.entrySet()) {
            event.registerLayerDefinition(entry.getKey(), entry.getValue());
        }
    }
}
