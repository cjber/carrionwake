package dev.carrionwake;

import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/**
 * The risen body of each {@link FeralSkin}: its family's hand-built cuboids, plus the parts that make its species
 * recognisable (a goat's horns, a fox's brush, mushrooms on a mooshroom), laid out on that skin's texture. Every
 * body has a {@code frame} at ground level, a {@code body} holding the head, its {@code jaw} and the legs, and
 * optionally a tail and wings, which {@link FeralModel} animates by name.
 */
final class FeralModels {
    private FeralModels() {
    }

    static LayerDefinition of(FeralSkin skin) {
        return switch (skin.family()) {
            case COW -> cow(skin);
            case PIG -> pig(skin);
            case SHEEP -> sheep(skin);
            case FOWL -> fowl(skin);
            case HORSE -> horse(skin);
            case HOUND -> hound(skin);
            case BEAR -> bear();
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

    private static LayerDefinition cow(FeralSkin skin) {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        CubeListBuilder bodyCubes = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6F, 4F, -8F, 12, 6, 18)
                .texOffs(34, 50).addBox(-6F, 10F, -8F, 12, 4, 3)
                .texOffs(0, 50).addBox(-6F, 10F, 5F, 12, 4, 5)
                .texOffs(16, 24).addBox(-4.5F, 10F, -5F, 9, 3, 10)
                .texOffs(60, 9).addBox(-6F, 10F, -4F, 1, 4, 1)
                .texOffs(60, 9).addBox(-6F, 10F, -1.5F, 1, 4, 1)
                .texOffs(60, 9).addBox(-6F, 10F, 1F, 1, 4, 1)
                .texOffs(60, 9).addBox(-6F, 10F, 3.5F, 1, 4, 1)
                .texOffs(60, 9).addBox(5F, 10F, -4F, 1, 4, 1)
                .texOffs(12, 38).addBox(5F, 10F, -1.5F, 1, 2, 1)
                .texOffs(60, 9).addBox(5F, 10F, 1F, 1, 4, 1)
                .texOffs(60, 9).addBox(5F, 10F, 3.5F, 1, 4, 1)
                .texOffs(44, 43).addBox(-1F, 3F, -6F, 2, 1, 2)
                .texOffs(44, 43).addBox(-1F, 3F, -1F, 2, 1, 2)
                .texOffs(44, 43).addBox(-1F, 3F, 4F, 2, 1, 2);
        if (is(skin, FeralSkin.MOOSHROOM)) {
            bodyCubes
                    .texOffs(60, 14).addBox(-3.5F, 1F, -4.5F, 1, 3, 1)
                    .texOffs(0, 38).addBox(-4.5F, 0F, -5.5F, 3, 1, 3)
                    .texOffs(60, 14).addBox(2F, 1F, 0.5F, 1, 3, 1)
                    .texOffs(0, 42).addBox(1F, 0F, -0.5F, 3, 1, 3)
                    .texOffs(60, 14).addBox(-2.5F, 1F, 5.5F, 1, 3, 1)
                    .texOffs(0, 38).addBox(-3.5F, 0F, 4.5F, 3, 1, 3);
        }
        PartDefinition body = frame.addOrReplaceChild("body", bodyCubes,
                PartPose.offset(0F, -24F, 0F));
        CubeListBuilder headCubes = CubeListBuilder.create()
                .texOffs(16, 37).addBox(-4F, -5F, -6F, 8, 7, 6)
                .texOffs(44, 37).addBox(-3F, -2F, -9F, 6, 3, 3)
                .texOffs(60, 18).addBox(4F, -6F, -4F, 1, 3, 1)
                .texOffs(60, 22).addBox(-5F, -5F, -4F, 1, 1, 1);
        if (is(skin, FeralSkin.MOOSHROOM)) {
            headCubes
                    .texOffs(60, 14).addBox(-0.5F, -8F, -3.5F, 1, 3, 1)
                    .texOffs(0, 38).addBox(-1.5F, -9F, -4.5F, 3, 1, 3);
        }
        PartDefinition head = body.addOrReplaceChild("head", headCubes,
                PartPose.offsetAndRotation(0F, 8F, -8F, 0.45F, 0F, 0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(34, 57).addBox(-3F, 0F, -5F, 6, 2, 5),
                PartPose.offsetAndRotation(0F, 2F, -4F, 0.55F, 0F, 0F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-2F, 0F, -2F, 4, 10, 4),
                PartPose.offset(-4F, 14F, 7F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-2F, 0F, -2F, 4, 10, 4),
                PartPose.offset(4F, 14F, 7F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-2F, 0F, -2F, 4, 10, 4),
                PartPose.offset(-4F, 14F, -6F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(54, 24).addBox(-1F, 0F, -1F, 2, 10, 2),
                PartPose.offset(4F, 14F, -6F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-0.5F, 0F, 0F, 1, 8, 1),
                PartPose.offsetAndRotation(0F, 5F, 10F, 0.35F, 0F, 0F));
        return LayerDefinition.create(data, 64, 64);
    }

    private static LayerDefinition pig(FeralSkin skin) {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        CubeListBuilder bodyCubes = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5F, 8F, -7F, 10, 8, 15)
                .texOffs(0, 37).addBox(-3F, 16F, -3F, 6, 2, 7);
        if (!is(skin, FeralSkin.HOGLIN)) {
            bodyCubes
                    .texOffs(50, 16).addBox(-1F, 7F, -4F, 2, 1, 2)
                    .texOffs(50, 16).addBox(-1F, 7F, 1F, 2, 1, 2);
        }
        if (is(skin, FeralSkin.HOGLIN)) {
            bodyCubes
                    .texOffs(30, 23).addBox(-1.5F, 4F, -7F, 3, 4, 9);
        }
        PartDefinition body = frame.addOrReplaceChild("body", bodyCubes,
                PartPose.offset(0F, -24F, 0F));
        CubeListBuilder headCubes = CubeListBuilder.create()
                .texOffs(0, 23).addBox(-4F, -4F, -7F, 8, 7, 7)
                .texOffs(50, 7).addBox(-2.5F, -1F, -9F, 5, 3, 2)
                .texOffs(58, 12).addBox(3F, -5F, -3F, 2, 2, 1);
        if (is(skin, FeralSkin.HOGLIN)) {
            headCubes
                    .texOffs(50, 12).addBox(-3.5F, -3F, -8F, 1, 3, 1)
                    .texOffs(50, 12).addBox(2.5F, -3F, -8F, 1, 3, 1)
                    .texOffs(50, 0).addBox(-1F, -6F, -6F, 2, 2, 5);
        }
        PartDefinition head = body.addOrReplaceChild("head", headCubes,
                PartPose.offsetAndRotation(0F, 12F, -7F, 0.3F, 0F, 0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-3F, 0F, -5F, 6, 1, 5),
                PartPose.offsetAndRotation(0F, 3F, -3F, 0.45F, 0F, 0F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(30, 36).addBox(-2F, 0F, -2F, 4, 8, 4),
                PartPose.offset(-3F, 16F, 5F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(30, 36).addBox(-2F, 0F, -2F, 4, 8, 4),
                PartPose.offset(3F, 16F, 5F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(30, 36).addBox(-2F, 0F, -2F, 4, 8, 4),
                PartPose.offset(-3F, 16F, -5F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(30, 36).addBox(-2F, 0F, -2F, 4, 8, 4),
                PartPose.offset(3F, 16F, -5F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(54, 12).addBox(-0.5F, 0F, 0F, 1, 3, 1),
                PartPose.offsetAndRotation(0F, 9F, 8F, 0.9F, 0F, 0F));
        return LayerDefinition.create(data, 64, 64);
    }

    private static LayerDefinition sheep(FeralSkin skin) {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        CubeListBuilder bodyCubes = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, 6F, -8F, 8, 7, 16)
                .texOffs(42, 32).addBox(-1F, 5F, -1F, 2, 1, 2);
        if (!is(skin, FeralSkin.GOAT)) {
            bodyCubes
                    .texOffs(26, 37).addBox(-5F, 4.5F, -7F, 10, 3, 5)
                    .texOffs(26, 45).addBox(0F, 5F, 0F, 5, 2, 4)
                    .texOffs(48, 14).addBox(-5F, 5F, 4F, 4, 5, 4);
        }
        if (is(skin, FeralSkin.SHEEP)) {
            bodyCubes
                    .texOffs(42, 23).addBox(-4.5F, 10F, -4F, 3, 4, 5);
        }
        if (is(skin, FeralSkin.GOAT)) {
            bodyCubes
                    .texOffs(0, 23).addBox(-4.5F, 12F, -7F, 9, 2, 12);
        }
        PartDefinition body = frame.addOrReplaceChild("body", bodyCubes,
                PartPose.offset(0F, -24F, 0F));
        CubeListBuilder headCubes = CubeListBuilder.create()
                .texOffs(0, 37).addBox(-3F, -4F, -7F, 6, 6, 7)
                .texOffs(58, 27).addBox(3F, -3F, -2F, 2, 1, 1);
        if (is(skin, FeralSkin.GOAT)) {
            headCubes
                    .texOffs(58, 29).addBox(-5F, -3F, -2F, 2, 1, 1);
        }
        PartDefinition head = body.addOrReplaceChild("head", headCubes,
                PartPose.offsetAndRotation(0F, 8F, -8F, 0.55F, 0F, 0F));
        if (is(skin, FeralSkin.GOAT)) {
            head.addOrReplaceChild("horns", CubeListBuilder.create()
                    .texOffs(60, 0).addBox(-2.5F, -5F, -0.5F, 1, 5, 1)
                    .texOffs(60, 0).addBox(1.5F, -5F, -0.5F, 1, 5, 1),
                    PartPose.offsetAndRotation(0F, -4F, -2.5F, -0.75F, 0F, 0F));
        }
        CubeListBuilder jawCubes = CubeListBuilder.create()
                .texOffs(44, 45).addBox(-2F, 0F, -5F, 4, 1, 5);
        if (is(skin, FeralSkin.GOAT)) {
            jawCubes
                    .texOffs(58, 23).addBox(-1F, 1F, -5F, 2, 3, 1);
        }
        head.addOrReplaceChild("jaw", jawCubes,
                PartPose.offsetAndRotation(0F, 2F, -2F, 0.4F, 0F, 0F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5F, 0F, -1.5F, 3, 11, 3),
                PartPose.offset(-2.5F, 13F, 6F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5F, 0F, -1.5F, 3, 11, 3),
                PartPose.offset(2.5F, 13F, 6F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5F, 0F, -1.5F, 3, 11, 3),
                PartPose.offset(-2.5F, 13F, -6F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5F, 0F, -1.5F, 3, 11, 3),
                PartPose.offset(2.5F, 13F, -6F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(60, 6).addBox(-0.5F, 0F, 0F, 1, 4, 1),
                PartPose.offsetAndRotation(0F, 7F, 8F, 0.5F, 0F, 0F));
        return LayerDefinition.create(data, 64, 64);
    }

    private static LayerDefinition fowl(FeralSkin skin) {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        CubeListBuilder bodyCubes = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, 12F, -3F, 6, 6, 8);
        if (!is(skin, FeralSkin.PARROT)) {
            bodyCubes
                    .texOffs(28, 10).addBox(-1F, 11F, 5F, 2, 3, 2);
        }
        if (is(skin, FeralSkin.PARROT)) {
            bodyCubes
                    .texOffs(0, 14).addBox(-1.5F, 13F, 5F, 3, 1, 5);
        }
        PartDefinition body = frame.addOrReplaceChild("body", bodyCubes,
                PartPose.offset(0F, -24F, 0F));
        CubeListBuilder headCubes = CubeListBuilder.create()
                .texOffs(42, 0).addBox(-2F, -6F, -3F, 4, 6, 3)
                .texOffs(28, 15).addBox(-2F, -4F, -5F, 4, 1, 2);
        if (!is(skin, FeralSkin.PARROT)) {
            headCubes
                    .texOffs(56, 12).addBox(-1F, -8F, -2F, 2, 2, 2);
        }
        if (is(skin, FeralSkin.PARROT)) {
            headCubes
                    .texOffs(56, 0).addBox(-0.5F, -9F, -1F, 1, 3, 3);
        }
        PartDefinition head = body.addOrReplaceChild("head", headCubes,
                PartPose.offsetAndRotation(0F, 13F, -3F, 0.7F, 0F, 0F));
        CubeListBuilder jawCubes = CubeListBuilder.create()
                .texOffs(40, 16).addBox(-1.5F, 0F, -2F, 3, 1, 2);
        if (is(skin, FeralSkin.CHICKEN)) {
            jawCubes
                    .texOffs(36, 10).addBox(-1F, 1F, -2F, 2, 2, 1);
        }
        head.addOrReplaceChild("jaw", jawCubes,
                PartPose.offsetAndRotation(0F, -3F, -3F, 0.5F, 0F, 0F));
        body.addOrReplaceChild("wing0", CubeListBuilder.create()
                .texOffs(42, 9).addBox(-1F, 0F, -3F, 1, 1, 6)
                .texOffs(60, 6).addBox(-1F, 1F, -2F, 1, 3, 1)
                .texOffs(60, 6).addBox(-1F, 1F, 0F, 1, 3, 1)
                .texOffs(50, 16).addBox(-1F, 1F, 2F, 1, 2, 1),
                PartPose.offset(-3F, 13F, 0F));
        body.addOrReplaceChild("wing1", CubeListBuilder.create()
                .texOffs(28, 0).addBox(0F, 0F, -3F, 1, 4, 6),
                PartPose.offset(3F, 13F, 0F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(56, 6).addBox(-0.5F, 0F, -0.5F, 1, 5, 1)
                .texOffs(16, 14).addBox(-1.5F, 5F, -2.5F, 3, 1, 3),
                PartPose.offset(-1.5F, 18F, 1F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(56, 6).addBox(-0.5F, 0F, -0.5F, 1, 5, 1)
                .texOffs(16, 14).addBox(-1.5F, 5F, -2.5F, 3, 1, 3),
                PartPose.offset(1.5F, 18F, 1F));
        return LayerDefinition.create(data, 64, 64);
    }

    private static LayerDefinition horse(FeralSkin skin) {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        CubeListBuilder bodyCubes = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5F, 3F, -10F, 10, 6, 22)
                .texOffs(88, 29).addBox(-5F, 9F, -10F, 10, 4, 4)
                .texOffs(30, 28).addBox(-5F, 9F, 5F, 10, 4, 7)
                .texOffs(84, 15).addBox(-3.5F, 9F, -6F, 7, 3, 11)
                .texOffs(124, 0).addBox(-5F, 9F, -5F, 1, 4, 1)
                .texOffs(124, 0).addBox(-5F, 9F, -2F, 1, 4, 1)
                .texOffs(124, 0).addBox(-5F, 9F, 1F, 1, 4, 1)
                .texOffs(124, 0).addBox(4F, 9F, -5F, 1, 4, 1)
                .texOffs(124, 9).addBox(4F, 9F, -2F, 1, 2, 1)
                .texOffs(124, 0).addBox(4F, 9F, 1F, 1, 4, 1)
                .texOffs(64, 26).addBox(-1F, 2F, -8F, 2, 1, 2)
                .texOffs(64, 26).addBox(-1F, 2F, -4F, 2, 1, 2)
                .texOffs(64, 26).addBox(-1F, 2F, 0F, 2, 1, 2)
                .texOffs(64, 26).addBox(-1F, 2F, 4F, 2, 1, 2)
                .texOffs(64, 26).addBox(-1F, 2F, 8F, 2, 1, 2);
        if (is(skin, FeralSkin.CAMEL)) {
            bodyCubes
                    .texOffs(0, 28).addBox(-3.5F, -2F, -5F, 7, 5, 8);
        }
        PartDefinition body = frame.addOrReplaceChild("body", bodyCubes,
                PartPose.offset(0F, -24F, 0F));
        CubeListBuilder headCubes = CubeListBuilder.create()
                .texOffs(64, 0).addBox(-2F, -10F, -3F, 4, 11, 6)
                .texOffs(64, 29).addBox(-3F, -14F, -6F, 6, 5, 6)
                .texOffs(64, 17).addBox(-2F, -14F, -12F, 4, 3, 6);
        if (!is(skin, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA, FeralSkin.CAMEL)) {
            headCubes
                    .texOffs(108, 0).addBox(-1F, -11F, 3F, 2, 11, 2);
        }
        if (!is(skin, FeralSkin.DONKEY, FeralSkin.MULE, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA)) {
            headCubes
                    .texOffs(72, 26).addBox(1F, -16F, -2F, 2, 2, 1);
        }
        if (is(skin, FeralSkin.DONKEY, FeralSkin.MULE)) {
            headCubes
                    .texOffs(120, 22).addBox(-2.5F, -19F, -2F, 2, 5, 1)
                    .texOffs(120, 22).addBox(0.5F, -19F, -2F, 2, 5, 1);
        }
        if (is(skin, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA)) {
            headCubes
                    .texOffs(124, 5).addBox(-2.5F, -17F, -2F, 1, 3, 1)
                    .texOffs(124, 5).addBox(1.5F, -17F, -2F, 1, 3, 1);
        }
        PartDefinition head = body.addOrReplaceChild("head", headCubes,
                PartPose.offsetAndRotation(0F, 6F, -9F, 0.8F, 0F, 0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(88, 37).addBox(-2F, 0F, -7F, 4, 1, 7),
                PartPose.offsetAndRotation(0F, -11F, -5F, 0.35F, 0F, 0F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2F, 0F, -2F, 4, 11, 4),
                PartPose.offset(-3F, 13F, 9F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(116, 0).addBox(-1F, 0F, -1F, 2, 11, 2),
                PartPose.offset(3F, 13F, 9F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2F, 0F, -2F, 4, 11, 4),
                PartPose.offset(-3F, 13F, -7F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2F, 0F, -2F, 4, 11, 4),
                PartPose.offset(3F, 13F, -7F));
        CubeListBuilder tailCubes = CubeListBuilder.create()
                .texOffs(100, 0).addBox(-1F, 0F, 0F, 2, 12, 2);
        if (!is(skin, FeralSkin.LLAMA, FeralSkin.TRADER_LLAMA, FeralSkin.CAMEL)) {
            tailCubes
                    .texOffs(120, 13).addBox(-1.5F, 6F, 1F, 3, 8, 1);
        }
        body.addOrReplaceChild("tail", tailCubes,
                PartPose.offsetAndRotation(0F, 4F, 12F, 0.45F, 0F, 0F));
        return LayerDefinition.create(data, 128, 64);
    }

    private static LayerDefinition hound(FeralSkin skin) {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition body = frame.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, 9F, -3F, 6, 4, 10)
                .texOffs(32, 0).addBox(-4F, 8F, -8F, 8, 8, 5)
                .texOffs(44, 23).addBox(-3F, 13F, 4F, 6, 3, 3)
                .texOffs(8, 14).addBox(-2F, 13F, -3F, 4, 2, 7)
                .texOffs(38, 24).addBox(-3F, 13F, -2F, 1, 3, 1)
                .texOffs(38, 24).addBox(-3F, 13F, 0.5F, 1, 3, 1)
                .texOffs(38, 24).addBox(2F, 13F, -2F, 1, 3, 1)
                .texOffs(38, 24).addBox(2F, 13F, 0.5F, 1, 3, 1)
                .texOffs(60, 29).addBox(-3F, 13F, 3F, 1, 2, 1)
                .texOffs(60, 29).addBox(2F, 13F, 3F, 1, 2, 1)
                .texOffs(0, 28).addBox(-1F, 8F, -1F, 2, 1, 2)
                .texOffs(0, 28).addBox(-1F, 8F, 3F, 2, 1, 2),
                PartPose.offset(0F, -24F, 0F));
        CubeListBuilder headCubes = CubeListBuilder.create()
                .texOffs(44, 13).addBox(-3F, -4F, -4F, 6, 6, 4);
        if (!is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            headCubes
                    .texOffs(22, 24).addBox(-2F, -1F, -8F, 4, 2, 4);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            headCubes
                    .texOffs(50, 29).addBox(-1.5F, -1F, -6F, 3, 2, 2);
        }
        if (!is(skin, FeralSkin.FOX, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            headCubes
                    .texOffs(58, 10).addBox(1F, -6F, -2F, 2, 2, 1)
                    .texOffs(10, 32).addBox(-3F, -5F, -2F, 2, 1, 1);
        }
        if (is(skin, FeralSkin.FOX)) {
            headCubes
                    .texOffs(0, 24).addBox(-3F, -7F, -2F, 2, 3, 1)
                    .texOffs(0, 24).addBox(1F, -7F, -2F, 2, 3, 1);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT)) {
            headCubes
                    .texOffs(32, 30).addBox(-3F, -6F, -2F, 2, 2, 1)
                    .texOffs(32, 30).addBox(1F, -6F, -2F, 2, 2, 1);
        }
        if (is(skin, FeralSkin.RABBIT)) {
            headCubes
                    .texOffs(16, 23).addBox(-2.5F, -10F, -1.5F, 2, 6, 1)
                    .texOffs(16, 23).addBox(0.5F, -10F, -1.5F, 2, 6, 1);
        }
        PartDefinition head = body.addOrReplaceChild("head", headCubes,
                PartPose.offsetAndRotation(0F, 11F, -8F, 0.3F, 0F, 0F));
        CubeListBuilder jawCubes = CubeListBuilder.create();
        if (!is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            jawCubes
                    .texOffs(16, 30).addBox(-2F, 0F, -4F, 4, 1, 4);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT, FeralSkin.RABBIT)) {
            jawCubes
                    .texOffs(0, 32).addBox(-1.5F, 0F, -2F, 3, 1, 2);
        }
        head.addOrReplaceChild("jaw", jawCubes,
                PartPose.offsetAndRotation(0F, 1F, -4F, 0.5F, 0F, 0F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-1F, 0F, -1F, 2, 8, 2),
                PartPose.offset(-2F, 16F, 5F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-1F, 0F, -1F, 2, 8, 2),
                PartPose.offset(2F, 16F, 5F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-1F, 0F, -1F, 2, 8, 2),
                PartPose.offset(-2.5F, 16F, -6F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(8, 23).addBox(-0.5F, 0F, -0.5F, 1, 8, 1),
                PartPose.offset(2.5F, 16F, -6F));
        CubeListBuilder tailCubes = CubeListBuilder.create();
        if (!is(skin, FeralSkin.FOX, FeralSkin.RABBIT, FeralSkin.CAT, FeralSkin.OCELOT)) {
            tailCubes
                    .texOffs(12, 23).addBox(-0.5F, 0F, 0F, 1, 8, 1);
        }
        if (is(skin, FeralSkin.FOX)) {
            tailCubes
                    .texOffs(32, 13).addBox(-1.5F, 0F, -1F, 3, 8, 3);
        }
        if (is(skin, FeralSkin.CAT, FeralSkin.OCELOT)) {
            tailCubes
                    .texOffs(58, 0).addBox(-0.5F, 0F, 0F, 1, 9, 1);
        }
        if (is(skin, FeralSkin.RABBIT)) {
            tailCubes
                    .texOffs(38, 29).addBox(-1.5F, -1F, -1F, 3, 3, 3);
        }
        body.addOrReplaceChild("tail", tailCubes,
                PartPose.offsetAndRotation(0F, 10F, 7F, 1F, 0F, 0F));
        return LayerDefinition.create(data, 64, 64);
    }

    private static LayerDefinition bear() {
        MeshDefinition data = new MeshDefinition();
        PartDefinition root = data.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition body = frame.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6F, 6F, -9F, 12, 9, 19)
                .texOffs(28, 40).addBox(-5F, 4F, -9F, 10, 2, 8)
                .texOffs(32, 50).addBox(-4F, 15F, 1F, 8, 1, 8)
                .texOffs(0, 50).addBox(-4F, 15F, -7F, 8, 2, 8)
                .texOffs(60, 28).addBox(-5F, 15F, -6F, 1, 3, 1)
                .texOffs(60, 28).addBox(-5F, 15F, -3.5F, 1, 3, 1)
                .texOffs(60, 32).addBox(-5F, 15F, -1F, 1, 2, 1)
                .texOffs(60, 28).addBox(4F, 15F, -6F, 1, 3, 1)
                .texOffs(60, 28).addBox(4F, 15F, -3.5F, 1, 3, 1)
                .texOffs(52, 32).addBox(-1F, 5F, 0F, 2, 1, 2)
                .texOffs(52, 32).addBox(-1F, 5F, 4F, 2, 1, 2),
                PartPose.offset(0F, -24F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-4F, -4F, -6F, 8, 7, 6)
                .texOffs(0, 41).addBox(-2.5F, -1F, -9F, 5, 3, 3)
                .texOffs(52, 35).addBox(-4.5F, -6F, -3F, 2, 2, 1)
                .texOffs(52, 35).addBox(2.5F, -6F, -3F, 2, 2, 1),
                PartPose.offsetAndRotation(0F, 9F, -9F, 0.25F, 0F, 0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(32, 59).addBox(-2F, 0F, -4F, 4, 1, 4),
                PartPose.offsetAndRotation(0F, 2F, -6F, 0.5F, 0F, 0F));
        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(28, 28).addBox(-2F, 0F, -2F, 4, 8, 4),
                PartPose.offset(-3.5F, 16F, 7F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(28, 28).addBox(-2F, 0F, -2F, 4, 8, 4),
                PartPose.offset(3.5F, 16F, 7F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(44, 28).addBox(-1F, 0F, -1F, 2, 8, 2),
                PartPose.offset(-3.5F, 16F, -6F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(28, 28).addBox(-2F, 0F, -2F, 4, 8, 4),
                PartPose.offset(3.5F, 16F, -6F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(52, 28).addBox(-1F, 0F, 0F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 8F, 10F, 0.6F, 0F, 0F));
        return LayerDefinition.create(data, 64, 64);
    }
}
