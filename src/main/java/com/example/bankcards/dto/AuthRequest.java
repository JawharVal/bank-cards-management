package com.example.bankcards.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;



public record AuthRequest(
        @NotBlank String username,
        @NotBlank String password
) {}

