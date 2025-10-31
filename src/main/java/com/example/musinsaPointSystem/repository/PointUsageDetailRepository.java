package com.example.musinsaPointSystem.repository;

import com.example.musinsaPointSystem.domain.entity.PointUsageDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 포인트 사용 상세 리포지토리
 */
@Repository
public interface PointUsageDetailRepository extends JpaRepository<PointUsageDetail, Long> {

    /**
     * 사용 포인트 키로 사용 상세 목록 조회
     */
    List<PointUsageDetail> findByUsePointKey(String usePointKey);

}