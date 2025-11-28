package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardTransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock CardRepository cardRepository;
    @Mock UserRepository userRepository;
    @Mock CardTransferRepository cardTransferRepository;

    CardServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CardServiceImpl(cardRepository, userRepository, cardTransferRepository);
    }

    @Test
    void transferBetweenOwnCards_success() {
        var user = new User();
        user.setUsername("user1");

        var from = Card.builder()
                .id(1L)
                .owner(user)
                .status(CardStatus.ACTIVE)
                .balance(new BigDecimal("100.00"))
                .build();

        var to = Card.builder()
                .id(2L)
                .owner(user)
                .status(CardStatus.ACTIVE)
                .balance(new BigDecimal("50.00"))
                .build();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdAndOwner(2L, user)).thenReturn(Optional.of(to));

        TransferRequest req = new TransferRequest(1L, 2L, new BigDecimal("30.00"));

        service.transferBetweenOwnCards("user1", req);

        assertEquals(new BigDecimal("70.00"), from.getBalance());
        assertEquals(new BigDecimal("80.00"), to.getBalance());
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void transferBetweenOwnCards_notEnoughMoney_throwsException() {
        var user = new User();
        user.setUsername("user1");

        var from = Card.builder()
                .id(1L)
                .owner(user)
                .status(CardStatus.ACTIVE)
                .balance(new BigDecimal("10.00"))
                .build();

        var to = Card.builder()
                .id(2L)
                .owner(user)
                .status(CardStatus.ACTIVE)
                .balance(new BigDecimal("50.00"))
                .build();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdAndOwner(2L, user)).thenReturn(Optional.of(to));

        TransferRequest req = new TransferRequest(1L, 2L, new BigDecimal("30.00"));

        assertThrows(BusinessException.class,
                () -> service.transferBetweenOwnCards("user1", req));

        verify(cardRepository, never()).save(any(Card.class));
    }
}
