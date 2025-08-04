package com.fintech.converter.service;
import com.fintech.converter.dto.ExchangeRatesResponseDto;
import com.fintech.converter.dto.ExchangeRateHistoryResponseDto;
import com.fintech.converter.entity.ExchangeRate;
import com.fintech.converter.exception.ExchangeRateNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public interface ExchangeRateService {

    /**
     * Get the latest exchange rate for a currency pair
     *
     * @param baseCurrency   Base currency code
     * @param targetCurrency Target currency code
     * @return The exchange rate value
     */
    BigDecimal getExchangeRate(String baseCurrency, String targetCurrency);

    /**
     * Get the latest exchange rate entity for a currency pair
     *
     * @param baseCurrency   Base currency code
     * @param targetCurrency Target currency code
     * @return The exchange rate entity
     * @throws ExchangeRateNotFoundException if rate not found
     */
    ExchangeRate getLatestExchangeRate(String baseCurrency, String targetCurrency)
            throws ExchangeRateNotFoundException;

    /**
     * Get historical exchange rates for a currency pair
     *
     * @param baseCurrency   Base currency code
     * @param targetCurrency Target currency code
     * @param startDate      Start date for historical data
     * @param endDate        End date for historical data
     * @return List of exchange rates
     */
    List<ExchangeRate> getHistoricalRates(
            String baseCurrency,
            String targetCurrency,
            LocalDate startDate,
            LocalDate endDate);

    /**
     * Update exchange rates for all active currencies
     */
    void updateExchangeRates();

    /**
     * Update exchange rates for a specific base currency
     *
     * @param baseCurrency Base currency code
     */
    void updateExchangeRates(String baseCurrency);

    /**
     * Get all exchange rates for a base currency with optional symbol filtering
     *
     * @param baseCurrency Base currency code
     * @param symbols      Optional comma-separated list of target currencies
     * @return ExchangeRatesResponseDto containing all rates
     */
    ExchangeRatesResponseDto getAllExchangeRates(String baseCurrency, String symbols);

    /**
     * Get historical exchange rate data for charts
     *
     * @param baseCurrency   Base currency code
     * @param targetCurrency Target currency code
     * @param from           Start date (optional, defaults to 7 days ago)
     * @param to             End date (optional, defaults to today)
     * @return ExchangeRateHistoryResponseDto for chart visualization
     */
    ExchangeRateHistoryResponseDto getExchangeRateHistory(String baseCurrency, String targetCurrency, LocalDate from, LocalDate to);

}
