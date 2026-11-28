# 예약 API k6 테스트

예약 상세 조회 성능, 동시 예약 정원 초과 방지 및 동일 회원 중복 예약 방지를 검증하기 위한 k6 실행 가이드입니다.

## 1. 공통 실행 조건

- k6 설치 및 환경변수 설정은 상위 `k6/README.md` 참고
- 모든 명령어는 `k6` 디렉토리에서 실행
- `setup/create-users.js`를 통해 테스트 회원 사전 생성
- 예약 가능한 팝업 및 회차 데이터 준비
- 테스트 전 기존 활성 예약 및 회차 잔여 정원 확인
- 운영 환경이 아닌 테스트 전용 환경에서 실행
- 배포 환경에서는 `BASE_URL`을 테스트 서버 주소로 변경

## 2. 테스트 스크립트

| 테스트 | 대상 API | 스크립트 |
|---|---|---|
| 예약 상세 조회 | `GET /api/reservations/{reservationId}` | `reservation/reservation-read-test.js` |
| 정원 초과 예약 방지 | `POST /api/reservations` | `reservation/reservation-concurrency-test.js` |
| 동일 회원 중복 예약 방지 | `POST /api/reservations` | `reservation/reservation-duplicate-test.js` |

---

## 3. 테스트 실행 방법

### 3-1. 예약 상세 조회

**사전 준비**

- 공통 테스트 회원 1번 계정
- 해당 회원의 확정된 예약 데이터 1건
- 실제 예약 ID 확인

**환경변수**

```dotenv
RESERVATION_ID=234
```

※ `234`는 로컬 테스트에서 사용한 ID이며, 다른 환경에서는 실제 예약 ID로 변경한다.

**로컬 Smoke Test**

```bash
k6 run -e SMOKE=true reservation/reservation-read-test.js
```

**배포 환경 부하 테스트**

```bash
k6 run -e SMOKE=false reservation/reservation-read-test.js
```

현재 스크립트는 동일 회원의 동일 예약 데이터를 반복 조회한다.

여러 회원의 예약 조회 성능을 검증하려면 회원별 JWT와 예약 데이터를 별도로 준비해야 한다.

### 3-2. 동시 예약 정원 초과 방지

**사전 준비**

- 서로 다른 테스트 회원 10명
- 예약 가능한 OPEN 상태의 회차 1개
- 초기 잔여 정원 5명
- 해당 회차에 테스트 회원의 기존 활성 예약 없음

**환경변수**

```dotenv
TIME_SLOT_ID=63
VUS=10
AVAILABLE_CAPACITY=5
```

**실행**

```bash
k6 run reservation/reservation-concurrency-test.js
```

`TIME_SLOT_ID`는 실제 테스트 회차 ID로 변경한다.

`AVAILABLE_CAPACITY`는 테스트의 기대 성공·거절 건수 설정에 사용하므로 실제 DB 잔여 정원과 일치해야 한다.

### 3-3. 동일 회원 중복 예약 방지

**사전 준비**

- 공통 테스트 회원 1번 계정
- 예약 가능한 OPEN 상태의 회차 1개
- 초기 잔여 정원 20명
- 해당 회원의 기존 활성 예약 없음

**환경변수**

```dotenv
DUPLICATE_TIME_SLOT_ID=64
VUS=10
```

**실행**

```bash
k6 run reservation/reservation-duplicate-test.js
```

매번 기존 활성 예약이 없는 회차를 사용하거나 테스트 데이터를 초기화한 후 실행한다.

---

## 4. 배포 환경 실행 예시

### 4-1. 정원 초과 예약 방지

```bash
# 10명 / 잔여 정원 5명
k6 run -e VUS=10 -e AVAILABLE_CAPACITY=5 reservation/reservation-concurrency-test.js

# 30명 / 잔여 정원 15명
k6 run -e VUS=30 -e AVAILABLE_CAPACITY=15 reservation/reservation-concurrency-test.js

# 50명 / 잔여 정원 25명
k6 run -e VUS=50 -e AVAILABLE_CAPACITY=25 reservation/reservation-concurrency-test.js

# 100명 / 잔여 정원 50명
k6 run -e VUS=100 -e AVAILABLE_CAPACITY=50 reservation/reservation-concurrency-test.js
```

최대 100명의 서로 다른 테스트 회원을 사전에 준비한다.

각 단계는 독립적으로 실행하고 실제 회차의 잔여 정원을 환경변수와 일치시킨다.

### 4-2. 동일 회원 중복 예약 방지

```bash
k6 run -e VUS=10 reservation/reservation-duplicate-test.js

k6 run -e VUS=30 reservation/reservation-duplicate-test.js

k6 run -e VUS=50 reservation/reservation-duplicate-test.js

k6 run -e VUS=100 reservation/reservation-duplicate-test.js
```

각 단계마다 해당 회원의 기존 활성 예약이 없는 상태에서 실행한다.

## 5. 실행 시 주의사항

- 예약 정원 테스트에는 서로 다른 회원 계정을 사용한다.
- 중복 예약 테스트에는 동일 회원 계정을 사용한다.
- HTTP 409(`CAPACITY_EXCEEDED`, `DUPLICATE_RESERVATION`)는 예상한 에러 코드와 일치하는 경우 정상 거절로 처리한다.
- HOLD 예약은 10분 후 만료되므로 만료 이전에 DB 상태를 검증한다.
- 테스트 직후 `RESERVED_COUNT`, 활성 예약 건수 및 예약 인원 합계를 확인한다.
- 반복 실행 전 기존 예약 상태와 잔여 정원을 반드시 초기화하거나 확인한다.
- 배포 환경에서는 응답 시간, DB 커넥션 풀, 락 경합 및 서버 자원 사용량을 추가 모니터링한다.

## 6. 테스트 결과

실제 응답 시간, Threshold 판정 및 DB 데이터 정합성 검증 결과는 Notion의 **예약 API k6 테스트 결과** 문서에서 관리한다.