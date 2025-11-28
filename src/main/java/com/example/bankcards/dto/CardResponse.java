package com.example.bankcards.dto;


import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.util.CardMaskUtil;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardResponse(
        Long id,
        String maskedNumber,
        BigDecimal balance,
        CardStatus status,
        LocalDate expiryDate
) {
    public static CardResponse from(Card card) {
        return new CardResponse(
                card.getId(),
                CardMaskUtil.mask(card.getLast4()),
                card.getBalance(),
                card.getStatus(),
                card.getExpiryDate()
        );
    }
}
