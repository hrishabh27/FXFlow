package com.fintech.converter.controller;

import com.fintech.converter.dto.ConversionRequestDto;
import com.fintech.converter.dto.ConversionResponseDto;
import com.fintech.converter.dto.CurrencyDto;
import com.fintech.converter.dto.ExchangeRatesResponseDto;
import com.fintech.converter.dto.ExchangeRateHistoryResponseDto;
import com.fintech.converter.dto.SymbolsResponseDto;
import com.fintech.converter.entity.ConversionHistory;
import com.fintech.converter.entity.ExchangeRate;
import com.fintech.converter.service.CurrencyConverterService;
import com.fintech.converter.service.CurrencyService;
import com.fintech.converter.service.ExchangeRateService;
import com.fintech.converter.util.ClientIpResolver;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1")
//@RequiredArgsConstructor
//@SuppressWarnings("unused")

@Tag(name = "Currency Converter API", description = "API for currency conversion and rates")
public class CurrencyConverterRestController {

    private final CurrencyService currencyService;
    private final CurrencyConverterService currencyConverterService;
    private final ExchangeRateService exchangeRateService;
    private final ClientIpResolver clientIpResolver;

    public CurrencyConverterRestController(CurrencyService currencyService,
                                           CurrencyConverterService currencyConverterService,
                                           ExchangeRateService exchangeRateService,
                                           ClientIpResolver clientIpResolver) {
        this.currencyService = currencyService;
        this.currencyConverterService = currencyConverterService;
        this.exchangeRateService = exchangeRateService;
        this.clientIpResolver = clientIpResolver;
    }


    @PostMapping("/convert")
    @Operation(summary = "Convert currency", description = "Convert an amount from one currency to another")
    public ResponseEntity<ConversionResponseDto> convertCurrency(
            @Valid @RequestBody ConversionRequestDto request,
            HttpServletRequest httpRequest) {

        String ipAddress = clientIpResolver.getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        ConversionResponseDto response = currencyConverterService.convertCurrency(
                request, ipAddress, userAgent);

        return ResponseEntity.ok(response);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + ex.getMessage());
    }

    @GetMapping("/currencies")
    @Operation(summary = "Get all currencies", description = "Get a list of all active currencies")
    public ResponseEntity<List<CurrencyDto>> getAllCurrencies() {
        List<CurrencyDto> currencies = currencyService.getAllActiveCurrencies();
        if (currencies == null || currencies.isEmpty()) {
            log.error("No active currencies found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/currencies/{code}")
    @Operation(summary = "Get currency by code", description = "Get details of a specific currency by code")
    public ResponseEntity<CurrencyDto> getCurrencyByCode(@PathVariable String code) {
        CurrencyDto currency = currencyService.getCurrencyByCode(code);
        return ResponseEntity.ok(currency);
    }

    @GetMapping("/rates/{base}/{target}")
    @Operation(summary = "Get exchange rate", description = "Get the latest exchange rate for a currency pair")
    public ResponseEntity<ExchangeRate> getExchangeRate(
            @PathVariable String base,
            @PathVariable String target) {
        ExchangeRate rate = exchangeRateService.getLatestExchangeRate(base, target);
        return ResponseEntity.ok(rate);
    }

    @GetMapping("/rates/history/{base}/{target}")
    @Operation(summary = "Get historical rates", description = "Get historical exchange rates for a currency pair")
    public ResponseEntity<List<ExchangeRate>> getHistoricalRates(
            @PathVariable String base,
            @PathVariable String target,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<ExchangeRate> rates = exchangeRateService.getHistoricalRates(base, target, from, to);
        return ResponseEntity.ok(rates);
    }

    @GetMapping("/history")
    @Operation(summary = "Get recent conversions", description = "Get recent currency conversion history")
    public ResponseEntity<List<ConversionHistory>> getRecentConversions(
            @RequestParam(defaultValue = "10") int limit) {
        List<ConversionHistory> history = currencyConverterService.getRecentConversions(limit);
        return ResponseEntity.ok(history);
    }

//    @GetMapping("/history/{from}/{to}")
//    @Operation(summary = "Get conversion history by currency pair", description = "Get conversion history for a specific currency pair")
//    public ResponseEntity<List<ConversionHistory>> getConversionHistoryByCurrencyPair(
//            @PathVariable String from,
//            @PathVariable String to,
//            @RequestParam(defaultValue = "10") int limit) {
//        List<ConversionHistory> history = currencyConverterService
//                .getConversionHistoryByCurrencyPair(from, to, pageable);
//        return ResponseEntity.ok(history);
//    }
@GetMapping("/history/{from}/{to}")
@Operation(summary = "Get conversion history by currency pair", description = "Get conversion history for a specific currency pair")
public ResponseEntity<Page<ConversionHistory>> getConversionHistoryByCurrencyPair(
        @PathVariable String from,
        @PathVariable String to,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
    Pageable pageable = PageRequest.of(page, size);
    Page<ConversionHistory> history = currencyConverterService
            .getConversionHistoryByCurrencyPair(from, to, pageable);
    return ResponseEntity.ok(history);
}

// NEW API ENDPOINTS FOR UI ENHANCEMENT

@GetMapping("/rates")
@Operation(summary = "Get all exchange rates for a base currency",
           description = "Get all exchange rates for a given base currency with optional target filtering")
public ResponseEntity<ExchangeRatesResponseDto> getAllExchangeRates(
        @RequestParam String base,
        @RequestParam(required = false) String symbols) {
    ExchangeRatesResponseDto response = exchangeRateService.getAllExchangeRates(base, symbols);
    return ResponseEntity.ok(response);
}

@GetMapping("/rates/history")
@Operation(summary = "Get historical exchange rates for charts",
           description = "Get time-series data for a currency pair for chart visualization")
public ResponseEntity<ExchangeRateHistoryResponseDto> getExchangeRateHistory(
        @RequestParam String base,
        @RequestParam String target,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
    ExchangeRateHistoryResponseDto response = exchangeRateService.getExchangeRateHistory(base, target, from, to);
    return ResponseEntity.ok(response);
}

@GetMapping("/symbols")
@Operation(summary = "Get currency symbols",
           description = "Get simplified list of currency codes and names for UI dropdowns")
public ResponseEntity<SymbolsResponseDto> getCurrencySymbols() {
    SymbolsResponseDto response = currencyService.getCurrencySymbols();
    return ResponseEntity.ok(response);
}

}
