# 무료 포인트 시스템 API

## 프로젝트 개요
포인트 적립, 사용, 취소 기능을 제공하는 RESTful API 시스템

## 기술 스택
- Java 21
- Spring Boot 3.3.5
- H2 Database
- JPA/Hibernate
- Gradle
- Lombok

## 주요 기능
### 1. **포인트 적립**
- 일반 적립
- 관리자 수기 지급
- 최대 보유 한도 검증
### 2. **적립 취소**
- 전액 미사용 포인트 적립건에 한해 취소 가능
### 3. **포인트 사용**
- 주문 시 관리자 수기 지급 건, 만료일 짧은 순 기준으로 우선순위 사용
- 사용된 주문 건 관리
### 4. **사용 취소**
- 전체/부분 취소
- 만료 포인트 재적립

## 데이터베이스 설계

### 테이블구조
### 1. PointTransaction (포인트 거래 테이블)
- 모든 적립/사용/취소 거래를 **INSERT로만** 기록
- `remainingAmount`는 현재 잔액만 표시 (UPDATE 발생)
- 거래 자체는 절대 삭제/수정되지 않음

### 2. PointUsageDetail (포인트 사용 상세 테이블)
- 어떤 적립 건에서 얼마를 사용했는지 **1원 단위 추적**
- 사용 취소 내역도 모두 기록

상세 ERD는 `src/main/resources/erd.png` 참조

# 프로젝트 구조

```
point-system/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── pointsystem/
│   │   │               ├── MssPointSystemApplication.java
│   │   │               ├── config/
│   │   │               │   └── PointConfig.java
│   │   │               ├── controller/
│   │   │               │   └── PointController.java
│   │   │               ├── domain/
│   │   │               │   └── entity/
│   │   │               │   │   ├── PointTransaction.java
│   │   │               │   │   └── PointUsageDetail.java
│   │   │               │   └── policy/
│   │   │               │   │   └── PointPolicy.java
│   │   │               │   │   └── PointPolicyImpl.java
│   │   │               │   └── support/
│   │   │               │       └── PointKeyGenerator.java
│   │   │               ├── dto/
│   │   │               │   ├── PointEarnRequest.java
│   │   │               │   ├── PointEarnResponse.java
│   │   │               │   ├── PointCancelEarnRequest.java
│   │   │               │   ├── PointCancelEarnResponse.java
│   │   │               │   ├── PointUseRequest.java
│   │   │               │   ├── PointUseResponse.java
│   │   │               │   ├── PointCancelUseRequest.java
│   │   │               │   ├── PointCancelUseResponse.java
│   │   │               │   ├── PointBalanceResponse.java
│   │   │               │   └── PointHistoryResponse.java
│   │   │               ├── exception/
│   │   │               │   ├── PointNotFoundException.java
│   │   │               │   ├── InvalidPointException.java
│   │   │               │   ├── PointException.java
│   │   │               │   ├── PointOperationException.java
│   │   │               │   └── GlobalExceptionHandler.java
│   │   │               ├── repository/
│   │   │               │   ├── PointTransactionRepository.java
│   │   │               │   └── PointUsageDetailRepository.java
│   │   │               └── service/
│   │   │                   └── PointBalanceService.java
│   │   │                   └── PointEarnService.java
│   │   │                   └── PointUseService.java
│   │   │                   └── PointHistoryService.java

│       └── resources/
│           ├── application.yml
│           └── erd.png
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── .gitignore
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
└── README.md
```

## 패키지 구조 설명

### 1. config
- **PointConfig.java**: 포인트 시스템 설정 관리
    - 최대/최소 적립 금액
    - 최대 보유 가능 포인트
    - 만료일 설정

### 2. controller
- **PointController.java**: REST API 엔드포인트 정의
    - 포인트 적립/취소
    - 포인트 사용/취소
    - 잔액/히스토리 조회

### 3. domain/entity
- **PointTransaction.java**: 포인트 거래 기록 엔티티
    - 적립, 사용, 취소 모든 거래 기록
    - pointKey로 각 거래 고유 식별
    - 만료일, 잔여 금액 관리

- **PointUsageDetail.java**: 포인트 사용 상세 내역
    - 어떤 적립건에서 얼마를 사용했는지 추적
    - 사용 취소 금액 관리

### 4. dto
요청/응답 데이터 전송 객체

