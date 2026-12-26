package dev.carrionwake.gametest;

import java.util.Arrays;
import java.util.List;
import dev.carrionwake.CarrionConfig;
import dev.carrionwake.Carrionwake;
import dev.carrionwake.CorpseEntity;
import dev.carrionwake.FeralEntity;
import dev.carrionwake.FeralFamily;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** The loop after a feral rises: it hunts, its kills rise fast, and what it drops keeps corpses down. */
@SuppressWarnings("deprecation")
public final class LoopGameTests {
    private static final BlockPos SITE = new BlockPos(2, 1, 2);
    private static final BlockPos ENCLOSURE_CENTER = new BlockPos(3, 1, 3);

    // Its own batch, so the feral cannot pick a cow from a neighbouring test.
    public void feralsHuntAnimalsThatLeaveCorpses(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        floor(context);
        FeralEntity feral = spawnFeral(context, SITE);
        Cow cow = TestSupport.spawnMob(context, EntityType.COW, SITE.east(2));
        context.succeedWhen(() -> context.assertTrue(feral.getTarget() == cow, "A feral must hunt a nearby cow"));
    }

    public void feralsLeaveTamedPetsAlone(net.minecraft.gametest.framework.GameTestHelper context) {
        // With pets leaving bodies, only the pet rule itself keeps ferals off them.
        CarrionConfig config = CarrionConfig.defaults();
        config.tamedAnimalsLeaveCorpses = true;
        Carrionwake.setConfig(config);
        floor(context);
        FeralEntity feral = spawnFeral(context, SITE);
        Wolf wolf = TestSupport.spawnMob(context, EntityType.WOLF, SITE.east(2));
        TestSupport.setTamed(wolf, true);
        TestSupport.setWolfOwner(wolf, TestSupport.mockSurvivalPlayer(context));
        BlockPos camelSpot = SITE.west(1).north(1);
        Camel saddledCamel = TestSupport.spawnMob(context, EntityType.CAMEL, camelSpot);
        saddledCamel.setBaby(false);
        TestSupport.saddleHorse(saddledCamel);
        context.runAfterDelay(70, () -> {
            context.assertTrue(feral.getTarget() != wolf, "A feral must leave a tamed wolf alone");
            context.assertTrue(feral.getTarget() != saddledCamel,
                    "A feral must leave a saddled camel alone");
            saddledCamel.discard();
            Camel camel = TestSupport.spawnMob(context, EntityType.CAMEL, camelSpot);
            camel.setBaby(false);
            context.succeedWhen(() -> {
                context.assertTrue(feral.getTarget() == camel, "A feral must hunt an unsaddled camel");
                Carrionwake.resetConfig();
            });
        });
    }

    public void feralsLeaveAnimalsAloneWhenHuntingIsOff(net.minecraft.gametest.framework.GameTestHelper context) {
        CarrionConfig config = CarrionConfig.defaults();
        config.feralsHuntAnimals = false;
        Carrionwake.setConfig(config);
        floor(context);
        FeralEntity feral = spawnFeral(context, SITE);
        TestSupport.spawnMob(context, EntityType.COW, SITE.east(2));
        context.runAfterDelay(70, () -> {
            context.assertTrue(feral.getTarget() == null, "With feralsHuntAnimals off a feral must ignore animals");
            Carrionwake.resetConfig();
            context.succeed();
        });
    }

