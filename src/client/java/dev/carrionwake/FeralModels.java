package dev.carrionwake;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/**
 * The risen body of each {@link FeralSkin}: its family's hand-built cuboids, plus the parts that make its species
 * recognisable (a goat's horns, a fox's brush, mushrooms on a mooshroom), laid out on that skin's texture. Every
 * body has a {@code frame} at ground level, a {@code body} holding the head, its {@code jaw} and the legs, and
 * optionally a tail and wings, which {@link FeralModel} animates by name.
 */
final class FeralModels {
    private FeralModels() {
    }

    static TexturedModelData of(FeralSkin skin) {
        return switch (skin.family()) {
            case COW -> cow(skin);
            case PIG -> pig(skin);
            case SHEEP -> sheep(skin);
            case FOWL -> fowl(skin);
            case HORSE -> horse(skin);
            case HOUND -> hound(skin);
            case BEAR -> bear(skin);
        };
    }

    private static boolean is(FeralSkin skin, FeralSkin... any) {
        for (FeralSkin one : any) {
            if (skin == one) {
                return true;
            }
        }
        return false;
    }

    private static TexturedModelData cow(FeralSkin skin) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartBuilder bodyCubes = ModelPartBuilder.create()
                .uv(0, 0).cuboid(-6F, 4F, -8F, 12, 6, 18)
                .uv(34, 50).cuboid(-6F, 10F, -8F, 12, 4, 3)
                .uv(0, 50).cuboid(-6F, 10F, 5F, 12, 4, 5)
                .uv(16, 24).cuboid(-4.5F, 10F, -5F, 9, 3, 10)
                .uv(60, 9).cuboid(-6F, 10F, -4F, 1, 4, 1)
                .uv(60, 9).cuboid(-6F, 10F, -1.5F, 1, 4, 1)
                .uv(60, 9).cuboid(-6F, 10F, 1F, 1, 4, 1)
                .uv(60, 9).cuboid(-6F, 10F, 3.5F, 1, 4, 1)
                .uv(60, 9).cuboid(5F, 10F, -4F, 1, 4, 1)
                .uv(12, 38).cuboid(5F, 10F, -1.5F, 1, 2, 1)
                .uv(60, 9).cuboid(5F, 10F, 1F, 1, 4, 1)
                .uv(60, 9).cuboid(5F, 10F, 3.5F, 1, 4, 1)
                .uv(44, 43).cuboid(-1F, 3F, -6F, 2, 1, 2)
                .uv(44, 43).cuboid(-1F, 3F, -1F, 2, 1, 2)
                .uv(44, 43).cuboid(-1F, 3F, 4F, 2, 1, 2);
        if (is(skin, FeralSkin.MOOSHROOM)) {
            bodyCubes
                    .uv(60, 14).cuboid(-3.5F, 1F, -4.5F, 1, 3, 1)
                    .uv(0, 38).cuboid(-4.5F, 0F, -5.5F, 3, 1, 3)
                    .uv(60, 14).cuboid(2F, 1F, 0.5F, 1, 3, 1)
                    .uv(0, 42).cuboid(1F, 0F, -0.5F, 3, 1, 3)
                    .uv(60, 14).cuboid(-2.5F, 1F, 5.5F, 1, 3, 1)
                    .uv(0, 38).cuboid(-3.5F, 0F, 4.5F, 3, 1, 3);
        }
        ModelPartData body = frame.addChild("body", bodyCubes,
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartBuilder headCubes = ModelPartBuilder.create()
                .uv(16, 37).cuboid(-4F, -5F, -6F, 8, 7, 6)
                .uv(44, 37).cuboid(-3F, -2F, -9F, 6, 3, 3)
                .uv(60, 18).cuboid(4F, -6F, -4F, 1, 3, 1)
                .uv(60, 22).cuboid(-5F, -5F, -4F, 1, 1, 1);
        if (is(skin, FeralSkin.MOOSHROOM)) {
            headCubes
                    .uv(60, 14).cuboid(-0.5F, -8F, -3.5F, 1, 3, 1)
                    .uv(0, 38).cuboid(-1.5F, -9F, -4.5F, 3, 1, 3);
        }
        ModelPartData head = body.addChild("head", headCubes,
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

    private static TexturedModelData pig(FeralSkin skin) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartBuilder bodyCubes = ModelPartBuilder.create()
                .uv(0, 0).cuboid(-5F, 8F, -7F, 10, 8, 15)
                .uv(0, 37).cuboid(-3F, 16F, -3F, 6, 2, 7);
        if (!is(skin, FeralSkin.HOGLIN)) {
            bodyCubes
                    .uv(50, 16).cuboid(-1F, 7F, -4F, 2, 1, 2)
                    .uv(50, 16).cuboid(-1F, 7F, 1F, 2, 1, 2);
        }
        if (is(skin, FeralSkin.HOGLIN)) {
            bodyCubes
                    .uv(30, 23).cuboid(-1.5F, 4F, -7F, 3, 4, 9);
        }
        ModelPartData body = frame.addChild("body", bodyCubes,
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartBuilder headCubes = ModelPartBuilder.create()
                .uv(0, 23).cuboid(-4F, -4F, -7F, 8, 7, 7)
                .uv(50, 7).cuboid(-2.5F, -1F, -9F, 5, 3, 2)
                .uv(58, 12).cuboid(3F, -5F, -3F, 2, 2, 1);
        if (is(skin, FeralSkin.HOGLIN)) {
            headCubes
                    .uv(50, 12).cuboid(-3.5F, -3F, -8F, 1, 3, 1)
                    .uv(50, 12).cuboid(2.5F, -3F, -8F, 1, 3, 1)
                    .uv(50, 0).cuboid(-1F, -6F, -6F, 2, 2, 5);
        }
        ModelPartData head = body.addChild("head", headCubes,
                ModelTransform.of(0F, 12F, -7F, 0.3F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(0, 46).cuboid(-3F, 0F, -5F, 6, 1, 5),
                ModelTransform.of(0F, 3F, -3F, 0.45F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(30, 36).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(-3F, 16F, 5F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(30, 36).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(3F, 16F, 5F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(30, 36).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(-3F, 16F, -5F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(30, 36).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(3F, 16F, -5F));
        body.addChild("tail", ModelPartBuilder.create()
                .uv(54, 12).cuboid(-0.5F, 0F, 0F, 1, 3, 1),
                ModelTransform.of(0F, 9F, 8F, 0.9F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData sheep(FeralSkin skin) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartBuilder bodyCubes = ModelPartBuilder.create()
                .uv(0, 0).cuboid(-4F, 6F, -8F, 8, 7, 16)
                .uv(42, 32).cuboid(-1F, 5F, -1F, 2, 1, 2);
        if (!is(skin, FeralSkin.GOAT)) {
            bodyCubes
                    .uv(26, 37).cuboid(-5F, 4.5F, -7F, 10, 3, 5)
                    .uv(26, 45).cuboid(0F, 5F, 0F, 5, 2, 4)
                    .uv(48, 14).cuboid(-5F, 5F, 4F, 4, 5, 4);
        }
        if (is(skin, FeralSkin.SHEEP)) {
            bodyCubes
                    .uv(42, 23).cuboid(-4.5F, 10F, -4F, 3, 4, 5);
        }
        if (is(skin, FeralSkin.GOAT)) {
            bodyCubes
                    .uv(0, 23).cuboid(-4.5F, 12F, -7F, 9, 2, 12);
        }
        ModelPartData body = frame.addChild("body", bodyCubes,
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartBuilder headCubes = ModelPartBuilder.create()
                .uv(0, 37).cuboid(-3F, -4F, -7F, 6, 6, 7)
                .uv(58, 27).cuboid(3F, -3F, -2F, 2, 1, 1);
        if (is(skin, FeralSkin.GOAT)) {
            headCubes
                    .uv(58, 29).cuboid(-5F, -3F, -2F, 2, 1, 1);
        }
        ModelPartData head = body.addChild("head", headCubes,
                ModelTransform.of(0F, 8F, -8F, 0.55F, 0F, 0F));
        if (is(skin, FeralSkin.GOAT)) {
            head.addChild("horns", ModelPartBuilder.create()
                    .uv(60, 0).cuboid(-2.5F, -5F, -0.5F, 1, 5, 1)
                    .uv(60, 0).cuboid(1.5F, -5F, -0.5F, 1, 5, 1),
                    ModelTransform.of(0F, -4F, -2.5F, -0.75F, 0F, 0F));
        }
        ModelPartBuilder jawCubes = ModelPartBuilder.create()
                .uv(44, 45).cuboid(-2F, 0F, -5F, 4, 1, 5);
        if (is(skin, FeralSkin.GOAT)) {
            jawCubes
                    .uv(58, 23).cuboid(-1F, 1F, -5F, 2, 3, 1);
        }
        head.addChild("jaw", jawCubes,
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
                .uv(60, 6).cuboid(-0.5F, 0F, 0F, 1, 4, 1),
                ModelTransform.of(0F, 7F, 8F, 0.5F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData fowl(FeralSkin skin) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartBuilder bodyCubes = ModelPartBuilder.create()
                .uv(0, 0).cuboid(-3F, 12F, -3F, 6, 6, 8);
        if (!is(skin, FeralSkin.PARROT)) {
            bodyCubes
                    .uv(28, 10).cuboid(-1F, 11F, 5F, 2, 3, 2);
        }
        if (is(skin, FeralSkin.PARROT)) {
            bodyCubes
                    .uv(0, 14).cuboid(-1.5F, 13F, 5F, 3, 1, 5);
        }
        ModelPartData body = frame.addChild("body", bodyCubes,
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartBuilder headCubes = ModelPartBuilder.create()
                .uv(42, 0).cuboid(-2F, -6F, -3F, 4, 6, 3)
                .uv(28, 15).cuboid(-2F, -4F, -5F, 4, 1, 2);
        if (!is(skin, FeralSkin.PARROT)) {
            headCubes
                    .uv(56, 12).cuboid(-1F, -8F, -2F, 2, 2, 2);
        }
        if (is(skin, FeralSkin.PARROT)) {
            headCubes
                    .uv(56, 0).cuboid(-0.5F, -9F, -1F, 1, 3, 3);
        }
        ModelPartData head = body.addChild("head", headCubes,
                ModelTransform.of(0F, 13F, -3F, 0.7F, 0F, 0F));
        ModelPartBuilder jawCubes = ModelPartBuilder.create()
                .uv(40, 16).cuboid(-1.5F, 0F, -2F, 3, 1, 2);
        if (is(skin, FeralSkin.CHICKEN)) {
            jawCubes
                    .uv(36, 10).cuboid(-1F, 1F, -2F, 2, 2, 1);
        }
        head.addChild("jaw", jawCubes,
                ModelTransform.of(0F, -3F, -3F, 0.5F, 0F, 0F));
        body.addChild("wing0", ModelPartBuilder.create()
                .uv(42, 9).cuboid(-1F, 0F, -3F, 1, 1, 6)
                .uv(60, 6).cuboid(-1F, 1F, -2F, 1, 3, 1)
                .uv(60, 6).cuboid(-1F, 1F, 0F, 1, 3, 1)
                .uv(50, 16).cuboid(-1F, 1F, 2F, 1, 2, 1),
                ModelTransform.pivot(-3F, 13F, 0F));
        body.addChild("wing1", ModelPartBuilder.create()
                .uv(28, 0).cuboid(0F, 0F, -3F, 1, 4, 6),
                ModelTransform.pivot(3F, 13F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(56, 6).cuboid(-0.5F, 0F, -0.5F, 1, 5, 1)
                .uv(16, 14).cuboid(-1.5F, 5F, -2.5F, 3, 1, 3),
                ModelTransform.pivot(-1.5F, 18F, 1F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(56, 6).cuboid(-0.5F, 0F, -0.5F, 1, 5, 1)
                .uv(16, 14).cuboid(-1.5F, 5F, -2.5F, 3, 1, 3),
                ModelTransform.pivot(1.5F, 18F, 1F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData horse(FeralSkin skin) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartBuilder bodyCubes = ModelPartBuilder.create()
                .uv(0, 0).cuboid(-5F, 3F, -10F, 10, 6, 22)
                .uv(88, 29).cuboid(-5F, 9F, -10F, 10, 4, 4)
                .uv(30, 28).cuboid(-5F, 9F, 5F, 10, 4, 7)
                .uv(84, 15).cuboid(-3.5F, 9F, -6F, 7, 3, 11)
                .uv(124, 0).cuboid(-5F, 9F, -5F, 1, 4, 1)
                .uv(124, 0).cuboid(-5F, 9F, -2F, 1, 4, 1)
                .uv(124, 0).cuboid(-5F, 9F, 1F, 1, 4, 1)
                .uv(124, 0).cuboid(4F, 9F, -5F, 1, 4, 1)
                .uv(124, 9).cuboid(4F, 9F, -2F, 1, 2, 1)
                .uv(124, 0).cuboid(4F, 9F, 1F, 1, 4, 1)
                .uv(64, 26).cuboid(-1F, 2F, -8F, 2, 1, 2)
                .uv(64, 26).cuboid(-1F, 2F, -4F, 2, 1, 2)
                .uv(64, 26).cuboid(-1F, 2F, 0F, 2, 1, 2)
                .uv(64, 26).cuboid(-1F, 2F, 4F, 2, 1, 2)
                .uv(64, 26).cuboid(-1F, 2F, 8F, 2, 1, 2);
        if (is(skin, FeralSkin.CAMEL)) {
            bodyCubes
                    .uv(0, 28).cuboid(-3.5F, -2F, -5F, 7, 5, 8);
        }
        ModelPartData body = frame.addChild("body", bodyCubes,
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartBuilder headCubes = ModelPartBuilder.create()
                .uv(64, 0).cuboid(-2F, -10F, -3F, 4, 11, 6)
                .uv(64, 29).cuboid(-3F, -14F, -6F, 6, 5, 6)
                .uv(64, 17).cuboid(-2F, -14F, -12F, 4, 3, 6);
        if (!is(skin, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA, FeralSkin.CAMEL)) {
            headCubes
                    .uv(108, 0).cuboid(-1F, -11F, 3F, 2, 11, 2);
        }
        if (!is(skin, FeralSkin.DONKEY, FeralSkin.MULE, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA)) {
            headCubes
                    .uv(72, 26).cuboid(1F, -16F, -2F, 2, 2, 1);
        }
        if (is(skin, FeralSkin.DONKEY, FeralSkin.MULE)) {
            headCubes
                    .uv(120, 22).cuboid(-2.5F, -19F, -2F, 2, 5, 1)
                    .uv(120, 22).cuboid(0.5F, -19F, -2F, 2, 5, 1);
        }
        if (is(skin, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA)) {
            headCubes
                    .uv(124, 5).cuboid(-2.5F, -17F, -2F, 1, 3, 1)
                    .uv(124, 5).cuboid(1.5F, -17F, -2F, 1, 3, 1);
        }
        ModelPartData head = body.addChild("head", headCubes,
                ModelTransform.of(0F, 6F, -9F, 0.8F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(88, 37).cuboid(-2F, 0F, -7F, 4, 1, 7),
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
        ModelPartBuilder tailCubes = ModelPartBuilder.create()
                .uv(100, 0).cuboid(-1F, 0F, 0F, 2, 12, 2);
        if (!is(skin, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA, FeralSkin.CAMEL)) {
            tailCubes
                    .uv(120, 13).cuboid(-1.5F, 6F, 1F, 3, 8, 1);
        }
        body.addChild("tail", tailCubes,
                ModelTransform.of(0F, 4F, 12F, 0.45F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    private static TexturedModelData hound(FeralSkin skin) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-3F, 9F, -3F, 6, 4, 10)
                .uv(32, 0).cuboid(-4F, 8F, -8F, 8, 8, 5)
                .uv(44, 23).cuboid(-3F, 13F, 4F, 6, 3, 3)
                .uv(8, 14).cuboid(-2F, 13F, -3F, 4, 2, 7)
                .uv(38, 24).cuboid(-3F, 13F, -2F, 1, 3, 1)
                .uv(38, 24).cuboid(-3F, 13F, 0.5F, 1, 3, 1)
                .uv(38, 24).cuboid(2F, 13F, -2F, 1, 3, 1)
                .uv(38, 24).cuboid(2F, 13F, 0.5F, 1, 3, 1)
                .uv(60, 29).cuboid(-3F, 13F, 3F, 1, 2, 1)
                .uv(60, 29).cuboid(2F, 13F, 3F, 1, 2, 1)
                .uv(0, 28).cuboid(-1F, 8F, -1F, 2, 1, 2)
                .uv(0, 28).cuboid(-1F, 8F, 3F, 2, 1, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartBuilder headCubes = ModelPartBuilder.create()
                .uv(44, 13).cuboid(-3F, -4F, -4F, 6, 6, 4);
        if (!is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            headCubes
                    .uv(22, 24).cuboid(-2F, -1F, -8F, 4, 2, 4);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            headCubes
                    .uv(50, 29).cuboid(-1.5F, -1F, -6F, 3, 2, 2);
        }
        if (!is(skin, FeralSkin.FOX, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            headCubes
                    .uv(58, 10).cuboid(1F, -6F, -2F, 2, 2, 1)
                    .uv(10, 32).cuboid(-3F, -5F, -2F, 2, 1, 1);
        }
        if (is(skin, FeralSkin.FOX)) {
            headCubes
                    .uv(0, 24).cuboid(-3F, -7F, -2F, 2, 3, 1)
                    .uv(0, 24).cuboid(1F, -7F, -2F, 2, 3, 1);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT)) {
            headCubes
                    .uv(32, 30).cuboid(-3F, -6F, -2F, 2, 2, 1)
                    .uv(32, 30).cuboid(1F, -6F, -2F, 2, 2, 1);
        }
        if (is(skin, FeralSkin.RABBIT)) {
            headCubes
                    .uv(16, 23).cuboid(-2.5F, -10F, -1.5F, 2, 6, 1)
                    .uv(16, 23).cuboid(0.5F, -10F, -1.5F, 2, 6, 1);
        }
        ModelPartData head = body.addChild("head", headCubes,
                ModelTransform.of(0F, 11F, -8F, 0.3F, 0F, 0F));
        ModelPartBuilder jawCubes = ModelPartBuilder.create();
        if (!is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            jawCubes
                    .uv(16, 30).cuboid(-2F, 0F, -4F, 4, 1, 4);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            jawCubes
                    .uv(0, 32).cuboid(-1.5F, 0F, -2F, 3, 1, 2);
        }
        head.addChild("jaw", jawCubes,
                ModelTransform.of(0F, 1F, -4F, 0.5F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(0, 14).cuboid(-1F, 0F, -1F, 2, 8, 2),
                ModelTransform.pivot(-2F, 16F, 5F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(0, 14).cuboid(-1F, 0F, -1F, 2, 8, 2),
                ModelTransform.pivot(2F, 16F, 5F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(0, 14).cuboid(-1F, 0F, -1F, 2, 8, 2),
                ModelTransform.pivot(-2.5F, 16F, -6F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(8, 23).cuboid(-0.5F, 0F, -0.5F, 1, 8, 1),
                ModelTransform.pivot(2.5F, 16F, -6F));
        ModelPartBuilder tailCubes = ModelPartBuilder.create();
        if (!is(skin, FeralSkin.FOX, FeralSkin.RABBIT, FeralSkin.CAT, FeralSkin.OCELOT)) {
            tailCubes
                    .uv(12, 23).cuboid(-0.5F, 0F, 0F, 1, 8, 1);
        }
        if (is(skin, FeralSkin.FOX)) {
            tailCubes
                    .uv(32, 13).cuboid(-1.5F, 0F, -1F, 3, 8, 3);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT)) {
            tailCubes
                    .uv(58, 0).cuboid(-0.5F, 0F, 0F, 1, 9, 1);
        }
        if (is(skin, FeralSkin.RABBIT)) {
            tailCubes
                    .uv(38, 29).cuboid(-1.5F, -1F, -1F, 3, 3, 3);
        }
        body.addChild("tail", tailCubes,
                ModelTransform.of(0F, 10F, 7F, 1F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData bear(FeralSkin skin) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData frame = root.addChild("frame", ModelPartBuilder.create(),
                ModelTransform.pivot(0F, 24F, 0F));
        ModelPartData body = frame.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-6F, 6F, -9F, 12, 9, 19)
                .uv(28, 40).cuboid(-5F, 4F, -9F, 10, 2, 8)
                .uv(32, 50).cuboid(-4F, 15F, 1F, 8, 1, 8)
                .uv(0, 50).cuboid(-4F, 15F, -7F, 8, 2, 8)
                .uv(60, 28).cuboid(-5F, 15F, -6F, 1, 3, 1)
                .uv(60, 28).cuboid(-5F, 15F, -3.5F, 1, 3, 1)
                .uv(60, 32).cuboid(-5F, 15F, -1F, 1, 2, 1)
                .uv(60, 28).cuboid(4F, 15F, -6F, 1, 3, 1)
                .uv(60, 28).cuboid(4F, 15F, -3.5F, 1, 3, 1)
                .uv(52, 32).cuboid(-1F, 5F, 0F, 2, 1, 2)
                .uv(52, 32).cuboid(-1F, 5F, 4F, 2, 1, 2),
                ModelTransform.pivot(0F, -24F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create()
                .uv(0, 28).cuboid(-4F, -4F, -6F, 8, 7, 6)
                .uv(0, 41).cuboid(-2.5F, -1F, -9F, 5, 3, 3)
                .uv(52, 35).cuboid(-4.5F, -6F, -3F, 2, 2, 1)
                .uv(52, 35).cuboid(2.5F, -6F, -3F, 2, 2, 1),
                ModelTransform.of(0F, 9F, -9F, 0.25F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(32, 59).cuboid(-2F, 0F, -4F, 4, 1, 4),
                ModelTransform.of(0F, 2F, -6F, 0.5F, 0F, 0F));
        body.addChild("leg0", ModelPartBuilder.create()
                .uv(28, 28).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(-3.5F, 16F, 7F));
        body.addChild("leg1", ModelPartBuilder.create()
                .uv(28, 28).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(3.5F, 16F, 7F));
        body.addChild("leg2", ModelPartBuilder.create()
                .uv(44, 28).cuboid(-1F, 0F, -1F, 2, 8, 2),
                ModelTransform.pivot(-3.5F, 16F, -6F));
        body.addChild("leg3", ModelPartBuilder.create()
                .uv(28, 28).cuboid(-2F, 0F, -2F, 4, 8, 4),
                ModelTransform.pivot(3.5F, 16F, -6F));
        body.addChild("tail", ModelPartBuilder.create()
                .uv(52, 28).cuboid(-1F, 0F, 0F, 2, 2, 2),
                ModelTransform.of(0F, 8F, 10F, 0.6F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }
}
