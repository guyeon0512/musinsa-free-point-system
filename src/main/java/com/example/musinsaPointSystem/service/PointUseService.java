package com.example.musinsaPointSystem.service;

import com.example.musinsaPointSystem.domain.entity.PointTransaction;
import com.example.musinsaPointSystem.domain.entity.PointUsageDetail;
import com.example.musinsaPointSystem.domain.policy.PointPolicy;
import com.example.musinsaPointSystem.domain.support.PointKeyGenerator;
import com.example.musinsaPointSystem.dto.PointCancelUseRequest;
import com.example.musinsaPointSystem.dto.PointCancelUseResponse;
import com.example.musinsaPointSystem.dto.PointUseRequest;
import com.example.musinsaPointSystem.dto.PointUseResponse;
import com.example.musinsaPointSystem.exception.InvalidPointException;
import com.example.musinsaPointSystem.exception.PointNotFoundException;
import com.example.musinsaPointSystem.exception.PointOperationException;
import com.example.musinsaPointSystem.repository.PointTransactionRepository;
import com.example.musinsaPointSystem.repository.PointUsageDetailRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 포인트 서비스
 * 포인트 적립, 사용, 취소 로직 처리
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class PointUseService {

    private final PointTransactionRepository pointTransactionRepository;
    private final PointUsageDetailRepository pointUsageDetailRepository;
    private final PointPolicy pointPolicy;
    private final PointKeyGenerator pointKeyGenerator;
    private final PointBalanceService  pointBalanceService;
    private final PointEarnService pointEarnService;

    /**
     * 포인트 사용
     * - 수기 지급 포인트 우선 사용
     * - 만료일 짧은 순서로 차감
     * - 1원 단위 추적 (PointUsageDetail)
     */
    @Transactional
    public PointUseResponse usePoints(PointUseRequest request) {
        pointPolicy.validateUseAmount(request.getUserId(), request.getAmount());

        List<PointTransaction> availablePoints = pointTransactionRepository
                .findAvailablePointsForUse(request.getUserId(), LocalDateTime.now());

        BigDecimal remainingUseAmount = request.getAmount();
        List<PointUsageDetail> usageDetails = new ArrayList<>();
        String usePointKey = pointKeyGenerator.generatePointKey();

        for (PointTransaction earnTx : availablePoints) {
            if (remainingUseAmount.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal availableAmount = earnTx.getRemainingAmount();
            BigDecimal useAmount = remainingUseAmount.min(availableAmount);//적립 주문건의 잔여금액이 사용 될 금액보다 크면 사용금액 적으면 적립권금액으로 처리

            PointUsageDetail detail = PointUsageDetail.builder()
                    .usePointKey(usePointKey)
                    .earnPointKey(earnTx.getPointKey())
                    .usedAmount(useAmount)
                    .canceledAmount(BigDecimal.ZERO)
                    .userId(request.getUserId())
                    .orderNumber(request.getOrderNumber())
                    .build();

            usageDetails.add(detail);
            earnTx.updateRemainingAmount(availableAmount.subtract(useAmount));
            remainingUseAmount = remainingUseAmount.subtract(useAmount);
        }

        if (remainingUseAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new PointOperationException("사용 가능한 포인트가 부족합니다.");
        }

        pointUsageDetailRepository.saveAll(usageDetails);

        PointTransaction useTransaction = PointTransaction.builder()
                .pointKey(usePointKey)
                .userId(request.getUserId())
                .transactionType(PointTransaction.TransactionType.USE)
                .amount(request.getAmount().negate())
                .remainingAmount(request.getAmount().negate())
                .isManual(false)
                .orderNumber(request.getOrderNumber())
                .isExpired(false)
                .description("주문 사용: " + request.getOrderNumber())
                .build();

        pointTransactionRepository.save(useTransaction);

        log.info("포인트 사용 완료 - pointKey: {}, userId: {}, amount: {}, orderNumber: {}",
                usePointKey, request.getUserId(), request.getAmount(), request.getOrderNumber());

        return PointUseResponse.builder()
                .pointKey(usePointKey)
                .userId(request.getUserId())
                .usedAmount(request.getAmount())
                .orderNumber(request.getOrderNumber())
                .currentBalance(pointBalanceService.getCurrentBalance(request.getUserId()))
                .build();
    }

    /**
     * 사용 취소
     * - 만료된 포인트는 신규 적립 처리
     * - 만료 안 된 포인트는 원래 적립건에 복구
     */
    @Transactional
    public PointCancelUseResponse cancelUse(PointCancelUseRequest request) {
        PointTransaction useTransaction = pointTransactionRepository
                .findByPointKeyAndUserId(request.getPointKey(), request.getUserId())
                .orElseThrow(() -> new PointNotFoundException("사용 내역을 찾을 수 없습니다."));

        if (useTransaction.getTransactionType() != PointTransaction.TransactionType.USE) {
            throw new InvalidPointException("사용 건만 취소할 수 있습니다.");
        }

        List<PointUsageDetail> usageDetails = pointUsageDetailRepository
                .findByUsePointKey(request.getPointKey());

        BigDecimal totalAvailableCancel = usageDetails.stream()
                .map(PointUsageDetail::getAvailableCancelAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal cancelAmount = request.getAmount() != null ?
                request.getAmount() : totalAvailableCancel;

        if (cancelAmount.compareTo(totalAvailableCancel) > 0) {
            throw new PointOperationException("취소 가능한 금액을 초과했습니다.");
        }

        BigDecimal remainingCancelAmount = cancelAmount;
        String cancelPointKey = pointKeyGenerator.generatePointKey();

        for (PointUsageDetail detail : usageDetails) {
            if (remainingCancelAmount.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal availableCancel = detail.getAvailableCancelAmount();
            BigDecimal currentCancelAmount = remainingCancelAmount.min(availableCancel);

            PointTransaction earnTransaction = pointTransactionRepository
                    .findByPointKey(detail.getEarnPointKey())
                    .orElseThrow(() -> new PointNotFoundException("원 적립 건을 찾을 수 없습니다."));

            if (earnTransaction.getIsExpired()) {
                pointEarnService.createNewEarnForExpiredPoint(request.getUserId(), currentCancelAmount, earnTransaction);
            } else {
                earnTransaction.updateRemainingAmount(
                        earnTransaction.getRemainingAmount().add(currentCancelAmount));
            }

            detail.addCanceledAmount(currentCancelAmount);
            remainingCancelAmount = remainingCancelAmount.subtract(currentCancelAmount);
        }

        PointTransaction cancelTransaction = PointTransaction.builder()
                .pointKey(cancelPointKey)
                .userId(request.getUserId())
                .transactionType(PointTransaction.TransactionType.USE_CANCEL)
                .amount(cancelAmount)
                .remainingAmount(BigDecimal.ZERO)
                .isManual(false)
                .orderNumber(useTransaction.getOrderNumber())
                .relatedPointKey(request.getPointKey())
                .isExpired(false)
                .description("사용 취소: " + request.getPointKey())
                .build();

        pointTransactionRepository.save(cancelTransaction);

        log.info("포인트 사용 취소 완료 - originalPointKey: {}, cancelPointKey: {}, amount: {}",
                request.getPointKey(), cancelPointKey, cancelAmount);

        return PointCancelUseResponse.builder()
                .cancelPointKey(cancelPointKey)
                .originalPointKey(request.getPointKey())
                .canceledAmount(cancelAmount)
                .currentBalance(pointBalanceService.getCurrentBalance(request.getUserId()))
                .build();
    }
}