    public void animalKilledByAFeralRisesSoon(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        floor(context);
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        FeralEntity feral = spawnFeral(context, SITE.west(1));
        feral.setSpecies(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.PIG));
        feral.setNoAi(true);
        Cow cow = TestSupport.spawnMob(context, EntityType.COW, SITE);
        cow.setNoAi(true);
        TestSupport.kill(context, cow, cow.damageSources().mobAttack(feral));
        List<CorpseEntity> corpses = TestSupport.entitiesInside(context, interior, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1 && corpses.get(0).isBlighted(),
                "A feral's kill must leave a blighted corpse");
        CorpseEntity corpse = CorpseGameTests.reload(context, corpses.get(0));
        context.assertTrue(corpse.isBlighted(), "A blighted corpse must stay blighted through save and load");
        context.runAfterDelay(190, () -> {
            context.assertTrue(!corpse.isRemoved(), "Blighted corpse rose before ten seconds");
            List<FeralEntity> early = cowFerals(context, interior);
            context.assertTrue(early.isEmpty(),
                    "Blighted cow rose early: " + TestSupport.describeEntities(early));
        });
        context.runAfterDelay(210, () -> {
            context.assertTrue(corpse.isRemoved(), "Blighted corpse must rise after ten seconds");
            List<FeralEntity> risen = cowFerals(context, interior);
            context.assertTrue(risen.size() == 1,
                    "The blighted cow must rise as exactly one feral cow, found "
                            + TestSupport.describeEntities(risen));
            context.succeed();
        });
    }

    public void feralsDropCarrionMarrow(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        floor(context);
        Player player = TestSupport.mockSurvivalPlayer(context);
        FeralEntity feral = spawnFeral(context, SITE);
        TestSupport.kill(context, feral, feral.damageSources().playerAttack(player));
        context.assertTrue(count(context, Carrionwake.CARRION_MARROW) >= 1, "A feral must drop carrion marrow");
        context.succeed();
    }

    public void graveSaltStopsTheRiseAndKeepsTheLoot(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        floor(context);
        AABB interior = TestSupport.buildEnclosure(context, ENCLOSURE_CENTER);
        CorpseEntity corpse = killCow(context);
        Player player = TestSupport.mockSurvivalPlayer(context);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Carrionwake.GRAVE_SALT, 2));
        TestSupport.interact(corpse, player, InteractionHand.MAIN_HAND);
        context.assertTrue(corpse.isSalted(), "Grave salt must salt the corpse");
        context.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1,
                "Salting must use one grave salt");
        context.assertTrue(TestSupport.entitiesInside(context, interior, ItemEntity.class).isEmpty(),
                "Salting must not release the loot");

        CorpseEntity reloaded = CorpseGameTests.reload(context, corpse);
        context.assertTrue(reloaded.isSalted(), "A salted corpse must stay salted through save and load");
        CorpseGameTests.expire(reloaded, context);
        List<Zombie> zombies = TestSupport.entitiesInside(context, interior, Zombie.class);
        context.assertTrue(!reloaded.isRemoved() && zombies.isEmpty(),
                "A salted corpse must not rise after its deadline: " + TestSupport.describeEntities(zombies));

        TestSupport.interact(reloaded, player, InteractionHand.MAIN_HAND);
        context.assertTrue(!reloaded.isRemoved() && TestSupport.countInside(context, interior, Items.BEEF) == 0,
                "Grave salt on a salted corpse must leave it in place");
        context.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1,
                "Grave salt on a salted corpse must use no salt");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        TestSupport.interact(reloaded, player, InteractionHand.MAIN_HAND);
        context.assertTrue(reloaded.isRemoved() && TestSupport.countInside(context, interior, Items.BEEF) > 0,
                "A salted corpse must still be harvested for its beef");
        context.succeed();
    }

    public void saltingGrantsLaidToRest(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        floor(context);
        ServerPlayer player = TestSupport.mockCreativeServerPlayer(context);
        CorpseEntity corpse = killCow(context);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Carrionwake.GRAVE_SALT));
        TestSupport.interact(corpse, player, InteractionHand.MAIN_HAND);
        context.assertTrue(CorpseGameTests.advancementDone(player, "laid_to_rest"), "Salting must grant Laid to Rest");
        context.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1,
                "Creative salting keeps the salt");
        context.succeed();
    }

    public void boneBrothFeedsAndRegenerates(net.minecraft.gametest.framework.GameTestHelper context) {
        Player player = TestSupport.mockSurvivalPlayer(context);
        player.getFoodData().setFoodLevel(4);
        ItemStack left = new ItemStack(Carrionwake.BONE_BROTH).finishUsingItem(context.getLevel(), player);
        context.assertTrue(player.getFoodData().getFoodLevel() == 10, "Bone broth must restore six hunger");
        context.assertTrue(player.hasEffect(MobEffects.REGENERATION), "Bone broth must give Regeneration");
        context.assertTrue(left.getItem() == Items.BOWL, "Bone broth must leave its bowl");
        context.succeed();
    }

    public void marrowCraftsSaltAndBroth(net.minecraft.gametest.framework.GameTestHelper context) {
        TestSupport.assertRecipe(context, "grave_salt", Carrionwake.GRAVE_SALT, 2,
                Carrionwake.CARRION_MARROW, Items.BONE_MEAL);
        TestSupport.assertRecipe(context, "bone_broth", Carrionwake.BONE_BROTH, 1,
                Carrionwake.CARRION_MARROW, Items.BROWN_MUSHROOM, Items.BOWL);
        context.succeed();
    }

    public void everyAnimalThatLeavesACorpseHasOneRisenFamily(
            net.minecraft.gametest.framework.GameTestHelper context) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (FeralFamily.isType(type, CorpseEntity.NO_CORPSE)
                    || !(TestSupport.createEntity(type, context.getLevel()) instanceof Animal)) {
                continue;
            }
            long families = Arrays.stream(FeralFamily.values())
                    .filter(family -> FeralFamily.isType(type, family.tag())).count();
            context.assertTrue(families == 1, BuiltInRegistries.ENTITY_TYPE.getKey(type)
                    + " must rise as exactly one family, has " + families);
        }
        context.assertTrue(FeralFamily.of(EntityType.MOOSHROOM) == FeralFamily.COW
                        && FeralFamily.of(EntityType.CAMEL) == FeralFamily.HORSE
                        && FeralFamily.of(EntityType.PARROT) == FeralFamily.FOWL
                        && FeralFamily.of(EntityType.POLAR_BEAR) == FeralFamily.BEAR
                        && FeralFamily.of(EntityType.PANDA) == FeralFamily.BEAR
                        && FeralFamily.of(EntityType.IRON_GOLEM) == FeralFamily.HOUND,
                "Tagged species take their family and anything else rises as a hound");
        context.succeed();
    }

    public void animalsWithoutARisenBodyDropLootNormally(net.minecraft.gametest.framework.GameTestHelper context) {
        Carrionwake.resetConfig();
        floor(context);
        for (EntityType<?> type : List.of(EntityType.BEE, EntityType.AXOLOTL, EntityType.FROG, EntityType.TURTLE,
                EntityType.STRIDER, EntityType.SNIFFER)) {
            context.assertTrue(FeralFamily.isType(type, CorpseEntity.NO_CORPSE),
                    BuiltInRegistries.ENTITY_TYPE.getKey(type) + " must be no_corpse");
        }
        var strider = TestSupport.spawnMob(context, EntityType.STRIDER, SITE);
        TestSupport.kill(context, strider, strider.damageSources().generic());
        context.assertTrue(near(context, CorpseEntity.class).isEmpty(), "A strider must not leave a corpse");
        context.assertTrue(count(context, Items.STRING) > 0, "A strider must drop its string");
        context.succeed();
    }

    private static void floor(net.minecraft.gametest.framework.GameTestHelper context) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                context.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
    }

    private static FeralEntity spawnFeral(net.minecraft.gametest.framework.GameTestHelper context, BlockPos pos) {
        FeralEntity feral = context.spawn(Carrionwake.FERAL, pos);
        feral.setSpecies(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.COW));
        return feral;
    }

    private static CorpseEntity killCow(net.minecraft.gametest.framework.GameTestHelper context) {
        Cow cow = TestSupport.spawnMob(context, EntityType.COW, SITE);
        TestSupport.kill(context, cow, cow.damageSources().generic());
        List<CorpseEntity> corpses = context.getLevel().getEntitiesOfClass(CorpseEntity.class,
                new AABB(context.absolutePos(SITE)), Entity::isAlive);
        context.assertTrue(corpses.size() == 1, "Cow death must leave exactly one corpse");
        return corpses.get(0);
    }

    private static int count(net.minecraft.gametest.framework.GameTestHelper context, Item item) {
        return near(context, ItemEntity.class).stream().map(ItemEntity::getItem)
                .filter(stack -> stack.getItem() == item).mapToInt(ItemStack::getCount).sum();
    }


    private static List<FeralEntity> cowFerals(net.minecraft.gametest.framework.GameTestHelper context, AABB bounds) {
        return TestSupport.entitiesInside(context, bounds, FeralEntity.class).stream()
                .filter(feral -> feral.species() == EntityType.COW).toList();
    }

    private static <T extends Entity> List<T> near(net.minecraft.gametest.framework.GameTestHelper context,
            Class<T> type) {
        return context.getLevel().getEntitiesOfClass(type,
                new AABB(context.absolutePos(SITE)).inflate(3.5), Entity::isAlive);
    }
}
