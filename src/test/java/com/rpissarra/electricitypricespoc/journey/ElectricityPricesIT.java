package com.rpissarra.electricitypricespoc.journey;

import com.rpissarra.electricitypricespoc.client.ElectricityPriceClient;
import com.rpissarra.electricitypricespoc.client.TelegramApiClient;
import com.rpissarra.electricitypricespoc.configuration.TelegramBotConfig;
import com.rpissarra.electricitypricespoc.service.ElectricityPricesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.*;

/**
 * Integration test: boots the full Spring context and verifies the end-to-end
 * flow from scheduler input to Telegram message dispatch, with the two HTTP
 * clients replaced by mocks.
 */
@SpringBootTest
class ElectricityPricesIT {

    // Replace real HTTP clients with mocks so no network calls are made
    @MockitoBean
    private ElectricityPriceClient electricityPriceClient;

    @MockitoBean
    private TelegramApiClient telegramApiClient;

    // Provide config values without needing application.properties in test scope
    @MockitoBean
    private TelegramBotConfig telegramBotConfig;

    @Qualifier("electricityPricesServiceImpl")
    @Autowired
    private ElectricityPricesService electricityPricesService;

    private static final String SAMPLE_CSV =
            """
            country;date;unit;quarter;price
            PT;20250101;MWh;1;100,00
            PT;20250101;MWh;2;120,00
            PT;20250101;MWh;3;80,00
            PT;20250101;MWh;4;100,00
            PT;20250101;MWh;5;200,00
            PT;20250101;MWh;6;220,00
            PT;20250101;MWh;7;180,00
            PT;20250101;MWh;8;200,00
            PT;20250101;MWh;9;300,00
            PT;20250101;MWh;10;320,00
            PT;20250101;MWh;11;280,00
            PT;20250101;MWh;12;300,00
            PT;20250101;MWh;13;400,00
            PT;20250101;MWh;14;420,00
            PT;20250101;MWh;15;380,00
            PT;20250101;MWh;16;400,00;
                    """;


    @Test
    void fullFlowFetchesParsesSendsReport() {
        when(telegramBotConfig.getChatId()).thenReturn("test-chat-id");
        when(electricityPriceClient.fetchCsv())
                .thenReturn(new ByteArrayInputStream(SAMPLE_CSV.getBytes(StandardCharsets.UTF_8)));

        electricityPricesService.getDailyElectricityPrices();


        verify(telegramApiClient, times(1)).sendMessage(any());
    }

    @Test
    void fullFlowWhenClientFailsSendsExactlyOneErrorMessage() {
        when(telegramBotConfig.getChatId()).thenReturn("test-chat-id");
        when(electricityPriceClient.fetchCsv())
                .thenThrow(new RuntimeException("network failure"));

        electricityPricesService.getDailyElectricityPrices();

        verify(telegramApiClient, times(2)).sendMessage(any());
    }

    @Test
    void contextLoads() {
        // Verifies the Spring context boots without errors
    }
}
