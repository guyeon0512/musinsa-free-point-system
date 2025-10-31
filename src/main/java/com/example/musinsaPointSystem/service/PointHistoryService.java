package com.example.musinsaPointSystem.service;

import com.example.musinsaPointSystem.domain.entity.PointTransaction;
import com.example.musinsaPointSystem.dto.*;
import com.example.musinsaPointSystem.exception.*;
import com.example.musinsaPointSystem.repository.PointTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 포인트 서비스
 * 포인트 적립, 사용, 취소 로직 처리
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class PointHistoryService {

    private final PointTransactionRepository pointTransactionRepository;

    @Transactional(readOnly = true)
    public List<PointHistoryResponse> getHistory(Long userId) {
        List<PointTransaction> transactions = pointTransactionRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
        // 빈 리스트면 예외 던지기
        if (transactions.isEmpty()) {
            throw new PointNotFoundException("포인트 이력이 없는 고객 아이디입니다.");
        }

        return transactions.stream()
                .map(tx -> PointHistoryResponse.builder()
                        .pointKey(tx.getPointKey())
                        .transactionType(tx.getTransactionType().name())
                        .amount(tx.getAmount())
                        .remainingAmount(tx.getRemainingAmount())
                        .orderNumber(tx.getOrderNumber())
                        .description(tx.getDescription())
                        .expirationDate(tx.getExpirationDate())
                        .isExpired(tx.getIsExpired())
                        .createdAt(tx.getCreatedAt())
                        .build())
                .toList();
    }


}