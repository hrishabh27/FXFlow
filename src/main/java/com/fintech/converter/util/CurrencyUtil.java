package com.fintech.converter.util;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;
@Component
public class CurrencyUtil {
    private static final Set<String> POPULAR_CURRENCIES = new HashSet<>();

    static {
        POPULAR_CURRENCIES.add("USD");
        POPULAR_CURRENCIES.add("EUR");
        POPULAR_CURRENCIES.add("GBP");
        POPULAR_CURRENCIES.add("JPY");
        POPULAR_CURRENCIES.add("CAD");
        POPULAR_CURRENCIES.add("AUD");
        POPULAR_CURRENCIES.add("CHF");
        POPULAR_CURRENCIES.add("CNY");
        POPULAR_CURRENCIES.add("INR");
        POPULAR_CURRENCIES.add("SGD");
    }

    /**
     * Format currency amount with proper decimal places
     * @param amount The amount to format
     * @param currencyCode The currency code to determine precision
     * @return Formatted amount
     */
    public BigDecimal formatCurrencyAmount(BigDecimal amount, String currencyCode) {
        int scale = getCurrencyPrecision(currencyCode);
        return amount.setScale(scale, RoundingMode.HALF_UP);
    }

    /**
     * Get the appropriate decimal precision for a currency
     * @param currencyCode The currency code
     * @return Number of decimal places
     */
    public int getCurrencyPrecision(String currencyCode) {
        if (currencyCode == null) {
            return 2;
        }

        switch (currencyCode) {
            case "JPY":
            case "KRW":
            case "IDR":
            case "VND":
            case "ISK":
            case "CLP":
            case "TWD":
            case "HUF":
                return 0;
            case "BHD":
            case "IQD":
            case "JOD":
            case "KWD":
            case "LYD":
            case "OMR":
            case "TND":
                return 3;
            default:
                return 2;
        }
    }

    /**
     * Check if a currency is considered popular
     * @param currencyCode The currency code
     * @return true if the currency is popular
     */
    public boolean isPopularCurrency(String currencyCode) {
        return POPULAR_CURRENCIES.contains(currencyCode);
    }
}