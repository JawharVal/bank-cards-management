package com.example.bankcards.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;



public record TransferRequest(
        @NotNull Long fromCardId,
        @NotNull Long toCardId,
        @Positive BigDecimal amount
) {}

