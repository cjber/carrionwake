package dev.carrionwake.gametest.forge;

import dev.carrionwake.gametest.CorpseGameTests;
import dev.carrionwake.gametest.LoopGameTests;
import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class ForgeGameTests {
    private final CorpseGameTests corpse = new CorpseGameTests();
    private final LoopGameTests loop = new LoopGameTests();

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 640)
    public void harvestedCorpsePaysOnceAndNeverRises(GameTestHelper context) {
        corpse.harvestedCorpsePaysOnceAndNeverRises(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void harvestReleasesAllRolledLoot(GameTestHelper context) {
        corpse.harvestReleasesAllRolledLoot(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void deathStillDropsExperienceAndSaddles(GameTestHelper context) {
        corpse.deathStillDropsExperienceAndSaddles(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 640)
    public void unharvestedCorpseKeepsDeadlineAndRises(GameTestHelper context) {
        corpse.unharvestedCorpseKeepsDeadlineAndRises(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void feralKeepsItsSpeciesThroughSaveAndLoad(GameTestHelper context) {
        corpse.feralKeepsItsSpeciesThroughSaveAndLoad(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void babyCorpseRisesAsASmallFeral(GameTestHelper context) {
        corpse.babyCorpseRisesAsASmallFeral(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void corpseFallsWhenItsSupportIsRemoved(GameTestHelper context) {
        corpse.corpseFallsWhenItsSupportIsRemoved(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 160)
    public void corpseFloatsInWater(GameTestHelper context) {
        corpse.corpseFloatsInWater(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void tamedWolfCorpseKeepsItsCollar(GameTestHelper context) {
        corpse.tamedWolfCorpseKeepsItsCollar(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void deadSheepKeepsItsFleece(GameTestHelper context) {
        corpse.deadSheepKeepsItsFleece(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void feralZombieHealthMatchesAnimalSize(GameTestHelper context) {
        corpse.feralZombieHealthMatchesAnimalSize(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void camelsLeaveABodyUnlessSaddled(GameTestHelper context) {
        corpse.camelsLeaveABodyUnlessSaddled(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 60, batch = "config_window")
    public void configControlsWindowAndFeralSpeed(GameTestHelper context) {
        corpse.configControlsWindowAndFeralSpeed(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "config_tamed")
    public void tamedPetsNeedTheConfigFlag(GameTestHelper context) {
        corpse.tamedPetsNeedTheConfigFlag(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "config_baby")
    public void babyAnimalsLeaveEmptyCorpsesUnlessDisabled(GameTestHelper context) {
        corpse.babyAnimalsLeaveEmptyCorpsesUnlessDisabled(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void harvestAndRiseGrantAdvancements(GameTestHelper context) {
        corpse.harvestAndRiseGrantAdvancements(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void expiredCorpseDecaysInPeaceful(GameTestHelper context) {
        corpse.expiredCorpseDecaysInPeaceful(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void fireCooksTheLootAndStopsTheRise(GameTestHelper context) {
        corpse.fireCooksTheLootAndStopsTheRise(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void lavaDestroysTheCorpseAndItsLoot(GameTestHelper context) {
        corpse.lavaDestroysTheCorpseAndItsLoot(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "config_fire")
    public void fireIsIgnoredWhenConfigDisablesIt(GameTestHelper context) {
        corpse.fireIsIgnoredWhenConfigDisablesIt(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void countdownShowsOnlyToAPlayerAimingAtTheCorpse(GameTestHelper context) {
        corpse.countdownShowsOnlyToAPlayerAimingAtTheCorpse(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void tagsDecideWhichMobsLeaveCorpses(GameTestHelper context) {
        corpse.tagsDecideWhichMobsLeaveCorpses(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void feralZombieIsNamedAfterItsAnimal(GameTestHelper context) {
        corpse.feralZombieIsNamedAfterItsAnimal(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "hunting")
    public void feralsHuntAnimalsThatLeaveCorpses(GameTestHelper context) {
        loop.feralsHuntAnimalsThatLeaveCorpses(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200, batch = "hunting_pets")
    public void feralsLeaveTamedPetsAlone(GameTestHelper context) {
        loop.feralsLeaveTamedPetsAlone(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 80, batch = "config_hunting")
    public void feralsLeaveAnimalsAloneWhenHuntingIsOff(GameTestHelper context) {
        loop.feralsLeaveAnimalsAloneWhenHuntingIsOff(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 260)
    public void animalKilledByAFeralRisesSoon(GameTestHelper context) {
        loop.animalKilledByAFeralRisesSoon(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void feralsDropCarrionMarrow(GameTestHelper context) {
        loop.feralsDropCarrionMarrow(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void graveSaltStopsTheRiseAndKeepsTheLoot(GameTestHelper context) {
        loop.graveSaltStopsTheRiseAndKeepsTheLoot(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void saltingGrantsLaidToRest(GameTestHelper context) {
        loop.saltingGrantsLaidToRest(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void boneBrothFeedsAndRegenerates(GameTestHelper context) {
        loop.boneBrothFeedsAndRegenerates(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void marrowCraftsSaltAndBroth(GameTestHelper context) {
        loop.marrowCraftsSaltAndBroth(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void everyAnimalThatLeavesACorpseHasOneRisenFamily(GameTestHelper context) {
        loop.everyAnimalThatLeavesACorpseHasOneRisenFamily(context);
    }

    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
    public void animalsWithoutARisenBodyDropLootNormally(GameTestHelper context) {
        loop.animalsWithoutARisenBodyDropLootNormally(context);
    }

}
