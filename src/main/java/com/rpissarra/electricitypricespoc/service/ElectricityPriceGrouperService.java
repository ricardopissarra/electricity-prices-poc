package com.rpissarra.electricitypricespoc.service;

import com.rpissarra.electricitypricespoc.model.HourGroup;

import java.util.Map;
import java.util.Optional;

public interface ElectricityPriceGrouperService {

    /**
     * Finds the consecutive cheapest hours from a Map<Integer, Double>
     * where key = hour (0-23) and value = price in €/MWh.
     * @param hourlyPrices
     * @return the longest consecutive streak with the cheapest average
     */
    Optional<HourGroup> findLongestConsecutiveCheapestStreak(Map<Integer, Double> hourlyPrices);
}
