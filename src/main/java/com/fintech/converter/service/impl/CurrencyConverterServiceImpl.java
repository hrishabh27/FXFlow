package com.fintech.converter.service.impl;

import com.fintech.converter.dto.ConversionRequestDto;
import com.fintech.converter.dto.ConversionResponseDto;
import com.fintech.converter.entity.ConversionHistory;
import com.fintech.converter.entity.Currency;
import com.fintech.converter.exception.ConversionException;
import com.fintech.converter.repository.ConversionHistoryRepository;
import com.fintech.converter.service.CurrencyConverterService;
import com.fintech.converter.service.CurrencyService;
import com.fintech.converter.service.ExchangeRateService;
import com.fintech.converter.util.CurrencyFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CurrencyConverterServiceImpl implements CurrencyConverterService {

    private final CurrencyService currencyService;
    private final ExchangeRateService exchangeRateService;
    private final ConversionHistoryRepository conversionHistoryRepository;
    private final CurrencyFormatter currencyFormatter;

    @Override
    public ConversionResponseDto convertCurrency(ConversionRequestDto request, String ipAddress, String userAgent) {
        log.debug("Converting {} {} to {}", request.getAmount(), request.getBaseCurrency(), request.getTargetCurrency());

        log.info("Validating conversion request: {}", request);
        validateConversionRequest(request);

        String baseCurrency = request.getBaseCurrency().trim().toUpperCase();
        String targetCurrency = request.getTargetCurrency().trim().toUpperCase();

        log.info("Normalized base currency: {}", baseCurrency);
        log.info("Normalized target currency: {}", targetCurrency);

        log.info("Fetching currency details for base currency: {}", baseCurrency);
        Currency fromCurrency = currencyService.getCurrencyEntityByCode(baseCurrency);
        if (fromCurrency == null) {
            log.error("Base currency {} not found.", baseCurrency);
            throw new ConversionException("Base currency not found: " + baseCurrency);
        }

        log.info("Fetching currency details for target currency: {}", targetCurrency);
        Currency toCurrency = currencyService.getCurrencyEntityByCode(targetCurrency);
        if (toCurrency == null) {
            log.error("Target currency {} not found.", targetCurrency);
            throw new ConversionException("Target currency not found: " + targetCurrency);
        }

        log.info("Fetching exchange rate for {} to {}", fromCurrency.getCode(), toCurrency.getCode());
        BigDecimal exchangeRate = exchangeRateService.getExchangeRate(
                fromCurrency.getCode(), toCurrency.getCode());
        if (exchangeRate == null) {
            log.error("Exchange rate not found for {} to {}.", fromCurrency.getCode(), toCurrency.getCode());
            throw new ConversionException("Exchange rate not found for " + fromCurrency.getCode() + " to " + toCurrency.getCode());
        }

        return performConversion(request, ipAddress, userAgent, fromCurrency, toCurrency, exchangeRate);
    }

    @Transactional
    public ConversionResponseDto performConversion(ConversionRequestDto request, String ipAddress, String userAgent,
                                                   Currency fromCurrency, Currency toCurrency, BigDecimal exchangeRate) {
        try {
            log.info("Raw amount from request: {}", request.getAmount());
            if (request.getAmount() == null) {
                log.error("Amount is null. Cannot proceed with conversion.");
                throw new ConversionException("Amount must not be null.");
            }
            BigDecimal amount = normalizeAmount(request.getAmount());
            log.info("Normalized amount: {}", amount);

            log.info("Calculating converted amount for {} {} to {}", amount, fromCurrency.getCode(), toCurrency.getCode());
            BigDecimal convertedAmount = currencyFormatter.calculateConvertedAmount(
                    amount, exchangeRate, java.util.Currency.getInstance(toCurrency.getCode()));

            log.info("Converted amount: {}", convertedAmount);

            log.info("Saving conversion history for {} {} to {}", amount, fromCurrency.getCode(), toCurrency.getCode());
            ConversionHistory history = saveConversionHistory(request, convertedAmount, exchangeRate, ipAddress, userAgent);

            return buildConversionResponse(fromCurrency, toCurrency, amount, convertedAmount, exchangeRate, history.getCreatedAt());
        } catch (Exception e) {
            log.error("Error during conversion: {}", e.getMessage(), e);
            throw new ConversionException("An error occurred during the conversion process.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversionHistory> getRecentConversions(int limit) {
        Pageable pageable = PageRequest.of(0, Math.min(limit, 100));
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        return conversionHistoryRepository.findRecentConversions(since, pageable).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConversionHistory> getConversionHistoryByCurrencyPair(String from, String to, Pageable pageable) {
        return conversionHistoryRepository.findByFromCurrencyAndToCurrency(
                from.toUpperCase(), to.toUpperCase(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConversionHistory> getConversionHistoryByIpAddress(String ipAddress, Pageable pageable) {
        return conversionHistoryRepository.findByIpAddress(ipAddress, pageable);
    }

    @Override
    public List<String> getAvailableCurrencies() {
        return currencyService.getAllCurrencyCodes();
    }

    private void validateConversionRequest(ConversionRequestDto request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConversionException("Amount must be greater than zero");
        }

        if (request.getBaseCurrency() == null || request.getBaseCurrency().trim().isEmpty()) {
            throw new ConversionException("From currency is required");
        }

        if (request.getTargetCurrency() == null || request.getTargetCurrency().trim().isEmpty()) {
            throw new ConversionException("To currency is required");
        }

        if (request.getBaseCurrency().equalsIgnoreCase(request.getTargetCurrency())) {
            throw new ConversionException("From and to currencies must be different");
        }
    }

    private ConversionHistory saveConversionHistory(ConversionRequestDto request, BigDecimal convertedAmount,
                                                    BigDecimal exchangeRate, String ipAddress, String userAgent) {
        ConversionHistory history = ConversionHistory.builder()
                .fromCurrency(request.getBaseCurrency().toUpperCase())
                .toCurrency(request.getTargetCurrency().toUpperCase())
                .amount(request.getAmount())
                .convertedAmount(convertedAmount)
                .exchangeRate(exchangeRate)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();

        return conversionHistoryRepository.save(history);
    }

    private ConversionResponseDto buildConversionResponse(Currency fromCurrency, Currency toCurrency,
                                                          BigDecimal amount, BigDecimal convertedAmount,
                                                          BigDecimal exchangeRate, LocalDateTime timestamp) {
        return ConversionResponseDto.builder()
                .fromCurrency(fromCurrency.getCode())
                .toCurrency(toCurrency.getCode())
                .fromCurrencyName(fromCurrency.getName())
                .toCurrencyName(toCurrency.getName())
                .fromSymbol(fromCurrency.getSymbol())
                .toSymbol(toCurrency.getSymbol())
                .amount(amount)
                .convertedAmount(convertedAmount)
                .exchangeRate(exchangeRate)
                .timestamp(timestamp)
                .source("exchangerate-api.com")
                .build();
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}