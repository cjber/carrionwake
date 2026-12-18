package dev.carrionwake;

//? if <1.21.11 {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
*///?}

//? if <1.21.11 {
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
                && !ClientHud.hidden(client)
                && feral != client.getCameraEntity()
                && client.player != null && !feral.isInvisibleTo(client.player)
                && !feral.isVehicle();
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
//?} else {
/*final class FeralRenderer extends MobRenderer<FeralEntity, FeralRenderState, FeralModel> {
    private final Map<FeralSkin, FeralModel> models = new EnumMap<>(FeralSkin.class);

    FeralRenderer(EntityRendererProvider.Context context) {
        super(context, new FeralModel(context.bakeLayer(FeralSkin.WOLF.layer())), 0.5F);
        for (FeralSkin skin : FeralSkin.values()) {
            models.put(skin, new FeralModel(context.bakeLayer(skin.layer())));
        }
        addLayer(new Eyes(this));
    }

    @Override
    public FeralRenderState createRenderState() {
        return new FeralRenderState();
    }

    @Override
    public void extractRenderState(FeralEntity feral, FeralRenderState state, float tickDelta) {
        super.extractRenderState(feral, state, tickDelta);
        EntityType<?> species = feral.species();
        FeralFamily family = FeralFamily.of(species);
        state.skin = FeralSkin.of(species);
        state.speciesHeight = species == null ? family.modelHeight() : species.getHeight();
        state.familyHeight = family.modelHeight();
        state.aggressive = feral.isAggressive();
    }

    @Override
    public void submit(FeralRenderState state, PoseStack matrices, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        model = models.get(state.skin);
        super.submit(state, matrices, collector, camera);
    }

    @Override
    protected void scale(FeralRenderState state, PoseStack matrices) {
        float size = state.speciesHeight / state.familyHeight * (state.isBaby ? 0.5F : 1.0F);
        matrices.scale(size, size, size);
    }

    @Override
    protected float getShadowRadius(FeralRenderState state) {
        return state.boundingBoxWidth * 0.6F;
    }

    @Override
    protected boolean shouldShowName(FeralEntity feral, double distance) {
        Minecraft client = Minecraft.getInstance();
        return feral.hasCustomName()
                && (feral.isCustomNameVisible() || feral == entityRenderDispatcher.crosshairPickEntity)
                && !ClientHud.hidden(client)
                && feral != client.getCameraEntity()
                && client.player != null && !feral.isInvisibleTo(client.player)
                && !feral.isVehicle();
    }

    @Override
    public Identifier getTextureLocation(FeralRenderState state) {
        return state.skin.texture();
    }

    private static final class Eyes extends RenderLayer<FeralRenderState, FeralModel> {
        Eyes(RenderLayerParent<FeralRenderState, FeralModel> context) {
            super(context);
        }

        @Override
        public void submit(PoseStack matrices, SubmitNodeCollector collector, int light,
                           FeralRenderState state, float limbAngle, float limbDistance) {
            collector.submitModel(getParentModel(), state, matrices,
                    RenderTypes.eyes(state.skin.eyes()), 0xF00000, OverlayTexture.NO_OVERLAY, -1, null);
        }
    }
}
*///?}
