package com.example.musinsaPointSystem.dto;

import lombok.*;
import java.math.BigDecimal;

/**
 * 포인트 잔액 조회 응답 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointBalanceResponse {
    /** 사용자 ID */
    private Long userId;

    /** 현재 포인트 잔액 */
    private BigDecimal balance;
}