package com.rpissarra.electricitypricespoc.service;

public interface ElectricityPricesService {
    /**
     * Gets the daily electricity prices from a CSV and parses it to be sent to the telegram service
     */
    void getDailyElectricityPrices();
}
