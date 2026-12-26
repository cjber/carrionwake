package dev.carrionwake.gametest.fabric;

import dev.carrionwake.gametest.CorpseGameTests;
import dev.carrionwake.gametest.LoopGameTests;
import net.minecraft.gametest.framework.GameTestHelper;

public final class FabricGameTests {
    private final CorpseGameTests corpse = new CorpseGameTests();
    private final LoopGameTests loop = new LoopGameTests();

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 640, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 640)
    //?}
    public void harvestedCorpsePaysOnceAndNeverRises(GameTestHelper context) {
        corpse.harvestedCorpsePaysOnceAndNeverRises(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void harvestReleasesAllRolledLoot(GameTestHelper context) {
        corpse.harvestReleasesAllRolledLoot(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void deathStillDropsExperienceAndSaddles(GameTestHelper context) {
        corpse.deathStillDropsExperienceAndSaddles(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 640, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 640)
    //?}
    public void unharvestedCorpseKeepsDeadlineAndRises(GameTestHelper context) {
        corpse.unharvestedCorpseKeepsDeadlineAndRises(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void feralKeepsItsSpeciesThroughSaveAndLoad(GameTestHelper context) {
        corpse.feralKeepsItsSpeciesThroughSaveAndLoad(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void babyCorpseRisesAsASmallFeral(GameTestHelper context) {
        corpse.babyCorpseRisesAsASmallFeral(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void corpseFallsWhenItsSupportIsRemoved(GameTestHelper context) {
        corpse.corpseFallsWhenItsSupportIsRemoved(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 160, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 160)
    //?}
    public void corpseFloatsInWater(GameTestHelper context) {
        corpse.corpseFloatsInWater(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void tamedWolfCorpseKeepsItsCollar(GameTestHelper context) {
        corpse.tamedWolfCorpseKeepsItsCollar(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void deadSheepKeepsItsFleece(GameTestHelper context) {
        corpse.deadSheepKeepsItsFleece(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void feralZombieHealthMatchesAnimalSize(GameTestHelper context) {
        corpse.feralZombieHealthMatchesAnimalSize(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void camelsLeaveABodyUnlessSaddled(GameTestHelper context) {
        corpse.camelsLeaveABodyUnlessSaddled(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 60, environment = "carrionwake_gametest:config_window")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 60, batch = "config_window")
    //?}
    public void configControlsWindowAndFeralSpeed(GameTestHelper context) {
        corpse.configControlsWindowAndFeralSpeed(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:config_tamed")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "config_tamed")
    //?}
    public void tamedPetsNeedTheConfigFlag(GameTestHelper context) {
        corpse.tamedPetsNeedTheConfigFlag(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:config_baby")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "config_baby")
    //?}
    public void babyAnimalsLeaveEmptyCorpsesUnlessDisabled(GameTestHelper context) {
        corpse.babyAnimalsLeaveEmptyCorpsesUnlessDisabled(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void harvestAndRiseGrantAdvancements(GameTestHelper context) {
        corpse.harvestAndRiseGrantAdvancements(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void expiredCorpseDecaysInPeaceful(GameTestHelper context) {
        corpse.expiredCorpseDecaysInPeaceful(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void fireCooksTheLootAndStopsTheRise(GameTestHelper context) {
        corpse.fireCooksTheLootAndStopsTheRise(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void lavaDestroysTheCorpseAndItsLoot(GameTestHelper context) {
        corpse.lavaDestroysTheCorpseAndItsLoot(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:config_fire")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "config_fire")
    //?}
    public void fireIsIgnoredWhenConfigDisablesIt(GameTestHelper context) {
        corpse.fireIsIgnoredWhenConfigDisablesIt(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void countdownShowsOnlyToAPlayerAimingAtTheCorpse(GameTestHelper context) {
        corpse.countdownShowsOnlyToAPlayerAimingAtTheCorpse(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void tagsDecideWhichMobsLeaveCorpses(GameTestHelper context) {
        corpse.tagsDecideWhichMobsLeaveCorpses(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void feralZombieIsNamedAfterItsAnimal(GameTestHelper context) {
        corpse.feralZombieIsNamedAfterItsAnimal(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:hunting")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "hunting")
    //?}
    public void feralsHuntAnimalsThatLeaveCorpses(GameTestHelper context) {
        loop.feralsHuntAnimalsThatLeaveCorpses(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "carrionwake_gametest:hunting_pets")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 200, batch = "hunting_pets")
    //?}
    public void feralsLeaveTamedPetsAlone(GameTestHelper context) {
        loop.feralsLeaveTamedPetsAlone(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 80, environment = "carrionwake_gametest:config_hunting")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 80, batch = "config_hunting")
    //?}
    public void feralsLeaveAnimalsAloneWhenHuntingIsOff(GameTestHelper context) {
        loop.feralsLeaveAnimalsAloneWhenHuntingIsOff(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 260, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 260)
    //?}
    public void animalKilledByAFeralRisesSoon(GameTestHelper context) {
        loop.animalKilledByAFeralRisesSoon(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void feralsDropCarrionMarrow(GameTestHelper context) {
        loop.feralsDropCarrionMarrow(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void graveSaltStopsTheRiseAndKeepsTheLoot(GameTestHelper context) {
        loop.graveSaltStopsTheRiseAndKeepsTheLoot(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void saltingGrantsLaidToRest(GameTestHelper context) {
        loop.saltingGrantsLaidToRest(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void boneBrothFeedsAndRegenerates(GameTestHelper context) {
        loop.boneBrothFeedsAndRegenerates(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void marrowCraftsSaltAndBroth(GameTestHelper context) {
        loop.marrowCraftsSaltAndBroth(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void everyAnimalThatLeavesACorpseHasOneRisenFamily(GameTestHelper context) {
        loop.everyAnimalThatLeavesACorpseHasOneRisenFamily(context);
    }

    //? if >=1.21.11 {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "carrionwake_gametest:default")
    *///?} else {
    @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
    //?}
    public void animalsWithoutARisenBodyDropLootNormally(GameTestHelper context) {
        loop.animalsWithoutARisenBodyDropLootNormally(context);
    }

}
