package com.fintech.converter.repository;
import com.fintech.converter.entity.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long> {

    Optional<Currency> findByCode(String code);

    @Query("SELECT c FROM Currency c WHERE c.isActive = true ORDER BY c.code")
    List<Currency> findAllActive();

    @Query("SELECT c.code FROM Currency c WHERE c.isActive = true ORDER BY c.code")
    List<String> findAllActiveCodes();

    boolean existsByCode(String code);

    boolean existsByCodeAndIsActiveTrue(String code);
}