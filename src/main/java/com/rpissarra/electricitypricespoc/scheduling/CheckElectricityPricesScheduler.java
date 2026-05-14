package com.rpissarra.electricitypricespoc.scheduling;

import com.rpissarra.electricitypricespoc.service.ElectricityPricesService;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CheckElectricityPricesScheduler {

    private final ElectricityPricesService electricityPricesService;

    public CheckElectricityPricesScheduler(
            @Qualifier("electricityPricesServiceImpl") ElectricityPricesService electricityPricesService
    ) {
        this.electricityPricesService = electricityPricesService;
    }

//    @Scheduled(cron = "0 0 15 * * *")
    @Scheduled(initialDelay = 0)
    public void checkElectricityPrices() {
        electricityPricesService.getDailyElectricityPrices();
    }
}
