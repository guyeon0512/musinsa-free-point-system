package com.example.musinsaPointSystem.controller;

import com.example.musinsaPointSystem.dto.*;
import com.example.musinsaPointSystem.service.PointBalanceService;
import com.example.musinsaPointSystem.service.PointEarnService;
import com.example.musinsaPointSystem.service.PointHistoryService;
import com.example.musinsaPointSystem.service.PointUseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 포인트 API 컨트롤러
 *
 * 포인트 적립, 사용, 취소 등의 HTTP 요청을 처리하는 REST API 컨트롤러
 */
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointController {

    private final PointEarnService pointEarnService;
    private final PointUseService pointUseService;
    private final PointBalanceService pointBalanceService;
    private final PointHistoryService  pointHistoryService;

    /**
     * 포인트 적립
     *
     * @param request 적립 요청 정보 (userId, amount, isManual 등)
     * @return 적립 결과 (pointKey, 현재 잔액 등)
     */
    @PostMapping("/earn")
    public ResponseEntity<PointEarnResponse> earnPoints(
            @Valid @RequestBody PointEarnRequest request) {
        return ResponseEntity.ok(pointEarnService.earnPoints(request));
    }

    /**
     * 포인트 적립 취소
     *
     * @param request 취소 요청 정보 (pointKey, userId)
     * @return 취소 결과 (cancelPointKey, 취소 금액 등)
     */
    @PostMapping("/cancel-earn")
    public ResponseEntity<PointCancelEarnResponse> cancelEarn(
            @Valid @RequestBody PointCancelEarnRequest request) {
        return ResponseEntity.ok(pointEarnService.cancelEarn(request));
    }

    /**
     * 포인트 사용
     *
     * @param request 사용 요청 정보 (userId, amount, orderNumber)
     * @return 사용 결과 (usePointKey, 사용된 포인트 내역 등)
     */
    @PostMapping("/use")
    public ResponseEntity<PointUseResponse> usePoints(
            @Valid @RequestBody PointUseRequest request) {
        return ResponseEntity.ok(pointUseService.usePoints(request));
    }

    /**
     * 포인트 사용 취소
     *
     * @param request 사용 취소 요청 정보 (usePointKey, userId)
     * @return 사용 취소 결과 (새로 생성된 적립 포인트 목록 등)
     */
    @PostMapping("/cancel-use")
    public ResponseEntity<PointCancelUseResponse> cancelUse(
            @Valid @RequestBody PointCancelUseRequest request) {
        return ResponseEntity.ok(pointUseService.cancelUse(request));
    }

    /**
     * 사용자 포인트 잔액 조회
     *
     * @param userId 사용자 ID
     * @return 현재 사용 가능한 포인트 잔액
     */
    @GetMapping("/balance/{userId}")
    public ResponseEntity<PointBalanceResponse> getBalance(
            @PathVariable Long userId) {
        return ResponseEntity.ok(pointBalanceService.getBalance(userId));
    }

    /**
     * 포인트 거래 내역 조회
     *
     * @param userId 사용자 ID
     * @return 포인트 거래 내역 목록 (적립, 사용, 취소)
     */
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<PointHistoryResponse>> getHistory(
            @PathVariable Long userId) {
        return ResponseEntity.ok(pointHistoryService.getHistory(userId));
    }
}