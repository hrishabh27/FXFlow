package com.fintech.converter.service.impl;

import com.fintech.converter.dto.CurrencyDto;
import com.fintech.converter.dto.SymbolsResponseDto;
import com.fintech.converter.entity.Currency;
import com.fintech.converter.exception.CurrencyNotFoundException;
import com.fintech.converter.repository.CurrencyRepository;
import com.fintech.converter.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository currencyRepository;

    @Override
    public List<CurrencyDto> getAllActiveCurrencies() {
        return currencyRepository.findAll().stream()
                .filter(currency -> currency.getIsActive() != null && currency.getIsActive())
                .map(this::toDto)
                .collect(Collectors.toList());
    }


    @Override
    public CurrencyDto getCurrencyByCode(String code) throws CurrencyNotFoundException {
        log.debug("Fetching currency details for code: {}", code);
        Currency currency = currencyRepository.findByCode(code)
                .orElseThrow(() -> {
                    log.error("Currency not found for code: {}", code);
                    return new CurrencyNotFoundException("Currency not found: " + code);
                });
        log.debug("Fetched currency details: {}", currency);
        return toDto(currency);
    }

    @Override
    public boolean currencyExists(String code) {
        return currencyRepository.existsByCode(code);
    }

    @Override
    public Currency getCurrencyEntityByCode(String code) throws CurrencyNotFoundException {
        return currencyRepository.findByCode(code)
                .orElseThrow(() -> new CurrencyNotFoundException("Currency not found: " + code));
    }

    @Override
    public List<String> getAllCurrencyCodes() {
        return currencyRepository.findAll().stream()
                .map(Currency::getCode)
                .collect(Collectors.toList());
    }

    private CurrencyDto toDto(Currency currency) {
        return CurrencyDto.builder()
                .code(currency.getCode())
                .name(currency.getName())
                .symbol(currency.getSymbol())
                .active(currency.getIsActive() != null ? currency.getIsActive() : false)
                .build();
    }

    @Override
    public SymbolsResponseDto getCurrencySymbols() {
        log.info("Getting currency symbols for UI dropdowns");

        List<SymbolsResponseDto.Symbol> symbols = currencyRepository.findAll().stream()
                .filter(currency -> currency.getIsActive() != null && currency.getIsActive())
                .map(currency -> SymbolsResponseDto.Symbol.builder()
                        .code(currency.getCode())
                        .name(currency.getName())
                        .build())
                .collect(Collectors.toList());

        return SymbolsResponseDto.builder()
                .symbols(symbols)
                .build();
    }

}
