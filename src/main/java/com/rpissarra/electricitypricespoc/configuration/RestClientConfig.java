package com.rpissarra.electricitypricespoc.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean("telegramApiRestClient")
    public RestClient restClientBot() {
        return RestClient.builder()
                .baseUrl("https://api.telegram.org")
                .build();
    }

    @Bean("electricityPriceRestClient")
    public RestClient restClientPricing() {
        return RestClient.builder()
                .baseUrl("https://www.omie.es/es")
                .build();
    }
}
