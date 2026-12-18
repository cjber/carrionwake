package dev.carrionwake;

//? if <1.21.11 {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
*///?}

//? if <1.21.11 {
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
//?} else {
/*final class CorpseRenderer extends EntityRenderer<CorpseEntity, CorpseRenderer.State> {
    static final class State extends EntityRenderState {
        EntityRenderState appearanceState;
        float yRot;
        float animalWidth;
        float animalHeight;
    }

    CorpseRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CorpseEntity corpse, State state, float tickDelta) {
        super.extractRenderState(corpse, state, tickDelta);
        state.yRot = corpse.getYRot();
        LivingEntity animal = corpse.appearance();
        if (animal != null) {
            state.animalWidth = animal.getBbWidth();
            state.animalHeight = animal.getBbHeight();
            state.appearanceState = entityRenderDispatcher.extractEntity(animal, tickDelta);
            state.appearanceState.lightCoords = state.lightCoords;
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.appearanceState != null) {
            matrices.pushPose();
            matrices.mulPose(new org.joml.Matrix4f().rotationY((float) Math.toRadians(-state.yRot)));
            matrices.translate(state.animalHeight * 0.5F, state.animalWidth * 0.5F, 0);
            matrices.mulPose(new org.joml.Matrix4f().rotationZ((float) Math.toRadians(90)));
            ((EntityRenderer) entityRenderDispatcher.getRenderer(state.appearanceState))
                    .submit(state.appearanceState, matrices, collector, camera);
            matrices.popPose();
        }
        super.submit(state, matrices, collector, camera);
    }
}
*///?}
