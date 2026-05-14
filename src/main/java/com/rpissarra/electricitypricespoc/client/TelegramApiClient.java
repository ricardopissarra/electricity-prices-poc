package com.rpissarra.electricitypricespoc.client;

import com.rpissarra.electricitypricespoc.configuration.TelegramBotConfig;
import com.rpissarra.electricitypricespoc.model.SendMessageRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TelegramApiClient {

    private static final String TELEGRAM_API_URL = "/bot%s/sendMessage";

    private final TelegramBotConfig telegramBotConfig;

    private final RestClient restClient;

    public TelegramApiClient(
            TelegramBotConfig telegramBotConfig,
            @Qualifier("telegramApiRestClient") RestClient restClient
    ) {
        this.telegramBotConfig = telegramBotConfig;
        this.restClient = restClient;
    }

    public void sendMessage(SendMessageRequest message) {

        restClient.post()
                .uri(String.format(TELEGRAM_API_URL, telegramBotConfig.getApiKey()))
                .body(message)
                .retrieve()
                .body(String.class);
    }
}
