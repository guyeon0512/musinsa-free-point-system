package com.example.musinsaPointSystem.exception;
/**
 * 포인트 비즈니스 로직 오류 예외
 *
 * 포인트 부족, 이미 사용됨 등 비즈니스 규칙 위반 시 발생
 */
public class PointOperationException extends PointException {
    public PointOperationException(String message) {
        super(message);
    }
}