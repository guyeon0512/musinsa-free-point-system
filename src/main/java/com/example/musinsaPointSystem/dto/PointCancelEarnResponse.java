package com.example.musinsaPointSystem.dto;

import lombok.*;
import java.math.BigDecimal;

/**
 * 포인트 적립 취소 응답 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointCancelEarnResponse {
    /** 생성된 취소 거래 키 */
    private String cancelPointKey;

    /** 원본 적립 포인트 키 */
    private String originalPointKey;

    /** 취소된 금액 */
    private BigDecimal canceledAmount;

    /** 취소 후 현재 잔액 */
    private BigDecimal currentBalance;
}