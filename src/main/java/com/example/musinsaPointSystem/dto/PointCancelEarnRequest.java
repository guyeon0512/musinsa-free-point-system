package com.example.musinsaPointSystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * 포인트 적립 취소 요청 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointCancelEarnRequest {
    /** 취소할 적립 포인트 키 */
    @NotBlank(message = "포인트 키는 필수입니다.")
    private String pointKey;

    /** 사용자 ID */
    @NotNull(message = "사용자 ID는 필수입니다.")
    private Long userId;
}