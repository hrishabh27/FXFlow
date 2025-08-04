package com.fintech.converter.repository;

import com.fintech.converter.entity.ConversionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConversionHistoryRepository extends JpaRepository<ConversionHistory, Long> {

    @Query("SELECT ch FROM ConversionHistory ch WHERE ch.createdAt >= :since ORDER BY ch.createdAt DESC")
    Page<ConversionHistory> findRecentConversions(
            @Param("since") LocalDateTime since,
            Pageable pageable);



    @Query("SELECT COUNT(ch) FROM ConversionHistory ch WHERE ch.createdAt >= :since")
    Long countConversionsSince(@Param("since") LocalDateTime since);

    @Query("SELECT ch FROM ConversionHistory ch WHERE ch.fromCurrency = :from AND ch.toCurrency = :to ORDER BY ch.createdAt DESC")
    Page<ConversionHistory> findByFromCurrencyAndToCurrency(
            @Param("from") String fromCurrency,
            @Param("to") String toCurrency,
            Pageable pageable);

    @Query("SELECT ch FROM ConversionHistory ch WHERE ch.ipAddress = :ipAddress ORDER BY ch.createdAt DESC")
    Page<ConversionHistory> findByIpAddress(
            @Param("ipAddress") String ipAddress,
            Pageable pageable);
}
