package com.example.musinsaPointSystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * 포인트 사용 요청 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointUseRequest {
    /** 사용자 ID */
    @NotNull(message = "사용자 ID는 필수입니다.")
    private Long userId;

    /** 사용 금액 */
    @NotNull(message = "사용 금액은 필수입니다.")
    @DecimalMin(value = "1", message = "사용 금액은 1원 이상이어야 합니다.")
    private BigDecimal amount;

    /** 주문 번호 */
    @NotBlank(message = "주문번호는 필수입니다.")
    private String orderNumber;
}