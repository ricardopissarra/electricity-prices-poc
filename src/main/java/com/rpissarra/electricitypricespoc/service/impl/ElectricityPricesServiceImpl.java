package com.rpissarra.electricitypricespoc.service.impl;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;
import com.rpissarra.electricitypricespoc.client.ElectricityPriceClient;
import com.rpissarra.electricitypricespoc.model.ElectricityPrice;
import com.rpissarra.electricitypricespoc.service.ElectricityPricesService;
import com.rpissarra.electricitypricespoc.service.TelegramBotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("electricityPricesServiceImpl")
@Slf4j
public class ElectricityPricesServiceImpl implements ElectricityPricesService {

    private final ElectricityPriceClient electricityPrice;
    private final TelegramBotService telegramBotService;

    public ElectricityPricesServiceImpl(ElectricityPriceClient electricityPrice, TelegramBotService telegramBotService) {
        this.electricityPrice = electricityPrice;
        this.telegramBotService = telegramBotService;
    }

    @Override
    public void getDailyElectricityPrices() {

        try (InputStream in = electricityPrice.fetchCsv();
             InputStreamReader isr = new InputStreamReader(in);
             CSVReader reader = new CSVReaderBuilder(isr)
                     .withCSVParser(new CSVParserBuilder()
                             .withSeparator(';')
                             .build())
                     .build()) {

            List<ElectricityPrice> prices = parsePrices(reader);

            Map<Integer, Double> result = calculateHourlyAverages(prices);

            telegramBotService.sendPriceReport(result);
        } catch (Exception er) {
            log.error("Error while getting daily electricity prices: {}", er.getMessage(), er);
            telegramBotService.sendErrorCalculatingPricesMessage();
        }
    }

    private List<ElectricityPrice> parsePrices(CSVReader reader) throws CsvValidationException, IOException {
        List<ElectricityPrice> prices = new ArrayList<>();

        reader.skip(1); // header

        String[] line;
        while ((line = reader.readNext()) != null) {

            if (line.length < 5) continue;

            try {
                int hour = Integer.parseInt(line[3].trim());
                double price = Double.parseDouble(line[4].replace(",", "."));

                prices.add(new ElectricityPrice(hour, price));

            } catch (NumberFormatException nfe) {
                log.warn("Wrong number format, {}", nfe.getMessage());
            }
        }

        return prices;
    }

    private Map<Integer, Double> calculateHourlyAverages(List<ElectricityPrice> prices) {
        return prices.stream()
                .collect(Collectors.groupingBy(
                        p -> ((p.quarter() - 1) / 4) + 1,
                        Collectors.averagingDouble(ElectricityPrice::price)
                ));
    }
}
