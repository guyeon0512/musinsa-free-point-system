package com.example.musinsaPointSystem.domain.policy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 포인트 정책 정의 인터페이스
 * - 적립/사용/한도/만료 정책 등의 기준 정의
 * - 구현체(PointPolicyImpl)에서 실제 정책 로직 구현
 */
public interface PointPolicy {

    /**
     * 적립 금액 검증
     * @param amount 적립 요청 금액
     * @throws com.example.musinsaPointSystem.exception.InvalidPointException 정책 위반 시
     */
    void validateEarnAmount(BigDecimal amount);

    /**
     * 포인트 만료일 검증
     * @param expirationDays 설정된 만료일(일 단위)
     * @throws com.example.musinsaPointSystem.exception.InvalidPointException 정책 위반 시
     */
    void validateExpirationDays(Integer expirationDays);

    /**
     * 최대 보유 한도 검증
     * @param userId 사용자 ID
     * @param earnAmount 새로 적립될 포인트 금액
     * @throws com.example.musinsaPointSystem.exception.PointOperationException 한도 초과 시
     */
    void validateMaxBalance(Long userId, BigDecimal earnAmount);

    /**
     * 사용 가능한 포인트 금액 검증
     * @param userId 사용자 ID
     * @param useAmount 요청 사용 금액
     * @throws com.example.musinsaPointSystem.exception.PointOperationException 보유 금액 부족 시
     */
    void validateUseAmount(Long userId, BigDecimal useAmount);

    /**
     * 만료일 계산
     * @param expirationDays 요청 만료일 (null 가능)
     * @return 계산된 만료일(LocalDateTime)
     */
    LocalDateTime calculateExpirationDate(Integer expirationDays);
}