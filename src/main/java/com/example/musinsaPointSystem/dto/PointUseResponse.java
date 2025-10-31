package com.example.musinsaPointSystem.dto;

import lombok.*;
import java.math.BigDecimal;

/**
 * 포인트 사용 응답 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointUseResponse {
    /** 생성된 사용 거래 키 */
    private String pointKey;

    /** 사용자 ID */
    private Long userId;

    /** 사용한 금액 */
    private BigDecimal usedAmount;

    /** 주문 번호 */
    private String orderNumber;

    /** 사용 후 현재 잔액 */
    private BigDecimal currentBalance;
}