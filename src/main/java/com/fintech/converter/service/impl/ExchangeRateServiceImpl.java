package com.fintech.converter.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fintech.converter.dto.ExchangeRatesResponseDto;
import com.fintech.converter.dto.ExchangeRateHistoryResponseDto;
import com.fintech.converter.entity.ExchangeRate;
import com.fintech.converter.exception.ExchangeRateNotFoundException;
import com.fintech.converter.exception.ExternalApiException;
import com.fintech.converter.repository.CurrencyRepository;
import com.fintech.converter.repository.ExchangeRateRepository;
import com.fintech.converter.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private static final String EXCHANGE_RATES_CACHE = "exchange-rates";
    private static final String PRIMARY_SOURCE = "exchangerate-api.com";
    private static final String FALLBACK_SOURCE = "fixer.io";

    private final WebClient webClient;
    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;

    @Value("${currency.api.primary.url}")
    private String primaryApiUrl;

    @Value("${currency.api.fallback.url}")
    private String fallbackApiUrl;

    @Value("${currency.api.fallback.key:}")
    private String fallbackApiKey;

    @Value("${currency.cache.ttl-hours:1}")
    private int cacheTtlHours;

    @Override
    @Cacheable(value = EXCHANGE_RATES_CACHE, key = "#baseCurrency + '-' + #targetCurrency")
    @Transactional(readOnly = true)
    public BigDecimal getExchangeRate(String baseCurrency, String targetCurrency) {
        log.debug("Entering getExchangeRate method with baseCurrency: {} and targetCurrency: {}", baseCurrency, targetCurrency);
        if (baseCurrency.equals(targetCurrency)) {
            return BigDecimal.ONE;
        }

        // Validate cached data type
        log.debug("Validating cached data type for exchange rate...");
        log.debug("Inspecting cached data for exchange rate...");
        Optional<ExchangeRate> cachedRate = exchangeRateRepository.findLatestRateSince(
                baseCurrency, targetCurrency, LocalDateTime.now().minusHours(cacheTtlHours));
        if (cachedRate.isPresent()) {
            return cachedRate.get().getRate();
        }

        // Fetch from external APIs
        try {
            BigDecimal rate = fetchRateFromPrimaryApi(baseCurrency, targetCurrency);
            saveExchangeRate(baseCurrency, targetCurrency, rate, PRIMARY_SOURCE);
            return rate;
        } catch (Exception e) {
            log.warn("Primary API failed for {}/{}, trying fallback: {}",
                    baseCurrency, targetCurrency, e.getMessage());

            try {
                BigDecimal fallbackRate = fetchRateFromFallbackApi(baseCurrency, targetCurrency);
                saveExchangeRate(baseCurrency, targetCurrency, fallbackRate, FALLBACK_SOURCE);
                return fallbackRate;
            } catch (Exception fallbackException) {
                log.error("Fallback API also failed for {}/{}: {}",
                        baseCurrency, targetCurrency, fallbackException.getMessage());

                // Last resort: try to get any available rate from database
                Optional<ExchangeRate> mostRecentRate = exchangeRateRepository.findMostRecentRate(baseCurrency, targetCurrency);
                if (mostRecentRate.isPresent()) {
                    return mostRecentRate.get().getRate();
                } else {
                    log.error("No exchange rate found for {}/{}", baseCurrency, targetCurrency);
                    throw new ExchangeRateNotFoundException("Exchange rate not found for " + baseCurrency + " to " + targetCurrency);
                }
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ExchangeRate getLatestExchangeRate(String baseCurrency, String targetCurrency) {
        return exchangeRateRepository.findLatestRate(baseCurrency, targetCurrency)
                .orElseThrow(() -> new ExchangeRateNotFoundException(
                        String.format("Exchange rate not found for %s/%s", baseCurrency, targetCurrency)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExchangeRate> getHistoricalRates(String baseCurrency, String targetCurrency,
                                                 LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        return exchangeRateRepository.findRatesInDateRange(baseCurrency, targetCurrency, startDateTime, endDateTime);
    }

    private BigDecimal fetchRateFromPrimaryApi(String baseCurrency, String targetCurrency) {
        log.debug("Calling primary API for base currency: {} and target currency: {}", baseCurrency, targetCurrency);
        String url = primaryApiUrl + baseCurrency;
        log.debug("Primary API URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)).maxBackoff(Duration.ofSeconds(10)))
                .timeout(Duration.ofSeconds(10))
                .doOnNext(response -> log.debug("Primary API response: {}", response))
                .map(response -> parseRateFromResponse(response, targetCurrency))
                .doOnError(error -> log.error("Primary API error for {}/{}: {}", baseCurrency, targetCurrency, error.getMessage()))
                .block();
    }

    private BigDecimal fetchRateFromFallbackApi(String baseCurrency, String targetCurrency) {
        if (fallbackApiKey == null || fallbackApiKey.trim().isEmpty()) {
            throw new ExternalApiException("Fallback API key not configured");
        }

        String url = String.format("%s?access_key=%s&base=%s&symbols=%s",
                fallbackApiUrl, fallbackApiKey, baseCurrency, targetCurrency);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .retryWhen(Retry.backoff(2, Duration.ofSeconds(2)).maxBackoff(Duration.ofSeconds(5)))
                .timeout(Duration.ofSeconds(15))
                .map(response -> parseRateFromResponse(response, targetCurrency))
                .doOnError(error -> log.error("Fallback API error for {}/{}: {}",
                        baseCurrency, targetCurrency, error.getMessage()))
                .block();
    }

    private BigDecimal parseRateFromResponse(JsonNode response, String targetCurrency) {
        if (response == null || !response.has("rates")) {
            log.error("Invalid API response format: response is null or missing 'rates' field");
            throw new ExternalApiException("Invalid API response format");
        }

        JsonNode ratesNode = response.get("rates");

        log.debug("Parsing rate from API response for target currency: {}", targetCurrency);
        JsonNode targetRateNode = ratesNode.get(targetCurrency);
        if (targetRateNode == null) {
            log.error("Target currency not found in API response: {}", targetCurrency);
            throw new ExternalApiException("Target currency not found in API response: " + targetCurrency);
        }
        try {
            BigDecimal rate = new BigDecimal(targetRateNode.asText());
            log.debug("Parsed rate: {}", rate);
            return rate;
        } catch (NumberFormatException e) {
            log.error("Invalid rate format in API response: {}", targetRateNode.asText(), e);
            throw new ExternalApiException("Invalid rate format in API response: " + targetRateNode.asText());
        }
    }

    private void saveExchangeRate(String baseCurrency, String targetCurrency, BigDecimal rate, String source) {
        try {
            ExchangeRate exchangeRate = ExchangeRate.builder()
                    .baseCurrency(baseCurrency)
                    .targetCurrency(targetCurrency)
                    .rate(rate)
                    .source(source)
                    .lastUpdated(LocalDateTime.now())
                    .build();

            exchangeRateRepository.save(exchangeRate);

            log.debug("Saved exchange rate {}/{} = {} from {}", baseCurrency, targetCurrency, rate, source);
        } catch (Exception e) {
            log.error("Failed to save exchange rate to database: {}", e.getMessage());
        }
    }

    @Override
    @CacheEvict(value = EXCHANGE_RATES_CACHE, allEntries = true)
    @Scheduled(cron = "${currency.update.cron:0 0 */1 * * *}")
    public void updateExchangeRates() {
        log.info("Starting scheduled update of exchange rates");

        List<String> activeCurrencies = currencyRepository.findAllActiveCodes();
        int successCount = 0;
        int failCount = 0;

        for (String baseCurrency : activeCurrencies) {
            try {
                updateExchangeRatesForBase(baseCurrency);
                successCount++;
                Thread.sleep(100); // Rate limiting
            } catch (Exception e) {
                failCount++;
                log.error("Failed to update rates for {}: {}", baseCurrency, e.getMessage());
            }
        }

        log.info("Completed scheduled update: {} successful, {} failed", successCount, failCount);
    }

    @Override
    @Transactional
    public void updateExchangeRates(String baseCurrency) {
        updateExchangeRatesForBase(baseCurrency);
    }

    private void updateExchangeRatesForBase(String baseCurrency) {
        log.debug("Updating exchange rates for base currency: {}", baseCurrency);

        List<String> targetCurrencies = currencyRepository.findAllActiveCodes();

        try {
            String url = primaryApiUrl + baseCurrency;

            JsonNode response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            if (response != null && response.has("rates")) {
                JsonNode ratesNode = response.get("rates");

                for (String targetCurrency : targetCurrencies) {
                    if (!baseCurrency.equals(targetCurrency) && ratesNode.has(targetCurrency)) {
                        try {
                            BigDecimal rate = new BigDecimal(ratesNode.get(targetCurrency).asText());
                            saveExchangeRate(baseCurrency, targetCurrency, rate, PRIMARY_SOURCE);
                        } catch (Exception e) {
                            log.warn("Failed to save rate for {}/{}: {}", baseCurrency, targetCurrency, e.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to update exchange rates for {}: {}", baseCurrency, e.getMessage());
            throw new ExternalApiException("Failed to update exchange rates for " + baseCurrency, e);
        }
    }

    @Override
    public ExchangeRatesResponseDto getAllExchangeRates(String baseCurrency, String symbols) {
        log.info("Getting all exchange rates for base currency: {}, symbols: {}", baseCurrency, symbols);

        // Validate base currency exists
        if (!currencyRepository.existsByCodeAndIsActiveTrue(baseCurrency)) {
            throw new ExchangeRateNotFoundException("Base currency not found: " + baseCurrency);
        }

        List<ExchangeRate> rates;
        if (symbols != null && !symbols.trim().isEmpty()) {
            // Filter by specific symbols
            String[] targetCurrencies = symbols.split(",");
            List<String> trimmedTargets = List.of(targetCurrencies).stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
            rates = exchangeRateRepository.findLatestRatesForTargets(baseCurrency, trimmedTargets);
        } else {
            // Get all rates for the base currency
            rates = exchangeRateRepository.findLatestRatesByBaseCurrency(baseCurrency);
        }

        if (rates.isEmpty()) {
            throw new ExchangeRateNotFoundException("No exchange rates found for base currency: " + baseCurrency);
        }

        // Deduplicate and get only the latest rate for each target currency
        Map<String, BigDecimal> ratesMap = rates.stream()
            .collect(Collectors.groupingBy(
                ExchangeRate::getTargetCurrency,
                Collectors.collectingAndThen(
                    Collectors.maxBy(Comparator.comparing(ExchangeRate::getLastUpdated)),
                    optionalRate -> optionalRate.map(ExchangeRate::getRate).orElse(BigDecimal.ZERO)
                )
            ));

        return ExchangeRatesResponseDto.builder()
            .base(baseCurrency)
            .date(LocalDateTime.now())
            .rates(ratesMap)
            .build();
    }

    @Override
    public ExchangeRateHistoryResponseDto getExchangeRateHistory(String baseCurrency, String targetCurrency,
                                                                 LocalDate from, LocalDate to) {
        log.info("Getting exchange rate history for {}/{} from {} to {}", baseCurrency, targetCurrency, from, to);

        // Set default dates if not provided
        if (from == null) {
            from = LocalDate.now().minusDays(7);
        }
        if (to == null) {
            to = LocalDate.now();
        }

        // Validate currencies exist
        if (!currencyRepository.existsByCodeAndIsActiveTrue(baseCurrency)) {
            throw new ExchangeRateNotFoundException("Base currency not found: " + baseCurrency);
        }
        if (!currencyRepository.existsByCodeAndIsActiveTrue(targetCurrency)) {
            throw new ExchangeRateNotFoundException("Target currency not found: " + targetCurrency);
        }

        // Convert dates to datetime range
        LocalDateTime fromDateTime = from.atStartOfDay();
        LocalDateTime toDateTime = to.atTime(LocalTime.MAX);

        List<ExchangeRate> historicalRates = exchangeRateRepository
                .findHistoricalRates(baseCurrency, targetCurrency, fromDateTime, toDateTime);

        if (historicalRates.isEmpty()) {
            throw new ExchangeRateNotFoundException(
                    String.format("No historical rates found for %s to %s between %s and %s",
                            baseCurrency, targetCurrency, from, to));
        }

        // Convert to history entries grouped by date
        List<ExchangeRateHistoryResponseDto.HistoryEntry> history = historicalRates.stream()
                .collect(Collectors.groupingBy(
                        rate -> rate.getLastUpdated().toLocalDate(),
                        Collectors.averagingDouble(rate -> rate.getRate().doubleValue())
                ))
                .entrySet().stream()
                .map(entry -> ExchangeRateHistoryResponseDto.HistoryEntry.builder()
                        .date(entry.getKey())
                        .rate(BigDecimal.valueOf(entry.getValue()))
                        .build())
                .sorted(Comparator.comparing(ExchangeRateHistoryResponseDto.HistoryEntry::getDate))
                .collect(Collectors.toList());

        return ExchangeRateHistoryResponseDto.builder()
                .base(baseCurrency)
                .target(targetCurrency)
                .history(history)
                .build();
    }

}
