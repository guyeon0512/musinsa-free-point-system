package com.example.musinsaPointSystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * 포인트 적립 요청 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointEarnRequest {

    /** 사용자 ID (필수) */
    @NotNull(message = "사용자 ID는 필수입니다.")
    private Long userId;

    /** 적립 금액 (1원 이상, 필수) */
    @NotNull(message = "적립 금액은 필수입니다.")
    @DecimalMin(value = "1", message = "적립 금액은 1원 이상이어야 합니다.")
    private BigDecimal amount;

    /** 관리자 수기 지급 여부 (기본값: false) */
    @Builder.Default
    private Boolean isManual = false;

    /** 포인트 만료 일수 (기본값: 365일) */
    @Min(value = 1, message = "만료일은 최소 1일 이상이어야 합니다.")
    @Builder.Default
    private Integer expirationDays = 365;

    /** 적립 설명 (선택사항) */
    private String description;
}