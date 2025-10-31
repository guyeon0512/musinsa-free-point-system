package com.example.musinsaPointSystem.exception;
/**
 * 포인트 데이터를 찾을 수 없음 예외
 *
 * 조회하려는 포인트 거래 내역이 존재하지 않을 때 발생
 */
public class PointNotFoundException extends PointException {
    public PointNotFoundException(String message) {
        super(message);
    }
}