package com.example.musinsaPointSystem.exception;

import jakarta.persistence.OptimisticLockException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 전역 예외 처리 핸들러
 *
 * 애플리케이션에서 발생하는 모든 예외를 처리하고 적절한 HTTP 응답 반환
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 입력값 검증 실패 예외 처리 (400)
     */
    @ExceptionHandler(InvalidPointException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidPoint(InvalidPointException e) {
        log.warn("입력값 오류: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * 데이터 없음 예외 처리 (404)
     */
    @ExceptionHandler(PointNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(PointNotFoundException e) {
        log.warn("데이터 없음: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * 비즈니스 로직 오류 예외 처리 (409)
     */
    @ExceptionHandler(PointOperationException.class)
    public ResponseEntity<Map<String, Object>> handleOperation(PointOperationException e) {
        log.warn("비즈니스 오류: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * 낙관적 락 충돌 예외 처리 (409)
     */
    @ExceptionHandler(OptimisticLockException.class)
    public ResponseEntity<Map<String, Object>> handleOptimisticLock(OptimisticLockException e) {
        log.warn("동시성 충돌: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.CONFLICT,
                "다른 사용자가 먼저 처리했습니다. 다시 시도해주세요.");
    }

    /**
     * 기타 예외 처리 (500)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception e) {
        log.error("서버 오류", e);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다.");
    }

    /**
     * 에러 응답 생성 헬퍼 메서드
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status.value());
        body.put("message", message);
        body.put("timestamp", LocalDateTime.now());
        return ResponseEntity.status(status).body(body);
    }
}