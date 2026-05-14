package com.rpissarra.electricitypricespoc.service.impl;

import com.rpissarra.electricitypricespoc.client.ElectricityPriceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ElectricityPricesServiceImplTest {

    @Mock
    private ElectricityPriceClient electricityPriceClient;

    @Mock
    private TelegramBotServiceImpl telegramBotService;

    private ElectricityPricesServiceImpl underTest;

    @BeforeEach
    void setUp() {
        underTest = new ElectricityPricesServiceImpl(electricityPriceClient, telegramBotService);
    }

    // ---------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------

    /**
     * Builds a minimal CSV matching OMIE's format:
     * col[0]=country, col[1]=date, col[2]=?, col[3]=quarter, col[4]=price
     * Quarter values 1-4 → hour 1, 5-8 → hour 2, etc.
     */
    private InputStream csvWith(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    private String validCsvHeader() {
        return "country;date;unit;quarter;price\n";
    }

    @Test
    void getDailyElectricityPrices_callsSendPriceReport() {

        // given
        String csv = validCsvHeader()
                + "PT;20250101;MWh;1;100,00\n"
                + "PT;20250101;MWh;2;100,00\n"
                + "PT;20250101;MWh;3;100,00\n"
                + "PT;20250101;MWh;4;100,00\n"
                + "PT;20250101;MWh;5;200,00\n"
                + "PT;20250101;MWh;6;200,00\n"
                + "PT;20250101;MWh;7;200,00\n"
                + "PT;20250101;MWh;8;200,00\n";

        // when
        when(electricityPriceClient.fetchCsv()).thenReturn(csvWith(csv));

        underTest.getDailyElectricityPrices();

        // then
        verify(telegramBotService, times(1)).sendPriceReport(argThat(map ->
                map.containsKey(1) && map.get(1) == 100.0 &&
                map.containsKey(2) && map.get(2) == 200.0
        ));
    }



    @Test
    void getDailyElectricityPrices_skipsHeaderRow() {
        // given
        // Only the data row should be parsed, not the header
        String csv = validCsvHeader()
                + "PT;20250101;MWh;1;50,00\n";

        // when
        when(electricityPriceClient.fetchCsv()).thenReturn(csvWith(csv));

        underTest.getDailyElectricityPrices();

        // then
        verify(telegramBotService).sendPriceReport(argThat(map ->
                map.size() == 1 && map.containsKey(1)
        ));
    }

    @Test
    void getDailyElectricityPrices_aggregatesQuartersIntoHourlyAverage() {
        // given
        String csv = validCsvHeader()
                + "PT;20250101;MWh;1;100,00\n"
                + "PT;20250101;MWh;2;200,00\n"
                + "PT;20250101;MWh;3;300,00\n"
                + "PT;20250101;MWh;4;400,00\n";

        // when
        when(electricityPriceClient.fetchCsv()).thenReturn(csvWith(csv));

        underTest.getDailyElectricityPrices();

        // then
        verify(telegramBotService).sendPriceReport(argThat(map ->
                map.containsKey(1) && map.get(1) == 250.0
        ));
    }

    @Test
    void getDailyElectricityPrices_skipsMalformedRows() {

        // given
        String csv = validCsvHeader()
                + "PT;20250101;MWh;BAD_QUARTER;100,00\n"
                + "PT;20250101;MWh;2;100,00\n";

        // when
        when(electricityPriceClient.fetchCsv()).thenReturn(csvWith(csv));

        underTest.getDailyElectricityPrices();

        // then
        verify(telegramBotService).sendPriceReport(argThat(map -> map.size() == 1));
    }

    @Test
    void getDailyElectricityPrices_skipsRowsWithTooFewColumns() {
        // given
        String csv = validCsvHeader()
                + "PT;20250101\n"             // only 2 columns
                + "PT;20250101;MWh;1;50,00\n"; // valid

        // when
        when(electricityPriceClient.fetchCsv()).thenReturn(csvWith(csv));

        underTest.getDailyElectricityPrices();

        // then
        verify(telegramBotService).sendPriceReport(argThat(map -> map.size() == 1));
    }

    @Test
    void getDailyElectricityPrices_whenClientThrows_sendsErrorMessage() {
        // when
        when(electricityPriceClient.fetchCsv()).thenThrow(new RuntimeException("network error"));

        underTest.getDailyElectricityPrices();

        // then
        verify(telegramBotService, times(1)).sendErrorCalculatingPricesMessage();
        verify(telegramBotService, never()).sendPriceReport(any());
    }
}
