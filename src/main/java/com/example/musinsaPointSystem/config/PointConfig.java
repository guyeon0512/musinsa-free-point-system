package com.example.musinsaPointSystem.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

/**
 * 포인트 시스템 설정 (application.yml)
 */
@Configuration
@ConfigurationProperties(prefix = "point")
@Getter
@Setter
public class PointConfig {//하드코딩 방지
    //변동 값은 application.yml에 선언하고 초기값 셋팅
    private BigDecimal maxEarnAmount = new BigDecimal("100000");
    private BigDecimal minEarnAmount = new BigDecimal("1");
    private BigDecimal maxBalance = new BigDecimal("1000000");
    //포인트 만료일 기본 365일 (최소 1일이상 최대 5년미만)
    private Integer defaultExpirationDays = 365;
    private Integer minExpirationDays = 1;
    private Integer maxExpirationDays = 1825;
}