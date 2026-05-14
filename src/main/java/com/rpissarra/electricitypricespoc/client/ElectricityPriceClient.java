package com.rpissarra.electricitypricespoc.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
public class ElectricityPriceClient {
    private static final String DOWNLOAD_URL = "/file-download?parents=marginalpdbcpt&filename=marginalpdbcpt_%s.1";
    private static final Integer ONE = 1;

    private final RestClient restClient;

    public ElectricityPriceClient(
            @Qualifier(value = "electricityPriceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public InputStream fetchCsv() {
        ZoneId zone = ZoneId.of("Europe/Lisbon");
        LocalDate tomorrow = LocalDate.now(zone).plusDays(ONE);

        String dateStr = tomorrow.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        String urlStr = String.format(DOWNLOAD_URL, dateStr);

        return restClient.get()
                .uri(urlStr)
                .retrieve()
                .body(InputStream.class);
    }
}
