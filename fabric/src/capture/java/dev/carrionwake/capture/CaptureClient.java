package dev.carrionwake.capture;

import com.mojang.blaze3d.platform.NativeImage;
import dev.carrionwake.CorpseEntity;
import dev.carrionwake.FeralEntity;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scripted client capture mode used by scripts/capture.sh. It runs only when CARRIONWAKE_CAPTURE
 * is set and lives in the test-only capture source set, outside the published jar.
 *
 * <p>Each shot is staged by the function of the same name under data/carrionwake_capture in and around a
 * plains village of a fixed seed. This class waits for the scene, sets it off and takes the picture.
 */
public final class CaptureClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("carrionwake-capture");
    private static final String WORLD_DIRECTORY = "carrionwake-capture";
    private static final long WORLD_SEED = 20261217L;
    private static final String LEADER = "Feral Cow";
    /** How far the leader walks from where it rose before the picture is taken. */
    private static final double STRIDE = 4.4;
    /** How far the leader's body extends from its centre, head and swinging legs included. */
    private static final double LEADER_REACH = 1.3;
    private static final int WALK_FOV = 64;
    private static final int DEFAULT_FOV = 70;
    private static final double REACH = 3.0;
    /** How squarely a dropped item must face the camera, as the cosine of the angle off its face. */
    private static final double FACING = 0.97;
    /** How far a lying item turns each tick, in radians, as the item renderer spins it. */
    private static final double SPIN = 1.0 / 20.0;

    private enum Trigger {
        /** Photograph the scene as it settled. */
        NONE,
        /** Stop the world's ticks on a frame that shows a sculk soul, so the soul is in the picture. */
        SOUL,
        /** Wait for terrain before starting the short-lived scene. */
        PREY,
        COUNTDOWN,
        /** Right-click every corpse in reach as the player would. */
        HARVEST,
        /**
         * Run the shot's second function, named after it with _start, and photograph a set time later. Items spin
         * as they lie, so the function runs only once the dropped item nearest the camera will face it at that time.
         */
        START,
        /**
         * Wait for the leader to rise, send the risen at the villager, run the shot's _cue function and
         * photograph the leader once it has walked a set distance, all of it is in the picture and the whole
         * pack is on the ground.
         */
        WALK
    }

    private record Shot(String name, boolean showHud, int settleTicks, Trigger trigger,
                        int captureTicks) {
    }

    private static final List<Shot> SHOTS = List.of(
            new Shot("feral-zombie", true, 100, Trigger.WALK, 0),
            new Shot("feral-outbreak", false, 100, Trigger.PREY, 50),
            new Shot("blighted-corpse", true, 60, Trigger.SOUL, 10),
            // Wait 24 seconds of the 30-second harvest window so the final warning smoke is visible.
            new Shot("countdown-hint", true, 100, Trigger.COUNTDOWN, 480),
            new Shot("harvest-loot", true, 100, Trigger.HARVEST, 60),
            new Shot("grave-salt", true, 100, Trigger.NONE, 30),
            new Shot("burning-corpse", false, 140, Trigger.START, 14),
            new Shot("floating-corpse", false, 180, Trigger.NONE, 5),
            new Shot("config-in-use", false, 100, Trigger.NONE, 5),
            new Shot("ferals-farm", true, 100, Trigger.PREY, 50),
            new Shot("ferals-mounts", true, 100, Trigger.PREY, 50),
            new Shot("ferals-wild", true, 100, Trigger.PREY, 50),
            new Shot("marrow-and-broth", false, 100, Trigger.NONE, 5));

    private static boolean enabled;
    private static int state;
    private static int ticks;
    private static int shotIndex;
    private static int stage;
    private static boolean walkArmed;
    private static Vec3 risenAt;
    private static boolean lootArmed;
    private static boolean soulHeld;
    private static File pendingFile;
    private static String pendingName;
    private static int screenshotTicks;

    @Override
    public void onInitializeClient() {
        enabled = System.getenv("CARRIONWAKE_CAPTURE") != null;
        if (enabled) {
            ClientTickEvents.END_CLIENT_TICK.register(CaptureClient::tick);
            WorldRenderEvents.LAST.register(CaptureClient::captureWalk);
            WorldRenderEvents.LAST.register(CaptureClient::captureLoot);
        }
    }

    private static void tick(Minecraft client) {
        if (!enabled || state == 4) {
            return;
        }
        ticks++;
        if (ticks > 6000) {
            fail(client, "Timed out in state " + state + " stage " + stage);
            return;
        }
        switch (state) {
            case 0 -> tickCreateWorld(client);
            case 1 -> {
                if (client.player == null || client.level == null || client.getSingleplayerServer() == null) {
                    ticks = 0;
                } else {
                    if (ticks == 1) {
                        run(client.getSingleplayerServer(), "setup");
                    }
                    if (ticks > 200) {
                        state = 2;
                        ticks = 0;
                    }
                }
            }
            case 2 -> tickScene(client);
            case 3 -> {
                if (ticks >= 20) {
                    client.stop();
                    state = 4;
                }
            }
            default -> {
            }
        }
    }

    private static void tickCreateWorld(Minecraft client) {
        if (ticks == 25) {
            client.getWindow().setWindowed(1600, 900);
            client.options.pauseOnLostFocus = false;
            client.options.renderDistance().set(10);
            client.options.gamma().set(1.0);
        }
        if (ticks > 60 && client.screen != null && client.getOverlay() == null
                && client.level == null) {
            try {
                client.createWorldOpenFlows().createFreshLevel(
                        WORLD_DIRECTORY,
                        new LevelSettings("Carrionwake Capture", GameType.SURVIVAL, false,
                                Difficulty.NORMAL, true, new GameRules(),
                                WorldDataConfiguration.DEFAULT),
                        new WorldOptions(WORLD_SEED, true, false),
                        WorldPresets::createNormalWorldDimensions,
                        client.screen);
                state = 1;
                ticks = 0;
            } catch (RuntimeException exception) {
                fail(client, "Could not create the capture world: " + exception);
            }
        }
    }

    private static void tickScene(Minecraft client) {
        IntegratedServer server = client.getSingleplayerServer();
        if (server == null || client.player == null) {
            return;
        }
        if (shotIndex >= SHOTS.size()) {
            LOGGER.info("Carrionwake screenshots captured");
            state = 3;
            ticks = 0;
            return;
        }
        Shot shot = SHOTS.get(shotIndex);
        switch (stage) {
            case 0 -> {
                client.options.hideGui = !shot.showHud();
                client.options.tutorialStep = TutorialSteps.NONE;
                client.getTutorial().setStep(TutorialSteps.NONE);
                // Minimal particles, if saved in the run's options, would drop every sculk soul.
                client.options.particles().set(ParticleStatus.ALL);
                client.options.fov().set(switch (shot.trigger()) {
                    case WALK -> WALK_FOV;
                    case COUNTDOWN -> 42;
                    default -> DEFAULT_FOV;
                });
                command(server, "tick unfreeze");
                run(server, "reset");
                run(server, shot.name());
                nextStage();
            }
            case 1 -> {
                if (ticks < shot.settleTicks() || !client.levelRenderer.hasRenderedAllSections()) {
                    return;
                }
                client.getToasts().clear();
                client.gui.getChat().clearMessages(true);
                switch (shot.trigger()) {
                    case PREY -> run(server, "blight");
                    case COUNTDOWN -> command(server, "kill @e[tag=first]");
                    case HARVEST -> harvest(server);
                    case START -> lootArmed = true;
                    case WALK -> {
                        walkArmed = true;
                        risenAt = null;
                    }
                    default -> {
                    }
                }
                nextStage();
            }
            case 2 -> {
                if (walkArmed || lootArmed) {
                    return;
                }
                if (shot.trigger() == Trigger.SOUL && !soulHeld) {
                    // Freeze, let the frame draw and look at it; with no soul showing, let the world run on.
                    if (ticks % 8 == 1) {
                        command(server, "tick freeze");
                    } else if (ticks % 8 == 5) {
                        if (soulInView(client)) {
                            soulHeld = true;
                            ticks = 0;
                        } else {
                            command(server, "tick unfreeze");
                        }
                    }
                    return;
                }
                if (pendingFile == null) {
                    if (ticks < shot.captureTicks()) {
                        return;
                    }
                    beginScreenshot(client, shot.name() + ".png");
                }
                nextStage();
            }
            case 3 -> {
                if (screenshotReady()) {
                    shotIndex++;
                    soulHeld = false;
                    nextStage();
                    stage = 0;
                }
            }
            default -> {
            }
        }
    }

    private static void nextStage() {
        stage++;
        ticks = 0;
    }

    private static void run(IntegratedServer server, String function) {
        command(server, "function carrionwake_capture:" + function);
    }

    private static void command(IntegratedServer server, String command) {
        server.executeBlocking(() -> server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withPermission(4).withSuppressedOutput(), command));
    }

    /**
     * Whether the frame shows the bright cyan of a sculk soul. Most souls drift inside or behind the lying animal,
     * and the drawn pixels are the one test of what the picture will show. Nothing else in the scene has the colour.
     */
    private static boolean soulInView(Minecraft client) {
        try (NativeImage frame = Screenshot.takeScreenshot(client.getMainRenderTarget())) {
            int cyan = 0;
            for (int x = 0; x < frame.getWidth(); x++) {
                for (int y = 0; y < frame.getHeight(); y++) {
                    int abgr = frame.getPixelRGBA(x, y);
                    int red = abgr & 0xff;
                    int green = abgr >> 8 & 0xff;
                    int blue = abgr >> 16 & 0xff;
                    if (green > 150 && blue > 150 && green - red > 100) {
                        cyan++;
                    }
                }
            }
            // About the lit face of one soul, so a sliver peeking past a leg does not count.
            return cyan >= 120;
        }
    }

    /** A spectator cannot touch a corpse, so the camera turns into a player for the clicks. */
    private static void harvest(IntegratedServer server) {
        server.executeBlocking(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            player.setGameMode(GameType.SURVIVAL);
            for (CorpseEntity corpse : server.overworld().getEntitiesOfClass(CorpseEntity.class,
                    player.getBoundingBox().inflate(REACH),
                    found -> player.distanceToSqr(found) <= REACH * REACH)) {
                corpse.interact(player, InteractionHand.MAIN_HAND);
            }
            player.setGameMode(GameType.SPECTATOR);
        });
    }

    /**
     * Runs as each frame finishes drawing, so the picture matches where the leader is in it. The camera
     * stays still while the leader crosses the view on its way to a villager outside it.
     */
    private static void captureWalk(WorldRenderContext context) {
        if (!walkArmed) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
        for (FeralEntity feral : context.world().getEntitiesOfClass(FeralEntity.class,
                client.player.getBoundingBox().inflate(16.0),
                found -> found.hasCustomName() && LEADER.equals(found.getCustomName().getString()))) {
            Vec3 at = feral.getPosition(partialTick);
            String shot = SHOTS.get(shotIndex).name();
            if (risenAt == null) {
                risenAt = at;
                sendAtVillager(client.getSingleplayerServer());
                run(client.getSingleplayerServer(), shot + "_cue");
            }
            if (horizontalLength(at.subtract(risenAt)) >= STRIDE && inPicture(context, at)
                    && packGrounded(context, client)) {
                walkArmed = false;
                beginScreenshot(client, shot + ".png");
            }
            return;
        }
    }

    /** Whether the leader is clear of the picture's sides. Its path can swing close to the camera, where it fills more. */
    private static boolean inPicture(WorldRenderContext context, Vec3 at) {
        Vec3 toLeader = at.subtract(context.camera().getPosition());
        Vec3 look = Vec3.directionFromRotation(0, context.camera().getYRot());
        double ahead = toLeader.dot(look);
        double aside = Math.abs(toLeader.x * look.z - toLeader.z * look.x);
        double halfWidth = Math.tan(Math.toRadians(WALK_FOV / 2.0)) * 16 / 9;
        return aside + LEADER_REACH <= (ahead - LEADER_REACH) * halfWidth;
    }

    /** Whether every feral in view stands on the ground, so none is caught mid-hop above its shadow. */
    private static boolean packGrounded(WorldRenderContext context, Minecraft client) {
        return context.world().getEntitiesOfClass(FeralEntity.class, client.player.getBoundingBox().inflate(16.0),
                found -> !found.onGround()).isEmpty();
    }

    /**
     * Runs as each frame finishes drawing and starts the shot once the item nearest the camera will face it when the
     * picture is taken.
     */
    private static void captureLoot(WorldRenderContext context) {
        if (!lootArmed) {
            return;
        }
        Vec3 eye = context.camera().getPosition();
        float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
        context.world().getEntitiesOfClass(ItemEntity.class, AABB.ofSize(eye, 16.0, 16.0, 16.0),
                found -> true).stream()
                .min(Comparator.comparingDouble(found -> found.distanceToSqr(eye)))
                .ifPresent(item -> {
                    Vec3 toItem = item.getPosition(partialTick).subtract(eye);
                    Shot shot = SHOTS.get(shotIndex);
                    double turn = item.getSpin(partialTick) + shot.captureTicks() * SPIN;
                    double facing = (Math.sin(turn) * toItem.x + Math.cos(turn) * toItem.z)
                            / horizontalLength(toItem);
                    if (Math.abs(facing) >= FACING) {
                        lootArmed = false;
                        ticks = 0;
                        run(Minecraft.getInstance().getSingleplayerServer(), shot.name() + "_start");
                    }
                });
    }

    private static double horizontalLength(Vec3 vector) {
        return Math.sqrt(vector.x * vector.x + vector.z * vector.z);
    }

    /**
     * Sends every risen feral at the villager. Like any zombie, a feral looks for targets only 4 blocks above and
     * below its own body. The villager stands down the slope below that reach, out of the picture, so the pack is
     * told where to walk as it rises.
     */
    private static void sendAtVillager(IntegratedServer server) {
        server.executeBlocking(() -> {
            ServerLevel world = server.overworld();
            AABB scene = server.getPlayerList().getPlayers().get(0).getBoundingBox().inflate(24.0);
            List<Villager> villagers = world.getEntitiesOfClass(Villager.class, scene, found -> true);
            if (villagers.isEmpty()) {
                return;
            }
            for (FeralEntity feral : world.getEntitiesOfClass(FeralEntity.class, scene, found -> true)) {
                feral.setTarget(villagers.get(0));
            }
        });
    }

    private static void beginScreenshot(Minecraft client, String filename) {
        File directory = new File(client.gameDirectory, "screenshots");
        if (!directory.isDirectory() && !directory.mkdirs()) {
            LOGGER.error("Could not create screenshot directory {}", directory);
        }
        pendingFile = new File(directory, filename);
        if (pendingFile.exists() && !pendingFile.delete()) {
            LOGGER.warn("Could not delete old screenshot {}", pendingFile);
        }
        pendingName = filename;
        screenshotTicks = 0;
        Screenshot.grab(client.gameDirectory, filename, client.getMainRenderTarget(),
                message -> {
                });
    }

    private static boolean screenshotReady() {
        screenshotTicks++;
        if (screenshotTicks > 200) {
            LOGGER.error("Timed out waiting for screenshot {}", pendingName);
            pendingFile = null;
            pendingName = null;
            return true;
        }
        if (screenshotTicks < 5) {
            return false;
        }
        if (pendingFile != null && pendingFile.isFile() && pendingFile.length() > 0) {
            LOGGER.info("Captured {}", pendingName);
            pendingFile = null;
            pendingName = null;
            return true;
        }
        return false;
    }

    private static void fail(Minecraft client, String message) {
        LOGGER.error("Capture failed: {}", message);
        state = 4;
        client.stop();
    }
}
