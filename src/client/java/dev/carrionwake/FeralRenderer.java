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
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;

/**
 * Draws a feral as the risen body of its {@link FeralFamily}, scaled to its species' height, with glowing eyes
 * that ignore light.
 */
final class FeralRenderer extends MobEntityRenderer<FeralEntity, FeralModel> {
    private static final Map<FeralFamily, EntityModelLayer> LAYERS = new EnumMap<>(FeralFamily.class);
    private final Map<FeralFamily, FeralModel> models = new EnumMap<>(FeralFamily.class);

    static {
        for (FeralFamily family : FeralFamily.values()) {
            LAYERS.put(family, new EntityModelLayer(new Identifier(Carrionwake.MOD_ID, "feral_" + family.id()), "main"));
        }
    }

    FeralRenderer(EntityRendererFactory.Context context) {
        super(context, new FeralModel(context.getPart(LAYERS.get(FeralFamily.HOUND))), 0.5F);
        for (FeralFamily family : FeralFamily.values()) {
            models.put(family, new FeralModel(context.getPart(LAYERS.get(family))));
        }
        addFeature(new Eyes(this));
    }

    static Map<FeralFamily, EntityModelLayer> layers() {
        return LAYERS;
    }

    @Override
    public void render(FeralEntity feral, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        model = models.get(FeralFamily.of(feral.species()));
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
        return texture(FeralFamily.of(feral.species()), "");
    }

    private static Identifier texture(FeralFamily family, String suffix) {
        return new Identifier(Carrionwake.MOD_ID, "textures/entity/feral/" + family.id() + suffix + ".png");
    }

    private static final class Eyes extends FeatureRenderer<FeralEntity, FeralModel> {
        Eyes(FeatureRendererContext<FeralEntity, FeralModel> context) {
            super(context);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light, FeralEntity feral,
                           float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                           float headYaw, float headPitch) {
            RenderLayer eyes = RenderLayer.getEyes(texture(FeralFamily.of(feral.species()), "_eyes"));
            getContextModel().render(matrices, vertices.getBuffer(eyes), 0xF00000, OverlayTexture.DEFAULT_UV,
                    1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
