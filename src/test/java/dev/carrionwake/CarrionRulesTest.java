package dev.carrionwake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CarrionRulesTest {
    @Test
    void deadlineUsesConfiguredSeconds() {
        assertEquals(1600L, CarrionRules.deadline(1000L, 30));
        assertEquals(1020L, CarrionRules.deadline(1000L, 1));
        assertEquals(13000L, CarrionRules.deadline(1000L, 600));
    }

    @Test
    void feralZombieHealthScalesWithAnimalSize() {
        assertEquals(26.0, CarrionRules.feralZombieHealth(0.9F, 1.4F));
        assertEquals(25.0, CarrionRules.feralZombieHealth(0.9F, 1.3F));
        assertEquals(21.0, CarrionRules.feralZombieHealth(0.9F, 0.9F));
        assertEquals(15.0, CarrionRules.feralZombieHealth(0.4F, 0.7F));
        assertEquals(14.0, CarrionRules.feralZombieHealth(0.4F, 0.5F));
    }

    @Test
    void feralZombieHealthStaysWithinBounds() {
        assertEquals(12.0, CarrionRules.feralZombieHealth(0.0F, 0.0F));
        assertEquals(12.0, CarrionRules.feralZombieHealth(-1.0F, 2.0F));
        assertEquals(32.0, CarrionRules.feralZombieHealth(10.0F, 10.0F));
    }

    @Test
    void shouldLeaveCorpseHonoursConfigFlags() {
        CarrionConfig defaults = CarrionConfig.defaults();
        assertTrue(CarrionRules.shouldLeaveCorpse(false, false, defaults));
        assertTrue(CarrionRules.shouldLeaveCorpse(true, false, defaults));
        assertFalse(CarrionRules.shouldLeaveCorpse(false, true, defaults));

        CarrionConfig allowAll = CarrionConfig.defaults();
        allowAll.babyAnimalsLeaveCorpses = true;
        allowAll.tamedAnimalsLeaveCorpses = true;
        assertTrue(CarrionRules.shouldLeaveCorpse(true, true, allowAll));

        CarrionConfig adultsOnly = CarrionConfig.defaults();
        adultsOnly.babyAnimalsLeaveCorpses = false;
        assertFalse(CarrionRules.shouldLeaveCorpse(true, false, adultsOnly));
        assertTrue(CarrionRules.shouldLeaveCorpse(false, false, adultsOnly));
    }

    @Test
    void secondsLeftRoundsUpAndNeverGoesNegative() {
        assertEquals(30, CarrionRules.secondsLeft(600L));
        assertEquals(30, CarrionRules.secondsLeft(581L));
        assertEquals(29, CarrionRules.secondsLeft(580L));
        assertEquals(1, CarrionRules.secondsLeft(1L));
        assertEquals(0, CarrionRules.secondsLeft(0L));
        assertEquals(0, CarrionRules.secondsLeft(-40L));
    }

    @Test
    void countdownMessageDependsOnDifficulty() {
        assertEquals("message.carrionwake.countdown", CarrionRules.countdownMessageKey(false));
        assertEquals("message.carrionwake.decay", CarrionRules.countdownMessageKey(true));
    }

    @Test
    void warningParticlesRunNearExpiry() {
        assertFalse(CarrionRules.shouldEmitWarningParticles(201));
        assertTrue(CarrionRules.shouldEmitWarningParticles(200));
        assertFalse(CarrionRules.shouldEmitWarningParticles(195));
        assertTrue(CarrionRules.shouldEmitWarningParticles(190));
        assertTrue(CarrionRules.shouldEmitWarningParticles(10));
        assertFalse(CarrionRules.shouldEmitWarningParticles(0));
        assertFalse(CarrionRules.shouldEmitWarningParticles(-10));
    }
}
