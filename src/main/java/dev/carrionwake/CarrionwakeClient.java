package dev.carrionwake;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public final class CarrionwakeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Carrionwake.CORPSE, CorpseRenderer::new);
        EntityRendererRegistry.register(Carrionwake.FERAL, FeralRenderer::new);
        for (FeralSkin skin : FeralSkin.values()) {
            EntityModelLayerRegistry.registerModelLayer(skin.layer(), () -> FeralModels.of(skin));
        }
    }

    private static final class CorpseRenderer extends EntityRenderer<CorpseEntity> {
        private CorpseRenderer(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public void render(CorpseEntity corpse, float yaw, float tickDelta, MatrixStack matrices,
                           VertexConsumerProvider vertices, int light) {
            LivingEntity animal = corpse.appearance();
            if (animal != null) {
                matrices.push();
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
                matrices.translate(animal.getHeight() * 0.5, animal.getWidth() * 0.5, 0);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90));
                dispatcher.getRenderer(animal).render(animal, 0, 0, matrices, vertices, light);
                matrices.pop();
            }
            super.render(corpse, yaw, tickDelta, matrices, vertices, light);
        }

        @Override
        public Identifier getTexture(CorpseEntity corpse) {
            LivingEntity animal = corpse.appearance();
            return animal == null ? MissingSprite.getMissingSpriteId() : dispatcher.getRenderer(animal).getTexture(animal);
        }
    }
}
