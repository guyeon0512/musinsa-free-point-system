package com.example.musinsaPointSystem.exception;
/**
 * 포인트 시스템 최상위 예외
 */
public class PointException extends RuntimeException {
    public PointException(String message) {
        super(message);
    }
}