package com.example.bankcards.service.impl;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.CardTransfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardTransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.CardEncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardTransferRepository cardTransferRepository;

    // ---------- ADMIN ----------

    @Override
    public CardResponse createCard(CreateCardRequest request) {
        var owner = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        String plainNumber = request.number();
        if (plainNumber == null || plainNumber.length() < 4) {
            throw new BusinessException("Card number is invalid");
        }

        String last4 = plainNumber.substring(plainNumber.length() - 4);

        // временно можно просто хранить как есть, но лучше через утилиту
        String encrypted;
        try {
            encrypted = CardEncryptionUtil.encrypt(plainNumber);
        } catch (Exception e) {
            throw new BusinessException("Failed to encrypt card number");
        }

        Card card = Card.builder()
                .owner(owner)
                .cardNumberEncrypted(encrypted)
                .last4(last4)
                .expiryDate(request.expiryDate())
                .status(CardStatus.ACTIVE)
                .balance(request.balance() != null ? request.balance() : BigDecimal.ZERO)
                .build();

        Card saved = cardRepository.save(card);
        return CardResponse.from(saved);
    }

    @Override
    public CardResponse blockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        if (card.getStatus() == CardStatus.BLOCKED) {
            return CardResponse.from(card);
        }

        card.setStatus(CardStatus.BLOCKED);
        return CardResponse.from(cardRepository.save(card));
    }

    @Override
    public CardResponse activateCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new BusinessException("Cannot activate expired card");
        }

        card.setStatus(CardStatus.ACTIVE);
        return CardResponse.from(cardRepository.save(card));
    }

    @Override
    public void deleteCard(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new NotFoundException("Card not found");
        }
        cardRepository.deleteById(cardId);
    }

    @Override
    public Page<CardResponse> getAllCards(CardStatus status, Pageable pageable) {
        Page<Card> cards;
        if (status != null) {
            cards = cardRepository.findByStatus(status, pageable);
        } else {
            cards = cardRepository.findAll(pageable);
        }
        return cards.map(CardResponse::from);
    }

    // ---------- USER ----------

    @Override
    public Page<CardResponse> getUserCards(String username, CardStatus status, Pageable pageable) {
        var owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Page<Card> cards;
        if (status != null) {
            cards = cardRepository.findByOwnerAndStatus(owner, status, pageable);
        } else {
            cards = cardRepository.findByOwner(owner, pageable);
        }

        return cards.map(CardResponse::from);
    }

    @Override
    public void transferBetweenOwnCards(String username, TransferRequest request) {
        var owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        var from = cardRepository.findByIdAndOwner(request.fromCardId(), owner)
                .orElseThrow(() -> new BusinessException("Source card not found or does not belong to user"));

        var to = cardRepository.findByIdAndOwner(request.toCardId(), owner)
                .orElseThrow(() -> new BusinessException("Target card not found or does not belong to user"));

        if (from.getStatus() != CardStatus.ACTIVE || to.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("Both cards must be active");
        }

        if (from.getBalance().compareTo(request.amount()) < 0) {
            throw new BusinessException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));

        cardRepository.save(from);
        cardRepository.save(to);

        // опционально — логируем перевод
        /*
        CardTransfer transfer = new CardTransfer();
        transfer.setFromCard(from);
        transfer.setToCard(to);
        transfer.setAmount(request.amount());
        transfer.setCreatedAt(LocalDateTime.now());
        cardTransferRepository.save(transfer);
        */
    }

    @Override
    public CardResponse requestBlock(String username, Long cardId) {
        var owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Card card = cardRepository.findByIdAndOwner(cardId, owner)
                .orElseThrow(() -> new BusinessException("Card not found or does not belong to user"));

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("Only active cards can be blocked");
        }

        // В обученном проекте можно сразу блокировать
        card.setStatus(CardStatus.BLOCKED);
        return CardResponse.from(cardRepository.save(card));
    }
}
