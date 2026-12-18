package dev.carrionwake;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/**
 * The risen body of each {@link FeralFamily}: hand-built cuboids laid out on the matching
 * {@code textures/entity/feral/<family>.png}. Every family has a {@code frame} at ground level, a {@code body}
 * holding the head, its {@code jaw} and the legs, and optionally a tail and wings, which {@link FeralModel}
 * animates by name.
 */
final class FeralModels {
    private FeralModels() {
    }

    static TexturedModelData of(FeralFamily family) {
        return switch (family) {
            case COW -> cow();
            case PIG -> pig();
            case SHEEP -> sheep();
            case FOWL -> fowl();
            case HORSE -> horse();
            case HOUND -> hound();
        };
    }

    private static TexturedModelData cow() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-6F, 4F, -8F, 12, 6, 18)
                .uv(34, 50).cuboid(-6F, 10F, -8F, 12, 4, 3)
                .uv(0, 50).cuboid(-6F, 10F, 5F, 12, 4, 5)
                .uv(16, 24).cuboid(-4.5F, 10F, -5F, 9, 3, 10)
                .uv(60, 9).cuboid(-6F, 10F, -4F, 1, 4, 1)
                .uv(60, 9).cuboid(-6F, 10F, -1.5F, 1, 4, 1)
                .uv(60, 9).cuboid(-6F, 10F, 1F, 1, 4, 1)
                .uv(60, 9).cuboid(-6F, 10F, 3.5F, 1, 4, 1)
                .uv(60, 9).cuboid(5F, 10F, -4F, 1, 4, 1)
                .uv(60, 18).cuboid(5F, 10F, -1.5F, 1, 2, 1)
                .uv(60, 9).cuboid(5F, 10F, 1F, 1, 4, 1)
                .uv(60, 9).cuboid(5F, 10F, 3.5F, 1, 4, 1)
                .uv(0, 38).cuboid(-1F, 3F, -6F, 2, 1, 2)
                .uv(0, 38).cuboid(-1F, 3F, -1F, 2, 1, 2)
                .uv(0, 38).cuboid(-1F, 3F, 4F, 2, 1, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create()
                .uv(16, 37).cuboid(-4F, -5F, -6F, 8, 7, 6)
                .uv(44, 37).cuboid(-3F, -2F, -9F, 6, 3, 3)
                .uv(60, 14).cuboid(4F, -6F, -4F, 1, 3, 1)
                .uv(60, 21).cuboid(-5F, -5F, -4F, 1, 1, 1),
                ModelTransform.of(0F, 8F, -8F, 0.45F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(34, 57).cuboid(-3F, 0F, -5F, 6, 2, 5),
                ModelTransform.of(0F, 2F, -4F, 0.55F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(0, 24).cuboid(-2F, 0F, -2F, 4, 10, 4),
                ModelTransform.pivot(-4F, 14F, 7F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(0, 24).cuboid(-2F, 0F, -2F, 4, 10, 4),
                ModelTransform.pivot(4F, 14F, 7F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(0, 24).cuboid(-2F, 0F, -2F, 4, 10, 4),
                ModelTransform.pivot(-4F, 14F, -6F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(54, 24).cuboid(-1F, 0F, -1F, 2, 10, 2),
                ModelTransform.pivot(4F, 14F, -6F));
        body.addChild("tail", ModelPartBuilder.create()
                .uv(60, 0).cuboid(-0.5F, 0F, 0F, 1, 8, 1),
                ModelTransform.of(0F, 5F, 10F, 0.35F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData pig() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-5F, 8F, -7F, 10, 8, 15)
                .uv(30, 35).cuboid(-3F, 16F, -3F, 6, 2, 7)
                .uv(54, 5).cuboid(-1F, 7F, -4F, 2, 1, 2)
                .uv(54, 5).cuboid(-1F, 7F, 1F, 2, 1, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create()
                .uv(0, 23).cuboid(-4F, -4F, -7F, 8, 7, 7)
                .uv(50, 0).cuboid(-2.5F, -1F, -9F, 5, 3, 2)
                .uv(54, 8).cuboid(3F, -5F, -3F, 2, 2, 1),
                ModelTransform.of(0F, 12F, -7F, 0.3F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(0, 37).cuboid(-3F, 0F, -5F, 6, 1, 5),
                ModelTransform.of(0F, 3F, -3F, 0.45F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(30, 23).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(-3F, 16F, 5F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(30, 23).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(3F, 16F, 5F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(30, 23).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(-3F, 16F, -5F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(30, 23).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(3F, 16F, -5F));
        body.addChild("tail", ModelPartBuilder.create()
                .uv(50, 5).cuboid(-0.5F, 0F, 0F, 1, 3, 1),
                ModelTransform.of(0F, 9F, 8F, 0.9F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData sheep() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-4F, 6F, -8F, 8, 7, 16)
                .uv(26, 23).cuboid(-5F, 4.5F, -7F, 10, 3, 5)
                .uv(26, 31).cuboid(0F, 5F, 0F, 5, 2, 4)
                .uv(48, 14).cuboid(-5F, 5F, 4F, 4, 5, 4)
                .uv(56, 23).cuboid(-1F, 5F, -1F, 2, 1, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create()
                .uv(0, 23).cuboid(-3F, -4F, -7F, 6, 6, 7)
                .uv(56, 26).cuboid(3F, -3F, -2F, 2, 1, 1),
                ModelTransform.of(0F, 8F, -8F, 0.55F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(44, 31).cuboid(-2F, 0F, -5F, 4, 1, 5),
                ModelTransform.of(0F, 2F, -2F, 0.4F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(48, 0).cuboid(-1.5F, 0F, -1.5F, 3, 11, 3),
                ModelTransform.pivot(-2.5F, 13F, 6F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(48, 0).cuboid(-1.5F, 0F, -1.5F, 3, 11, 3),
                ModelTransform.pivot(2.5F, 13F, 6F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(48, 0).cuboid(-1.5F, 0F, -1.5F, 3, 11, 3),
                ModelTransform.pivot(-2.5F, 13F, -6F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(48, 0).cuboid(-1.5F, 0F, -1.5F, 3, 11, 3),
                ModelTransform.pivot(2.5F, 13F, -6F));
        body.addChild("tail", ModelPartBuilder.create()
                .uv(60, 0).cuboid(-0.5F, 0F, 0F, 1, 4, 1),
                ModelTransform.of(0F, 7F, 8F, 0.5F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData fowl() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-3F, 12F, -3F, 6, 6, 8)
                .uv(56, 6).cuboid(-1F, 11F, 5F, 2, 3, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create()
                .uv(42, 0).cuboid(-2F, -6F, -3F, 4, 6, 3)
                .uv(0, 14).cuboid(-2F, -4F, -5F, 4, 1, 2)
                .uv(56, 11).cuboid(-1F, -8F, -2F, 2, 2, 2),
                ModelTransform.of(0F, 13F, -3F, 0.7F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(12, 14).cuboid(-1.5F, 0F, -2F, 3, 1, 2),
                ModelTransform.of(0F, -3F, -3F, 0.5F, 0F, 0F));
        body.addChild("wing0", ModelPartBuilder.create()
                .uv(42, 9).cuboid(-1F, 0F, -3F, 1, 1, 6)
                .uv(60, 0).cuboid(-1F, 1F, -2F, 1, 3, 1)
                .uv(60, 0).cuboid(-1F, 1F, 0F, 1, 3, 1)
                .uv(60, 0).cuboid(-1F, 1F, 2F, 1, 2, 1),
                ModelTransform.pivot(-3F, 13F, 0F));
        body.addChild("wing1", ModelPartBuilder.create()
                .uv(28, 0).cuboid(0F, 0F, -3F, 1, 4, 6),
                ModelTransform.pivot(3F, 13F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(56, 0).cuboid(-0.5F, 0F, -0.5F, 1, 5, 1)
                .uv(28, 10).cuboid(-1.5F, 5F, -2.5F, 3, 1, 3),
                ModelTransform.pivot(-1.5F, 18F, 1F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(56, 0).cuboid(-0.5F, 0F, -0.5F, 1, 5, 1)
                .uv(28, 10).cuboid(-1.5F, 5F, -2.5F, 3, 1, 3),
                ModelTransform.pivot(1.5F, 18F, 1F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData horse() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-5F, 3F, -10F, 10, 6, 22)
                .uv(58, 29).cuboid(-5F, 9F, -10F, 10, 4, 4)
                .uv(0, 28).cuboid(-5F, 9F, 5F, 10, 4, 7)
                .uv(84, 15).cuboid(-3.5F, 9F, -6F, 7, 3, 11)
                .uv(124, 0).cuboid(-5F, 9F, -5F, 1, 4, 1)
                .uv(124, 0).cuboid(-5F, 9F, -2F, 1, 4, 1)
                .uv(124, 0).cuboid(-5F, 9F, 1F, 1, 4, 1)
                .uv(124, 0).cuboid(4F, 9F, -5F, 1, 4, 1)
                .uv(124, 5).cuboid(4F, 9F, -2F, 1, 2, 1)
                .uv(124, 0).cuboid(4F, 9F, 1F, 1, 4, 1)
                .uv(120, 22).cuboid(-1F, 2F, -8F, 2, 1, 2)
                .uv(120, 22).cuboid(-1F, 2F, -4F, 2, 1, 2)
                .uv(120, 22).cuboid(-1F, 2F, 0F, 2, 1, 2)
                .uv(120, 22).cuboid(-1F, 2F, 4F, 2, 1, 2)
                .uv(120, 22).cuboid(-1F, 2F, 8F, 2, 1, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create()
                .uv(64, 0).cuboid(-2F, -10F, -3F, 4, 11, 6)
                .uv(108, 0).cuboid(-1F, -11F, 3F, 2, 11, 2)
                .uv(34, 28).cuboid(-3F, -14F, -6F, 6, 5, 6)
                .uv(64, 17).cuboid(-2F, -14F, -12F, 4, 3, 6)
                .uv(120, 25).cuboid(1F, -16F, -2F, 2, 2, 1),
                ModelTransform.of(0F, 6F, -9F, 0.8F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(86, 29).cuboid(-2F, 0F, -7F, 4, 1, 7),
                ModelTransform.of(0F, -11F, -5F, 0.35F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(84, 0).cuboid(-2F, 0F, -2F, 4, 11, 4),
                ModelTransform.pivot(-3F, 13F, 9F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(116, 0).cuboid(-1F, 0F, -1F, 2, 11, 2),
                ModelTransform.pivot(3F, 13F, 9F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(84, 0).cuboid(-2F, 0F, -2F, 4, 11, 4),
                ModelTransform.pivot(-3F, 13F, -7F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(84, 0).cuboid(-2F, 0F, -2F, 4, 11, 4),
                ModelTransform.pivot(3F, 13F, -7F));
        body.addChild("tail", ModelPartBuilder.create()
                .uv(100, 0).cuboid(-1F, 0F, 0F, 2, 12, 2)
                .uv(120, 13).cuboid(-1.5F, 6F, 1F, 3, 8, 1),
                ModelTransform.of(0F, 4F, 12F, 0.45F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    private static TexturedModelData hound() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-3F, 9F, -3F, 6, 4, 10)
                .uv(32, 0).cuboid(-4F, 8F, -8F, 8, 8, 5)
                .uv(0, 23).cuboid(-3F, 13F, 4F, 6, 3, 3)
                .uv(0, 14).cuboid(-2F, 13F, -3F, 4, 2, 7)
                .uv(22, 14).cuboid(-3F, 13F, -2F, 1, 3, 1)
                .uv(22, 14).cuboid(-3F, 13F, 0.5F, 1, 3, 1)
                .uv(22, 14).cuboid(2F, 13F, -2F, 1, 3, 1)
                .uv(22, 14).cuboid(2F, 13F, 0.5F, 1, 3, 1)
                .uv(22, 14).cuboid(-3F, 13F, 3F, 1, 2, 1)
                .uv(22, 14).cuboid(2F, 13F, 3F, 1, 2, 1)
                .uv(22, 18).cuboid(-1F, 8F, -1F, 2, 1, 2)
                .uv(22, 18).cuboid(-1F, 8F, 3F, 2, 1, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create()
                .uv(32, 13).cuboid(-3F, -4F, -4F, 6, 6, 4)
                .uv(18, 23).cuboid(-2F, -1F, -8F, 4, 2, 4)
                .uv(26, 14).cuboid(1F, -6F, -2F, 2, 2, 1)
                .uv(22, 21).cuboid(-3F, -5F, -2F, 2, 1, 1),
                ModelTransform.of(0F, 11F, -8F, 0.3F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(34, 23).cuboid(-2F, 0F, -4F, 4, 1, 4),
                ModelTransform.of(0F, 1F, -4F, 0.5F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(52, 13).cuboid(-1F, 0F, -1F, 2, 8, 2),
                ModelTransform.pivot(-2F, 16F, 5F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(52, 13).cuboid(-1F, 0F, -1F, 2, 8, 2),
                ModelTransform.pivot(2F, 16F, 5F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(52, 13).cuboid(-1F, 0F, -1F, 2, 8, 2),
                ModelTransform.pivot(-2.5F, 16F, -6F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(58, 0).cuboid(-0.5F, 0F, -0.5F, 1, 8, 1),
                ModelTransform.pivot(2.5F, 16F, -6F));
        body.addChild("tail", ModelPartBuilder.create()
                .uv(60, 9).cuboid(-0.5F, 0F, 0F, 1, 8, 1),
                ModelTransform.of(0F, 10F, 7F, 1F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }
}
