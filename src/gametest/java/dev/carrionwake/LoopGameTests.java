package dev.carrionwake;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** The loop after a feral rises: it hunts, its kills rise fast, and what it drops keeps corpses down. */
public final class LoopGameTests implements FabricGameTest {
    private static final BlockPos SITE = new BlockPos(2, 1, 2);

    // Its own batch, so the feral cannot pick a cow from a neighbouring test.
    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "hunting")
    public void feralsHuntAnimalsThatLeaveCorpses(TestContext context) {
        Carrionwake.resetConfig();
        floor(context);
        FeralEntity feral = spawnFeral(context, SITE);
        CowEntity cow = context.spawnMob(EntityType.COW, SITE.east(2));
        context.addInstantFinalTask(() -> context.assertTrue(feral.getTarget() == cow, "A feral must hunt a nearby cow"));
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "hunting_pets", tickLimit = 80)
    public void feralsLeaveTamedPetsAlone(TestContext context) {
        Carrionwake.resetConfig();
        floor(context);
        FeralEntity feral = spawnFeral(context, SITE);
        WolfEntity wolf = context.spawnMob(EntityType.WOLF, SITE.east(2));
        wolf.setTamed(true);
        wolf.setOwner(context.createMockSurvivalPlayer());
        context.waitAndRun(70, () -> {
            context.assertTrue(feral.getTarget() != wolf, "A feral must leave a tamed wolf alone");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "config_hunting", tickLimit = 80)
    public void feralsLeaveAnimalsAloneWhenHuntingIsOff(TestContext context) {
        CarrionConfig config = CarrionConfig.defaults();
        config.feralsHuntAnimals = false;
        Carrionwake.setConfig(config);
        floor(context);
        FeralEntity feral = spawnFeral(context, SITE);
        context.spawnMob(EntityType.COW, SITE.east(2));
        context.waitAndRun(70, () -> {
            context.assertTrue(feral.getTarget() == null, "With feralsHuntAnimals off a feral must ignore animals");
            Carrionwake.resetConfig();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 260)
    public void animalKilledByAFeralRisesSoon(TestContext context) {
        Carrionwake.resetConfig();
        floor(context);
        FeralEntity feral = spawnFeral(context, SITE.west(2));
        feral.setSpecies(Registries.ENTITY_TYPE.getId(EntityType.PIG));
        feral.setAiDisabled(true);
        CowEntity cow = context.spawnMob(EntityType.COW, SITE);
        cow.setAiDisabled(true);
        cow.damage(cow.getDamageSources().mobAttack(feral), Float.MAX_VALUE);
        List<CorpseEntity> corpses = near(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1 && corpses.get(0).isBlighted(), "A feral's kill must leave a blighted corpse");
        CorpseEntity corpse = CorpseGameTests.reload(context, corpses.get(0));
        context.assertTrue(corpse.isBlighted(), "A blighted corpse must stay blighted through save and load");
        context.waitAndRun(190, () -> context.assertTrue(!corpse.isRemoved(), "Blighted corpse rose before ten seconds"));
        context.waitAndRun(210, () -> {
            context.assertTrue(corpse.isRemoved(), "Blighted corpse must rise after ten seconds");
            context.assertTrue(near(context, FeralEntity.class).stream().anyMatch(risen -> risen.species() == EntityType.COW),
                    "The blighted cow must rise as a feral cow");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void feralsDropCarrionMarrow(TestContext context) {
        Carrionwake.resetConfig();
        floor(context);
        PlayerEntity player = context.createMockSurvivalPlayer();
        FeralEntity feral = spawnFeral(context, SITE);
        feral.damage(feral.getDamageSources().playerAttack(player), Float.MAX_VALUE);
        context.assertTrue(count(context, Carrionwake.CARRION_MARROW) >= 1, "A feral must drop carrion marrow");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void graveSaltStopsTheRiseAndKeepsTheLoot(TestContext context) {
        Carrionwake.resetConfig();
        floor(context);
        CorpseEntity corpse = killCow(context);
        PlayerEntity player = context.createMockSurvivalPlayer();
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Carrionwake.GRAVE_SALT, 2));
        corpse.interact(player, Hand.MAIN_HAND);
        context.assertTrue(corpse.isSalted(), "Grave salt must salt the corpse");
        context.assertTrue(player.getStackInHand(Hand.MAIN_HAND).getCount() == 1, "Salting must use one grave salt");
        context.assertTrue(near(context, ItemEntity.class).isEmpty(), "Salting must not release the loot");

        CorpseEntity reloaded = CorpseGameTests.reload(context, corpse);
        context.assertTrue(reloaded.isSalted(), "A salted corpse must stay salted through save and load");
        CorpseGameTests.expire(reloaded, context);
        context.assertTrue(!reloaded.isRemoved() && near(context, ZombieEntity.class).isEmpty(),
                "A salted corpse must not rise after its deadline");

        player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        reloaded.interact(player, Hand.MAIN_HAND);
        context.assertTrue(reloaded.isRemoved() && count(context, Items.BEEF) > 0,
                "A salted corpse must still be harvested for its beef");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void saltingGrantsLaidToRest(TestContext context) {
        Carrionwake.resetConfig();
        floor(context);
        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        CorpseEntity corpse = killCow(context);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Carrionwake.GRAVE_SALT));
        corpse.interact(player, Hand.MAIN_HAND);
        context.assertTrue(CorpseGameTests.advancementDone(player, "laid_to_rest"), "Salting must grant Laid to Rest");
        context.assertTrue(player.getStackInHand(Hand.MAIN_HAND).getCount() == 1, "Creative salting keeps the salt");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void boneBrothFeedsAndRegenerates(TestContext context) {
        PlayerEntity player = context.createMockSurvivalPlayer();
        player.getHungerManager().setFoodLevel(4);
        ItemStack left = new ItemStack(Carrionwake.BONE_BROTH).finishUsing(context.getWorld(), player);
        context.assertTrue(player.getHungerManager().getFoodLevel() == 10, "Bone broth must restore six hunger");
        context.assertTrue(player.hasStatusEffect(StatusEffects.REGENERATION), "Bone broth must give Regeneration");
        context.assertTrue(left.isOf(Items.BOWL), "Bone broth must leave its bowl");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void marrowCraftsSaltAndBroth(TestContext context) {
        assertRecipe(context, "grave_salt", Carrionwake.GRAVE_SALT, 2, Carrionwake.CARRION_MARROW, Items.BONE_MEAL);
        assertRecipe(context, "bone_broth", Carrionwake.BONE_BROTH, 1,
                Carrionwake.CARRION_MARROW, Items.BROWN_MUSHROOM, Items.BOWL);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void everyAnimalThatLeavesACorpseHasOneRisenFamily(TestContext context) {
        for (EntityType<?> type : Registries.ENTITY_TYPE) {
            if (type.isIn(CorpseEntity.NO_CORPSE) || !(type.create(context.getWorld()) instanceof AnimalEntity)) {
                continue;
            }
            long families = Arrays.stream(FeralFamily.values()).filter(f -> type.isIn(f.tag())).count();
            context.assertTrue(families == 1, Registries.ENTITY_TYPE.getId(type) + " must rise as exactly one family, has "
                    + families);
        }
        context.assertTrue(FeralFamily.of(EntityType.MOOSHROOM) == FeralFamily.COW
                && FeralFamily.of(EntityType.CAMEL) == FeralFamily.HORSE
                && FeralFamily.of(EntityType.PARROT) == FeralFamily.FOWL
                && FeralFamily.of(EntityType.POLAR_BEAR) == FeralFamily.BEAR
                && FeralFamily.of(EntityType.PANDA) == FeralFamily.BEAR
                && FeralFamily.of(EntityType.IRON_GOLEM) == FeralFamily.HOUND,
                "Tagged species take their family and anything else rises as a hound");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void animalsWithoutARisenBodyDropLootNormally(TestContext context) {
        Carrionwake.resetConfig();
        floor(context);
        for (EntityType<?> type : List.of(EntityType.BEE, EntityType.AXOLOTL, EntityType.FROG, EntityType.TURTLE,
                EntityType.STRIDER, EntityType.SNIFFER)) {
            context.assertTrue(type.isIn(CorpseEntity.NO_CORPSE), Registries.ENTITY_TYPE.getId(type) + " must be no_corpse");
        }
        var strider = context.spawnMob(EntityType.STRIDER, SITE);
        strider.damage(strider.getDamageSources().generic(), Float.MAX_VALUE);
        context.assertTrue(near(context, CorpseEntity.class).isEmpty(), "A strider must not leave a corpse");
        context.assertTrue(count(context, Items.STRING) > 0, "A strider must drop its string");
        context.complete();
    }

    private static void assertRecipe(TestContext context, String path, Item result, int count, Item... inputs) {
        Recipe<?> recipe = context.getWorld().getRecipeManager().get(new Identifier(Carrionwake.MOD_ID, path))
                .orElse(null);
        context.assertTrue(recipe != null, "Missing recipe " + path);
        ItemStack output = recipe.getOutput(context.getWorld().getRegistryManager());
        context.assertTrue(output.isOf(result) && output.getCount() == count, path + " makes the wrong output");
        context.assertTrue(recipe.getIngredients().size() == inputs.length, path + " has the wrong ingredient count");
        for (int index = 0; index < inputs.length; index++) {
            context.assertTrue(recipe.getIngredients().get(index).test(new ItemStack(inputs[index])),
                    path + " must take " + inputs[index]);
        }
    }

    private static void floor(TestContext context) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                context.setBlockState(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
    }

    private static FeralEntity spawnFeral(TestContext context, BlockPos pos) {
        FeralEntity feral = context.spawnEntity(Carrionwake.FERAL, pos);
        feral.setSpecies(Registries.ENTITY_TYPE.getId(EntityType.COW));
        return feral;
    }

    private static CorpseEntity killCow(TestContext context) {
        CowEntity cow = context.spawnMob(EntityType.COW, SITE);
        cow.damage(cow.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = near(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Cow death must leave exactly one corpse");
        return corpses.get(0);
    }

    private static int count(TestContext context, Item item) {
        return near(context, ItemEntity.class).stream().map(ItemEntity::getStack)
                .filter(stack -> stack.isOf(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static <T extends Entity> List<T> near(TestContext context, Class<T> type) {
        return context.getWorld().getEntitiesByClass(type, new Box(context.getAbsolutePos(SITE)).expand(3.5),
                Entity::isAlive);
    }
}
