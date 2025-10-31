package com.example.musinsaPointSystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * 포인트 사용 취소 요청 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointCancelUseRequest {
    /** 취소할 사용 포인트 키 */
    @NotBlank(message = "포인트 키는 필수입니다.")
    private String pointKey;

    /** 사용자 ID */
    @NotNull(message = "사용자 ID는 필수입니다.")
    private Long userId;

    /** 취소 금액 (null이면 전체 취소) */
    private BigDecimal amount;
}