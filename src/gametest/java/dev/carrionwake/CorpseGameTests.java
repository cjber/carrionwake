package dev.carrionwake;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;

public final class CorpseGameTests implements FabricGameTest {
    private static final BlockPos SITE = new BlockPos(1, 1, 1);

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 640)
    public void harvestedCorpsePaysOnceAndNeverRises(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        PlayerEntity player = context.createMockSurvivalPlayer();
        context.assertTrue(nearby(context, ItemEntity.class).isEmpty(), "Death released loot before harvest");
        CorpseEntity restored = reload(context, corpse);
        restored.interact(player, Hand.MAIN_HAND);
        int beef = countOnGround(context, Items.BEEF);
        context.assertTrue(beef > 0, "Harvested cow must release its beef after reload");
        context.assertTrue(restored.isRemoved(), "Harvested corpse must disappear");
        restored.interact(player, Hand.MAIN_HAND);
        context.assertTrue(countOnGround(context, Items.BEEF) == beef, "Second interaction duplicated the harvest");
        context.waitAndRun(605, () -> {
            context.assertTrue(nearby(context, ZombieEntity.class).isEmpty(), "Harvest spawned a zombie");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void harvestReleasesAllRolledLoot(TestContext context) {
        Carrionwake.resetConfig();
        context.setBlockState(SITE.down(), Blocks.STONE);
        SheepEntity sheep = context.spawnMob(EntityType.SHEEP, SITE);
        sheep.setColor(DyeColor.WHITE);
        sheep.damage(sheep.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Sheep death must leave one corpse");
        corpses.get(0).interact(context.createMockSurvivalPlayer(), Hand.MAIN_HAND);
        context.assertTrue(countOnGround(context, Items.MUTTON) > 0, "Sheep corpse must release mutton");
        context.assertTrue(countOnGround(context, Items.WHITE_WOOL) > 0, "Sheep corpse must release its wool");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void deathStillDropsExperienceAndSaddles(TestContext context) {
        Carrionwake.resetConfig();
        context.setBlockState(SITE.down(), Blocks.STONE);
        PlayerEntity killer = context.createMockSurvivalPlayer();
        CowEntity cow = context.spawnMob(EntityType.COW, SITE);
        cow.damage(cow.getDamageSources().playerAttack(killer), Float.MAX_VALUE);
        context.assertTrue(nearby(context, CorpseEntity.class).size() == 1, "Cow death must leave one corpse");
        context.assertTrue(!nearby(context, ExperienceOrbEntity.class).isEmpty(),
                "Experience must still drop when the corpse is formed");

        HorseEntity horse = context.spawnMob(EntityType.HORSE, SITE);
        horse.saddle(SoundCategory.NEUTRAL);
        horse.damage(horse.getDamageSources().generic(), Float.MAX_VALUE);
        int saddles = countOnGround(context, Items.SADDLE);
        context.assertTrue(saddles > 0, "A saddled horse must drop its saddle on death");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 640)
    public void unharvestedCorpseKeepsDeadlineAndRises(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        context.waitAndRun(250, () -> reload(context, corpse));
        context.waitAndRun(590, () -> {
            context.assertTrue(nearby(context, CorpseEntity.class).size() == 1, "Corpse disappeared early");
            context.assertTrue(nearby(context, ZombieEntity.class).isEmpty(), "Zombie rose early");
        });
        context.waitAndRun(603, () -> {
            context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(), "Expired corpse remained");
            List<ZombieEntity> risen = nearby(context, ZombieEntity.class);
            context.assertTrue(risen.size() == 1, "Expected one zombie at the original deadline after reload");
            context.assertTrue(risen.get(0) instanceof FeralEntity feral && feral.species() == EntityType.COW,
                    "A cow corpse must rise as a feral that keeps the cow body");
            context.assertTrue(nearby(context, ItemEntity.class).isEmpty(), "Expired corpse released loot");
            PlayerEntity player = context.createMockSurvivalPlayer();
            ZombieEntity zombie = risen.get(0);
            context.assertTrue(zombie.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) > 0.3,
                    "Risen zombie must move faster than an ordinary zombie");
            player.setPosition(zombie.getPos());
            float health = player.getHealth();
            context.assertTrue(zombie.canTarget(player) && zombie.tryAttack(player) && player.getHealth() < health,
                    "Risen zombie must be hostile to a survival player");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void feralKeepsItsSpeciesThroughSaveAndLoad(TestContext context) {
        FeralEntity feral = Carrionwake.FERAL.create(context.getWorld());
        context.assertTrue(feral != null, "Feral entity type must create an entity");
        feral.setSpecies(EntityType.getId(EntityType.HORSE));
        NbtCompound saved = new NbtCompound();
        feral.writeNbt(saved);
        FeralEntity loaded = Carrionwake.FERAL.create(context.getWorld());
        loaded.readNbt(saved);
        context.assertTrue(loaded.species() == EntityType.HORSE, "Loaded feral must keep its species");
        context.assertTrue(loaded.getWidth() == EntityType.HORSE.getWidth()
                        && loaded.getHeight() == EntityType.HORSE.getHeight(),
                "Loaded feral must take its species' size");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void babyCorpseRisesAsASmallFeral(TestContext context) {
        Carrionwake.resetConfig();
        context.setBlockState(SITE.down(), Blocks.STONE);
        CowEntity calf = context.spawnMob(EntityType.COW, SITE);
        calf.setBaby(true);
        float calfWidth = calf.getWidth();
        calf.damage(calf.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Baby cow should leave a corpse by default");
        expire(corpses.get(0), context);
        List<FeralEntity> risen = nearby(context, FeralEntity.class);
        context.assertTrue(risen.size() == 1 && risen.get(0).isBaby(), "A calf corpse must rise as a baby feral");
        FeralEntity loaded = Carrionwake.FERAL.create(context.getWorld());
        loaded.readNbt(risen.get(0).writeNbt(new NbtCompound()));
        context.assertTrue(loaded.isBaby() && loaded.getWidth() == calfWidth,
                "A baby feral must keep the calf's size through save and load");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void corpseFallsWhenItsSupportIsRemoved(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        // Isolate the support above the template floor. A cow spans more than one floor block.
        BlockPos support = SITE.up(3);
        context.setBlockState(support, Blocks.STONE);
        BlockPos start = context.getAbsolutePos(support.up());
        corpse.setPosition(start.getX() + 0.5, start.getY(), start.getZ() + 0.5);
        double startY = corpse.getY();
        context.waitAndRun(5, () -> {
            context.assertTrue(corpse.isOnGround(), "Corpse must settle on the isolated block");
            context.setBlockState(support, Blocks.AIR);
        });
        context.waitAndRun(15, () -> {
            context.assertTrue(corpse.getY() < startY, "Corpse must fall with its support gone");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 160)
    public void corpseFloatsInWater(TestContext context) {
        Carrionwake.resetConfig();
        BlockPos center = new BlockPos(3, 1, 3);
        CorpseEntity corpse = killCowAt(context, center);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                context.setBlockState(center.down().add(dx, 0, dz), Blocks.STONE);
                boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                context.setBlockState(center.add(dx, 0, dz), wall ? Blocks.STONE : Blocks.WATER);
                context.setBlockState(center.add(dx, 1, dz), wall ? Blocks.STONE : Blocks.WATER);
            }
        }
        double startY = corpse.getY();
        context.waitAndRun(40, () -> {
            context.assertTrue(!corpse.isRemoved(), "Floating corpse must survive its harvest window");
            context.assertTrue(corpse.getY() > startY + 0.2,
                    "Corpse must float upward in water (start=" + startY + ", now=" + corpse.getY()
                            + ", touching=" + corpse.isTouchingWater() + ")");
        });
        double[] restY = new double[1];
        context.waitAndRun(120, () -> restY[0] = corpse.getY());
        for (int tick = 121; tick <= 140; tick++) {
            context.waitAndRun(tick, () -> context.assertTrue(
                    corpse.isTouchingWater() && Math.abs(corpse.getY() - restY[0]) < 0.01,
                    "Floating corpse must come to rest in the water, not bob out of it (rest=" + restY[0]
                            + ", now=" + corpse.getY() + ", touching=" + corpse.isTouchingWater() + ")"));
        }
        context.waitAndRun(141, context::complete);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void tamedWolfCorpseKeepsItsCollar(TestContext context) {
        Carrionwake.resetConfig();
        CarrionConfig config = CarrionConfig.defaults();
        config.tamedAnimalsLeaveCorpses = true;
        Carrionwake.setConfig(config);
        context.setBlockState(SITE.down(), Blocks.STONE);
        WolfEntity wolf = context.spawnMob(EntityType.WOLF, SITE);
        wolf.setTamed(true);
        wolf.setCollarColor(DyeColor.RED);
        wolf.damage(wolf.getDamageSources().generic(), Float.MAX_VALUE);
        CorpseEntity corpse = reload(context, nearby(context, CorpseEntity.class).get(0));
        context.assertTrue(corpse.appearance() instanceof WolfEntity model
                && model.isTamed() && model.getCollarColor() == DyeColor.RED,
                "Saved tamed wolf corpse lost its red collar");
        Carrionwake.resetConfig();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void deadSheepKeepsItsFleece(TestContext context) {
        Carrionwake.resetConfig();
        SheepEntity sheep = context.spawnMob(EntityType.SHEEP, SITE);
        sheep.setColor(DyeColor.PURPLE);
        sheep.damage(sheep.getDamageSources().generic(), Float.MAX_VALUE);
        CorpseEntity corpse = reload(context, nearby(context, CorpseEntity.class).get(0));
        context.assertTrue(corpse.appearance() instanceof SheepEntity model && model.getColor() == DyeColor.PURPLE,
                "Saved sheep corpse lost its purple fleece");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void feralZombieHealthMatchesAnimalSize(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity cowCorpse = killCow(context);
        expire(cowCorpse, context);
        List<ZombieEntity> cowZombies = nearby(context, ZombieEntity.class);
        context.assertTrue(cowZombies.size() == 1, "Cow corpse must rise as one zombie");
        context.assertTrue(cowZombies.get(0).getAttributeValue(EntityAttributes.GENERIC_MAX_HEALTH) == 26.0,
                "Cow-sized feral zombie should have 26 health");
        cowZombies.forEach(Entity::discard);

        context.setBlockState(SITE.down(), Blocks.STONE);
        var chicken = context.spawnMob(EntityType.CHICKEN, SITE);
        chicken.damage(chicken.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> chickenCorpses = nearby(context, CorpseEntity.class);
        context.assertTrue(chickenCorpses.size() == 1, "Chicken death must leave one corpse");
        expire(chickenCorpses.get(0), context);
        List<ZombieEntity> chickenZombies = nearby(context, ZombieEntity.class);
        context.assertTrue(chickenZombies.size() == 1, "Chicken corpse must rise as one zombie");
        context.assertTrue(chickenZombies.get(0).getAttributeValue(EntityAttributes.GENERIC_MAX_HEALTH) == 15.0,
                "Chicken-sized feral zombie should have 15 health");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 60, batchId = "config_window")
    public void configControlsWindowAndFeralSpeed(TestContext context) {
        Carrionwake.resetConfig();
        CarrionConfig config = CarrionConfig.defaults();
        config.harvestSeconds = 1;
        config.feralZombieSpeed = 0.45;
        Carrionwake.setConfig(config);
        CorpseEntity corpse = killCow(context);
        context.waitAndRun(10, () -> context.assertTrue(!corpse.isRemoved(),
                "Corpse expired before its one second window"));
        context.waitAndRun(25, () -> {
            context.assertTrue(corpse.isRemoved(), "Configured one second corpse must be gone by 25 ticks");
            List<ZombieEntity> zombies = nearby(context, ZombieEntity.class);
            context.assertTrue(zombies.size() == 1, "Expired corpse must still rise");
            context.assertTrue(Math.abs(
                    zombies.get(0).getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) - 0.45) < 0.0001,
                    "Configured feral zombie speed must apply");
            Carrionwake.resetConfig();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "config_tamed")
    public void tamedPetsNeedTheConfigFlag(TestContext context) {
        Carrionwake.resetConfig();
        context.setBlockState(SITE.down(), Blocks.STONE);
        WolfEntity tameWolf = context.spawnMob(EntityType.WOLF, SITE);
        tameWolf.setTamed(true);
        tameWolf.damage(tameWolf.getDamageSources().generic(), Float.MAX_VALUE);
        context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(),
                "Tamed wolf left a corpse with the default config");

        WolfEntity wildWolf = context.spawnMob(EntityType.WOLF, SITE);
        wildWolf.damage(wildWolf.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Wild wolf should leave one corpse");
        corpses.forEach(Entity::discard);

        CarrionConfig config = CarrionConfig.defaults();
        config.tamedAnimalsLeaveCorpses = true;
        Carrionwake.setConfig(config);
        WolfEntity pet = context.spawnMob(EntityType.WOLF, SITE);
        pet.setTamed(true);
        pet.damage(pet.getDamageSources().generic(), Float.MAX_VALUE);
        context.assertTrue(nearby(context, CorpseEntity.class).size() == 1,
                "Tamed wolf should leave a corpse when the config allows it");
        Carrionwake.resetConfig();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "config_baby")
    public void babyAnimalsLeaveEmptyCorpsesUnlessDisabled(TestContext context) {
        Carrionwake.resetConfig();
        context.setBlockState(SITE.down(), Blocks.STONE);
        CowEntity calf = context.spawnMob(EntityType.COW, SITE);
        calf.setBaby(true);
        calf.damage(calf.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Baby cow should leave an empty corpse by default");
        corpses.get(0).interact(context.createMockSurvivalPlayer(), Hand.MAIN_HAND);
        context.assertTrue(nearby(context, ItemEntity.class).isEmpty(), "Baby corpse must not release loot");

        CarrionConfig config = CarrionConfig.defaults();
        config.babyAnimalsLeaveCorpses = false;
        Carrionwake.setConfig(config);
        CowEntity secondCalf = context.spawnMob(EntityType.COW, SITE);
        secondCalf.setBaby(true);
        secondCalf.damage(secondCalf.getDamageSources().generic(), Float.MAX_VALUE);
        context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(),
                "Baby cow should leave no corpse when the config disables it");
        Carrionwake.resetConfig();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void harvestAndRiseGrantAdvancements(TestContext context) {
        Carrionwake.resetConfig();
        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        BlockPos absolute = context.getAbsolutePos(SITE);
        player.setPosition(absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 0.5);

        CorpseEntity harvested = killCow(context);
        harvested.interact(player, Hand.MAIN_HAND);
        context.assertTrue(advancementDone(player, "still_fresh"), "Harvesting must grant Still Fresh");
        context.assertTrue(advancementDone(player, "root"), "Harvesting must grant the root advancement");

        CorpseEntity abandoned = killCow(context);
        expire(abandoned, context);
        context.assertTrue(advancementDone(player, "wake_the_dead"), "A rise must grant Wake the Dead");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void expiredCorpseDecaysInPeaceful(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        NbtCompound data = corpse.writeNbt(new NbtCompound());
        data.putLong("Deadline", context.getWorld().getTime());
        corpse.readNbt(data);
        var server = context.getWorld().getServer();
        Difficulty initial = context.getWorld().getDifficulty();
        try {
            server.setDifficulty(Difficulty.PEACEFUL, true);
            corpse.tick();
            context.assertTrue(corpse.isRemoved(), "Expired corpse remained in Peaceful");
            context.assertTrue(nearby(context, ZombieEntity.class).isEmpty(), "Spawned a zombie in Peaceful");
        } finally {
            server.setDifficulty(initial, true);
        }
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void fireCooksTheLootAndStopsTheRise(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        corpse.setOnFireFor(5);
        corpse.tick();
        context.assertFalse(corpse.isRemoved(), "A burning corpse smoulders before it is consumed");
        for (int i = 0; i < 40 && !corpse.isRemoved(); i++) {
            corpse.tick();
        }
        context.assertTrue(corpse.isRemoved(), "A burning corpse must be consumed");
        context.assertTrue(countOnGround(context, Items.COOKED_BEEF) > 0, "Fire must cook the beef");
        context.assertTrue(countOnGround(context, Items.BEEF) == 0, "No raw beef may survive the fire");
        context.assertTrue(nearby(context, ZombieEntity.class).isEmpty(), "A burnt corpse must not rise");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void lavaDestroysTheCorpseAndItsLoot(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        context.setBlockState(SITE, Blocks.LAVA);
        corpse.tick();
        context.assertTrue(corpse.isRemoved(), "Lava must consume the corpse");
        context.assertTrue(nearby(context, ItemEntity.class).isEmpty(), "Lava must destroy the loot");
        context.assertTrue(nearby(context, ZombieEntity.class).isEmpty(), "A corpse in lava must not rise");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "config_fire")
    public void fireIsIgnoredWhenConfigDisablesIt(TestContext context) {
        Carrionwake.resetConfig();
        CarrionConfig config = CarrionConfig.defaults();
        config.fireCooksCorpses = false;
        Carrionwake.setConfig(config);
        CorpseEntity corpse = killCow(context);
        corpse.setOnFireFor(5);
        corpse.tick();
        context.assertTrue(!corpse.isRemoved(), "Fire must leave the corpse alone when the config disables it");
        Carrionwake.resetConfig();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void countdownShowsOnlyToAPlayerAimingAtTheCorpse(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        Vec3d at = corpse.getPos().add(0.0, 0.3, 3.0);
        player.setPosition(at.x, at.y + 0.5, at.z);
        player.lookAt(EntityAnchor.EYES, corpse.getPos().add(0.0, 0.3, 0.0));
        Text hint = corpse.countdownHint(player);
        context.assertTrue(hint != null && hint.getContent() instanceof TranslatableTextContent content
                && content.getKey().equals("message.carrionwake.countdown")
                && content.getArgs()[0] instanceof Integer seconds && seconds >= 29 && seconds <= 30,
                "A player aiming at a fresh corpse must read about 30 seconds left, got " + hint);
        player.setYaw(player.getYaw() + 90.0F);
        player.setHeadYaw(player.getYaw());
        context.assertTrue(corpse.countdownHint(player) == null, "A player facing away must see no countdown");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void tagsDecideWhichMobsLeaveCorpses(TestContext context) {
        Carrionwake.resetConfig();
        context.setBlockState(SITE.down(), Blocks.STONE);
        var pig = context.spawnMob(EntityType.PIG, SITE);
        pig.damage(pig.getDamageSources().generic(), Float.MAX_VALUE);
        context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(), "A pig in no_corpse must drop normally");
        context.assertTrue(countOnGround(context, Items.PORKCHOP) > 0, "A pig in no_corpse must drop its porkchops");

        var golem = context.spawnMob(EntityType.IRON_GOLEM, SITE);
        golem.damage(golem.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "An iron golem in leaves_corpse must leave a corpse");
        corpses.get(0).interact(context.createMockSurvivalPlayer(), Hand.MAIN_HAND);
        context.assertTrue(countOnGround(context, Items.IRON_INGOT) > 0, "The golem corpse must release its iron");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void feralZombieIsNamedAfterItsAnimal(TestContext context) {
        Carrionwake.resetConfig();
        CorpseEntity corpse = killCow(context);
        expire(corpse, context);
        List<ZombieEntity> zombies = nearby(context, ZombieEntity.class);
        context.assertTrue(zombies.size() == 1, "The cow corpse must rise");
        Text name = zombies.get(0).getCustomName();
        context.assertTrue(name != null && name.getContent() instanceof TranslatableTextContent content
                && content.getKey().equals("entity.carrionwake.feral")
                && content.getArgs()[0] instanceof Text animal
                && animal.getContent() instanceof TranslatableTextContent animalName
                && animalName.getKey().equals("entity.minecraft.cow"),
                "The risen zombie must be named Feral Cow, got " + name);
        context.complete();
    }

    private static CorpseEntity killCow(TestContext context) {
        return killCowAt(context, SITE);
    }

    private static CorpseEntity killCowAt(TestContext context, BlockPos pos) {
        context.setBlockState(pos.down(), Blocks.STONE);
        CowEntity cow = context.spawnMob(EntityType.COW, pos);
        cow.damage(cow.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = context.getWorld().getEntitiesByClass(CorpseEntity.class,
                new Box(context.getAbsolutePos(pos)).expand(1.5), Entity::isAlive);
        context.assertTrue(corpses.size() == 1, "Cow death must leave exactly one corpse");
        return corpses.get(0);
    }

    private static void expire(CorpseEntity corpse, TestContext context) {
        NbtCompound data = corpse.writeNbt(new NbtCompound());
        data.putLong("Deadline", context.getWorld().getTime());
        corpse.readNbt(data);
        corpse.tick();
    }

    private static boolean advancementDone(ServerPlayerEntity player, String path) {
        Advancement advancement = player.getServer().getAdvancementLoader()
                .get(new Identifier("carrionwake", path));
        if (advancement == null) return false;
        AdvancementProgress progress = player.getAdvancementTracker().getProgress(advancement);
        return progress.isDone();
    }

    private static CorpseEntity reload(TestContext context, CorpseEntity original) {
        NbtCompound saved = new NbtCompound();
        context.assertTrue(original.saveNbt(saved), "Corpse must serialize");
        original.discard();
        Entity loaded = EntityType.getEntityFromNbt(saved, context.getWorld()).orElseThrow();
        context.assertTrue(loaded instanceof CorpseEntity && context.getWorld().spawnEntity(loaded),
                "Serialized corpse must reload in the world");
        return (CorpseEntity) loaded;
    }

    private static int countOnGround(TestContext context, Item item) {
        return nearby(context, ItemEntity.class).stream().map(ItemEntity::getStack)
                .filter(stack -> stack.isOf(item)).mapToInt(stack -> stack.getCount()).sum();
    }

    private static <T extends Entity> List<T> nearby(TestContext context, Class<T> type) {
        Box bounds = new Box(context.getAbsolutePos(SITE)).expand(1.5);
        return context.getWorld().getEntitiesByClass(type, bounds, Entity::isAlive);
    }
}
