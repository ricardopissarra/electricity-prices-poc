package com.rpissarra.electricitypricespoc.model;

import java.util.List;
import java.util.Map;

public record HourGroup(
        int startHour,
        int endHour,
        List<Map.Entry<Integer, Double>> hours
) {
    private static final double MWH_TO_KWH = 1000.0;
    private static final double VAT_RATE = 0.06;
    public double averageKwh() {
        return averageMWH() / MWH_TO_KWH;
    }

    public double averageKwhWithVat() {
        return averageKwh() * (1 + VAT_RATE);
    }

    public double averageMWH() {
        return hours.stream()
                .mapToDouble(Map.Entry::getValue)
                .average()
                .orElse(0);
    }

    public int length() {
        return endHour - startHour + 1;
    }
}
