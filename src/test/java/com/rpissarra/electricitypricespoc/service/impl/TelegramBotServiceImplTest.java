package com.rpissarra.electricitypricespoc.service.impl;

import com.rpissarra.electricitypricespoc.client.TelegramApiClient;
import com.rpissarra.electricitypricespoc.configuration.TelegramBotConfig;
import com.rpissarra.electricitypricespoc.model.SendMessageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelegramBotServiceImplTest {

    @Mock
    private TelegramApiClient telegramApiClient;

    @Mock
    private TelegramBotConfig telegramBotConfig;

    private ElectricityPriceConverterServiceImpl converterService;
    private ElectricityPriceGrouperServiceImpl grouperService;

    private TelegramBotServiceImpl service;

    private static final String CHAT_ID = "test-chat-123";

    @BeforeEach
    void setUp() {
        converterService = new ElectricityPriceConverterServiceImpl();
        grouperService = new ElectricityPriceGrouperServiceImpl();

        when(telegramBotConfig.getChatId()).thenReturn(CHAT_ID);

        service = new TelegramBotServiceImpl(
                telegramApiClient,
                telegramBotConfig,
                converterService,
                grouperService
        );
    }


    @Test
    void sendPriceReport_sendsMessageToCorrectChatId() {
        // Given
        service.sendPriceReport(Map.of(1, 100.0));

        // When
        ArgumentCaptor<SendMessageRequest> captor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(telegramApiClient).sendMessage(captor.capture());

        // Then
        assertThat(captor.getValue().chat_id()).isEqualTo(CHAT_ID);
    }

    @Test
    void sendPriceReport_usesHtmlParseMode() {
        // Given
        service.sendPriceReport(Map.of(1, 100.0));

        // When
        ArgumentCaptor<SendMessageRequest> captor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(telegramApiClient).sendMessage(captor.capture());

        // Then
        assertThat(captor.getValue().parse_mode()).isEqualTo("HTML");
    }

    @Test
    void sendPriceReport_messageContainsPriceInKwh() {
        // Given
        service.sendPriceReport(Map.of(1, 100.0));

        // When
        ArgumentCaptor<SendMessageRequest> captor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(telegramApiClient).sendMessage(captor.capture());

        // Then
        assertThat(captor.getValue().text()).contains("0.10");
    }

    @Test
    void sendPriceReport_messageContainsHeader() {
        // Given
        service.sendPriceReport(Map.of(1, 100.0));

        // When
        ArgumentCaptor<SendMessageRequest> captor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(telegramApiClient).sendMessage(captor.capture());

        // Then
        assertThat(captor.getValue().text()).contains("Hourly Price Chart");
    }


    @Test
    void sendErrorCalculatingPricesMessage_sendsToCorrectChatId() {
        // Given
        service.sendErrorCalculatingPricesMessage();

        // When
        ArgumentCaptor<SendMessageRequest> captor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(telegramApiClient).sendMessage(captor.capture());

        // Then
        assertThat(captor.getValue().chat_id()).isEqualTo(CHAT_ID);
    }

    @Test
    void sendErrorCalculatingPricesMessage_textMentionsError() {
        // Given
        service.sendErrorCalculatingPricesMessage();

        // When
        ArgumentCaptor<SendMessageRequest> captor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(telegramApiClient).sendMessage(captor.capture());

        // Then
        assertThat(captor.getValue().text()).containsIgnoringCase("error");
    }

}
