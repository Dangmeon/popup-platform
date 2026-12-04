# 결제 API k6 테스트

결제 승인, 동일 주문 중복 승인 방지, 서로 다른 주문의 동시 승인 및 중복 결제 취소를 검증하기 위한 k6 실행 가이드입니다.

## 1. 공통 실행 조건

- k6 설치 및 환경변수 설정은 상위 `k6/README.md` 참고
- 모든 명령어는 `k6` 디렉토리에서 실행
- 테스트 회원은 `setup/create-users.js`로 사전 생성
- Spring Boot는 `k6` 프로필로 실행
- Toss Payments API는 WireMock으로 대체
- 테스트 환경의 HikariCP 최대 커넥션 수 20
- 운영 환경이 아닌 테스트 전용 환경에서 실행
- 배포 환경에서는 `BASE_URL` 및 WireMock 연결 설정 변경

## 2. 테스트 스크립트

| 테스트 | 대상 API | 스크립트 |
|---|---|---|
| 정상 결제 승인 | `POST /api/payments/confirm` | `payment/payment-confirm-test.js` |
| 동일 주문 중복 승인 | `POST /api/payments/confirm` | `payment/payment-duplicate-test.js` |
| 서로 다른 주문 동시 승인 | `POST /api/orders`, `POST /api/payments/confirm` | `payment/payment-concurrency-test.js` |
| 동일 주문 중복 취소 | `PATCH /api/orders/{orderId}/cancel` | `payment/payment-cancel-test.js` |

---

## 3. 테스트 실행 방법

### 3-1. 정상 결제 승인

**사전 준비**

- 테스트 회원 1번 계정
- PENDING 상태 주문 1건
- 주문 만료 시간 10분 이내
- Toss 주문 ID 및 결제 금액 확인
- WireMock 승인 응답 설정

**환경변수**

```dotenv
TOSS_ORDER_ID=실제_TOSS_ORDER_ID
PAYMENT_AMOUNT=18000
PAYMENT_KEY=mock-payment-002
```

**실행**

```bash
k6 run payment/payment-confirm-test.js
```

테스트마다 새로운 PENDING 주문과 결제 키를 사용한다.

### 3-2. 동일 주문 중복 결제 승인

**사전 준비**

- PENDING 주문 1건
- 동일 주문 ID·결제 키·결제 금액 사용
- WireMock 승인 응답 설정
- HikariCP 커넥션 풀 설정 확인

**환경변수**

```dotenv
VUS=10
TOSS_ORDER_ID=실제_TOSS_ORDER_ID
PAYMENT_AMOUNT=119000
PAYMENT_KEY=mock-duplicate-002
```

**실행**

```bash
k6 run payment/payment-duplicate-test.js
```

결제 금액은 실제 주문 금액과 일치해야 한다.

### 3-3. 서로 다른 주문 동시 결제 승인

**사전 준비**

- 서로 다른 테스트 회원 10명
- 판매 가능한 OPEN 상태 상품
- 충분한 상품 재고 및 구매 가능 수량
- `setup()`에서 회원별 PENDING 주문 10건 자동 생성
- WireMock 승인 응답 설정

**환경변수**

```dotenv
VUS=10
PRODUCT_ID=26
```

**실행**

```bash
k6 run payment/payment-concurrency-test.js
```

`setup()`에서 각 회원이 로그인하여 주문을 생성한 후 VU별 결제 승인을 실행한다.

### 3-4. 동일 주문 중복 결제 취소

**사전 준비**

- 테스트 회원 1명
- 판매 가능한 OPEN 상태 상품
- `setup()`에서 PENDING 주문 생성
- WireMock으로 결제 승인 후 PAID 상태 준비
- WireMock 취소 응답 설정

**환경변수**

```dotenv
VUS=10
PRODUCT_ID=26
```

**WireMock 요청 기록 초기화**

```bash
curl -X POST http://localhost:8089/__admin/requests/reset
```

**실행**

```bash
k6 run payment/payment-cancel-test.js
```

테스트 실행 시 하나의 PAID 주문에 대해 여러 취소 요청을 동시에 전송한다.

---

## 4. 배포 환경 실행 예시

### 동일 주문 중복 결제 승인

```bash
k6 run -e VUS=10 payment/payment-duplicate-test.js
k6 run -e VUS=30 payment/payment-duplicate-test.js
k6 run -e VUS=50 payment/payment-duplicate-test.js
k6 run -e VUS=100 payment/payment-duplicate-test.js
```

### 서로 다른 주문 동시 결제 승인

```bash
k6 run -e VUS=10 payment/payment-concurrency-test.js
k6 run -e VUS=30 payment/payment-concurrency-test.js
k6 run -e VUS=50 payment/payment-concurrency-test.js
k6 run -e VUS=100 payment/payment-concurrency-test.js
```

### 동일 주문 중복 결제 취소

```bash
k6 run -e VUS=10 payment/payment-cancel-test.js
k6 run -e VUS=30 payment/payment-cancel-test.js
k6 run -e VUS=50 payment/payment-cancel-test.js
k6 run -e VUS=100 payment/payment-cancel-test.js
```

30~100 VU 테스트는 아직 실행하지 않았으며 테스트 서버의 커넥션 풀 및 처리 용량을 고려하여 단계적으로 진행한다.

## 5. 실행 시 주의사항

- 모든 결제 테스트는 WireMock 기반 테스트 환경에서 수행한다.
- 결제 승인마다 유효한 PENDING 주문과 결제 키를 새로 준비한다.
- 주문 생성 후 10분 이내에 결제 승인을 완료한다.
- 각 VU 단계는 독립적으로 실행하며 새로운 테스트 데이터를 사용한다.
- 중복 승인 테스트에서는 HTTP 200 또는 예상된 HTTP 409(`PAYMENT_PROCESSING`)를 정상 결과로 인정할 수 있다.
- 중복 취소 테스트에서는 HTTP 409(`ORDER_ALREADY_CANCELLED`)를 예상된 비즈니스 거절로 처리한다.
- 예상한 HTTP 상태뿐 아니라 실제 에러 코드까지 확인한다.
- `REQUIRES_NEW` 트랜잭션이 별도 DB 커넥션을 요청하므로 HikariCP 커넥션 풀 설정을 확인한다.
- 테스트 종료 후 DB 주문·결제 상태와 WireMock API 호출 횟수를 검증한다.

## 6. 테스트 결과

측정된 응답 시간, Threshold, DB 데이터 정합성, 발생 문제 및 해결 내역은 Notion의 **결제 API k6 테스트 결과**에서 관리한다.