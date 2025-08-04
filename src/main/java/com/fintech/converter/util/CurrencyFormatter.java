package com.fintech.converter.util;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency; // Correct import for java.util.Currency
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class CurrencyFormatter {

    private final CurrencyUtil currencyUtil;

    /**
     * Calculate converted amount with proper precision
     */
    public BigDecimal calculateConvertedAmount(BigDecimal amount, BigDecimal rate, Currency targetCurrency) {
        int precision = 2; // Default precision value
        return amount.multiply(rate).setScale(precision, RoundingMode.HALF_UP);
    }

    /**
     * Format currency amount for display
     */
    public String formatCurrencyAmount(BigDecimal amount, String currencyCode) {
        try {
            Currency currency = Currency.getInstance(currencyCode);
            NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
            formatter.setCurrency(currency);
            return formatter.format(amount);
        } catch (Exception e) {
            DecimalFormat df = new DecimalFormat("#,##0.00");
            return currencyCode + " " + df.format(amount);
        }
    }

    /**
     * Format exchange rate for display
     */
    public String formatExchangeRate(BigDecimal rate) {
        DecimalFormat df = new DecimalFormat("#,##0.00000000");
        return df.format(rate);
    }
}
