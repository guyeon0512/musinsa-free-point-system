package com.example.musinsaPointSystem.domain.policy;

import com.example.musinsaPointSystem.config.PointConfig;
import com.example.musinsaPointSystem.exception.InvalidPointException;
import com.example.musinsaPointSystem.exception.PointOperationException;
import com.example.musinsaPointSystem.repository.PointTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 포인트 정책 구현체
 * - PointConfig 설정값 기반으로 정책 검증 수행
 */
@Component
@RequiredArgsConstructor
public class PointPolicyImpl implements PointPolicy {

    private final PointConfig pointConfig;
    private final PointTransactionRepository pointTransactionRepository;

    @Override
    public void validateEarnAmount(BigDecimal amount) {
        if (amount.compareTo(pointConfig.getMinEarnAmount()) < 0 ||
                amount.compareTo(pointConfig.getMaxEarnAmount()) > 0) {
            throw new InvalidPointException(
                    String.format("적립 가능한 포인트는 %s원 이상 %s원 이하입니다.",
                            pointConfig.getMinEarnAmount(), pointConfig.getMaxEarnAmount()));
        }
    }

    @Override
    public void validateExpirationDays(Integer days) {
        if (days < pointConfig.getMinExpirationDays() ||
                days >= pointConfig.getMaxExpirationDays()) {
            throw new InvalidPointException(
                    String.format("만료일은 %d일 이상 %d일 미만으로 설정해야 합니다.",
                            pointConfig.getMinExpirationDays(), pointConfig.getMaxExpirationDays()));
        }
    }

    @Override
    public void validateMaxBalance(Long userId, BigDecimal earnAmount) {
        BigDecimal currentBalance = pointTransactionRepository.calculateCurrentBalance(userId);
        BigDecimal newBalance = currentBalance.add(earnAmount);

        if (newBalance.compareTo(pointConfig.getMaxBalance()) > 0) {
            throw new PointOperationException(
                    String.format("최대 보유 가능 포인트(%s원)를 초과합니다.",
                            pointConfig.getMaxBalance()));
        }
    }

    @Override
    public void validateUseAmount(Long userId, BigDecimal useAmount) {
        BigDecimal currentBalance = pointTransactionRepository.calculateCurrentBalance(userId);
        if (useAmount.compareTo(currentBalance) > 0) {
            throw new PointOperationException("사용 가능한 포인트가 부족합니다.");
        }
    }

    @Override
    public LocalDateTime calculateExpirationDate(Integer days) {
        int expirationDays = (days != null)
                ? days
                : pointConfig.getDefaultExpirationDays();
        return LocalDateTime.now().plusDays(expirationDays);
    }
}
