package dev.carrionwake.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
//? if >=1.21.11 {
/*import com.mojang.serialization.MapCodec;
import dev.carrionwake.Ids;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Rotation;
*///?}

@Mod("carrionwake_gametest")
public final class CarrionwakeNeoForgeGameTests {
    public CarrionwakeNeoForgeGameTests(IEventBus modBus) {
        modBus.addListener(this::onRegisterGameTests);
    }

    //? if >=1.21.11 {
    /*@SuppressWarnings({"rawtypes", "unchecked"})
    private void onRegisterGameTests(net.neoforged.neoforge.event.RegisterGameTestsEvent event) {
        Holder defaultEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "default"),
                new TestEnvironmentDefinition.AllOf());
        Holder configWindowEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "config_window"),
                new TestEnvironmentDefinition.AllOf());
        Holder configTamedEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "config_tamed"),
                new TestEnvironmentDefinition.AllOf());
        Holder configBabyEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "config_baby"),
                new TestEnvironmentDefinition.AllOf());
        Holder configFireEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "config_fire"),
                new TestEnvironmentDefinition.AllOf());
        Holder huntingEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "hunting"),
                new TestEnvironmentDefinition.AllOf());
        Holder huntingPetsEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "hunting_pets"),
                new TestEnvironmentDefinition.AllOf());
        Holder configHuntingEnv = event.registerEnvironment(Ids.of("carrionwake_gametest", "config_hunting"),
                new TestEnvironmentDefinition.AllOf());
        NeoForgeGameTests tests = new NeoForgeGameTests();
        register(event, defaultEnv, "corpse_game_tests/harvested_corpse_pays_once_and_never_rises", 640, tests::harvestedCorpsePaysOnceAndNeverRises);
        register(event, defaultEnv, "corpse_game_tests/harvest_releases_all_rolled_loot", 100, tests::harvestReleasesAllRolledLoot);
        register(event, defaultEnv, "corpse_game_tests/death_still_drops_experience_and_saddles", 100, tests::deathStillDropsExperienceAndSaddles);
        register(event, defaultEnv, "corpse_game_tests/unharvested_corpse_keeps_deadline_and_rises", 640, tests::unharvestedCorpseKeepsDeadlineAndRises);
        register(event, defaultEnv, "corpse_game_tests/feral_keeps_its_species_through_save_and_load", 100, tests::feralKeepsItsSpeciesThroughSaveAndLoad);
        register(event, defaultEnv, "corpse_game_tests/baby_corpse_rises_as_a_small_feral", 100, tests::babyCorpseRisesAsASmallFeral);
        register(event, defaultEnv, "corpse_game_tests/corpse_falls_when_its_support_is_removed", 100, tests::corpseFallsWhenItsSupportIsRemoved);
        register(event, defaultEnv, "corpse_game_tests/corpse_floats_in_water", 160, tests::corpseFloatsInWater);
        register(event, defaultEnv, "corpse_game_tests/tamed_wolf_corpse_keeps_its_collar", 100, tests::tamedWolfCorpseKeepsItsCollar);
        register(event, defaultEnv, "corpse_game_tests/dead_sheep_keeps_its_fleece", 100, tests::deadSheepKeepsItsFleece);
        register(event, defaultEnv, "corpse_game_tests/feral_zombie_health_matches_animal_size", 100, tests::feralZombieHealthMatchesAnimalSize);
        register(event, defaultEnv, "corpse_game_tests/camels_leave_a_body_unless_saddled", 100, tests::camelsLeaveABodyUnlessSaddled);
        register(event, configWindowEnv, "corpse_game_tests/config_controls_window_and_feral_speed", 60, tests::configControlsWindowAndFeralSpeed);
        register(event, configTamedEnv, "corpse_game_tests/tamed_pets_need_the_config_flag", 100, tests::tamedPetsNeedTheConfigFlag);
        register(event, configBabyEnv, "corpse_game_tests/baby_animals_leave_empty_corpses_unless_disabled", 100, tests::babyAnimalsLeaveEmptyCorpsesUnlessDisabled);
        register(event, defaultEnv, "corpse_game_tests/harvest_and_rise_grant_advancements", 100, tests::harvestAndRiseGrantAdvancements);
        register(event, defaultEnv, "corpse_game_tests/expired_corpse_decays_in_peaceful", 100, tests::expiredCorpseDecaysInPeaceful);
        register(event, defaultEnv, "corpse_game_tests/fire_cooks_the_loot_and_stops_the_rise", 100, tests::fireCooksTheLootAndStopsTheRise);
        register(event, defaultEnv, "corpse_game_tests/lava_destroys_the_corpse_and_its_loot", 100, tests::lavaDestroysTheCorpseAndItsLoot);
        register(event, configFireEnv, "corpse_game_tests/fire_is_ignored_when_config_disables_it", 100, tests::fireIsIgnoredWhenConfigDisablesIt);
        register(event, defaultEnv, "corpse_game_tests/countdown_shows_only_to_a_player_aiming_at_the_corpse", 100, tests::countdownShowsOnlyToAPlayerAimingAtTheCorpse);
        register(event, defaultEnv, "corpse_game_tests/tags_decide_which_mobs_leave_corpses", 100, tests::tagsDecideWhichMobsLeaveCorpses);
        register(event, defaultEnv, "corpse_game_tests/feral_zombie_is_named_after_its_animal", 100, tests::feralZombieIsNamedAfterItsAnimal);
        register(event, huntingEnv, "loop_game_tests/ferals_hunt_animals_that_leave_corpses", 100, tests::feralsHuntAnimalsThatLeaveCorpses);
        register(event, huntingPetsEnv, "loop_game_tests/ferals_leave_tamed_pets_alone", 200, tests::feralsLeaveTamedPetsAlone);
        register(event, configHuntingEnv, "loop_game_tests/ferals_leave_animals_alone_when_hunting_is_off", 80, tests::feralsLeaveAnimalsAloneWhenHuntingIsOff);
        register(event, defaultEnv, "loop_game_tests/animal_killed_by_a_feral_rises_soon", 260, tests::animalKilledByAFeralRisesSoon);
        register(event, defaultEnv, "loop_game_tests/ferals_drop_carrion_marrow", 100, tests::feralsDropCarrionMarrow);
        register(event, defaultEnv, "loop_game_tests/grave_salt_stops_the_rise_and_keeps_the_loot", 100, tests::graveSaltStopsTheRiseAndKeepsTheLoot);
        register(event, defaultEnv, "loop_game_tests/salting_grants_laid_to_rest", 100, tests::saltingGrantsLaidToRest);
        register(event, defaultEnv, "loop_game_tests/bone_broth_feeds_and_regenerates", 100, tests::boneBrothFeedsAndRegenerates);
        register(event, defaultEnv, "loop_game_tests/marrow_crafts_salt_and_broth", 100, tests::marrowCraftsSaltAndBroth);
        register(event, defaultEnv, "loop_game_tests/every_animal_that_leaves_a_corpse_has_one_risen_family", 100, tests::everyAnimalThatLeavesACorpseHasOneRisenFamily);
        register(event, defaultEnv, "loop_game_tests/animals_without_a_risen_body_drop_loot_normally", 100, tests::animalsWithoutARisenBodyDropLootNormally);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void register(net.neoforged.neoforge.event.RegisterGameTestsEvent event,
            Holder environment, String path, int maxTicks, Consumer<GameTestHelper> body) {
        TestData data = new TestData(environment, Ids.of("minecraft", "empty"), maxTicks, 0, true, Rotation.NONE);
        event.registerTest(Ids.of("carrionwake_gametest", path),
                testData -> new MethodGameTest(testData, body), data);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static final class MethodGameTest extends GameTestInstance {
        private final Consumer<GameTestHelper> body;

        private MethodGameTest(TestData data, Consumer<GameTestHelper> body) {
            super(data);
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return FunctionGameTestInstance.CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Carrionwake game test");
        }
    }
    *///?} else {
    private void onRegisterGameTests(net.neoforged.neoforge.event.RegisterGameTestsEvent event) {
        event.register(NeoForgeGameTests.class);
    }
    //?}
}
