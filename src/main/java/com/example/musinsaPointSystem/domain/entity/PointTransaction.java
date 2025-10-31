package com.example.musinsaPointSystem.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 포인트 거래 엔티티
 *
 * 모든 포인트 거래 내역(적립, 사용, 취소)을 기록하는 테이블
 * 각 거래는 고유한 pointKey를 가지며, 원본 거래와의 관계를 추적가능
 */
@Entity
@Table(name = "point_transaction", indexes = {
        @Index(name = "idx_user_id", columnList = "userId"),
        @Index(name = "idx_point_key", columnList = "pointKey"),
        @Index(name = "idx_order_number", columnList = "orderNumber")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class PointTransaction {

    /** 거래 고유 ID (Primary Key) oracle에서 주로 sequence로 부여하는 pk 값 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 포인트 거래 승인번호 고유 키 (UUID) */
    @Column(nullable = false, unique = true, length = 50)
    private String pointKey;

    /** 사용자 ID */
    @Column(nullable = false)
    private Long userId;

    /** 거래 유형 (EARN: 적립, USE: 사용, EARN_CANCEL: 적립 취소, USE_CANCEL: 사용 취소) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType transactionType;

    /** 거래 금액 (양수: 적립/복구, 음수: 사용/차감) */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    /** 잔여 금액 (현재 사용 가능한 금액, 적립 시에만 사용) */
    @Column(precision = 19, scale = 2)
    private BigDecimal remainingAmount;

    /** 관리자 수기 지급 여부 (true: 만료일 무제한) */
    @Column(nullable = false)
    private Boolean isManual;

    /** 주문번호 (사용 및 사용 취소 시에만 입력) */
    @Column(length = 50)
    private String orderNumber;

    /** 관련 거래 키 (취소 시 원본 pointKey 참조) */
    @Column(length = 50)
    private String relatedPointKey;

    /** 포인트 만료일 (적립 시에만 설정) */
    private LocalDateTime expirationDate;

    /** 만료 여부 (true: 만료됨) */
    @Column(nullable = false)
    private Boolean isExpired;

    /** 거래 설명 */
    @Column(length = 500)
    private String description;

    /** 거래 생성일시 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 거래 수정일시 */
    private LocalDateTime updatedAt;

    /** 낙관적 락을 위한 버전 관리 */
    @Version
    private Long version;

    /**
     * 엔티티 저장 전 자동으로 생성일시 및 기본값 설정
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isExpired == null) {
            isExpired = false;
        }
        if (isManual == null) {
            isManual = false;
        }
    }

    /**
     * 엔티티 수정 전 자동으로 수정일시 갱신
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 잔여 금액 업데이트
     *
     * @param amount 업데이트할 잔여 금액
     */
    public void updateRemainingAmount(BigDecimal amount) {
        this.remainingAmount = amount;
    }

    /**
     * 포인트를 만료 상태로 변경
     */
    public void markAsExpired() {
        this.isExpired = true;
    }

    /**
     * 포인트 거래 유형
     */
    public enum TransactionType {
        /** 포인트 적립 */
        EARN,

        /** 포인트 적립 취소 */
        EARN_CANCEL,

        /** 포인트 사용 */
        USE,

        /** 포인트 사용 취소 */
        USE_CANCEL
    }
}