package com.rpissarra.electricitypricespoc.service;

public interface ElectricityPriceConverterService {

    static final double MWH_TO_KWH = 1000.0;
    // 6% VAT
    static final double VAT_RATE = 0.06;

    /**
     * Converts a price from €/MWh to €/kWh.
     *
     * @param pricePerMwh price in €/MWh
     * @return price in €/kWh
     */
     double toKwh(double pricePerMwh);

    /**
     * Converts a price from €/MWh to €/kWh with 6% VAT applied.
     *
     * @param pricePerMwh price in €/MWh
     * @return price in €/kWh including VAT
     */
     double toKwhWithVAT(double pricePerMwh);
}
