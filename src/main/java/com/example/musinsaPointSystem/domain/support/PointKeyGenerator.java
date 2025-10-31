package com.example.musinsaPointSystem.domain.support;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PointKeyGenerator {
    public String generatePointKey() {
        /* 충돌 가능성 낮은 key 구현을 위해 UUID를 pointKey 값으로 사용 */
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
    }
}
