package com.rpissarra.electricitypricespoc.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ElectricityPriceConverterServiceImplTest {

    private ElectricityPriceConverterServiceImpl underTest;

    @BeforeEach
    void setUp() {
        underTest = new ElectricityPriceConverterServiceImpl();
    }

    @Test
    void toKwhConvertsCorrectly() {
        assertThat(underTest.toKwh(1000.0)).isEqualTo(1.0);
    }

    @Test
    void toKwhZeroPriceReturnsZero() {
        assertThat(underTest.toKwh(0.0)).isEqualTo(0.0);
    }

    @Test
    void toKwhSmallPriceReturnsSmallValue() {
        assertThat(underTest.toKwh(50.0)).isEqualTo(0.05);
    }

    @ParameterizedTest(name = "MWh price {0} → kWh {1}")
    @CsvSource({
            "100.0, 0.1",
            "250.0, 0.25",
            "500.0, 0.5",
            "1000.0, 1.0"
    })
    void toKwhParameterized(double mwh, double expectedKwh) {
        assertThat(underTest.toKwh(mwh)).isCloseTo(expectedKwh, within(1e-9));
    }

    @Test
    void toKwhWithVATAppliesSixPercentVat() {
        // given
        double mwhPrice = 1000.0;
        double expectedKwhWithVat = 1.0 * 1.06;
        // then
        assertThat(underTest.toKwhWithVAT(mwhPrice)).isCloseTo(expectedKwhWithVat, within(1e-9));
    }

    @Test
    void toKwhWithVATZeroPriceReturnsZero() {
        assertThat(underTest.toKwhWithVAT(0.0)).isEqualTo(0.0);
    }

    @ParameterizedTest(name = "MWh price {0} → kWh with VAT {1}")
    @CsvSource({
            "100.0, 0.106",
            "250.0, 0.265",
            "500.0, 0.53",
            "1000.0, 1.06"
    })
    void toKwhWithVATParameterized(double mwh, double expectedKwhVat) {
        assertThat(underTest.toKwhWithVAT(mwh)).isCloseTo(expectedKwhVat, within(1e-9));
    }

    @Test
    void toKwhWithVATIsAlwaysHigherThanToKwh() {
        // given
        double price = 300.0;

        // then
        assertThat(underTest.toKwhWithVAT(price)).isGreaterThan(underTest.toKwh(price));
    }
}
