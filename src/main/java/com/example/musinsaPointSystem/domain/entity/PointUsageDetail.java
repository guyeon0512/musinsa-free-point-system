package com.example.musinsaPointSystem.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 포인트 사용 상세 엔티티
 *
 * 포인트 사용 시 어떤 적립 건에서 얼마를 사용했는지 1원 단위로 추적
 */
@Entity
@Table(name = "point_usage_detail", indexes = {
        @Index(name = "idx_use_point_key", columnList = "usePointKey"),
        @Index(name = "idx_earn_point_key", columnList = "earnPointKey")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class PointUsageDetail {

    /** 기본키 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 사용 포인트 키 (USE 거래의 pointKey) */
    @Column(nullable = false, length = 50)
    private String usePointKey;

    /** 적립 포인트 키 (EARN 거래의 pointKey) */
    @Column(nullable = false, length = 50)
    private String earnPointKey;

    /** 사용한 금액 */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal usedAmount;

    /** 취소된 금액 */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal canceledAmount;

    /** 사용자 ID */
    @Column(nullable = false)
    private Long userId;

    /** 주문 번호 */
    @Column(length = 50)
    private String orderNumber;

    /** 생성 시간 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 수정 시간 */
    private LocalDateTime updatedAt;

    /** 낙관적 락 버전 */
    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (canceledAmount == null) {
            canceledAmount = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 취소 금액을 추가합니다.
     *
     * @param amount 추가할 취소 금액
     */
    public void addCanceledAmount(BigDecimal amount) {
        this.canceledAmount = this.canceledAmount.add(amount);
    }

    /**
     * 취소 가능한 금액을 계산합니다.
     *
     * @return 사용 금액 - 취소된 금액
     */
    public BigDecimal getAvailableCancelAmount() {
        return usedAmount.subtract(canceledAmount);
    }
}