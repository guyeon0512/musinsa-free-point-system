package com.example.musinsaPointSystem.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 포인트 적립 응답 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointEarnResponse {
    /** 생성된 포인트 거래 승인번호 */
    private String pointKey;

    /** 사용자 ID */
    private Long userId;

    /** 적립 금액 */
    private BigDecimal amount;

    /** 포인트 만료일 */
    private LocalDateTime expirationDate;

    /** 적립 후 현재 잔액 */
    private BigDecimal currentBalance;
}