package dev.carrionwake;

import java.util.Arrays;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * Animates any {@link FeralModels} body: a stiff quadruped (or biped) gait, a jaw that hangs open and snaps
 * wider when attacking, a twitching tail, flapping wings and a lurching frame that rolls with each step.
 */
final class FeralModel extends SinglePartEntityModel<FeralEntity> {
    private static final float DEGREES = (float) Math.PI / 180.0F;
    private final ModelPart root;
    private final ModelPart frame;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart[] legs;
    private final ModelPart tail;
    private final ModelPart[] wings;

    FeralModel(ModelPart root) {
        super(RenderLayer::getEntityCutoutNoCull);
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

    @Override
    public ModelPart getPart() {
        return root;
    }

    @Override
    public void setAngles(FeralEntity feral, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
        root.traverse().forEach(ModelPart::resetTransform);
        head.yaw += MathHelper.clamp(headYaw, -40.0F, 40.0F) * DEGREES;
        head.pitch += headPitch * DEGREES * 0.5F;
        for (int index = 0; index < legs.length; index++) {
            // Diagonal pairs move together: front left with back right, like a walking animal.
            float phase = index == 1 || index == 2 ? (float) Math.PI : 0.0F;
            legs[index].pitch += MathHelper.cos(limbAngle * 0.6662F + phase) * 1.4F * limbDistance;
        }
        float bite = feral.isAttacking() ? 0.35F + 0.25F * MathHelper.sin(animationProgress * 0.8F) : 0.0F;
        jaw.pitch += 0.08F * MathHelper.sin(animationProgress * 0.09F) + bite;
        if (tail != null) {
            tail.yaw += 0.25F * MathHelper.sin(animationProgress * 0.13F) + 0.5F * limbDistance
                    * MathHelper.cos(limbAngle * 0.6662F);
        }
        float flap = 0.15F * MathHelper.sin(animationProgress * 0.2F) + limbDistance
                * MathHelper.sin(animationProgress * 0.9F) * 0.6F;
        for (int index = 0; index < wings.length; index++) {
            wings[index].roll += index == 0 ? flap : -flap;
        }
        frame.roll += 0.06F * MathHelper.sin(limbAngle * 0.3331F) * Math.min(1.0F, limbDistance * 2.0F);
    }
}
