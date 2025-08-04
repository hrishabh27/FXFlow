package com.fintech.converter.repository;

import com.fintech.converter.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base AND er.targetCurrency = :target ORDER BY er.lastUpdated DESC")
    List<ExchangeRate> findByBaseCurrencyAndTargetCurrency(
            @Param("base") String baseCurrency,
            @Param("target") String targetCurrency);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base AND er.targetCurrency = :target ORDER BY er.lastUpdated DESC LIMIT 1")
    Optional<ExchangeRate> findLatestRate(
            @Param("base") String baseCurrency,
            @Param("target") String targetCurrency);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base AND er.targetCurrency = :target AND er.lastUpdated >= :since ORDER BY er.lastUpdated DESC")
    Optional<ExchangeRate> findLatestRateSince(
            @Param("base") String baseCurrency,
            @Param("target") String targetCurrency,
            @Param("since") LocalDateTime since);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base AND er.targetCurrency = :target ORDER BY er.lastUpdated DESC LIMIT 1")
    Optional<ExchangeRate> findMostRecentRate(
            @Param("base") String baseCurrency,
            @Param("target") String targetCurrency);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base AND er.targetCurrency = :target AND er.lastUpdated >= :startDate AND er.lastUpdated <= :endDate ORDER BY er.lastUpdated ASC")
    List<ExchangeRate> findRatesInDateRange(
            @Param("base") String baseCurrency,
            @Param("target") String targetCurrency,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // New methods for the additional API endpoints

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base AND er.targetCurrency IN :targets ORDER BY er.lastUpdated DESC")
    List<ExchangeRate> findLatestRatesForTargets(
            @Param("base") String baseCurrency,
            @Param("targets") List<String> targetCurrencies);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base ORDER BY er.lastUpdated DESC")
    List<ExchangeRate> findLatestRatesByBaseCurrency(@Param("base") String baseCurrency);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :base AND er.targetCurrency = :target AND er.lastUpdated >= :startDate AND er.lastUpdated <= :endDate ORDER BY er.lastUpdated ASC")
    List<ExchangeRate> findHistoricalRates(
            @Param("base") String baseCurrency,
            @Param("target") String targetCurrency,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

}
