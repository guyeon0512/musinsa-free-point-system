package com.example.musinsaPointSystem.service;

import com.example.musinsaPointSystem.dto.PointBalanceResponse;
import com.example.musinsaPointSystem.repository.PointTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
@Service
@RequiredArgsConstructor
@Slf4j
public class PointBalanceService {

    private final PointTransactionRepository pointTransactionRepository;

    @Transactional(readOnly = true)
    public PointBalanceResponse getBalance(Long userId) {
        BigDecimal balance = getCurrentBalance(userId);

        return PointBalanceResponse.builder()
                .userId(userId)
                .balance(balance)
                .build();
    }

    public BigDecimal getCurrentBalance(Long userId) {
        return pointTransactionRepository.calculateCurrentBalance(userId);
    }
}
