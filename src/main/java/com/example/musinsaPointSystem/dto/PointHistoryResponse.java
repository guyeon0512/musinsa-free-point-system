package com.example.musinsaPointSystem.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 포인트 히스토리 응답 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointHistoryResponse {
    /** 포인트 거래 키 */
    private String pointKey;

    /** 거래 유형 (EARN, USE, EARN_CANCEL, USE_CANCEL) */
    private String transactionType;

    /** 거래 금액 */
    private BigDecimal amount;

    /** 잔여 금액 */
    private BigDecimal remainingAmount;

    /** 주문 번호 */
    private String orderNumber;

    /** 거래 설명 */
    private String description;

    /** 만료일 */
    private LocalDateTime expirationDate;

    /** 만료 여부 */
    private Boolean isExpired;

    /** 거래 생성 시간 */
    private LocalDateTime createdAt;
}