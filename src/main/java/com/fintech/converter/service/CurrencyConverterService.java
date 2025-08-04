package com.fintech.converter.service;

import com.fintech.converter.dto.ConversionRequestDto;
import com.fintech.converter.dto.ConversionResponseDto;
import com.fintech.converter.entity.ConversionHistory;
import com.fintech.converter.exception.ConversionException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CurrencyConverterService {

    List<String> getAvailableCurrencies();

    ConversionResponseDto convertCurrency(
            ConversionRequestDto request,
            String ipAddress,
            String userAgent);

    List<ConversionHistory> getRecentConversions(int limit);


    @Transactional(readOnly = true)
    Page<ConversionHistory> getConversionHistoryByCurrencyPair(String fromCurrency,
                                                               String toCurrency,
                                                               Pageable pageable);

    default List<ConversionHistory> getConversionHistoryByCurrencyPair(String fromCurrency,
                                                                       String toCurrency,
                                                                       int limit) {
        Pageable pageable = Pageable.ofSize(limit);
        return getConversionHistoryByCurrencyPair(fromCurrency, toCurrency, pageable).getContent();
    }

    @Transactional(readOnly = true)
    Page<ConversionHistory> getConversionHistoryByIpAddress(String ipAddress, Pageable pageable);

    default List<ConversionHistory> getConversionHistoryByIpAddress(String ipAddress, int limit) {
        Pageable pageable = Pageable.ofSize(limit);
        return getConversionHistoryByIpAddress(ipAddress, pageable).getContent();
    }
}
