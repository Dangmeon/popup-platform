<div align="center">

<img width="300" height="200" alt="image" src="https://github.com/user-attachments/assets/acf0b59d-3691-4cda-ad39-6b4a9f451a79" />

팝업스토어 예약 · 현장 웨이팅 · 입장 관리 · 굿즈 주문/결제 통합 플랫폼

[프로젝트 소개](#-프로젝트-소개) · [주요 기능](#-주요-기능) · [화면 소개](#-화면-소개) · [기술 스택](#-기술-스택) · [실행 방법](#-실행-방법)

</div>

## 프로젝트 소개
<p align="center">   <img     width="620"     alt="POPQ 프로젝트 소개"     src="https://github.com/user-attachments/assets/281c0d53-cefa-4211-a646-dd168d28cad9"   /> </p>

팝업스토어 예약부터 굿즈 주문/결제까지 한 번에 이용할 수 있는 팝업스토어 통합 플랫폼입니다.

기존에는 팝업스토어의 운영 기간, 위치, 예약 방법, 굿즈 정보가 여러 채널에 흩어져 있어 사용자가 필요한 정보를 한 번에 확인하기 어렵고, 예약과 웨이팅, 상품 구매 역시 각각 다른 서비스에서 이루어지는 경우가 많았습니다.

POPQ는 이러한 불편을 줄이기 위해 팝업스토어 정보 조회, 사전 예약, 현장 웨이팅, 입장 관리, 굿즈 구매 기능을 하나의 플랫폼으로 통합했습니다.

특히 팝업 종료 후에도 관련 한정 굿즈를 온라인으로 구매할 수 있도록 구성해, 오프라인 방문 경험이 이후의 구매 경험으로 이어질 수 있도록 한 것이 특징입니다.

| PROJECT INFO | 내용 |
| :--- | :--- |
| 프로젝트명 | POPQ |
| 개발 기간 | 2026.10.22 ~ 2026.12.10 |
| 개발 인원 | 6명 (Frontend 2명 · Backend 4명) |
| 배포 환경 | AWS (배포 정보 추후 추가) |
| 서비스 URL | 추후 추가 |
| Frontend Repository | 추후 추가 |
| Backend Repository | 추후 추가 |

<br>

## 핵심 과제

POPQ는 팝업스토어 이용 과정에서 발생하는 여러 단절 지점을 하나의 서비스 흐름으로 연결하는 데 초점을 두었습니다.

| Challenge | Solution |
| :--- | :--- |
| **01. 팝업 정보와 이용 과정의 분산**<br>방문 전 정보 탐색부터 예약 및 구매까지 여러 서비스를 이용해야 하는 불편 | 팝업 탐색 → 상세 조회 → 예약/웨이팅 → 현장 방문 → 굿즈 구매를 하나의 플랫폼으로 연결 |
| **02. 예약과 현장 운영의 정합성**<br>동시 요청에 따른 정원 초과와 미확정 예약으로 인한 좌석 점유 | 회차 및 예약 비관적 락, 10분 HOLD 유효 시간, Redis TTL 및 만료 스케줄러로 예약 상태와 정원 관리 |
| **03. 팝업 종료 이후의 구매 경험**<br>오프라인 행사 종료 후 한정 굿즈 구매 기회 단절 | 팝업 종료일 이후 상품 판매 기간을 설정하고, 운영 상태와 판매 기간을 검증하여 온라인 구매 지원 |
| **04. 주문 · 결제 · 재고 정합성**<br>미결제 주문, 결제 실패 및 취소에 따른 상태 불일치 | 조건부 재고 차감, 주문 10분 만료, Toss Payments 승인·취소 및 결제 복구 처리 |
| **05. 운영 주체별 관리 범위**<br>사용자와 운영자, 전체 관리자의 권한 차이 | Spring Security 및 JWT 기반 인증, USER · MANAGER · ADMIN 역할 구분과 담당 팝업 접근 검증 |


<br>

<details>
<summary><b>구현 포인트 한눈에 보기</b></summary>
<br>

- **Popup** — 팝업 탐색, 상세 조회, 운영 상태 관리
- **Reservation** — 비관적 락 기반 동시성 제어, Redis TTL 10분 예약 관리
- **Waiting** — 현장 웨이팅 및 입장 상태 관리
- **Commerce** — 팝업 종료 후 온라인 굿즈 판매
- **Order** — Redis TTL 10분 미결제 주문 관리, 재고 및 주문 상태 관리
- **Payment** — Toss Payments 승인/취소 및 주문·결제 상태 연계
- **Admin** — 역할별 팝업 운영, 주문 및 매출 관리

</details>

<br>

## 팀원 역할

<!-- 이름, GitHub 링크, 프로필 이미지와 실제 담당 역할을 추가하세요. 아래는 배치 예시입니다. -->

| 구분 | Backend | Backend | Backend | Backend | Frontend | Frontend |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 프로필 | 🧑‍💻 | 🧑‍💻 | 🧑‍💻 | 🧑‍💻 | 🧑‍💻 | 🧑‍💻 |
| 이름 | 팀원 1 | 팀원 2 | 팀원 3 | 팀원 4 | 팀원 5 | 팀원 6 |
| GitHub | 추가 예정 | 추가 예정 | 추가 예정 | 추가 예정 | 추가 예정 | 추가 예정 |
| 담당 역할 | — | — | — | — | — | — |

<br>

## 주요 기능

### 사용자 서비스

| 기능 | 상세 내용 |
| :--- | :--- |
| 회원 및 인증 | 회원가입, 로그인, 이메일 인증 코드 기반 비밀번호 재설정, 회원 정보 수정 및 탈퇴 |
| 팝업 탐색 | 팝업 목록 및 상세 조회, 검색·카테고리·기간 상태 필터, 주변 팝업 지도 화면, 관심 팝업 등록 |
| 사전 예약 | 날짜·회차별 예약 가능 인원 확인, 예약 HOLD 및 확정, 예약 조회·변경·취소, QR 생성 |
| 현장 웨이팅 | 대기 등록, 대기 상태 조회 및 취소 |
| 굿즈 구매 | 상품 목록 및 상세, 장바구니 수량 변경 및 삭제, 구매 수량 제한, 주문 생성 및 조회 |
| 주문 및 결제 | 배송 정보 입력, Toss Payments 결제 승인, 주문 취소, 결제 및 재고 상태 관리 |
| 마이페이지 | 예약 내역, 주문 내역, 관심 팝업, 보유 쿠폰 및 계정 정보 |
| 문의 | Q&A 등록, 조회, 수정 및 삭제 |

### 운영자 및 관리자 서비스

| 기능 | 상세 내용 |
| :--- | :--- |
| 팝업 운영 | 팝업 등록·수정·삭제, 운영 중지·재개·취소, 담당 매니저 지정 |
| 회차 및 예약 관리 | 회차 생성·수정·취소, 팝업별 예약 현황 조회 |
| 현장 입장 관리 | 대기 목록 조회, 입장 호출 및 체크인, 입장 유효 시간 관리 |
| 상품 관리 | 상품 등록·수정·삭제, 판매 기간 및 재고 관리 |
| 주문 관리 | 관리자 주문 목록 및 상세 조회 |
| 회원 및 고객 관리 | 회원 목록 조회, 쿠폰 생성, Q&A 답변 |
| 운영 대시보드 | 운영 현황 및 팝업 순위, 전체·팝업별 매출 조회, 월별·주별 매출 통계 |
| 매출 예측 | Groq API 연동 기반 매출 예측 결과 조회 |

> 관리자 및 매니저는 역할과 담당 팝업에 따라 접근 가능한 기능이 달라집니다. 위 표는 소스에 확인되는 API 및 화면 구성 기준이며, 전체 화면 연동이나 배포 환경에서의 동작까지 검증한 결과는 아닙니다.

<br>

## 화면 소개

<!-- 화면 캡처를 docs/images/에 저장한 뒤 아래 예시 경로를 사용하세요.
<img src="docs/images/home.png" width="100%" alt="메인 화면">
-->

### 사용자 화면

| 메인 화면 | 팝업 목록 및 상세 |
| :---: | :---: |
| 화면 이미지 추가 예정 | 화면 이미지 추가 예정 |
| 팝업 및 굿즈 탐색 | 팝업 정보 및 회차 확인 |
| **예약 및 예약 완료** | **웨이팅 및 입장 안내** |
| 화면 이미지 추가 예정 | 화면 이미지 추가 예정 |
| 방문 날짜·시간·인원 선택 | 현장 대기 상태 확인 |
| **굿즈 및 장바구니** | **주문 및 결제** |
| 화면 이미지 추가 예정 | 화면 이미지 추가 예정 |
| 상품 조회 및 장바구니 | 배송 정보 및 결제 |
| **마이페이지** | **로그인 및 회원가입** |
| 화면 이미지 추가 예정 | 화면 이미지 추가 예정 |
| 예약·주문·관심 팝업 조회 | 회원 인증 및 계정 관리 |

### 관리자 화면

| 관리자 대시보드 | 팝업 및 회차 관리 |
| :---: | :---: |
| 화면 이미지 추가 예정 | 화면 이미지 추가 예정 |
| **예약 및 웨이팅 관리** | **상품 및 주문 관리** |
| 화면 이미지 추가 예정 | 화면 이미지 추가 예정 |
| **매출 통계 및 예측** | **회원 및 문의 관리** |
| 화면 이미지 추가 예정 | 화면 이미지 추가 예정 |

<br>

## 기술 스택

| 분류 | 기술 |
| :--- | :--- |
| Backend | ![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![Security](https://img.shields.io/badge/Spring%20Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) ![JPA](https://img.shields.io/badge/Spring%20Data%20JPA-6DB33F?style=flat-square) ![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=flat-square&logo=hibernate&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white) |
| Frontend | ![React](https://img.shields.io/badge/React-19-20232A?style=flat-square&logo=react&logoColor=61DAFB) ![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black) ![Vite](https://img.shields.io/badge/Vite-8-646CFF?style=flat-square&logo=vite&logoColor=white) ![Axios](https://img.shields.io/badge/Axios-5A29E4?style=flat-square&logo=axios&logoColor=white) ![CSS](https://img.shields.io/badge/CSS-1572B6?style=flat-square) React Router |
| Database / TTL | ![Oracle](https://img.shields.io/badge/Oracle-F80000?style=flat-square) ![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white) |
| Security / Communication | JWT · BCrypt · WebSocket/STOMP · REST API · Spring Mail |
| External API | Toss Payments · Naver Maps · Groq API |
| Deployment | AWS (상세 구성 추후 추가) |
| Collaboration / Tools | ![Git](https://img.shields.io/badge/Git-F05032?style=flat-square&logo=git&logoColor=white) ![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white) · 기타 협업 도구 추가 예정 |


<br>

## ERD
<img width="735" height="756" alt="image" src="https://github.com/user-attachments/assets/e119c9cd-244b-4667-b653-6a69924f0dab" />

<br>

## API 명세

<br>

## 성능 테스트

<br>

## 폴더 구조

<br>

## 실행 환경

| 구분 | 환경 |
| --- | --- |
| Java | JDK 21 |
| Backend | Spring Boot 4.1.1 |
| Build Tool | Maven |
| Database | Oracle Database |
| Cache / TTL | Redis |
| Frontend | React + TypeScript + Vite |
| Package Manager | npm |
| API Documentation | Swagger / OpenAPI |

## 실행 방법 및 환경 설정

### 사전 요구사항

프로젝트 실행을 위해 아래 환경이 필요합니다.

- JDK 21
- Node.js 20+
- npm
- Oracle Database
- Redis
- Maven

### 환경 변수 설정

Backend 실행에 필요한 민감 정보는 `.env` 파일에서 관리합니다.

프로젝트에 포함된 `.env.example`을 복사하여 `.env` 파일을 생성합니다.

```bash
cp .env.example .env
```

`.env`에는 다음과 같은 값을 설정합니다.

```env
DB_URL=
DB_USERNAME=
DB_PASSWORD=

REDIS_HOST=
REDIS_PORT=

JWT_SECRET=

TOSS_SECRET_KEY=
```

> 실제 DB 계정, JWT Secret, Toss Payments Secret Key 등의 민감 정보는 Git 저장소에 포함하지 않습니다.

### 인프라 실행

Backend 실행 전 Oracle Database와 Redis가 실행되어 있어야 합니다.

```text
Oracle Database
Redis
```

### Backend 실행

```bash
cd backend
./mvnw spring-boot:run
```

실행 후 Backend API는 아래 주소에서 확인할 수 있습니다.

```text
http://localhost:8080
```

### Frontend 실행

```bash
cd frontend
npm install
npm run dev
```

실행 후 아래 주소로 접속합니다.

```text
http://localhost:5173
```

### 배포

> 추후 배포 환경 구성 후 추가 예정
