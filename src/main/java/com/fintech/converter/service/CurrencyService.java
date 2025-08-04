package com.fintech.converter.service;

import com.fintech.converter.dto.CurrencyDto;
import com.fintech.converter.dto.SymbolsResponseDto;
import com.fintech.converter.entity.Currency;
import com.fintech.converter.exception.CurrencyNotFoundException;

import java.util.List;

public interface CurrencyService {

    /**
     * Get all active currencies
     * @return List of all active currencies
     */
    List<CurrencyDto> getAllActiveCurrencies();

    /**
     * Get currency by code
     * @param code The 3-letter currency code
     * @return The currency
     * @throws CurrencyNotFoundException if currency is not found
     */
    CurrencyDto getCurrencyByCode(String code) throws CurrencyNotFoundException;

    /**
     * Check if a currency exists
     * @param code The 3-letter currency code
     * @return true if currency exists
     */
    boolean currencyExists(String code);

    /**
     * Get Currency entity by code
     * @param code The 3-letter currency code
     * @return The Currency entity
     * @throws CurrencyNotFoundException if currency not found
     */
    Currency getCurrencyEntityByCode(String code) throws CurrencyNotFoundException;

    /**
     * Get all currency codes
     * @return List of all currency codes
     */
    List<String> getAllCurrencyCodes();

    /**
     * Get currency symbols for UI dropdowns
     * @return SymbolsResponseDto containing simplified currency data
     */
    SymbolsResponseDto getCurrencySymbols();

}
