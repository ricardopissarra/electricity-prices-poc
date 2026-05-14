package com.rpissarra.electricitypricespoc.service.impl;

import com.rpissarra.electricitypricespoc.client.TelegramApiClient;
import com.rpissarra.electricitypricespoc.configuration.TelegramBotConfig;
import com.rpissarra.electricitypricespoc.model.HourGroup;
import com.rpissarra.electricitypricespoc.model.SendMessageRequest;
import com.rpissarra.electricitypricespoc.service.ElectricityPriceConverterService;
import com.rpissarra.electricitypricespoc.service.ElectricityPriceGrouperService;
import com.rpissarra.electricitypricespoc.service.TelegramBotService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


@Slf4j
@Service
public class TelegramBotServiceImpl implements TelegramBotService {

    private final TelegramApiClient telegramApiClient;
    private final TelegramBotConfig telegramBotConfig;
    private final ElectricityPriceConverterService electricityPriceConverterService;
    private final ElectricityPriceGrouperService electricityPriceGrouperService;

    public TelegramBotServiceImpl(
            TelegramApiClient telegramApiClient,
            TelegramBotConfig telegramBotConfig,
            ElectricityPriceConverterService electricityPriceConverterService,
            ElectricityPriceGrouperService electricityPriceGrouperService
    ) {
        this.telegramApiClient = telegramApiClient;
        this.telegramBotConfig = telegramBotConfig;
        this.electricityPriceConverterService = electricityPriceConverterService;
        this.electricityPriceGrouperService = electricityPriceGrouperService;
    }

    @Override
    public void sendPriceReport(Map<Integer, Double> hourlyPrices) {
        Optional<HourGroup> longestOptional = electricityPriceGrouperService.findLongestConsecutiveCheapestStreak(hourlyPrices);
        SendMessageRequest request = new SendMessageRequest(
                telegramBotConfig.getChatId(),
                formatPriceChart(hourlyPrices ,longestOptional),
                "HTML"
        );
        log.info("Sending price report to Telegram");
        log.info(formatPriceChart(hourlyPrices, longestOptional));
        telegramApiClient.sendMessage(request);
    }

    @Override
    public void sendErrorCalculatingPricesMessage() {
        SendMessageRequest request = new SendMessageRequest(
                telegramBotConfig.getChatId(),
                "There was an error while checking the prices, I'll be back tomorrow\\.",
                "MarkdownV2"
        );

        telegramApiClient.sendMessage(request);
    }


    private String formatPriceChart(Map<Integer, Double> hourlyPrices, Optional<HourGroup> longestConsecutiveGroups) {
        StringBuilder sb = new StringBuilder();
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        sb.append(String.format("<b>⚡ Tomorrow - %s, %s %d</b>%n%n", tomorrow.getDayOfWeek(), tomorrow.getMonth(), tomorrow.getDayOfMonth()));

        List<Map.Entry<Integer, Double>> sorted = hourlyPrices.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();

        sb.append("📊Hourly Price Chart\n\n");
        double max = hourlyPrices.values().stream()
                .mapToDouble(Double::doubleValue).max().orElse(1);
        double min = hourlyPrices.values().stream()
                .mapToDouble(Double::doubleValue).min().orElse(0);
        double average = hourlyPrices.values().stream()
                .mapToDouble(Double::doubleValue).average().orElse(0);
        double range = max - min;

        sb.append(buildGraphic(sorted, min, range));

        if (longestConsecutiveGroups.isPresent()) {
            int startHour = longestConsecutiveGroups.get().startHour();
            int endHour = longestConsecutiveGroups.get().endHour();
            double averageKwh = longestConsecutiveGroups.get().averageKwh();

            sb.append("─".repeat(16) + "\n"
            + String.format("🟢 Longest streak: 🕐%02d:00 → %02d:00 (%d H with avg %.4f €/kWh)%n",
            startHour, endHour, endHour - startHour, averageKwh));
        }



        sb.append( "─".repeat(16) + "\n");
        sb.append(String.format("%nAvg: %.2f  |  Max: %.2f  |  Min: %.2f%n",
                electricityPriceConverterService.toKwh(average),
                electricityPriceConverterService.toKwh(max),
                electricityPriceConverterService.toKwh(min)
        ));

        return sb.toString();
    }

    private String buildGraphic(List<Map.Entry<Integer, Double>> sorted, double min, double range) {

        String[] partials = {"▁", "▂", "▃", "▄", "▅", "▆", "▇", "█"};

        StringBuilder graphic = new StringBuilder();
        for (Map.Entry<Integer, Double> entry : sorted) {
            double price = entry.getValue();

            int level = (range == 0) ? 0 :
                    (int) Math.round(((price - min) / range) * (partials.length - 1));
            level = Math.max(0, Math.min(partials.length - 1, level));

            String block = partials[level];

            graphic.append(block);
        }

        // Hour labels
        List<Integer> hours = sorted.stream().map(Map.Entry::getKey).toList();
        StringBuilder labelRow = new StringBuilder(" ".repeat(hours.size()));
        for (int hour : List.of(hours.getFirst(), 6, 12, 18, hours.getLast())) {
            int pos = hours.indexOf(hour);
            if (pos < 0) continue;
            String label = String.format("%02d", hour);
            if (pos + label.length() <= labelRow.length())
                labelRow.replace(pos, pos + label.length(), label);
        }

        return "<code>" + graphic + "\n"
                + "─".repeat(hours.size()) + "\n"
                + labelRow + "</code>\n";
    }
}
