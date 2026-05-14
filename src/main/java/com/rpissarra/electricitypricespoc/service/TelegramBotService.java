package com.rpissarra.electricitypricespoc.service;

import java.util.Map;

public interface TelegramBotService {

    /**
     * Sends a message to a telegram group with a price report for the day
     */
    void sendPriceReport(Map<Integer, Double> priceMap);

    /**
     * Sends a message to a telegram group stating there was
     * an error producing the report
     */
    void sendErrorCalculatingPricesMessage();
}
