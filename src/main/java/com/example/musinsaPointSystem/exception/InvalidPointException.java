package com.example.musinsaPointSystem.exception;
/**
 * 포인트 입력값 검증 실패 예외
 *
 * 금액, 만료일 등 입력값이 올바르지 않을 때 발생
 */
public class InvalidPointException extends PointException {
    public InvalidPointException(String message) {
        super(message);
    }
}