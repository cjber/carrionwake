package dev.carrionwake.forge;

import dev.carrionwake.Carrionwake;
import dev.carrionwake.CarrionwakeClient;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Carrionwake.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ForgeClientEvents {
    private static final ForgeClientPlatform PLATFORM = new ForgeClientPlatform();
    private static boolean initialized;

    private ForgeClientEvents() {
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
        for (Map.Entry<java.util.function.Supplier<? extends EntityType<? extends Entity>>, EntityRendererProvider<?>> entry
                : PLATFORM.renderers.entrySet()) {
            event.registerEntityRenderer((EntityType) entry.getKey().get(), entry.getValue());
        }
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ensureInitialized();
        for (Map.Entry<ModelLayerLocation, java.util.function.Supplier<LayerDefinition>> entry
                : PLATFORM.layers.entrySet()) {
            event.registerLayerDefinition(entry.getKey(), entry.getValue());
        }
    }
}
