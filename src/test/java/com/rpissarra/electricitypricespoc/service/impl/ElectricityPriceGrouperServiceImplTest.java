package com.rpissarra.electricitypricespoc.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ElectricityPriceGrouperServiceImplTest {

    private ElectricityPriceGrouperServiceImpl underTest;

    @BeforeEach
    void setUp() {
        underTest = new ElectricityPriceGrouperServiceImpl();
    }

    @Test
    void returnsLongestCheapStreak() {
        // given
        Map<Integer, Double> hourlyPrices = Map.of(
                0, 10.0,
                1, 10.0,
                2, 10.0,
                3, 10.0,
                4, 20.0,
                5, 20.0,
                6, 15.0,
                7, 15.0
                );
       // when
        var streak = underTest.findLongestConsecutiveCheapestStreak(hourlyPrices);

        // then
        assertEquals(0, streak.get().startHour());
        assertEquals(3, streak.get().endHour());
    }

    @Test
    void prefersCheaperOverLonger() {
        // given
        Map<Integer, Double> hourlyPrices = Map.of(
                0, 10.0,
                1, 10.0,
                2, 10.0,
                3, 10.0,
                4, 20.0,
                5, 20.0,
                6, 5.0,
                7, 5.0
        );

        // when
        var streak = underTest.findLongestConsecutiveCheapestStreak(hourlyPrices);

        // then
        assertEquals(6, streak.get().startHour());
        assertEquals(7, streak.get().endHour());
    }

    @Test
    void toleratesSmallPriceIncrease() {
        // given
        Map<Integer, Double> hourlyPrices = Map.of(
                0, 10.0,
                1, 11.0,
                2, 12.0,
                3, 10.6,
                4, 20.0,
                5, 20.0,
                6, 20.0,
                7, 20.0
        );

        // when
        var streak = underTest.findLongestConsecutiveCheapestStreak(hourlyPrices);

        // then
        assertEquals(0, streak.get().startHour());
        assertEquals(3, streak.get().endHour());
    }

    @Test
    void breakStreakOnSpikeAboveTolerance() {
        // given
        Map<Integer, Double> hourlyPrices = Map.of(
                0, 10.0,
                1, 30.0, // spike
                2, 12.0,
                3, 10.6,
                4, 11.0,
                5, 12.0,
                6, 20.0,
                7, 20.0
        );

        // when
        var streak = underTest.findLongestConsecutiveCheapestStreak(hourlyPrices);

        // then
        assertEquals(2, streak.get().startHour());
        assertEquals(5, streak.get().endHour());
    }

    @Test
    void ignoresSingleHourStreaks() {
        // given
        Map<Integer, Double> hourlyPrices = Map.of(
                0, 5.0, // ignored
                1, 11.0,
                2, 12.0,
                3, 10.6,
                4, 11.0,
                5, 12.0,
                6, 5.0 //ignored
        );

        // when
        var streak = underTest.findLongestConsecutiveCheapestStreak(hourlyPrices);

        // then
        assertEquals(1, streak.get().startHour());
        assertEquals(5, streak.get().endHour());
    }

    @Test
    void returnsNullWhenNoValidStreakExists() {
        // given
        Map<Integer, Double> hourlyPrices = Map.of(
                0, 5.0,
                1, 20.0,
                2, 5.0,
                3, 20.0,
                4, 5.0,
                5, 20.0,
                6, 5.0
        );

        // when
        var streak = underTest.findLongestConsecutiveCheapestStreak(hourlyPrices);

        // then
        assertFalse(streak.isPresent());
    }
}