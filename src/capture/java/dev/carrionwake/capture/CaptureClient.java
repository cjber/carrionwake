package dev.carrionwake.capture;

import dev.carrionwake.Carrionwake;
import dev.carrionwake.CorpseEntity;
import java.io.File;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scripted client capture mode used by scripts/capture.sh. It runs only when CARRIONWAKE_CAPTURE
 * is set and lives in the test-only capture source set, outside the published jar.
 */
public final class CaptureClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("carrionwake-capture");
    private static final String WORLD_DIRECTORY = "carrionwake-capture";
    private static final long WORLD_SEED = 20261217L;
    private static final double EYE_HEIGHT = 1.62;

    private enum Scene {
        HARVEST_LOOT,
        ADVANCEMENT_TOAST,
        FLOATING_CORPSE,
        CONFIG_TAMED_WOLF,
        FERAL_ZOMBIE,
        COUNTDOWN,
        BURNING_CORPSE
    }

    private record Shot(String name, Scene scene, boolean showHud, int settleTicks,
                        int captureTicks) {
    }

    private static final List<Shot> SHOTS = List.of(
            new Shot("harvest-loot", Scene.HARVEST_LOOT, false, 40, 45),
            new Shot("advancement-toast", Scene.ADVANCEMENT_TOAST, true, 40, 14),
            new Shot("floating-corpse", Scene.FLOATING_CORPSE, false, 160, 2),
            new Shot("config-in-use", Scene.CONFIG_TAMED_WOLF, false, 40, 5),
            new Shot("feral-zombie", Scene.FERAL_ZOMBIE, false, 40, 8),
            new Shot("countdown-hint", Scene.COUNTDOWN, true, 40, 20),
            new Shot("burning-corpse", Scene.BURNING_CORPSE, false, 40, 8));

    private static boolean enabled;
    private static int state;
    private static int ticks;
    private static int shotIndex;
    private static int stage;
    private static int groundY;
    private static int surface;
    private static boolean groundFound;
    private static CorpseEntity activeCorpse;
    private static boolean feralSeen;
    private static int feralSeenTicks;
    private static File pendingFile;
    private static String pendingName;
    private static int screenshotTicks;

    @Override
    public void onInitializeClient() {
        enabled = System.getenv("CARRIONWAKE_CAPTURE") != null;
        if (enabled) {
            ClientTickEvents.END_CLIENT_TICK.register(CaptureClient::tick);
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
                if (client.player != null && client.world != null && client.getServer() != null) {
                    client.options.pauseOnLostFocus = false;
                    client.options.tutorialStep = TutorialStep.NONE;
                    client.getTutorialManager().setStep(TutorialStep.NONE);
                    LOGGER.info("Capture config: harvestSeconds={}, feralZombieSpeed={}, "
                                    + "babyAnimalsLeaveCorpses={}, tamedAnimalsLeaveCorpses={}",
                            Carrionwake.config().harvestSeconds,
                            Carrionwake.config().feralZombieSpeed,
                            Carrionwake.config().babyAnimalsLeaveCorpses,
                            Carrionwake.config().tamedAnimalsLeaveCorpses);
                    LOGGER.info("Capture config: fireCooksCorpses={}, showCountdown={}",
                            Carrionwake.config().fireCooksCorpses,
                            Carrionwake.config().showCountdown);
                    state = 2;
                    ticks = 0;
                    shotIndex = 0;
                    stage = 0;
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
        }
        if (ticks > 60 && client.currentScreen != null && client.getOverlay() == null
                && client.world == null) {
            try {
                client.createIntegratedServerLoader().createAndStart(
                        WORLD_DIRECTORY,
                        new LevelInfo("Carrionwake Capture", GameMode.SURVIVAL, false,
                                Difficulty.NORMAL, true, new GameRules(),
                                DataConfiguration.SAFE_MODE),
                        new GeneratorOptions(WORLD_SEED, false, false),
                        CaptureClient::flatDimensions);
                state = 1;
                ticks = 0;
            } catch (RuntimeException exception) {
                fail(client, "Could not create the capture world: " + exception);
            }
        }
    }

    private static DimensionOptionsRegistryHolder flatDimensions(
            DynamicRegistryManager registries) {
        return registries.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                .createDimensionsRegistryHolder();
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
                if (ticks < 10) {
                    return;
                }
                client.options.hudHidden = !shot.showHud();
                client.options.tutorialStep = TutorialStep.NONE;
                client.getTutorialManager().setStep(TutorialStep.NONE);
                client.getToastManager().clear();
                client.inGameHud.getChatHud().clear(true);
                feralSeen = false;
                activeCorpse = null;
                runSetup(server, shot);
                stage = 1;
                ticks = 0;
            }
            case 1 -> {
                if (shot.scene() == Scene.FERAL_ZOMBIE) {
                    if (!feralSeen) {
                        if (ticks % 5 == 0 && hasFeralZombie(server)) {
                            feralSeen = true;
                            feralSeenTicks = ticks;
                        }
                        if (ticks > 1200) {
                            fail(client, "Feral zombie did not rise");
                            return;
                        }
                        return;
                    }
                    if (ticks - feralSeenTicks < 20) {
                        return;
                    }
                } else if (ticks < shot.settleTicks()) {
                    return;
                }
                frameShot(server, shot);
                stage = 2;
                ticks = 0;
            }
            case 2 -> {
                if (ticks < 25) {
                    return;
                }
                if (shot.scene() == Scene.ADVANCEMENT_TOAST) {
                    client.getToastManager().clear();
                    client.inGameHud.getChatHud().clear(true);
                }
                triggerShot(server, shot);
                stage = 3;
                ticks = 0;
            }
            case 3 -> {
                if (shot.showHud()) {
                    client.inGameHud.getChatHud().clear(false);
                }
                if (ticks < shot.captureTicks()) {
                    return;
                }
                beginScreenshot(client, shot.name() + ".png");
                stage = 4;
                ticks = 0;
            }
            case 4 -> {
                if (!screenshotReady()) {
                    return;
                }
                shotIndex++;
                stage = 0;
                ticks = 0;
            }
            default -> {
            }
        }
    }

    private static void runSetup(MinecraftServer server, Shot shot) {
        server.submitAndJoin(() -> {
            ServerWorld level = server.getOverworld();
            if (!groundFound) {
                groundY = findGround(level);
                surface = groundY + 1;
                groundFound = true;
            }
            for (String command : new String[] {
                    "gamerule doDaylightCycle false",
                    "gamerule doWeatherCycle false",
                    "gamerule doMobSpawning false",
                    "gamerule randomTickSpeed 0",
                    "gamerule announceAdvancements false",
                    "time set 6000",
                    "weather clear",
                    "difficulty normal",
                    "gamemode survival @a",
                    "kill @e[type=!player]",
                    "fill -12 " + surface + " -12 12 " + (surface + 10) + " 12 minecraft:air",
                    "fill -12 " + (groundY - 2) + " -12 12 " + (groundY - 2) + " 12 minecraft:dirt",
                    "fill -12 " + (groundY - 1) + " -12 12 " + (groundY - 1) + " 12 minecraft:dirt",
                    "fill -12 " + groundY + " -12 12 " + groundY + " 12 minecraft:grass_block"
            }) {
                execute(server, command);
            }
            switch (shot.scene()) {
                case HARVEST_LOOT -> setupHarvest(server, level, false);
                case ADVANCEMENT_TOAST -> setupHarvest(server, level, true);
                case FLOATING_CORPSE -> setupFloatingCorpse(server, level);
                case CONFIG_TAMED_WOLF -> setupTamedWolf(server, level);
                case FERAL_ZOMBIE -> setupFeralZombie(server, level);
                case COUNTDOWN, BURNING_CORPSE -> setupCowCorpse(server, level);
            }
        });
    }

    private static int findGround(ServerWorld level) {
        for (int y = 64; y >= level.getBottomY(); y--) {
            if (!level.getBlockState(new net.minecraft.util.math.BlockPos(0, y, 0)).isAir()) {
                return y;
            }
        }
        return 64;
    }

    private static void setupHarvest(MinecraftServer server, ServerWorld level, boolean cow) {
        decorate(server, -8, -7, 8, -8, new int[][] {
                {-4, 2}, {3, 3}, {-5, -2}, {4, -3}, {6, 1}, {-2, 6}
        });
        double eyeX = 1.5;
        double eyeZ = 4.2;
        if (cow) {
            execute(server, "advancement revoke @a only carrionwake:still_fresh");
            execute(server, "advancement revoke @a only carrionwake:wake_the_dead");
            execute(server, "advancement revoke @a only carrionwake:root");
            execute(server, look(eyeX, surface + EYE_HEIGHT, eyeZ, 0.5, surface + 0.4, 0.5));
            CowEntity animal = EntityType.COW.create(level);
            if (animal == null) {
                LOGGER.error("Could not create a cow for the advancement shot");
                return;
            }
            animal.refreshPositionAndAngles(0.5, surface, 0.5, 15.0F, 0.0F);
            level.spawnEntity(animal);
            animal.damage(animal.getDamageSources().generic(), Float.MAX_VALUE);
        } else {
            execute(server, look(eyeX, surface + EYE_HEIGHT, eyeZ, 0.5, surface + 0.35, 0.5));
            SheepEntity animal = EntityType.SHEEP.create(level);
            if (animal == null) {
                LOGGER.error("Could not create a sheep for the harvest shot");
                return;
            }
            animal.refreshPositionAndAngles(0.5, surface, 0.5, 15.0F, 0.0F);
            animal.setColor(DyeColor.WHITE);
            level.spawnEntity(animal);
            animal.damage(animal.getDamageSources().generic(), Float.MAX_VALUE);
        }
        activeCorpse = findCorpse(level);
        if (activeCorpse == null) {
            LOGGER.error("No corpse was left for {}", cow ? "advancement-toast" : "harvest-loot");
        }
    }

    private static void setupCowCorpse(MinecraftServer server, ServerWorld level) {
        decorate(server, -8, -7, 8, -8, new int[][] {
                {-4, 2}, {3, 3}, {-5, -2}, {4, -3}, {6, 1}, {-2, 6}
        });
        execute(server, look(1.5, surface + EYE_HEIGHT, 3.8, 0.5, surface + 0.3, 0.5));
        CowEntity animal = EntityType.COW.create(level);
        if (animal == null) {
            LOGGER.error("Could not create a cow for the corpse shot");
            return;
        }
        animal.refreshPositionAndAngles(0.5, surface, 0.5, 15.0F, 0.0F);
        level.spawnEntity(animal);
        animal.damage(animal.getDamageSources().generic(), Float.MAX_VALUE);
        activeCorpse = findCorpse(level);
        if (activeCorpse == null) {
            LOGGER.error("No corpse was left for the cow corpse shot");
        }
    }

    private static void setupFloatingCorpse(MinecraftServer server, ServerWorld level) {
        decorate(server, -9, -8, 9, -9, new int[][] {
                {-6, 1}, {6, 2}, {-6, -1}, {6, -2}, {-2, 6}, {3, 6}
        });
        execute(server, "fill -4 " + (groundY - 2) + " -4 4 " + (groundY - 2) + " 4 "
                + "minecraft:stone_bricks");
        execute(server, "fill -4 " + (groundY - 1) + " -4 4 " + groundY + " 4 "
                + "minecraft:stone_bricks");
        execute(server, "fill -3 " + (groundY - 1) + " -3 3 " + groundY + " 3 "
                + "minecraft:water");
        execute(server, "setblock -2 " + surface + " -2 minecraft:lily_pad");
        execute(server, "setblock 2 " + surface + " 2 minecraft:lily_pad");
        execute(server, look(2.0, surface + EYE_HEIGHT, 6.0, 0.5, surface - 0.3, 0.5));
        CowEntity animal = EntityType.COW.create(level);
        if (animal == null) {
            LOGGER.error("Could not create a cow for the floating corpse shot");
            return;
        }
        animal.refreshPositionAndAngles(0.5, groundY - 1, 0.5, 15.0F, 0.0F);
        level.spawnEntity(animal);
        animal.damage(animal.getDamageSources().generic(), Float.MAX_VALUE);
    }

    private static void setupTamedWolf(MinecraftServer server, ServerWorld level) {
        decorate(server, -8, -8, 8, -8, new int[][] {
                {-4, 3}, {4, 2}, {-5, 0}, {5, -1}, {0, 6}
        });
        execute(server, "fill -5 " + surface + " -3 5 " + surface + " -3 minecraft:oak_fence");
        execute(server, "setblock -5 " + (surface + 1) + " -3 minecraft:lantern");
        execute(server, "setblock 5 " + (surface + 1) + " -3 minecraft:lantern");
        execute(server, look(1.5, surface + EYE_HEIGHT, 3.8, 0.5, surface + 0.3, 0.5));
        WolfEntity wolf = EntityType.WOLF.create(level);
        if (wolf == null) {
            LOGGER.error("Could not create a wolf for the config shot");
            return;
        }
        wolf.refreshPositionAndAngles(0.5, surface, 0.5, 110.0F, 0.0F);
        wolf.setTamed(true);
        wolf.setCollarColor(DyeColor.RED);
        List<ServerPlayerEntity> players = level.getPlayers();
        if (!players.isEmpty()) {
            wolf.setOwner(players.get(0));
        }
        level.spawnEntity(wolf);
        wolf.damage(wolf.getDamageSources().generic(), Float.MAX_VALUE);
        activeCorpse = findCorpse(level);
        if (activeCorpse == null) {
            LOGGER.error("Tamed wolf left no corpse; check tamedAnimalsLeaveCorpses in "
                    + "config/carrionwake.json");
        }
    }

    private static void setupFeralZombie(MinecraftServer server, ServerWorld level) {
        decorate(server, -10, -9, 10, -10, new int[][] {
                {-7, 1}, {7, 2}, {-6, -2}, {6, -3}
        });
        execute(server, "fill -4 " + (surface - 1) + " -4 4 " + (surface - 1) + " 4 "
                + "minecraft:stone_bricks");
        execute(server, "fill -5 " + (surface + 4) + " -5 5 " + (surface + 4) + " 5 "
                + "minecraft:oak_planks");
        execute(server, "fill -4 " + surface + " -4 -4 " + (surface + 3) + " -4 minecraft:oak_log");
        execute(server, "fill 4 " + surface + " -4 4 " + (surface + 3) + " -4 minecraft:oak_log");
        execute(server, "fill -4 " + surface + " 4 -4 " + (surface + 3) + " 4 minecraft:oak_log");
        execute(server, "fill 4 " + surface + " 4 4 " + (surface + 3) + " 4 minecraft:oak_log");
        execute(server, "setblock -3 " + (surface - 1) + " -3 minecraft:glowstone");
        execute(server, "setblock 3 " + (surface - 1) + " -3 minecraft:glowstone");
        execute(server, "setblock -3 " + (surface - 1) + " 3 minecraft:glowstone");
        execute(server, "setblock 3 " + (surface - 1) + " 3 minecraft:glowstone");
        execute(server, "gamemode spectator @a");
        execute(server, look(1.4, surface + EYE_HEIGHT, 4.6, 0.5, surface + 0.95, 0.5));
        CowEntity cow = EntityType.COW.create(level);
        if (cow == null) {
            LOGGER.error("Could not create a cow for the feral zombie shot");
            return;
        }
        cow.refreshPositionAndAngles(0.5, surface, 0.5, 0.0F, 0.0F);
        level.spawnEntity(cow);
        cow.damage(cow.getDamageSources().generic(), Float.MAX_VALUE);
    }

    private static void decorate(MinecraftServer server, int tree1X, int tree1Z, int tree2X,
                                 int tree2Z, int[][] flowers) {
        placeTree(server, tree1X, tree1Z);
        placeTree(server, tree2X, tree2Z);
        String[] kinds = {"poppy", "dandelion", "cornflower", "oxeye_daisy", "poppy",
                "dandelion"};
        for (int index = 0; index < flowers.length && index < kinds.length; index++) {
            execute(server, "setblock " + flowers[index][0] + " " + surface + " "
                    + flowers[index][1] + " minecraft:" + kinds[index]);
        }
    }

    private static void placeTree(MinecraftServer server, int x, int z) {
        execute(server, "fill " + x + " " + surface + " " + z + " " + x + " " + (surface + 3)
                + " " + z + " minecraft:oak_log");
        execute(server, "fill " + (x - 2) + " " + (surface + 3) + " " + (z - 2) + " " + (x + 2)
                + " " + (surface + 5) + " " + (z + 2) + " minecraft:oak_leaves");
        execute(server, "fill " + (x - 1) + " " + (surface + 6) + " " + (z - 1) + " " + (x + 1)
                + " " + (surface + 6) + " " + (z + 1) + " minecraft:oak_leaves");
    }

    private static CorpseEntity findCorpse(ServerWorld level) {
        List<CorpseEntity> corpses = level.getEntitiesByClass(CorpseEntity.class, bounds(),
                corpse -> !corpse.isRemoved());
        return corpses.isEmpty() ? null : corpses.get(0);
    }

    private static Box bounds() {
        return new Box(-12, surface - 4, -12, 12, surface + 12, 12);
    }

    private static boolean hasFeralZombie(MinecraftServer server) {
        boolean[] found = {false};
        server.submitAndJoin(() -> {
            ServerWorld level = server.getOverworld();
            for (ZombieEntity zombie : level.getEntitiesByClass(ZombieEntity.class, bounds(),
                    entity -> !entity.isRemoved())) {
                found[0] = true;
                zombie.refreshPositionAndAngles(0.5, surface, 0.5, 0.0F, 0.0F);
                zombie.setAiDisabled(true);
                zombie.setVelocity(0.0, 0.0, 0.0);
                zombie.setHeadYaw(0.0F);
                zombie.setYaw(0.0F);
            }
        });
        return found[0];
    }

    private static void frameShot(MinecraftServer server, Shot shot) {
        server.submitAndJoin(() -> {
            switch (shot.scene()) {
                case HARVEST_LOOT -> execute(server, look(1.5, surface + EYE_HEIGHT, 4.2,
                        0.5, surface + 0.25, 0.5));
                case ADVANCEMENT_TOAST -> execute(server, look(2.0, surface + EYE_HEIGHT, 5.4,
                        0.5, surface + 0.4, 0.5));
                case FLOATING_CORPSE -> execute(server, look(2.0, surface + EYE_HEIGHT, 6.0,
                        0.5, surface - 0.3, 0.5));
                case CONFIG_TAMED_WOLF -> execute(server, look(1.5, surface + EYE_HEIGHT, 3.8,
                        0.5, surface + 0.3, 0.5));
                case COUNTDOWN -> execute(server, look(1.5, surface + EYE_HEIGHT,
                        3.8, 0.5, surface + 0.3, 0.5));
                case BURNING_CORPSE -> execute(server, look(1.5, surface + 1.9, 6.5,
                        0.5, surface + 0.6, 0.5));
                case FERAL_ZOMBIE -> {
                    ServerWorld level = server.getOverworld();
                    for (ZombieEntity zombie : level.getEntitiesByClass(ZombieEntity.class,
                            bounds(), entity -> !entity.isRemoved())) {
                        zombie.setAiDisabled(true);
                        zombie.setVelocity(0.0, 0.0, 0.0);
                    }
                    execute(server, look(1.4, surface + EYE_HEIGHT, 4.6,
                            0.5, surface + 0.95, 0.5));
                }
            }
        });
    }

    private static void triggerShot(MinecraftServer server, Shot shot) {
        if (shot.scene() == Scene.BURNING_CORPSE) {
            server.submitAndJoin(() -> {
                if (activeCorpse == null || activeCorpse.isRemoved()) {
                    LOGGER.error("No corpse to set alight for {}", shot.name());
                    return;
                }
                activeCorpse.setOnFireFor(3);
            });
            return;
        }
        if (shot.scene() != Scene.HARVEST_LOOT && shot.scene() != Scene.ADVANCEMENT_TOAST) {
            return;
        }
        server.submitAndJoin(() -> {
            ServerWorld level = server.getOverworld();
            List<ServerPlayerEntity> players = level.getPlayers();
            if (activeCorpse == null || activeCorpse.isRemoved() || players.isEmpty()) {
                LOGGER.error("Could not harvest the corpse for {}", shot.name());
                return;
            }
            activeCorpse.interact(players.get(0), Hand.MAIN_HAND);
        });
    }

    private static String look(double x, double y, double z, double lookX, double lookY,
                               double lookZ) {
        double dx = lookX - x;
        double dy = lookY - y;
        double dz = lookZ - z;
        double yaw = Math.toDegrees(Math.atan2(-dx, dz));
        double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        return String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f %.2f %.2f",
                x, y - EYE_HEIGHT, z, yaw, pitch);
    }

    private static void execute(MinecraftServer server, String command) {
        ServerCommandSource source = server.getCommandSource().withLevel(4).withSilent();
        server.getCommandManager().executeWithPrefix(source, command);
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
