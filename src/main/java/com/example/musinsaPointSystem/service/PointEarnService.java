package com.example.musinsaPointSystem.service;

import com.example.musinsaPointSystem.config.PointConfig;
import com.example.musinsaPointSystem.domain.entity.PointTransaction;
import com.example.musinsaPointSystem.domain.policy.PointPolicy;
import com.example.musinsaPointSystem.domain.support.PointKeyGenerator;
import com.example.musinsaPointSystem.dto.PointCancelEarnRequest;
import com.example.musinsaPointSystem.dto.PointCancelEarnResponse;
import com.example.musinsaPointSystem.dto.PointEarnRequest;
import com.example.musinsaPointSystem.dto.PointEarnResponse;
import com.example.musinsaPointSystem.exception.InvalidPointException;
import com.example.musinsaPointSystem.exception.PointNotFoundException;
import com.example.musinsaPointSystem.exception.PointOperationException;
import com.example.musinsaPointSystem.repository.PointTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PointEarnService {
    private final PointTransactionRepository pointTransactionRepository;
    private final PointKeyGenerator pointKeyGenerator;
    private final PointConfig pointConfig;
    private final PointPolicy pointPolicy;
    private final PointBalanceService pointBalanceService;

    /**
     * 포인트 적립
     * - 금액 검증 (1원 ~ 10만원)
     * - 최대 보유 한도 체크
     * - 만료일 설정
     */
    @Transactional
    public PointEarnResponse earnPoints(PointEarnRequest request) {
        pointPolicy.validateEarnAmount(request.getAmount());
        pointPolicy.validateExpirationDays(request.getExpirationDays());
        pointPolicy.validateMaxBalance(request.getUserId(), request.getAmount());

        String pointKey = pointKeyGenerator.generatePointKey();
        LocalDateTime expirationDate = pointPolicy.calculateExpirationDate(request.getExpirationDays());

        PointTransaction transaction = PointTransaction.builder()
                .pointKey(pointKey)
                .userId(request.getUserId())
                .transactionType(PointTransaction.TransactionType.EARN)
                .amount(request.getAmount())
                .remainingAmount(request.getAmount())
                .isManual(request.getIsManual())
                .expirationDate(expirationDate)
                .isExpired(false)
                .description(request.getDescription())
                .build();

        pointTransactionRepository.save(transaction);

        log.info("포인트 적립 완료 - pointKey: {}, userId: {}, amount: {}",
                pointKey, request.getUserId(), request.getAmount());

        return PointEarnResponse.builder()
                .pointKey(pointKey)
                .userId(request.getUserId())
                .amount(request.getAmount())
                .expirationDate(expirationDate)
                .currentBalance(pointBalanceService.getCurrentBalance(request.getUserId()))
                .build();
    }

    @Transactional
    public PointCancelEarnResponse cancelEarn(PointCancelEarnRequest request) {
        PointTransaction earnTransaction = pointTransactionRepository
                .findByPointKeyAndUserId(request.getPointKey(), request.getUserId())
                .orElseThrow(() -> new PointNotFoundException("적립 내역을 찾을 수 없습니다."));

        if (earnTransaction.getTransactionType() != PointTransaction.TransactionType.EARN) {
            throw new InvalidPointException("적립 건만 취소할 수 있습니다.");
        }

        if (!earnTransaction.getRemainingAmount().equals(earnTransaction.getAmount())) {
            throw new PointOperationException("이미 사용된 포인트가 있어 취소할 수 없습니다.");
        }

        String cancelPointKey = pointKeyGenerator.generatePointKey();
        PointTransaction cancelTransaction = PointTransaction.builder()
                .pointKey(cancelPointKey)
                .userId(request.getUserId())
                .transactionType(PointTransaction.TransactionType.EARN_CANCEL)
                .amount(earnTransaction.getAmount().negate())
                .remainingAmount(BigDecimal.ZERO)
                .isManual(false)
                .relatedPointKey(request.getPointKey())
                .isExpired(false)
                .description("적립 취소: " + request.getPointKey())
                .build();

        earnTransaction.updateRemainingAmount(BigDecimal.ZERO);

        pointTransactionRepository.save(cancelTransaction);

        log.info("포인트 적립 취소 완료 - originalPointKey: {}, cancelPointKey: {}, amount: {}",
                request.getPointKey(), cancelPointKey, earnTransaction.getAmount());

        return PointCancelEarnResponse.builder()
                .cancelPointKey(cancelPointKey)
                .originalPointKey(request.getPointKey())
                .canceledAmount(earnTransaction.getAmount())
                .currentBalance(pointBalanceService.getCurrentBalance(request.getUserId()))
                .build();
    }

    public void createNewEarnForExpiredPoint(Long userId, BigDecimal amount,
                                             PointTransaction originalEarn) {
        String newPointKey = pointKeyGenerator.generatePointKey();
        LocalDateTime newExpirationDate = LocalDateTime.now()
                .plusDays(pointConfig.getDefaultExpirationDays());

        PointTransaction newEarn = PointTransaction.builder()
                .pointKey(newPointKey)
                .userId(userId)
                .transactionType(PointTransaction.TransactionType.EARN)
                .amount(amount)
                .remainingAmount(amount)
                .isManual(originalEarn.getIsManual())
                .expirationDate(newExpirationDate)
                .isExpired(false)
                .relatedPointKey(originalEarn.getPointKey())
                .description("만료 포인트 재적립: " + originalEarn.getPointKey())
                .build();

        pointTransactionRepository.save(newEarn);

        log.info("만료 포인트 신규 적립 - newPointKey: {}, originalKey: {}, amount: {}",
                newPointKey, originalEarn.getPointKey(), amount);
    }
}
