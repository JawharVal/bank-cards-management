package com.example.bankcards.service;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CardService {
    CardResponse createCard(CreateCardRequest request);
    CardResponse blockCard(Long cardId);
    CardResponse activateCard(Long cardId);
    void deleteCard(Long cardId);
    Page<CardResponse> getAllCards(CardStatus status, Pageable pageable);


    CardResponse requestBlock(String username, Long cardId);

    Page<CardResponse> getUserCards(String username, CardStatus status, Pageable pageable);

    void transferBetweenOwnCards(String username, TransferRequest request);
}
