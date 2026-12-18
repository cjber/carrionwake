package dev.carrionwake.capture;

import dev.carrionwake.CorpseEntity;
import dev.carrionwake.FeralEntity;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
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
        /** Right-click every corpse in reach as the player would. */
        HARVEST,
        /**
         * Run the shot's second function, named after it with _start, and photograph a set time later. Items spin
         * as they lie, so the function runs only once the dropped item nearest the camera will face it at that time.
         */
        START,
        /**
         * Wait for the leader to rise, send the risen at the villager, run the shot's _cue function and
         * photograph the leader once it has walked a set distance and the whole pack is on the ground.
         */
        WALK
    }

    private record Shot(String name, boolean showHud, int settleTicks, Trigger trigger,
                        int captureTicks) {
    }

    private static final List<Shot> SHOTS = List.of(
            new Shot("feral-zombie", true, 100, Trigger.WALK, 0),
            new Shot("feral-outbreak", false, 100, Trigger.NONE, 10),
            new Shot("feral-outbreak-torch", false, 100, Trigger.NONE, 10),
            new Shot("blighted-corpse", true, 60, Trigger.NONE, 20),
            new Shot("countdown-hint", true, 100, Trigger.NONE, 30),
            new Shot("harvest-loot", true, 100, Trigger.HARVEST, 60),
            new Shot("grave-salt", true, 100, Trigger.NONE, 30),
            new Shot("burning-corpse", false, 140, Trigger.START, 14),
            new Shot("floating-corpse", false, 180, Trigger.NONE, 5),
            new Shot("config-in-use", false, 100, Trigger.NONE, 5),
            new Shot("ferals-farm", true, 100, Trigger.NONE, 5),
            new Shot("ferals-mounts", true, 100, Trigger.NONE, 5),
            new Shot("ferals-wild", true, 100, Trigger.NONE, 5),
            new Shot("marrow-and-broth", false, 100, Trigger.NONE, 5));

    private static boolean enabled;
    private static int state;
    private static int ticks;
    private static int shotIndex;
    private static int stage;
    private static boolean walkArmed;
    private static Vec3d risenAt;
    private static boolean lootArmed;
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

    private static void tick(MinecraftClient client) {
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
                if (client.player == null || client.world == null || client.getServer() == null) {
                    ticks = 0;
                } else {
                    if (ticks == 1) {
                        run(client.getServer(), "setup");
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
                    client.scheduleStop();
                    state = 4;
                }
            }
            default -> {
            }
        }
    }

    private static void tickCreateWorld(MinecraftClient client) {
        if (ticks == 25) {
            client.getWindow().setWindowedSize(1600, 900);
            client.options.pauseOnLostFocus = false;
            client.options.getViewDistance().setValue(10);
            client.options.getGamma().setValue(1.0);
        }
        if (ticks > 60 && client.currentScreen != null && client.getOverlay() == null
                && client.world == null) {
            try {
                client.createIntegratedServerLoader().createAndStart(
                        WORLD_DIRECTORY,
                        new LevelInfo("Carrionwake Capture", GameMode.SURVIVAL, false,
                                Difficulty.NORMAL, true, new GameRules(),
                                DataConfiguration.SAFE_MODE),
                        new GeneratorOptions(WORLD_SEED, true, false),
                        WorldPresets::createDemoOptions);
                state = 1;
                ticks = 0;
            } catch (RuntimeException exception) {
                fail(client, "Could not create the capture world: " + exception);
            }
        }
    }

    private static void tickScene(MinecraftClient client) {
        IntegratedServer server = client.getServer();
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
                client.options.hudHidden = !shot.showHud();
                client.options.tutorialStep = TutorialStep.NONE;
                client.getTutorialManager().setStep(TutorialStep.NONE);
                client.options.getFov().setValue(
                        shot.trigger() == Trigger.WALK ? WALK_FOV : DEFAULT_FOV);
                run(server, "reset");
                run(server, shot.name());
                nextStage();
            }
            case 1 -> {
                if (ticks < shot.settleTicks() || !client.worldRenderer.isTerrainRenderComplete()) {
                    return;
                }
                client.getToastManager().clear();
                client.inGameHud.getChatHud().clear(true);
                switch (shot.trigger()) {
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

    private static void run(MinecraftServer server, String function) {
        server.submitAndJoin(() -> server.getCommandManager().executeWithPrefix(
                server.getCommandSource().withLevel(4).withSilent(),
                "function carrionwake_capture:" + function));
    }

    /** A spectator cannot touch a corpse, so the camera turns into a player for the clicks. */
    private static void harvest(MinecraftServer server) {
        server.submitAndJoin(() -> {
            ServerPlayerEntity player = server.getPlayerManager().getPlayerList().get(0);
            player.changeGameMode(GameMode.SURVIVAL);
            for (CorpseEntity corpse : server.getOverworld().getEntitiesByClass(CorpseEntity.class,
                    player.getBoundingBox().expand(REACH), found -> player.isInRange(found, REACH))) {
                corpse.interact(player, Hand.MAIN_HAND);
            }
            player.changeGameMode(GameMode.SPECTATOR);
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
        MinecraftClient client = MinecraftClient.getInstance();
        for (FeralEntity feral : context.world().getEntitiesByClass(FeralEntity.class,
                client.player.getBoundingBox().expand(16.0),
                found -> found.hasCustomName() && LEADER.equals(found.getCustomName().getString()))) {
            Vec3d at = feral.getLerpedPos(context.tickDelta());
            String shot = SHOTS.get(shotIndex).name();
            if (risenAt == null) {
                risenAt = at;
                sendAtVillager(client.getServer());
                run(client.getServer(), shot + "_cue");
            }
            if (at.subtract(risenAt).horizontalLength() >= STRIDE && packGrounded(context, client)) {
                walkArmed = false;
                beginScreenshot(client, shot + ".png");
            }
            return;
        }
    }

    /** Whether every feral in view stands on the ground, so none is caught mid-hop above its shadow. */
    private static boolean packGrounded(WorldRenderContext context, MinecraftClient client) {
        return context.world().getEntitiesByClass(FeralEntity.class, client.player.getBoundingBox().expand(16.0),
                found -> !found.isOnGround()).isEmpty();
    }

    /**
     * Runs as each frame finishes drawing and starts the shot once the item nearest the camera will face it when the
     * picture is taken.
     */
    private static void captureLoot(WorldRenderContext context) {
        if (!lootArmed) {
            return;
        }
        Vec3d eye = context.camera().getPos();
        context.world().getEntitiesByClass(ItemEntity.class, Box.of(eye, 16.0, 16.0, 16.0), found -> true).stream()
                .min(Comparator.comparingDouble(found -> found.squaredDistanceTo(eye)))
                .ifPresent(item -> {
                    Vec3d toItem = item.getLerpedPos(context.tickDelta()).subtract(eye);
                    Shot shot = SHOTS.get(shotIndex);
                    double turn = item.getRotation(context.tickDelta()) + shot.captureTicks() * SPIN;
                    double facing = (Math.sin(turn) * toItem.x + Math.cos(turn) * toItem.z)
                            / toItem.horizontalLength();
                    if (Math.abs(facing) >= FACING) {
                        lootArmed = false;
                        ticks = 0;
                        run(MinecraftClient.getInstance().getServer(), shot.name() + "_start");
                    }
                });
    }

    /**
     * Sends every risen feral at the villager. Like any zombie, a feral looks for targets only 4 blocks above and
     * below its own body. The villager stands down the slope below that reach, out of the picture, so the pack is
     * told where to walk as it rises.
     */
    private static void sendAtVillager(MinecraftServer server) {
        server.submitAndJoin(() -> {
            ServerWorld world = server.getOverworld();
            Box scene = server.getPlayerManager().getPlayerList().get(0).getBoundingBox().expand(24.0);
            List<VillagerEntity> villagers = world.getEntitiesByClass(VillagerEntity.class, scene, found -> true);
            if (villagers.isEmpty()) {
                return;
            }
            for (FeralEntity feral : world.getEntitiesByClass(FeralEntity.class, scene, found -> true)) {
                feral.setTarget(villagers.get(0));
            }
        });
    }

    private static void beginScreenshot(MinecraftClient client, String filename) {
        File directory = new File(client.runDirectory, "screenshots");
        if (!directory.isDirectory() && !directory.mkdirs()) {
            LOGGER.error("Could not create screenshot directory {}", directory);
        }
        pendingFile = new File(directory, filename);
        if (pendingFile.exists() && !pendingFile.delete()) {
            LOGGER.warn("Could not delete old screenshot {}", pendingFile);
        }
        pendingName = filename;
        screenshotTicks = 0;
        ScreenshotRecorder.saveScreenshot(client.runDirectory, filename, client.getFramebuffer(),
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

    private static void fail(MinecraftClient client, String message) {
        LOGGER.error("Capture failed: {}", message);
        state = 4;
        client.scheduleStop();
    }
}