### 5. exception
- 커스텀 예외 클래스들
- **GlobalExceptionHandler.java**: 전역 예외 처리
-  PointNotFoundException.java : 포인트 데이터를 찾을 수 없음 예외
-  InvalidPointException.java : 포인트 입력값 검증 실패 예외
-  PointException.java : 포인트 시스템 최상위 예외
-  PointOperationException.java : 포인트 비즈니스 로직 오류 예외

### 6. repository
- JPA 리포지토리 인터페이스
- 쿼리 작

### 7. service
- **PointService.java**: 핵심 비즈니스 로직
    - 포인트 적립/사용/취소 처리
    - 만료 포인트 관리
    - 사용 우선순위 제어

## 비즈니스 로직 설명
### 1. 트랜잭션 관리
- `@Transactional` 어노테이션을 통한 선언적 트랜잭션
- 각 작업의 원자성 보장

### 2. 동시성 제어
- JPA Optimistic Locking (`@Version`) 사용
- 동시에 같은 포인트를 사용하는 경우 방지

### 3. pointKey 생성
- 중복 key생성 방지를 위한 UUID 기반으로 20자리 고유 키 생성
- 각 거래를 고유하게 식별

### 4. 적립 취소 제약
- 해당 적립 건에서 사용된 포인트가 있으면 취소 불가
- 
### 5. 포인트 사용 우선순위
1. 관리자 수기 지급 포인트 우선 (`isManual = true`)
2. 만료일이 짧은 순서
3. 위 조건을 쿼리로 구현:
```sql
ORDER BY isManual DESC, expirationDate ASC
```
### 6. 사용 취소 시 만료 포인트 처리
- 만료된 포인트는 원래 적립 건으로 복구하지 않고 신규 적립 처리
- 만료되지 않은 포인트는 원래 적립 건의 가용 잔액으로 복구

### 7. 만료 포인트 처리
- 사용 취소 시 원 적립건이 만료되었다면
- 신규 적립으로 처리 (새로운 pointKey 발급)
- 원래 적립건의 pointKey를 `relatedPointKey`에 기록 (운영시 데이터 추적을 위한 추가 설정 값)

### 8. 포인트 추적
- `PointUsageDetail` 테이블로 1원 단위 추적
- usePointKey와 earnPointKey로 연결
- 어떤 주문에서 어떤 적립건을 사용했는지 추적가능
- 사용취소시 신규발급 방식이 아닌 기존 적립금 원복이기 때문에 적립-사용 거래 간의 관계 필요

## 설정 관리

### application.yml
- H2 데이터베이스 설정
- JPA 설정
- 포인트 시스템 비즈니스 규칙 설정

### 하드코딩 방지
모든 제약 조건을 `PointConfig`에서 관리:
```yaml
point:
  max-earn-amount: 100000 # 1회 최대 적립 가능 포인트
  min-earn-amount: 1
  max-balance: 1000000 # 개인별 최대 보유 가능 포인트
  default-expiration-days: 365 # 기본 만료일
  min-expiration-days: 1
  max-expiration-days: 1825
```
## 빌드 및 실행
```bash
# 프로젝트 클론
git clone <repository-url>
cd point-system

# 빌드
./gradlew clean build

# 실행
./gradlew bootRun

# 또는 JAR 파일 실행
java -jar build/libs/point-system-0.0.1-SNAPSHOT.jar
```
## H2 Console 접속

애플리케이션 실행 후 다음 URL로 접속:
```
http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:pointdb
Username: sa
Password: (공백)
```

## API 사용예시

### 1. 포인트 적립
```http
POST /api/points/earn
Content-Type: application/json

{
  "userId": 1,
  "amount": 1000,
  "isManual": false,
  "expirationDays": 365,
  "description": "구매 적립"
}
```

### 2. 적립 취소
```http
POST /api/points/cancel-earn
Content-Type: application/json

{
  "pointKey": "A",
  "userId": 1
}
```

### 3. 포인트 사용
```http
POST /api/points/use
Content-Type: application/json

{
  "userId": 1,
  "amount": 1200,
  "orderNumber": "A1234"
}
```

### 4. 사용 취소
```http
POST /api/points/cancel-use
Content-Type: application/json

{
  "pointKey": "C",
  "userId": 1,
  "amount": 1100
}
```

