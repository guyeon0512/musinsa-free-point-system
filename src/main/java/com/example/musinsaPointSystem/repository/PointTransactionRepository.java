package com.example.musinsaPointSystem.repository;

import com.example.musinsaPointSystem.domain.entity.PointTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 포인트 거래 리포지토리
 */
@Repository
public interface PointTransactionRepository extends JpaRepository<PointTransaction, Long> {

    /**
     * 포인트 키와 사용자 ID로 거래 조회
     */
    Optional<PointTransaction> findByPointKeyAndUserId(String pointKey, Long userId);

    /**
     * 포인트 키로 거래 조회
     */
    Optional<PointTransaction> findByPointKey(String pointKey);

    /**
     * 사용자의 모든 거래 내역 조회 (최신순)
     */
    List<PointTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 사용 가능한 포인트 조회 (수기지급 우선, 만료일 짧은 순)
     */
    @Query("SELECT pt FROM PointTransaction pt " +
            "WHERE pt.userId = :userId " +
            "AND pt.transactionType = 'EARN' " +
            "AND pt.remainingAmount > 0 " +
            "AND pt.isExpired = false " +
            "AND pt.expirationDate > :currentDate " +
            "ORDER BY pt.isManual DESC, pt.expirationDate ASC")
    List<PointTransaction> findAvailablePointsForUse(
            @Param("userId") Long userId,
            @Param("currentDate") LocalDateTime currentDate);

    /**
     * 사용자의 현재 포인트 잔액 계산
     */
    @Query("SELECT COALESCE(SUM(pt.amount), 0) FROM PointTransaction pt " +
            "WHERE pt.userId = :userId")
    BigDecimal calculateCurrentBalance(@Param("userId") Long userId);

    /**
     * 만료된 포인트 조회
     */
    @Query("SELECT pt FROM PointTransaction pt " +
            "WHERE pt.transactionType = 'EARN' " +
            "AND pt.isExpired = false " +
            "AND pt.expirationDate <= :currentDate")
    List<PointTransaction> findExpiredPoints(@Param("currentDate") LocalDateTime currentDate);
}