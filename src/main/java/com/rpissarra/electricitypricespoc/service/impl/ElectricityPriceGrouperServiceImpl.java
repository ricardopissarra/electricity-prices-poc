package com.rpissarra.electricitypricespoc.service.impl;

import com.rpissarra.electricitypricespoc.model.HourGroup;
import com.rpissarra.electricitypricespoc.service.ElectricityPriceGrouperService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ElectricityPriceGrouperServiceImpl implements ElectricityPriceGrouperService {

    private static final double THRESHOLD = 5; // 5€/MWh -> 0.005€/kWh


    @Override
    public Optional<HourGroup> findLongestConsecutiveCheapestStreak(Map<Integer, Double> hourlyPrices) {
        HourGroup bestStreak = null;
        List<Map.Entry<Integer, Double>> sortedPrices = sortedHours(hourlyPrices);
        int streakStart = 0;

        List<Double> currentPrices = new ArrayList<>();
        currentPrices.add(sortedPrices.get(0).getValue());

        for (int hour = 1; hour < sortedPrices.size(); hour++) {

            double currentAvg = currentPrices.stream().mapToDouble(Double::doubleValue).average().getAsDouble();
            if (Math.abs(currentAvg - sortedPrices.get(hour).getValue()) <= THRESHOLD) {
                currentPrices.add(sortedPrices.get(hour).getValue());
            } else {
                bestStreak = evaluateAndUpdate(currentPrices, streakStart, bestStreak, sortedPrices);
                streakStart = hour;
                currentPrices = new ArrayList<>();
                currentPrices.add(sortedPrices.get(hour).getValue());
            }
        }

        bestStreak = evaluateAndUpdate(currentPrices, streakStart, bestStreak, sortedPrices);

        return Optional.ofNullable(bestStreak);
    }

    private List<Map.Entry<Integer, Double>> sortedHours(Map<Integer, Double> hourlyPrices) {
        return hourlyPrices.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();
    }

    private static HourGroup evaluateAndUpdate(List<Double> candidate, int startHour, HourGroup best, List<Map.Entry<Integer, Double>> currentPrices) {
        if (candidate.size() < 2) return best;

        double avgPrice = candidate.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(Double.MAX_VALUE);

        int endHour = startHour + candidate.size() - 1;

        if (best == null
                || avgPrice < best.averageMWH()
                || (avgPrice == best.averageMWH() && candidate.size() > best.length())) {
            return new HourGroup(startHour, endHour, currentPrices.subList(startHour, endHour));
        }

        return best;
    }

}

