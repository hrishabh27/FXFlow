package com.fintech.converter.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fintech.converter.util.BigDecimalDeserializer;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversionRequestDto {
    @NotBlank(message = "From currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
    private String baseCurrency;
    @NotBlank(message = "To currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
    private String targetCurrency;
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "Amount has too many digits")
    @JsonDeserialize(using = BigDecimalDeserializer.class)
    private BigDecimal amount;
}