package dev.carrionwake;

//? if <1.21.11 {
import java.util.Arrays;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
//?} else {
/*import java.util.Arrays;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
*///?}

/**
 * Animates any {@link FeralModels} body: a stiff quadruped (or biped) gait, a jaw that hangs open and snaps
 * wider when attacking, a twitching tail, flapping wings and a lurching frame that rolls with each step.
 */
//? if <1.21.11 {
final class FeralModel extends EntityModel<FeralEntity> {
    private static final float DEGREES = (float) Math.PI / 180.0F;
    private final ModelPart root;
    private final ModelPart frame;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart[] legs;
    private final ModelPart tail;
    private final ModelPart[] wings;

    FeralModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
        this.frame = root.getChild("frame");
        ModelPart body = frame.getChild("body");
        this.head = body.getChild("head");
        this.jaw = head.getChild("jaw");
        this.legs = children(body, "leg0", "leg1", "leg2", "leg3");
        this.tail = body.hasChild("tail") ? body.getChild("tail") : null;
        this.wings = children(body, "wing0", "wing1");
    }

    private static ModelPart[] children(ModelPart parent, String... names) {
        return Arrays.stream(names).filter(parent::hasChild).map(parent::getChild)
                .toArray(ModelPart[]::new);
    }

    //? if >=1.21 {
    /*@Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
    *///?} else {
    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
    //?}

    @Override
    public void setupAnim(FeralEntity feral, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        head.yRot += Mth.clamp(headYaw, -40.0F, 40.0F) * DEGREES;
        head.xRot += headPitch * DEGREES * 0.5F;
        for (int index = 0; index < legs.length; index++) {
            // Diagonal pairs move together: front left with back right, like a walking animal.
            float phase = index == 1 || index == 2 ? (float) Math.PI : 0.0F;
            legs[index].xRot += Mth.cos(limbAngle * 0.6662F + phase) * 1.4F * limbDistance;
        }
        float bite = feral.isAggressive() ? 0.35F + 0.25F * Mth.sin(animationProgress * 0.8F) : 0.0F;
        jaw.xRot += 0.08F * Mth.sin(animationProgress * 0.09F) + bite;
        if (tail != null) {
            tail.yRot += 0.25F * Mth.sin(animationProgress * 0.13F) + 0.5F * limbDistance
                    * Mth.cos(limbAngle * 0.6662F);
        }
        float flap = 0.15F * Mth.sin(animationProgress * 0.2F) + limbDistance
                * Mth.sin(animationProgress * 0.9F) * 0.6F;
        for (int index = 0; index < wings.length; index++) {
            wings[index].zRot += index == 0 ? flap : -flap;
        }
        frame.zRot += 0.06F * Mth.sin(limbAngle * 0.3331F) * Math.min(1.0F, limbDistance * 2.0F);
    }
}
//?} else {
/*final class FeralModel extends EntityModel<FeralRenderState> {
    private static final float DEGREES = (float) Math.PI / 180.0F;
    private final ModelPart frame;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart[] legs;
    private final ModelPart tail;
    private final ModelPart[] wings;

    FeralModel(ModelPart root) {
        super(root, RenderTypes::entityCutoutNoCull);
        this.frame = root.getChild("frame");
        ModelPart body = frame.getChild("body");
        this.head = body.getChild("head");
        this.jaw = head.getChild("jaw");
        this.legs = children(body, "leg0", "leg1", "leg2", "leg3");
        this.tail = body.hasChild("tail") ? body.getChild("tail") : null;
        this.wings = children(body, "wing0", "wing1");
    }

    private static ModelPart[] children(ModelPart parent, String... names) {
        return Arrays.stream(names).filter(parent::hasChild).map(parent::getChild)
                .toArray(ModelPart[]::new);
    }

    @Override
    public void setupAnim(FeralRenderState state) {
        resetPose();
        head.yRot += Math.max(-40.0F, Math.min(40.0F, state.yRot)) * DEGREES;
        head.xRot += state.xRot * DEGREES * 0.5F;
        float limbAngle = state.walkAnimationPos;
        float limbDistance = state.walkAnimationSpeed;
        float animationProgress = state.ageInTicks;
        for (int index = 0; index < legs.length; index++) {
            float phase = index == 1 || index == 2 ? (float) Math.PI : 0.0F;
            legs[index].xRot += Mth.cos(limbAngle * 0.6662F + phase) * 1.4F * limbDistance;
        }
        float bite = state.aggressive ? 0.35F + 0.25F * Mth.sin(animationProgress * 0.8F) : 0.0F;
        jaw.xRot += 0.08F * Mth.sin(animationProgress * 0.09F) + bite;
        if (tail != null) {
            tail.yRot += 0.25F * Mth.sin(animationProgress * 0.13F) + 0.5F * limbDistance
                    * Mth.cos(limbAngle * 0.6662F);
        }
        float flap = 0.15F * Mth.sin(animationProgress * 0.2F) + limbDistance
                * Mth.sin(animationProgress * 0.9F) * 0.6F;
        for (int index = 0; index < wings.length; index++) {
            wings[index].zRot += index == 0 ? flap : -flap;
        }
        frame.zRot += 0.06F * Mth.sin(limbAngle * 0.3331F) * Math.min(1.0F, limbDistance * 2.0F);
    }
}
*///?}
