package com.rpissarra.electricitypricespoc.service.impl;

import com.rpissarra.electricitypricespoc.service.ElectricityPriceConverterService;
import org.springframework.stereotype.Service;

@Service
public class ElectricityPriceConverterServiceImpl implements ElectricityPriceConverterService {

    @Override
    public double toKwh(double pricePerMwh) {
        return pricePerMwh / MWH_TO_KWH;
    }

    @Override
    public double toKwhWithVAT(double pricePerMwh) {
        return toKwh(pricePerMwh) * (1 + VAT_RATE);
    }
}
