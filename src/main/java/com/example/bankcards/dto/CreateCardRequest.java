package com.example.bankcards.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;

public record CreateCardRequest(
        Long userId,
        String number,
        LocalDate expiryDate,
        BigDecimal balance
) {}
