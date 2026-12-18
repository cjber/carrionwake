package dev.carrionwake;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/**
 * Draws a feral as the animal it rose from: the vanilla model of its species with a decayed skin from
 * {@code carrionwake:textures/entity/feral/}, named after the vanilla texture it replaces, and a glowing
 * eyes pass from the matching {@code _eyes} texture. A species with no decayed skin, or drawn by a renderer
 * other than a {@link LivingEntityRenderer}, keeps its vanilla look.
 */
final class FeralRenderer extends EntityRenderer<FeralEntity> {
    private static final VertexConsumer DISCARD = new DiscardingConsumer();
    /** Per renderer instance: the game builds new renderers on every resource reload, so a pack change shows. */
    private final Map<Identifier, Optional<Identifier>> skins = new HashMap<>();

    FeralRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(FeralEntity feral, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        LivingEntity animal = feral.appearance();
        if (animal != null) {
            pose(feral, animal);
            shadowRadius = animal.getWidth() * 0.7F;
            EntityRenderer<? super LivingEntity> renderer = dispatcher.getRenderer(animal);
            Identifier vanilla = renderer.getTexture(animal);
            Optional<Identifier> skin = skin(vanilla);
            if (skin.isPresent() && renderer instanceof LivingEntityRenderer<?, ?> living) {
                RenderLayer base = living.getModel().getLayer(vanilla);
                RenderLayer decayed = living.getModel().getLayer(skin.get());
                renderer.render(animal, yaw, tickDelta, matrices,
                        layer -> vertices.getBuffer(layer == base ? decayed : layer), light);
                RenderLayer eyes = RenderLayer.getEyes(eyes(skin.get()));
                renderer.render(animal, yaw, tickDelta, matrices,
                        layer -> layer == base ? vertices.getBuffer(eyes) : DISCARD, light);
            } else {
                renderer.render(animal, yaw, tickDelta, matrices, vertices, light);
            }
        }
        super.render(feral, yaw, tickDelta, matrices, vertices, light);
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
        LivingEntity animal = feral.appearance();
        if (animal == null) {
            return MissingSprite.getMissingSpriteId();
        }
        Identifier vanilla = dispatcher.getRenderer(animal).getTexture(animal);
        return skin(vanilla).orElse(vanilla);
    }

    /** Copies the feral's position, facing, animation clock and hurt state onto its animal body. */
    private static void pose(FeralEntity feral, LivingEntity animal) {
        animal.setPosition(feral.getX(), feral.getY(), feral.getZ());
        animal.prevX = feral.prevX;
        animal.prevY = feral.prevY;
        animal.prevZ = feral.prevZ;
        animal.bodyYaw = feral.bodyYaw;
        animal.prevBodyYaw = feral.prevBodyYaw;
        animal.headYaw = feral.headYaw;
        animal.prevHeadYaw = feral.prevHeadYaw;
        animal.setYaw(feral.getYaw());
        animal.prevYaw = feral.prevYaw;
        animal.setPitch(feral.getPitch());
        animal.prevPitch = feral.prevPitch;
        animal.age = feral.age;
        animal.hurtTime = feral.hurtTime;
        animal.deathTime = feral.deathTime;
        animal.setOnGround(feral.isOnGround());
    }

    /** The decayed skin for a vanilla entity texture, or empty when the mod has none for it. */
    private Optional<Identifier> skin(Identifier vanilla) {
        return skins.computeIfAbsent(vanilla, id -> {
            String path = id.getPath().replaceFirst("^textures/entity/", "textures/entity/feral/");
            Identifier skin = new Identifier(Carrionwake.MOD_ID, path);
            return MinecraftClient.getInstance().getResourceManager().getResource(skin).map(resource -> skin);
        });
    }

    private static Identifier eyes(Identifier skin) {
        return new Identifier(skin.getNamespace(), skin.getPath().replace(".png", "_eyes.png"));
    }

    /** Swallows the vertices of every part but the base skin during the eyes pass. */
    private static final class DiscardingConsumer implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void next() {
        }

        @Override
        public void fixedColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unfixColor() {
        }
    }
}
