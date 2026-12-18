package dev.carrionwake;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;

/**
 * Draws a feral in its species' {@link FeralSkin} on the body of its {@link FeralFamily}, scaled to its species'
 * height, with glowing eyes that ignore light.
 */
final class FeralRenderer extends MobEntityRenderer<FeralEntity, FeralModel> {
    private final Map<FeralSkin, FeralModel> models = new EnumMap<>(FeralSkin.class);

    FeralRenderer(EntityRendererFactory.Context context) {
        super(context, new FeralModel(context.getPart(FeralSkin.WOLF.layer())), 0.5F);
        for (FeralSkin skin : FeralSkin.values()) {
            models.put(skin, new FeralModel(context.getPart(skin.layer())));
        }
        addFeature(new Eyes(this));
    }

    @Override
    public void render(FeralEntity feral, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        model = models.get(FeralSkin.of(feral.species()));
        shadowRadius = feral.getWidth() * 0.6F;
        super.render(feral, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    protected void scale(FeralEntity feral, MatrixStack matrices, float tickDelta) {
        EntityType<?> species = feral.species();
        float height = species == null ? FeralFamily.HOUND.modelHeight() : species.getHeight();
        float size = height / FeralFamily.of(species).modelHeight() * (feral.isBaby() ? 0.5F : 1.0F);
        matrices.scale(size, size, size);
    }

    /** Like any living mob, a feral shows its name while the crosshair is on it, not only when always shown. */
    @Override
    protected boolean hasLabel(FeralEntity feral) {
        MinecraftClient client = MinecraftClient.getInstance();
        return feral.hasCustomName()
                && (feral.isCustomNameVisible() || feral == dispatcher.targetedEntity)
                && MinecraftClient.isHudEnabled()
                && feral != client.getCameraEntity()
                && client.player != null && !feral.isInvisibleTo(client.player)
                && !feral.hasPassengers();
    }

    @Override
    public Identifier getTexture(FeralEntity feral) {
        return FeralSkin.of(feral.species()).texture();
    }

    private static final class Eyes extends FeatureRenderer<FeralEntity, FeralModel> {
        Eyes(FeatureRendererContext<FeralEntity, FeralModel> context) {
            super(context);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light, FeralEntity feral,
                           float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                           float headYaw, float headPitch) {
            RenderLayer eyes = RenderLayer.getEyes(FeralSkin.of(feral.species()).eyes());
            getContextModel().render(matrices, vertices.getBuffer(eyes), 0xF00000, OverlayTexture.DEFAULT_UV,
                    1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
