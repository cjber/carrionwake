package dev.carrionwake.gametest;

import java.util.List;
import dev.carrionwake.CarrionConfig;
import dev.carrionwake.Carrionwake;
import dev.carrionwake.CorpseEntity;
import dev.carrionwake.FeralEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CorpseGameTests {
    private static final BlockPos SITE = new BlockPos(1, 1, 1);
    private static final BlockPos ENCLOSURE_CENTER = new BlockPos(3, 1, 3);

    public void harvestedCorpsePaysOnceAndNeverRises(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        CorpseEntity corpse = killCow(context);
        Player player = TestSupport.mockSurvivalPlayer(context);
        context.assertTrue(TestSupport.entitiesInside(context, interior, ItemEntity.class).isEmpty(),
                "Death released loot before harvest");
        CorpseEntity restored = reload(context, corpse);
        context.assertTrue(restored.appearance() instanceof Cow model
                        && model.getId() == CorpseEntity.DISPLAY_ENTITY_ID,
                "Cow corpse appearance must carry the display entity id");
        TestSupport.interact(restored, player, InteractionHand.MAIN_HAND);
        int beef = TestSupport.countInside(context, interior, Items.BEEF);
        context.assertTrue(beef > 0, "Harvested cow must release its beef after reload");
        context.assertTrue(restored.isRemoved(), "Harvested corpse must disappear");
        TestSupport.interact(restored, player, InteractionHand.MAIN_HAND);
        context.assertTrue(TestSupport.countInside(context, interior, Items.BEEF) == beef,
                "Second interaction duplicated the harvest");
        context.runAfterDelay(605, () -> {
            List<Zombie> zombies = TestSupport.entitiesInside(context, interior, Zombie.class);
            context.assertTrue(zombies.isEmpty(),
                    "Harvest spawned a zombie: " + TestSupport.describeEntities(zombies));
            context.succeed();
        });
    }

    public void harvestReleasesAllRolledLoot(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        context.setBlock(SITE.below(), Blocks.STONE);
        Sheep sheep = TestSupport.spawnMob(context, EntityType.SHEEP, SITE);
        sheep.setColor(DyeColor.WHITE);
        TestSupport.kill(context, sheep, sheep.damageSources().generic());
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Sheep death must leave one corpse");
        TestSupport.interact(corpses.get(0), TestSupport.mockSurvivalPlayer(context), InteractionHand.MAIN_HAND);
        context.assertTrue(countOnGround(context, Items.MUTTON) > 0, "Sheep corpse must release mutton");
        context.assertTrue(countOnGround(context, Items.WHITE_WOOL) > 0, "Sheep corpse must release its wool");
        context.succeed();
    }

    public void deathStillDropsExperienceAndSaddles(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        context.setBlock(SITE.below(), Blocks.STONE);
        Player killer = TestSupport.mockSurvivalPlayer(context);
        Cow cow = TestSupport.spawnMob(context, EntityType.COW, SITE);
        TestSupport.kill(context, cow, cow.damageSources().playerAttack(killer));
        context.assertTrue(nearby(context, CorpseEntity.class).size() == 1, "Cow death must leave one corpse");
        context.assertTrue(!nearby(context, ExperienceOrb.class).isEmpty(),
                "Experience must still drop when the corpse is formed");

        Horse horse = TestSupport.spawnMob(context, EntityType.HORSE, SITE);
        TestSupport.saddleHorse(horse);
        TestSupport.kill(context, horse, horse.damageSources().generic());
        int saddles = countOnGround(context, Items.SADDLE);
        context.assertTrue(saddles > 0, "A saddled horse must drop its saddle on death");
        context.succeed();
    }

    public void unharvestedCorpseKeepsDeadlineAndRises(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        long startTime = context.getLevel().getGameTime();
        CorpseEntity corpse = killCow(context);
        long expectedDeadline = startTime + 20L * Carrionwake.config().harvestSeconds;
        long originalDeadline = TestSupport.savedDeadline(corpse, context.getLevel());
        context.assertTrue(originalDeadline == expectedDeadline,
                "Fresh corpse must save deadline " + expectedDeadline + ", got " + originalDeadline);
        CorpseEntity[] reloadedHolder = new CorpseEntity[1];
        context.runAfterDelay(250, () -> {
            CorpseEntity reloaded = reload(context, corpse);
            reloadedHolder[0] = reloaded;
            long reloadedDeadline = TestSupport.savedDeadline(reloaded, context.getLevel());
            context.assertTrue(reloadedDeadline == originalDeadline,
                    "Reload changed the corpse deadline from " + originalDeadline + " to " + reloadedDeadline);
        });
        context.runAfterDelay(590, () -> {
            CorpseEntity reloaded = reloadedHolder[0];
            context.assertTrue(reloaded != null, "Corpse was not reloaded at tick 250");
            context.assertTrue(!reloaded.isRemoved(), "Corpse disappeared early");
            List<CorpseEntity> corpses = TestSupport.entitiesInside(context, interior, CorpseEntity.class);
            context.assertTrue(corpses.size() == 1 && corpses.get(0) == reloaded,
                    "Enclosure must hold only the reloaded corpse, found "
                            + TestSupport.describeEntities(corpses));
            List<Zombie> zombies = TestSupport.entitiesInside(context, interior, Zombie.class);
            context.assertTrue(zombies.isEmpty(),
                    "Zombie rose early: " + TestSupport.describeEntities(zombies));
        });
        context.runAfterDelay(603, () -> {
            CorpseEntity reloaded = reloadedHolder[0];
            context.assertTrue(reloaded != null, "Corpse was not reloaded at tick 250");
            context.assertTrue(reloaded.isRemoved(), "Expired corpse remained alive");
            List<CorpseEntity> corpses = TestSupport.entitiesInside(context, interior, CorpseEntity.class);
            context.assertTrue(corpses.isEmpty(),
                    "Expired corpse remained: " + TestSupport.describeEntities(corpses));
            List<FeralEntity> ferals = TestSupport.entitiesInside(context, interior, FeralEntity.class);
            context.assertTrue(ferals.size() == 1,
                    "Expected exactly one feral cow at the original deadline after reload, found "
                            + TestSupport.describeEntities(ferals));
            List<Zombie> risen = TestSupport.entitiesInside(context, interior, Zombie.class);
            context.assertTrue(risen.size() == 1,
                    "Expected exactly one zombie at the original deadline after reload, found "
                            + TestSupport.describeEntities(risen));
            FeralEntity feral = ferals.get(0);
            context.assertTrue(feral.species() == EntityType.COW,
                    "A cow corpse must rise as a feral that keeps the cow body, got " + feral.species());
            List<ItemEntity> items = TestSupport.entitiesInside(context, interior, ItemEntity.class);
            context.assertTrue(items.isEmpty(),
                    "Expired corpse released loot: " + TestSupport.describeEntities(items));
            Player player = TestSupport.mockSurvivalPlayer(context);
            context.assertTrue(feral.getAttributeValue(
                            net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) > 0.3,
                    "Risen zombie must move faster than an ordinary zombie");
            player.setPos(feral.position());
            float health = player.getHealth();
            context.assertTrue(feral.canAttack(player)
                            && TestSupport.hurtTarget(feral, context.getLevel(), player)
                            && player.getHealth() < health,
                    "Risen zombie must be hostile to a survival player");
            context.succeed();
        });
    }

    public void feralKeepsItsSpeciesThroughSaveAndLoad(net.minecraft.gametest.framework.GameTestHelper context) {
        FeralEntity feral = TestSupport.createFeral(context.getLevel());
        context.assertTrue(feral != null, "Feral entity type must create an entity");
        feral.setSpecies(EntityType.getKey(EntityType.HORSE));
        CompoundTag saved = TestSupport.saveFull(context, feral);
        FeralEntity loaded = (FeralEntity) TestSupport.loadFull(Carrionwake.FERAL, saved, context.getLevel());
        context.assertTrue(loaded.species() == EntityType.HORSE, "Loaded feral must keep its species");
        context.assertTrue(loaded.getBbWidth() == EntityType.HORSE.getWidth()
                        && loaded.getBbHeight() == EntityType.HORSE.getHeight(),
                "Loaded feral must take its species' size");
        context.succeed();
    }

    public void babyCorpseRisesAsASmallFeral(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        context.setBlock(SITE.below(), Blocks.STONE);
        Cow calf = TestSupport.spawnMob(context, EntityType.COW, SITE);
        calf.setBaby(true);
        float calfWidth = calf.getBbWidth();
        TestSupport.kill(context, calf, calf.damageSources().generic());
        List<CorpseEntity> corpses = TestSupport.entitiesInside(context, interior, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Baby cow should leave a corpse by default");
        expire(corpses.get(0), context);
        List<FeralEntity> risen = TestSupport.entitiesInside(context, interior, FeralEntity.class);
        context.assertTrue(risen.size() == 1 && risen.get(0).isBaby(), "A calf corpse must rise as a baby feral");
        FeralEntity loaded = TestSupport.createFeral(context.getLevel());
        CompoundTag data = TestSupport.saveWithoutId(risen.get(0), context.getLevel());
        TestSupport.loadWithoutId(loaded, data, context.getLevel());
        context.assertTrue(loaded.isBaby() && loaded.getBbWidth() == calfWidth,
                "A baby feral must keep the calf's size through save and load");
        context.succeed();
    }

    public void corpseFallsWhenItsSupportIsRemoved(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        // Isolate the support above the template floor. A cow spans more than one floor block.
        BlockPos support = SITE.above(3);
        context.setBlock(support, Blocks.STONE);
        BlockPos start = context.absolutePos(support.above());
        corpse.setPos(start.getX() + 0.5, start.getY(), start.getZ() + 0.5);
        double startY = corpse.getY();
        corpse.tick();
        context.assertTrue(corpse.onGround() && corpse.getY() == startY,
                "Corpse must settle on the isolated block");
        context.setBlock(support, Blocks.AIR);
        corpse.tick();
        context.assertTrue(corpse.getY() < startY, "Corpse must fall with its support gone");
        context.succeed();
    }

    public void corpseFloatsInWater(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        BlockPos center = new BlockPos(3, 1, 3);
        CorpseEntity corpse = killCowAt(context, center);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                context.setBlock(center.below().offset(dx, 0, dz), Blocks.STONE);
                boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                context.setBlock(center.offset(dx, 0, dz), wall ? Blocks.STONE : Blocks.WATER);
                context.setBlock(center.offset(dx, 1, dz), wall ? Blocks.STONE : Blocks.WATER);
            }
        }
        double startY = corpse.getY();
        context.runAfterDelay(40, () -> {
            context.assertTrue(!corpse.isRemoved(), "Floating corpse must survive its harvest window");
            context.assertTrue(corpse.getY() > startY + 0.2,
                    "Corpse must float upward in water (start=" + startY + ", now=" + corpse.getY()
                            + ", touching=" + corpse.isInWater() + ")");
        });
        double[] restY = new double[1];
        context.runAfterDelay(120, () -> restY[0] = corpse.getY());
        for (int tick = 121; tick <= 140; tick++) {
            context.runAfterDelay(tick, () -> {
                context.assertTrue(
                        corpse.isInWater() && Math.abs(corpse.getY() - restY[0]) < 0.01,
                        "Floating corpse must come to rest in the water, not bob out of it (rest=" + restY[0]
                                + ", now=" + corpse.getY() + ", touching=" + corpse.isInWater() + ")");
            });
        }
        context.runAfterDelay(141, context::succeed);
    }

    public void tamedWolfCorpseKeepsItsCollar(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        CarrionConfig config = CarrionConfig.defaults();
        config.tamedAnimalsLeaveCorpses = true;
        Carrionwake.setConfig(config);
        context.setBlock(SITE.below(), Blocks.STONE);
        Wolf wolf = TestSupport.spawnMob(context, EntityType.WOLF, SITE);
        TestSupport.setTamed(wolf, true);
        TestSupport.setWolfCollar(wolf, DyeColor.RED);
        TestSupport.kill(context, wolf, wolf.damageSources().generic());
        CorpseEntity corpse = reload(context, nearby(context, CorpseEntity.class).get(0));
        context.assertTrue(corpse.appearance() instanceof Wolf model
                        && model.isTame() && model.getCollarColor() == DyeColor.RED,
                "Saved tamed wolf corpse lost its red collar");
        Carrionwake.resetConfig();
        context.succeed();
    }

    public void deadSheepKeepsItsFleece(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        Sheep sheep = TestSupport.spawnMob(context, EntityType.SHEEP, SITE);
        sheep.setColor(DyeColor.PURPLE);
        TestSupport.kill(context, sheep, sheep.damageSources().generic());
        CorpseEntity corpse = reload(context, nearby(context, CorpseEntity.class).get(0));
        context.assertTrue(corpse.appearance() instanceof Sheep model && model.getColor() == DyeColor.PURPLE,
                "Saved sheep corpse lost its purple fleece");
        context.succeed();
    }

    public void feralZombieHealthMatchesAnimalSize(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        CorpseEntity cowCorpse = killCow(context);
        expire(cowCorpse, context);
        List<Zombie> cowZombies = TestSupport.entitiesInside(context, interior, Zombie.class);
        context.assertTrue(cowZombies.size() == 1, "Cow corpse must rise as one zombie");
        context.assertTrue(cowZombies.get(0).getAttributeValue(
                        net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) == 26.0,
                "Cow-sized feral zombie should have 26 health");
        cowZombies.forEach(Entity::discard);

        context.setBlock(SITE.below(), Blocks.STONE);
        var chicken = TestSupport.spawnMob(context, EntityType.CHICKEN, SITE);
        TestSupport.kill(context, chicken, chicken.damageSources().generic());
        List<CorpseEntity> chickenCorpses = TestSupport.entitiesInside(context, interior, CorpseEntity.class);
        context.assertTrue(chickenCorpses.size() == 1, "Chicken death must leave one corpse");
        expire(chickenCorpses.get(0), context);
        List<Zombie> chickenZombies = TestSupport.entitiesInside(context, interior, Zombie.class);
        context.assertTrue(chickenZombies.size() == 1, "Chicken corpse must rise as one zombie");
        context.assertTrue(chickenZombies.get(0).getAttributeValue(
                        net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) == 15.0,
                "Chicken-sized feral zombie should have 15 health");
        context.succeed();
    }

    public void camelsLeaveABodyUnlessSaddled(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        var saddled = TestSupport.spawnMob(context, EntityType.CAMEL, ENCLOSURE_CENTER);
        saddled.setBaby(false);
        TestSupport.saddleHorse(saddled);
        TestSupport.kill(context, saddled, saddled.damageSources().generic());
        List<CorpseEntity> saddledCorpses = TestSupport.entitiesInside(context, interior, CorpseEntity.class);
        context.assertTrue(saddledCorpses.isEmpty(),
                "A saddled camel must leave no corpse: " + TestSupport.describeEntities(saddledCorpses));
        context.assertTrue(TestSupport.countInside(context, interior, Items.SADDLE) > 0,
                "A saddled camel must still drop its saddle");
        TestSupport.entitiesInside(context, interior, ItemEntity.class).forEach(Entity::discard);

        var camel = TestSupport.spawnMob(context, EntityType.CAMEL, ENCLOSURE_CENTER);
        camel.setBaby(false);
        TestSupport.kill(context, camel, camel.damageSources().generic());
        List<CorpseEntity> corpses = TestSupport.entitiesInside(context, interior, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1,
                "An unsaddled camel must leave one corpse, found " + TestSupport.describeEntities(corpses));
        expire(corpses.get(0), context);
        List<FeralEntity> ferals = TestSupport.entitiesInside(context, interior, FeralEntity.class);
        context.assertTrue(ferals.size() == 1 && ferals.get(0).species() == EntityType.CAMEL,
                "An unsaddled camel must rise as one feral camel, found "
                        + TestSupport.describeEntities(ferals));
        context.succeed();
    }

    public void configControlsWindowAndFeralSpeed(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        CarrionConfig config = CarrionConfig.defaults();
        config.harvestSeconds = 1;
        config.feralZombieSpeed = 0.45;
        Carrionwake.setConfig(config);
        CorpseEntity corpse = killCow(context);
        context.runAfterDelay(10, () -> context.assertTrue(!corpse.isRemoved(),
                "Corpse expired before its one second window"));
        context.runAfterDelay(25, () -> {
            context.assertTrue(corpse.isRemoved(), "Configured one second corpse must be gone by 25 ticks");
            List<Zombie> zombies = nearby(context, Zombie.class);
            context.assertTrue(zombies.size() == 1, "Expired corpse must still rise");
            context.assertTrue(Math.abs(zombies.get(0).getAttributeValue(
                    net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) - 0.45) < 0.0001,
                    "Configured feral zombie speed must apply");
            Carrionwake.resetConfig();
            context.succeed();
        });
    }

    public void tamedPetsNeedTheConfigFlag(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        context.setBlock(SITE.below(), Blocks.STONE);
        Wolf tameWolf = TestSupport.spawnMob(context, EntityType.WOLF, SITE);
        TestSupport.setTamed(tameWolf, true);
        TestSupport.kill(context, tameWolf, tameWolf.damageSources().generic());
        context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(),
                "Tamed wolf left a corpse with the default config");

        Wolf wildWolf = TestSupport.spawnMob(context, EntityType.WOLF, SITE);
        TestSupport.kill(context, wildWolf, wildWolf.damageSources().generic());
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Wild wolf should leave one corpse");
        corpses.forEach(Entity::discard);

        CarrionConfig config = CarrionConfig.defaults();
        config.tamedAnimalsLeaveCorpses = true;
        Carrionwake.setConfig(config);
        Wolf pet = TestSupport.spawnMob(context, EntityType.WOLF, SITE);
        TestSupport.setTamed(pet, true);
        TestSupport.kill(context, pet, pet.damageSources().generic());
        context.assertTrue(nearby(context, CorpseEntity.class).size() == 1,
                "Tamed wolf should leave a corpse when the config allows it");
        Carrionwake.resetConfig();
        context.succeed();
    }

    public void babyAnimalsLeaveEmptyCorpsesUnlessDisabled(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        context.setBlock(SITE.below(), Blocks.STONE);
        Cow calf = TestSupport.spawnMob(context, EntityType.COW, SITE);
        calf.setBaby(true);
        TestSupport.kill(context, calf, calf.damageSources().generic());
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Baby cow should leave an empty corpse by default");
        TestSupport.interact(corpses.get(0), TestSupport.mockSurvivalPlayer(context), InteractionHand.MAIN_HAND);
        context.assertTrue(nearby(context, ItemEntity.class).isEmpty(), "Baby corpse must not release loot");

        CarrionConfig config = CarrionConfig.defaults();
        config.babyAnimalsLeaveCorpses = false;
        Carrionwake.setConfig(config);
        Cow secondCalf = TestSupport.spawnMob(context, EntityType.COW, SITE);
        secondCalf.setBaby(true);
        TestSupport.kill(context, secondCalf, secondCalf.damageSources().generic());
        context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(),
                "Baby cow should leave no corpse when the config disables it");
        Carrionwake.resetConfig();
        context.succeed();
    }

    public void harvestAndRiseGrantAdvancements(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        ServerPlayer player = TestSupport.mockCreativeServerPlayer(context);
        BlockPos absolute = context.absolutePos(SITE);
        player.setPos(absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 0.5);

        CorpseEntity harvested = killCow(context);
        TestSupport.interact(harvested, player, InteractionHand.MAIN_HAND);
        context.assertTrue(advancementDone(player, "still_fresh"), "Harvesting must grant Still Fresh");
        context.assertTrue(advancementDone(player, "root"), "Harvesting must grant the root advancement");

        CorpseEntity abandoned = killCow(context);
        CompoundTag expired = TestSupport.saveWithoutId(abandoned, context.getLevel());
        expired.putLong("Deadline", context.getLevel().getGameTime());
        TestSupport.loadWithoutId(abandoned, expired, context.getLevel());
        TestSupport.interact(abandoned, player, InteractionHand.MAIN_HAND);
        context.assertTrue(advancementDone(player, "wake_the_dead"), "A rise must grant Wake the Dead");
        context.succeed();
    }

    public void expiredCorpseDecaysInPeaceful(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        CorpseEntity corpse = killCow(context);
        CompoundTag data = TestSupport.saveWithoutId(corpse, context.getLevel());
        data.putLong("Deadline", context.getLevel().getGameTime());
        TestSupport.loadWithoutId(corpse, data, context.getLevel());
        var server = context.getLevel().getServer();
        Difficulty initial = context.getLevel().getDifficulty();
        try {
            server.setDifficulty(Difficulty.PEACEFUL, true);
            corpse.tick();
            context.assertTrue(corpse.isRemoved(), "Expired corpse remained in Peaceful");
            List<Zombie> zombies = TestSupport.entitiesInside(context, interior, Zombie.class);
            context.assertTrue(zombies.isEmpty(),
                    "Spawned a zombie in Peaceful: " + TestSupport.describeEntities(zombies));
        } finally {
            server.setDifficulty(initial, true);
        }
        context.succeed();
    }

    public void fireCooksTheLootAndStopsTheRise(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        burnCow(context, killCow(context), SITE);
        CorpseEntity straddling = killCowAt(context, ENCLOSURE_CENTER);
        BlockPos edge = context.absolutePos(ENCLOSURE_CENTER);
        straddling.setPos(edge.getX() + 0.01, edge.getY(), edge.getZ() + 0.5);
        burnCow(context, straddling, ENCLOSURE_CENTER.west());
        // Let real item ticks run in persistent fire before checking what the player can collect.
        context.runAfterDelay(60, () -> {
            context.assertTrue(context.getBlockState(SITE).is(Blocks.FIRE), "The original fire must still burn");
            context.assertTrue(TestSupport.countInside(context, new AABB(context.absolutePos(SITE)).inflate(1),
                    Items.COOKED_BEEF) > 0,
                    "Cooked beef must survive beside the fire");
            context.assertTrue(TestSupport.countInside(context, new AABB(edge), Items.COOKED_BEEF) > 0,
                    "Drops from a corpse straddling fire must stay clear of the flames");
            context.assertTrue(TestSupport.countInside(context, interior, Items.BEEF) == 0,
                    "No raw beef may survive the fire");
            List<Zombie> zombies = TestSupport.entitiesInside(context, interior, Zombie.class);
            context.assertTrue(zombies.isEmpty(),
                    "A burnt corpse must not rise: " + TestSupport.describeEntities(zombies));
            context.succeed();
        });
    }

    private static void burnCow(net.minecraft.gametest.framework.GameTestHelper context, CorpseEntity corpse,
            BlockPos fire) {
        context.setBlock(fire.below(), Blocks.NETHERRACK);
        context.setBlock(fire, Blocks.FIRE);
        TestSupport.ignite(corpse, 5);
        corpse.tick();
        context.assertFalse(corpse.isRemoved(), "A burning corpse smoulders before it is consumed");
        for (int i = 0; i < 40 && !corpse.isRemoved(); i++) {
            corpse.tick();
        }
        context.assertTrue(corpse.isRemoved(), "A burning corpse must be consumed");
    }

    public void lavaDestroysTheCorpseAndItsLoot(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        CorpseEntity corpse = killCow(context);
        context.setBlock(SITE, Blocks.LAVA);
        corpse.tick();
        context.assertTrue(corpse.isRemoved(), "Lava must consume the corpse");
        List<ItemEntity> items = TestSupport.entitiesInside(context, interior, ItemEntity.class);
        context.assertTrue(items.isEmpty(), "Lava must destroy the loot: " + TestSupport.describeEntities(items));
        List<Zombie> zombies = TestSupport.entitiesInside(context, interior, Zombie.class);
        context.assertTrue(zombies.isEmpty(),
                "A corpse in lava must not rise: " + TestSupport.describeEntities(zombies));
        context.succeed();
    }

    public void fireIsIgnoredWhenConfigDisablesIt(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        CarrionConfig config = CarrionConfig.defaults();
        config.fireCooksCorpses = false;
        Carrionwake.setConfig(config);
        CorpseEntity corpse = killCow(context);
        TestSupport.ignite(corpse, 5);
        corpse.tick();
        context.assertTrue(!corpse.isRemoved(), "Fire must leave the corpse alone when the config disables it");
        Carrionwake.resetConfig();
        context.succeed();
    }

    public void countdownShowsOnlyToAPlayerAimingAtTheCorpse(
            net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        ServerPlayer player = TestSupport.mockCreativeServerPlayer(context);
        Vec3 at = corpse.position().add(0.0, 0.3, 3.0);
        player.setPos(at.x, at.y + 0.5, at.z);
        Vec3 eye = player.getEyePosition();
        Vec3 target = corpse.position().add(0.0, 0.3, 0.0);
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        player.setXRot((float) (-(net.minecraft.util.Mth.atan2(dy, horizontal) * 180.0F / (float) Math.PI)));
        player.setYRot((float) (net.minecraft.util.Mth.atan2(dz, dx) * 180.0F / (float) Math.PI) - 90.0F);
        player.setYHeadRot(player.getYRot());
        var server = context.getLevel().getServer();
        Difficulty initial = context.getLevel().getDifficulty();
        try {
            for (Difficulty difficulty : List.of(Difficulty.NORMAL, Difficulty.PEACEFUL)) {
                server.setDifficulty(difficulty, true);
                Component hint = corpse.countdownHint(player);
                String expected = difficulty == Difficulty.PEACEFUL
                        ? "message.carrionwake.decay" : "message.carrionwake.countdown";
                context.assertTrue(hint != null && hint.getContents() instanceof TranslatableContents content
                                && content.getKey().equals(expected)
                                && content.getArgs()[0] instanceof Integer seconds && seconds >= 29 && seconds <= 30,
                        "Expected " + expected + " with about 30 seconds left, got " + hint);
            }
        } finally {
            server.setDifficulty(initial, true);
        }
        BlockPos wall = BlockPos.containing(player.getEyePosition().add(corpse.position()).scale(0.5));
        var level = context.getLevel();
        var before = level.getBlockState(wall);
        level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        context.assertTrue(corpse.countdownHint(player) == null, "A wall in the way must hide the countdown");
        level.setBlockAndUpdate(wall, Blocks.GLASS.defaultBlockState());
        context.assertTrue(corpse.countdownHint(player) != null, "Glass must not hide the countdown");
        level.setBlockAndUpdate(wall, before);
        player.setYRot(player.getYRot() + 90.0F);
        player.setYHeadRot(player.getYRot());
        context.assertTrue(corpse.countdownHint(player) == null, "A player facing away must see no countdown");
        context.succeed();
    }

    public void tagsDecideWhichMobsLeaveCorpses(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        context.setBlock(SITE.below(), Blocks.STONE);
        var pig = TestSupport.spawnMob(context, EntityType.PIG, SITE);
        TestSupport.kill(context, pig, pig.damageSources().generic());
        context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(), "A pig in no_corpse must drop normally");
        context.assertTrue(countOnGround(context, Items.PORKCHOP) > 0, "A pig in no_corpse must drop its porkchops");

        var golem = TestSupport.spawnMob(context, EntityType.IRON_GOLEM, SITE);
        TestSupport.kill(context, golem, golem.damageSources().generic());
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "An iron golem in leaves_corpse must leave a corpse");
        TestSupport.interact(corpses.get(0), TestSupport.mockSurvivalPlayer(context), InteractionHand.MAIN_HAND);
        context.assertTrue(countOnGround(context, Items.IRON_INGOT) > 0,
                "The golem corpse must release its iron");
        context.succeed();
    }

    public void feralZombieIsNamedAfterItsAnimal(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        CorpseEntity corpse = killCow(context);
        expire(corpse, context);
        List<Zombie> zombies = TestSupport.entitiesInside(context, interior, Zombie.class);
        context.assertTrue(zombies.size() == 1, "The cow corpse must rise");
        Component name = zombies.get(0).getCustomName();
        context.assertTrue(name != null && name.getContents() instanceof TranslatableContents content
                        && content.getKey().equals("entity.carrionwake.feral")
                        && content.getArgs()[0] instanceof Component animal
                        && animal.getContents() instanceof TranslatableContents animalName
                        && animalName.getKey().equals("entity.minecraft.cow"),
                "The risen zombie must be named Feral Cow, got " + name);
        context.succeed();
    }

    private static CorpseEntity killCow(net.minecraft.gametest.framework.GameTestHelper context) {
        return killCowAt(context, SITE);
    }

    private static CorpseEntity killCowAt(net.minecraft.gametest.framework.GameTestHelper context, BlockPos pos) {
        context.setBlock(pos.below(), Blocks.STONE);
        Cow cow = TestSupport.spawnMob(context, EntityType.COW, pos);
        TestSupport.kill(context, cow, cow.damageSources().generic());
        List<CorpseEntity> corpses = context.getLevel().getEntitiesOfClass(CorpseEntity.class,
                new AABB(context.absolutePos(pos)), Entity::isAlive);
        context.assertTrue(corpses.size() == 1, "Cow death must leave exactly one corpse");
        return corpses.get(0);
    }

    static void expire(CorpseEntity corpse, net.minecraft.gametest.framework.GameTestHelper context) {
        CompoundTag data = TestSupport.saveWithoutId(corpse, context.getLevel());
        data.putLong("Deadline", context.getLevel().getGameTime());
        TestSupport.loadWithoutId(corpse, data, context.getLevel());
        corpse.tick();
    }

    static boolean advancementDone(ServerPlayer player, String path) {
        return TestSupport.advancementDone(player, path);
    }

    static CorpseEntity reload(net.minecraft.gametest.framework.GameTestHelper context, CorpseEntity original) {
        CompoundTag saved = TestSupport.saveFull(context, original);
        original.discard();
        Entity loaded = TestSupport.loadFull(Carrionwake.CORPSE, saved, context.getLevel());
        context.assertTrue(loaded instanceof CorpseEntity && context.getLevel().addFreshEntity(loaded),
                "Serialized corpse must reload in the world");
        return (CorpseEntity) loaded;
    }

    private static int countOnGround(net.minecraft.gametest.framework.GameTestHelper context, Item item) {
        return nearby(context, ItemEntity.class).stream().map(ItemEntity::getItem)
                .filter(stack -> stack.getItem() == item).mapToInt(ItemStack::getCount).sum();
    }


    private static <T extends Entity> List<T> nearby(net.minecraft.gametest.framework.GameTestHelper context,
            Class<T> type) {
        AABB bounds = new AABB(context.absolutePos(SITE)).inflate(1.5);
        return context.getLevel().getEntitiesOfClass(type, bounds, Entity::isAlive);
    }
}
