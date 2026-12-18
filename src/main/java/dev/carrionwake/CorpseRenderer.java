package dev.carrionwake;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

final class CorpseRenderer extends EntityRenderer<CorpseEntity> {
    CorpseRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(CorpseEntity corpse, float yaw, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertices, int light) {
        LivingEntity animal = corpse.appearance();
        if (animal != null) {
            matrices.pushPose();
            matrices.mulPose(Axis.YP.rotationDegrees(-yaw));
            matrices.translate(animal.getBbHeight() * 0.5, animal.getBbWidth() * 0.5, 0);
            matrices.mulPose(Axis.ZP.rotationDegrees(90));
            entityRenderDispatcher.getRenderer(animal).render(animal, 0, 0, matrices, vertices, light);
            matrices.popPose();
        }
        super.render(corpse, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    public ResourceLocation getTextureLocation(CorpseEntity corpse) {
        LivingEntity animal = corpse.appearance();
        return animal == null ? MissingTextureAtlasSprite.getLocation()
                : entityRenderDispatcher.getRenderer(animal).getTextureLocation(animal);
    }
}
