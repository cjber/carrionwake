package dev.carrionwake;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/**
 * Draws a feral in its species' {@link FeralSkin} on the body of its {@link FeralFamily}, scaled to its species'
 * height, with glowing eyes that ignore light.
 */
final class FeralRenderer extends MobRenderer<FeralEntity, FeralModel> {
    private final Map<FeralSkin, FeralModel> models = new EnumMap<>(FeralSkin.class);

    FeralRenderer(EntityRendererProvider.Context context) {
        super(context, new FeralModel(context.bakeLayer(FeralSkin.WOLF.layer())), 0.5F);
        for (FeralSkin skin : FeralSkin.values()) {
            models.put(skin, new FeralModel(context.bakeLayer(skin.layer())));
        }
        addLayer(new Eyes(this));
    }

    @Override
    public void render(FeralEntity feral, float yaw, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertices, int light) {
        model = models.get(FeralSkin.of(feral.species()));
        shadowRadius = feral.getBbWidth() * 0.6F;
        super.render(feral, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    protected void scale(FeralEntity feral, PoseStack matrices, float tickDelta) {
        EntityType<?> species = feral.species();
        float height = species == null ? FeralFamily.HOUND.modelHeight() : species.getHeight();
        float size = height / FeralFamily.of(species).modelHeight() * (feral.isBaby() ? 0.5F : 1.0F);
        matrices.scale(size, size, size);
    }

    /** Like any living mob, a feral shows its name while the crosshair is on it, not only when always shown. */
    @Override
    protected boolean shouldShowName(FeralEntity feral) {
        Minecraft client = Minecraft.getInstance();
        return feral.hasCustomName()
                && (feral.isCustomNameVisible() || feral == entityRenderDispatcher.crosshairPickEntity)
                && Minecraft.renderNames()
                && feral != client.getCameraEntity()
                && client.player != null && !feral.isInvisibleTo(client.player)
                && !feral.isPassenger();
    }

    @Override
    public ResourceLocation getTextureLocation(FeralEntity feral) {
        return FeralSkin.of(feral.species()).texture();
    }

    private static final class Eyes extends RenderLayer<FeralEntity, FeralModel> {
        Eyes(RenderLayerParent<FeralEntity, FeralModel> context) {
            super(context);
        }

        @Override
        public void render(PoseStack matrices, MultiBufferSource vertices, int light, FeralEntity feral,
                           float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                           float headYaw, float headPitch) {
            RenderType eyes = RenderType.eyes(FeralSkin.of(feral.species()).eyes());
            //? if >=1.21 {
            /*getParentModel().renderToBuffer(matrices, vertices.getBuffer(eyes), 0xF00000,
                    OverlayTexture.NO_OVERLAY, -1);
            *///?} else {
            getParentModel().renderToBuffer(matrices, vertices.getBuffer(eyes), 0xF00000, OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, 1.0F);
            //?}
        }
    }
}
