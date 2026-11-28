# 주문 API k6 테스트

주문 조회 성능, 재고 초과 판매 방지, 1인 구매 제한 및 중복 주문 취소 방지를 검증하기 위한 k6 실행 가이드입니다.

## 1. 공통 실행 조건

- k6 설치 및 공통 환경변수는 상위 `k6/README.md` 참고
- 모든 명령어는 `k6` 디렉토리에서 실행
- 테스트 회원 및 상품 데이터 사전 준비
- 배포 환경에서는 `BASE_URL` 변경
- Redis 만료 이벤트 알림 설정 확인
- 실제 운영 환경이 아닌 테스트 전용 환경에서 실행

## 2. 테스트 스크립트

| 테스트 | 대상 API | 스크립트 |
|---|---|---|
| 주문 목록 조회 | `GET /api/orders` | `order/order-read-test.js` |
| 재고 초과 판매 방지 | `POST /api/orders` | `order/order-stock-test.js` |
| 1인 구매 제한 | `POST /api/orders` | `order/order-limit-test.js` |
| 중복 주문 취소 | `PATCH /api/orders/{orderId}/cancel` | `order/order-cancel-test.js` |

---

## 3. 테스트 실행 방법

### 3-1. 주문 목록 조회

**사전 준비**

- 공통 테스트 회원 1번 계정
- 해당 회원의 주문 데이터 1건 이상
- 별도 주문 ID 환경변수 불필요

**로컬 Smoke Test**

```bash
k6 run -e SMOKE=true order/order-read-test.js
```

**배포 환경 부하 테스트**

```bash
k6 run -e SMOKE=false order/order-read-test.js
```

현재 스크립트는 동일 회원의 주문 목록을 반복 조회한다. 다중 회원 조회 부하 테스트에서는 회원별 JWT와 주문 데이터를 별도로 준비해야 한다.

### 3-2. 재고 초과 판매 방지

**사전 준비**

- 서로 다른 테스트 회원 10명
- 판매 가능한 상품 1개
- 초기 상품 재고 7개
- 요청당 구매 수량 1개
- 기존 구매 내역 및 미결제 주문 만료 처리가 테스트에 영향을 주지 않도록 준비

**환경변수**

```dotenv
PRODUCT_ID=28
INITIAL_STOCK=7
VUS=10
```

**실행**

```bash
k6 run order/order-stock-test.js
```

`INITIAL_STOCK`은 예상 성공 건수 계산용으로, 실제 DB 상품 재고를 변경하지 않는다.

반복 실행 전 기존 주문의 만료 처리 및 상품 재고 복구 여부를 확인한다.

### 3-3. 1인 구매 수량 제한

**사전 준비**

- 공통 테스트 회원 1번 계정
- 판매 가능한 상품 1개
- 초기 상품 재고 80개
- 1인 최대 구매 수량 2개
- 기존 PENDING 및 PAID 구매 내역 없음

**환경변수**

```dotenv
LIMIT_PRODUCT_ID=27
MAX_QTY=2
VUS=10
```

**실행**

```bash
k6 run order/order-limit-test.js
```

### 3-4. 중복 주문 취소

**사전 준비**

- 공통 테스트 회원 1번 계정
- 결제되지 않은 PENDING 주문 1건
- 주문 수량 1개
- 주문 전 재고 30개, 생성 후 재고 29개
- 취소 요청 전 주문 만료 여부 확인

**환경변수**

```dotenv
CANCEL_ORDER_ID=109
VUS=10
```

**실행**

```bash
k6 run order/order-cancel-test.js
```

반복 테스트에서는 새로운 PENDING 주문을 생성하고 `CANCEL_ORDER_ID`를 변경한다.

---

## 4. 배포 환경 실행 예시

### 재고 초과 판매

```bash
k6 run -e VUS=10 -e INITIAL_STOCK=5 order/order-stock-test.js
k6 run -e VUS=30 -e INITIAL_STOCK=15 order/order-stock-test.js
k6 run -e VUS=50 -e INITIAL_STOCK=25 order/order-stock-test.js
k6 run -e VUS=100 -e INITIAL_STOCK=50 order/order-stock-test.js
```

### 구매 수량 제한

```bash
k6 run -e VUS=10 order/order-limit-test.js
k6 run -e VUS=30 order/order-limit-test.js
k6 run -e VUS=50 order/order-limit-test.js
k6 run -e VUS=100 order/order-limit-test.js
```

### 중복 주문 취소

```bash
k6 run -e VUS=10 order/order-cancel-test.js
k6 run -e VUS=30 order/order-cancel-test.js
k6 run -e VUS=50 order/order-cancel-test.js
k6 run -e VUS=100 order/order-cancel-test.js
```

각 단계는 독립적으로 실행하며, VU에 맞는 테스트 회원 및 실제 DB 초기 재고를 준비한다.

## 5. 실행 시 주의사항

- PENDING 주문은 10분 후 만료되므로 만료 처리 전에 주문 및 재고 상태를 검증한다.
- HTTP 409(`INSUFFICIENT_STOCK`, `PURCHASE_LIMIT_EXCEEDED`, `ORDER_ALREADY_CANCELLED`)는 예상한 에러 코드와 일치하는 경우에만 정상 거절로 처리한다.
- 동시 취소 테스트에서는 매번 새로운 주문을 사용한다.
- 테스트 종료 후 실제 DB의 주문 개수, 주문 상품 수량 합계 및 상품 재고를 확인한다.
- 배포 환경에서는 DB 커넥션 풀, 락 경합 및 응답 시간을 추가 모니터링한다.

## 6. 테스트 결과

실제 측정값, Threshold 판정, DB 정합성 및 발견된 문제는 Notion의 **주문 API k6 테스트 결과** 문서에서 관리한다.