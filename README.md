<div align="center">

<img width="300" height="200" alt="image" src="https://github.com/user-attachments/assets/acf0b59d-3691-4cda-ad39-6b4a9f451a79" />

팝업스토어 예약 · 현장 웨이팅 · 입장 관리 · 굿즈 주문/결제 통합 플랫폼

[프로젝트 소개](#프로젝트-소개) ·
[핵심 과제](#핵심-과제) ·
[핵심 기술 구현](#핵심-기술-구현) ·
[팀원 역할](#팀원-역할) ·
[주요 기능](#주요-기능) ·
[화면 소개](#화면-소개)

[기술 스택](#기술-스택) ·
[시스템 아키텍처](#시스템-아키텍처) ·
[ERD](#erd) ·
[API 명세서](#api-명세서) ·
[성능 테스트](#성능-테스트) ·
[CI/CD](#cicd-및-배포) ·
[실행 방법](#실행-방법) ·
[향후 개선 방향](#향후-개선-방향)
</div>

## 프로젝트 소개
<p align="center">   <img     width="620"     alt="POPQ 프로젝트 소개"     src="https://github.com/user-attachments/assets/e0191466-9b77-45fd-83c0-793cd23d2469"   /> </p>

팝업스토어 예약부터 굿즈 주문/결제까지 한 번에 이용할 수 있는 팝업스토어 통합 플랫폼입니다.

기존에는 팝업스토어의 운영 기간, 위치, 예약 방법, 굿즈 정보가 여러 채널에 흩어져 있어 사용자가 필요한 정보를 한 번에 확인하기 어렵고, 예약과 웨이팅, 상품 구매 역시 각각 다른 서비스에서 이루어지는 경우가 많았습니다.

POPQ는 이러한 불편을 줄이기 위해 팝업스토어 정보 조회, 사전 예약, 현장 웨이팅, 입장 관리, 굿즈 구매 기능을 하나의 플랫폼으로 통합했습니다.

특히 팝업 종료 후에도 관련 한정 굿즈를 온라인으로 구매할 수 있도록 구성해, 오프라인 방문 경험이 이후의 구매 경험으로 이어질 수 있도록 한 것이 특징입니다.

| PROJECT INFO | 내용 |
| :--- | :--- |
| 프로젝트명 | POPQ |
| 개발 기간 | 2026.10.22 ~ 2026.12.10 |
| 개발 인원 | 6명 (Backend 4명 · Full Stack 1명 · Frontend 1명) |
| 배포 환경 | AWS EC2 · Nginx · Spring Boot · Docker(Oracle·Redis) |
| 서비스 URL | [POPQ 서버](http://56.155.59.237/) |
| Frontend Repository | [프론트 깃허브 주소](https://github.com/Dangmeon/popup-platform-frontend.git) |
| Backend Repository | [백엔드 깃허브 주소](https://github.com/Dangmeon/popup-platform.git) |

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

## 핵심 기술 구현

<details>
<summary><b>01. 예약 동시성 제어</b></summary>
<br>

![Pessimistic Lock](https://img.shields.io/badge/Pessimistic%20Lock-475569?style=flat-square)
![Redis TTL](https://img.shields.io/badge/Redis%20TTL-DC382D?style=flat-square&logo=redis&logoColor=white)
![Scheduler](https://img.shields.io/badge/Scheduler-6DB33F?style=flat-square)

- 비관적 락(`SELECT FOR UPDATE`)을 적용하여 동일 회차의 동시 예약 요청을 순차적으로 처리하고 정원 초과를 방지합니다.
- Redis TTL을 활용해 미확정 예약을 10분 후 자동 만료시키고, 보조 스케줄러로 만료 이벤트 누락에 대비합니다.

</details>

<details>
<summary><b>02. 주문 및 재고 정합성</b></summary>
<br>

![Conditional UPDATE](https://img.shields.io/badge/Conditional%20UPDATE-F80000?style=flat-square)
![Transaction](https://img.shields.io/badge/Transaction-6DB33F?style=flat-square)
![Pessimistic Lock](https://img.shields.io/badge/Pessimistic%20Lock-475569?style=flat-square)

- 조건부 UPDATE를 통해 재고가 충분한 경우에만 차감하여 초과 판매를 방지합니다.
- 회원 단위 비관적 락으로 구매 수량 제한을 보장하고, 주문 만료 및 취소 시 차감된 재고를 복구합니다.

</details>

<details>
<summary><b>03. 결제 멱등성 및 장애 복구</b></summary>
<br>

![Idempotency Key](https://img.shields.io/badge/Idempotency--Key-0064FF?style=flat-square)
![REQUIRES_NEW](https://img.shields.io/badge/REQUIRES__NEW-6DB33F?style=flat-square)
![UNIQUE Constraint](https://img.shields.io/badge/UNIQUE%20Constraint-F80000?style=flat-square)

- 주문 비관적 락과 멱등성 키를 활용하여 중복 결제 승인을 방지합니다.
- 결제 작업 이력을 별도 트랜잭션으로 저장하고, 장애 발생 시 복구 스케줄러가 Toss Payments의 실제 결제 상태를 조회하여 내부 데이터와의 정합성을 유지합니다.

</details>

<details>
<summary><b>04. 실시간 웨이팅 및 입장 관리</b></summary>
<br>

![WebSocket](https://img.shields.io/badge/WebSocket-010101?style=flat-square)
![STOMP](https://img.shields.io/badge/STOMP-64748B?style=flat-square)
![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white)

- 현장 대기열과 입장 상태를 관리하고, WebSocket과 STOMP를 활용하여 사용자에게 실시간 상태 변경 정보를 전달합니다.
- 사용자가 반복적으로 새로고침하지 않아도 대기 및 입장 상태를 확인할 수 있도록 구성했습니다.

</details>

<details>
<summary><b>05. 역할 기반 접근 제어</b></summary>
<br>

![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white)
![RBAC](https://img.shields.io/badge/RBAC-475569?style=flat-square)

- USER, MANAGER, ADMIN 역할에 따라 API 접근 권한을 분리합니다.
- 매니저는 자신이 담당하는 팝업만 관리할 수 있도록 리소스 단위의 추가 접근 검증을 적용했습니다.

</details>

<br>

## 팀원 역할
| 구분 | Backend | Backend | Backend | Backend | Full Stack | Frontend |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 프로필 | <img width="200" height="200" alt="강아지" src="https://github.com/user-attachments/assets/b16cbe63-92c5-4511-8988-5e05d6821798" /> | <img width="200" height="200" alt="물범" src="https://github.com/user-attachments/assets/bc9d6a50-1064-43ae-a75f-4df53a2d5bd6" /> | <img width="200" height="200" alt="고양이" src="https://github.com/user-attachments/assets/f1124aa9-b7bf-453f-b89e-7544078e8b47" /> | <img width="200" height="200" alt="해달" src="https://github.com/user-attachments/assets/4b7f37aa-44df-492b-97ac-d2bbb789e866" /> | <img width="200" height="200" alt="레서판다" src="https://github.com/user-attachments/assets/0b44faa8-81a3-4edc-8040-5d52fa9ed2ca" /> | <img width="200" height="200" alt="원숭이" src="https://github.com/user-attachments/assets/0682a914-ef08-4df0-af18-f79d433a3659" /> |
| 이름 | 정세호(팀장) | 이다연 | 정두현 | 안성현 | 김태후 | 이윤혁 |
| GitHub | [GitHub](https://github.com/Jeongseho2217) | [GitHub](https://github.com/Dangmeon) | [GitHub](https://github.com/Jdh104810) | [GitHub](https://github.com/malbono200) | [GitHub](https://github.com/taehoo03) | [GitHub](https://github.com/lyhhhh222) |
| 담당 역할 | 현장 대기열<br>AI 매출 예측<br>고객센터 Q&A<br>찜<br>실시간 알림 | 예약<br>주문<br>결제<br>재고 관리<br>매출 집계 | 회원가입·로그인<br>회원 관리<br>비밀번호 재설정<br>쿠폰 | 팝업 관리<br>회차 관리<br>굿즈 관리<br>이미지 관리<br>관리자 대시보드 | 메인페이지<br>팝업 상세<br>예약·웨이팅<br>마이페이지<br>관리자·매출 화면<br>장바구니 | 굿즈·팝업 목록<br>검색·필터<br>장바구니<br>주문·결제 화면<br>할인·배송지 |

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

<br>

## 화면 소개

### 사용자 화면

| 메인 화면 | 팝업 목록 및 상세 |
| :---: | :---: |
| <img width="400" alt="메인 화면" src="https://github.com/user-attachments/assets/bd6f6e5f-06a7-483c-a1d1-177e9d2b9b45" /> | <img width="400" alt="popup-detail" src="https://github.com/user-attachments/assets/8969e07b-7f45-40a3-9b47-60b5484e49d9" /> |
| **예약 및 예약 완료** | **웨이팅 및 입장 안내** |
| <img width="400" alt="reservation" src="https://github.com/user-attachments/assets/19825837-60aa-432b-a48a-89692a95243f" /> | <img width="400" alt="wa-re-re" src="https://github.com/user-attachments/assets/49165056-34ec-4db7-9a3e-694d9cb3e99d" /> |
| **굿즈 및 장바구니** | **주문 및 결제** |
| <img width="400" alt="goods" src="https://github.com/user-attachments/assets/eaa0334e-53a6-4ea8-b447-967102716859" /> | <img width="400" alt="payment" src="https://github.com/user-attachments/assets/7b17fc8f-79b8-4336-b599-0c05fea902bf" /> |
| **마이페이지** | **로그인 및 회원가입** |
| <img width="400" alt="my-page" src="https://github.com/user-attachments/assets/aec4fdbe-962d-46b1-84e3-2ac8742b40eb" /> | <img width="400" alt="login" src="https://github.com/user-attachments/assets/2ae38cbc-42d8-4ab6-8398-edd2f6d27450" /> |

### 관리자 화면

| 관리자 대시보드 | 팝업 및 회차 관리 |
| :---: | :---: |
| <img width="400" alt="ma-dash" src="https://github.com/user-attachments/assets/b322d040-10f6-40ad-9700-1865e31c4ff0" /> | <img width="400" alt="popup-mana" src="https://github.com/user-attachments/assets/efbb6493-03a2-4432-ba38-dec9b75a0bc4" /> |
| **예약 및 웨이팅 관리** | **상품 및 주문 관리** |
| <img width="400" alt="re-wa-ma" src="https://github.com/user-attachments/assets/652ff69e-6459-4c8c-aeb9-7e41eb3f4cdf" /> | <img width="400" alt="goods-order" src="https://github.com/user-attachments/assets/bd53c654-742e-4daa-bab2-7e8f843b4d5e" /> |
| **매출 통계 및 예측** | **회원 및 문의 관리/쿠폰** |
| <img width="400" alt="sles-re" src="https://github.com/user-attachments/assets/35ea970d-004b-49b1-9ef5-78a8af8f0a09" /> | <img width="400" alt="user-ma" src="https://github.com/user-attachments/assets/1a550ae2-b1f7-4e92-9d00-c0c4d86a6db6" /> |

### 매니저 화면

| 매니저 대시보드 및 매출 | 팝업 및 회차 관리 |
| :---: | :---: |
| <img width="400" alt="manager" src="https://github.com/user-attachments/assets/84937d64-ad2a-4a0a-97e1-ebe3d7facf17" /> | <img width="400" alt="mana-timeslot" src="https://github.com/user-attachments/assets/1e510487-2f2e-478b-9457-f25fad0c106c" /> |

<br>

## 기술 스택

| 분류 | 기술 |
| :--- | :--- |
| **Backend** | ![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) ![JPA](https://img.shields.io/badge/Spring%20Data%20JPA-6DB33F?style=flat-square&logo=spring&logoColor=white) ![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=flat-square&logo=hibernate&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white) ![ZXing](https://img.shields.io/badge/ZXing-4285F4?style=flat-square) |
| **Frontend** | ![React](https://img.shields.io/badge/React-19-20232A?style=flat-square&logo=react&logoColor=61DAFB) ![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black) ![Vite](https://img.shields.io/badge/Vite-8-646CFF?style=flat-square&logo=vite&logoColor=white) ![Axios](https://img.shields.io/badge/Axios-5A29E4?style=flat-square&logo=axios&logoColor=white) ![CSS](https://img.shields.io/badge/CSS-1572B6?style=flat-square&logo=css&logoColor=white) ![React Router](https://img.shields.io/badge/React%20Router-CA4245?style=flat-square&logo=reactrouter&logoColor=white) ![Node.js](https://img.shields.io/badge/Node.js-24-339933?style=flat-square&logo=nodedotjs&logoColor=white) |
| **Database / Cache** | ![Oracle](https://img.shields.io/badge/Oracle-F80000?style=flat-square) ![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white) |
| **Security / Communication** | ![JWT](https://img.shields.io/badge/JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white) ![BCrypt](https://img.shields.io/badge/BCrypt-475569?style=flat-square) ![REST API](https://img.shields.io/badge/REST%20API-009688?style=flat-square) ![WebSocket](https://img.shields.io/badge/WebSocket-010101?style=flat-square) ![STOMP](https://img.shields.io/badge/STOMP-64748B?style=flat-square) ![Spring Mail](https://img.shields.io/badge/Spring%20Mail-6DB33F?style=flat-square&logo=spring&logoColor=white) |
| **External API** | ![Toss Payments](https://img.shields.io/badge/Toss%20Payments-0064FF?style=flat-square) ![Naver Maps](https://img.shields.io/badge/Naver%20Maps-03C75A?style=flat-square&logo=naver&logoColor=white) ![Groq](https://img.shields.io/badge/Groq%20API-F55036?style=flat-square) |
| **Testing / Performance** | ![Postman](https://img.shields.io/badge/Postman-FF6C37?style=flat-square&logo=postman&logoColor=white) ![k6](https://img.shields.io/badge/k6-7D64FF?style=flat-square&logo=k6&logoColor=white) ![WireMock](https://img.shields.io/badge/WireMock-FF6B35?style=flat-square) ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat-square&logo=junit5&logoColor=white) ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=flat-square&logo=swagger&logoColor=black) |
| **Deployment** | ![AWS EC2](https://img.shields.io/badge/AWS%20EC2-FF9900?style=flat-square) ![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white) ![Nginx](https://img.shields.io/badge/Nginx-009639?style=flat-square&logo=nginx&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white) |
| **Collaboration / Tools** | ![Git](https://img.shields.io/badge/Git-F05032?style=flat-square&logo=git&logoColor=white) ![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white) ![Figma](https://img.shields.io/badge/Figma-F24E1E?style=flat-square&logo=figma&logoColor=white) ![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ%20IDEA-000000?style=flat-square&logo=intellijidea&logoColor=white) |

<br>


<br>

## 시스템 아키텍처
<img width="1682" height="1118" alt="image" src="https://github.com/user-attachments/assets/a16a4bb4-fddf-4e81-9975-b22fd2b3a722" />


<br>

## ERD
<img width="1504" height="1595" alt="image" src="https://github.com/user-attachments/assets/b8c5d07b-c096-4e61-a609-845dacd806d5" />


<br>

## API 명세서

서비스의 도메인별 API 엔드포인트, HTTP Method,
사용자 접근 권한 및 요청·응답 데이터를 정의하였습니다.
<br><br>
[전체 API 명세서 보기](https://app.notion.com/p/API-40ddfc7441dd821592d601032c38b904?source=copy_link)

| 인증·회원 | 예약 |
| :---: | :---: |
| <img width="450" height="300" alt="스크린샷 2026-12-04 오전 10 44 01" src="https://github.com/user-attachments/assets/86f2f3a0-b42d-4542-b119-68149ec70365" /> | <img width="450" height="300" alt="스크린샷 2026-12-04 오전 10 45 29" src="https://github.com/user-attachments/assets/73f4c6e3-bf82-4f04-8841-86667211a7b1" /> |
| **팝업스토어** | **현장 대기열** |
| <img width="450" height="300" alt="스크린샷 2026-12-04 오전 10 45 46" src="https://github.com/user-attachments/assets/e47c9a1f-95fb-4975-a70e-0cc36cbc8eed" /> | <img width="450" height="300" alt="image" src="https://github.com/user-attachments/assets/3bec9d36-bf6c-4b1e-828a-23b379294229" /> |
| **장바구니** | **매출** |
| <img width="450" height="300" alt="image" src="https://github.com/user-attachments/assets/69f78afe-a700-46be-b834-eeb0b19b6b40" /> | <img width="450" height="300" alt="image" src="https://github.com/user-attachments/assets/57886ede-642e-41ac-ab06-754df5050463" />

<br>

## 성능 테스트

Grafana k6와 JUnit을 활용하여 동시 요청에 대한 데이터 정합성과 AWS 배포 환경에서의 API 응답 성능을 검증했습니다.

### 테스트 시나리오

| **시나리오** | **검증 내용** | **결과** |
| :--- | :--- | :--- |
| A. 예약 동시성 | 10건 동시 예약 요청 | 정원 초과 0건 · 중복 예약 0건 |
| B. 주문 동시성 | 10건 동시 주문 및 취소 요청 | 초과 판매 0건 · 구매 한도 초과 0건 · 중복 재고 복구 0건 |
| C. 결제 동시성 | 10건 동시 승인 및 취소 요청 | 중복 승인 0건 · 중복 취소 0건 |
| D. 장바구니 동시성 | 4건 병렬 상품 담기 요청 | 상품 항목 1개 · 수량 4개 |
| E. 잔여 재고 경쟁 | 2개 계정 동시 주문 | 주문 성공 1건 · 최종 재고 0개 |
| F. 조회 API 부하 | 최대 100 VU 단계별 부하 | HTTP 실패 0건 · 성능 기준 충족 |

### 로컬 환경 데이터 정합성 검증

| **검증 대상** | **적용 기술** | **동시 요청** | **결과** |
| :--- | :--- | :---: | :--- |
| 예약 정원 | 비관적 락 | 10건 | 정원 초과 0건 |
| 중복 예약 | 비관적 락 | 10건 | 중복 예약 0건 |
| 상품 재고 | 조건부 UPDATE | 10건 | 초과 판매 0건 |
| 회원별 구매 한도 | 회원 비관적 락 | 10건 | 구매 한도 초과 0건 |
| 주문 취소 | 주문 비관적 락 | 10건 | 중복 재고 복구 0건 |
| 결제 승인 | 비관적 락 · 멱등성 키 | 10건 | 중복 승인 0건 · 동일 승인 요청 정상 응답률 100% |
| 결제 취소 | 비관적 락 · 상태 검증 | 10건 | 중복 취소 0건 |

> 테스트 환경: Local · JUnit 멀티스레드 기반  
> 별도의 결제 API k6 테스트에서는 WireMock을 활용하여 Toss Payments API를 모킹했습니다.

### AWS 실배포 환경 부하 검증

10 → 30 → 50 → 100 VU로 부하를 단계적으로 증가시키며
조회 API의 응답 성능과 안정성을 검증했습니다.

| **조회 시나리오** | **요청 수** | **실패율** | **검증 성공률** | **p95** |
| :--- | ---: | ---: | ---: | ---: |
| 팝업 목록·필터·정렬, 상세, 상품 목록, 회차 | 60,240 | 0% | 100% | 60.17ms |
| 장바구니, 내 예약·웨이팅·주문 목록 | 13,976 | 0% | 100% | 35.60ms |
| 내 정보, 쿠폰함, 상품 상세 | 6,567 | 0% | 100% | 29.22ms |

> 테스트 환경: AWS EC2 · Grafana k6  
> 통과 기준: p95 1,000ms 미만 · HTTP 실패율 1% 미만 · 검증 성공률 99% 초과  
> 인증 조회는 단일 계정으로 진행했으며, 장바구니·예약·웨이팅·주문 목록은 빈 데이터를 대상으로 측정했습니다.

### 장바구니 및 재고 통합 검증

| **검증 항목** | **테스트 조건** | **결과** |
| :--- | :--- | :--- |
| 동시 상품 담기 | 4건 병렬 요청 | 상품 항목 1개 · 수량 4개 |
| 장바구니 조회 | 5 VU · 145건 | p95 66.39ms |
| 잔여 재고 동시 주문 | 2개 계정 동시 요청 | 1건만 성공 |
| 최종 재고 | DB 데이터 검증 | 재고 0개 · 초과 판매 없음 |

### 최종 결과

| **항목** | **성과** |
| :--- | :--- |
| 부하 대응 | 최대 **100 VU · 80,783건** 조회 요청 검증 |
| 응답 속도 | 조회 시나리오 3종 **p95 61ms 미만** |
| 서비스 안정성 | 조회 API **HTTP 실패율 0% · 응답 검증 성공률 100%** |
| 데이터 정합성 | 정원 초과 0건 · 초과 판매 0건 · 중복 예약 0건 |
| 결제 멱등성 | 중복 승인 0건 · 중복 취소 0건 |
| 재고 정합성 | 구매 한도 초과 0건 · 중복 재고 복구 0건 |

<br>

## 폴더 구조

<details>
<summary><b>Backend — popq-platform</b></summary>

```text
popq-platform/
├── pom.xml
├── mvnw
└── src/main/
    ├── java/com/popq/platform/
    │   ├── auth/          # 인증 및 회원
    │   ├── cart/          # 장바구니
    │   ├── common/        # 공통 예외 및 Redis
    │   ├── config/        # 공통 설정
    │   ├── coupon/        # 쿠폰
    │   ├── dashboard/     # 관리자 대시보드
    │   ├── favorite/      # 관심 팝업
    │   ├── image/         # 이미지 업로드
    │   ├── mypage/        # 마이페이지
    │   ├── order/         # 주문
    │   ├── payment/       # 결제 및 복구
    │   ├── popup/         # 팝업스토어
    │   ├── product/       # 굿즈 및 재고
    │   ├── qna/           # 문의
    │   ├── reservation/   # 예약
    │   ├── sales/         # 매출 및 예측
    │   ├── timeslot/      # 회차 및 실시간 정보
    │   └── waiting/       # 현장 웨이팅
    └── resources/         # 애플리케이션 설정
```

</details>

<details>
<summary><b>Frontend — popup-platform-frontend</b></summary>

```text
popup-platform-frontend/
├── package.json
├── vite.config.js
├── public/
└── src/
    ├── api/          # API 호출
    ├── assets/       # 정적 리소스
    ├── components/   # 공통 UI 컴포넌트
    ├── context/      # 전역 상태 관련 Context
    ├── data/         # 화면용 데이터
    ├── hooks/        # 커스텀 Hook 및 실시간 구독
    ├── pages/        # 사용자 및 관리자 화면
    ├── styles/       # 스타일
    └── utils/        # 공통 유틸리티
```

</details>

<br>

## 실행 방법
### 1. 실행 환경

| 구분 | 요구 환경 |
| :--- | :--- |
| Java | JDK 21 |
| Backend | Spring Boot 4.1.1 |
| Build Tool | Maven Wrapper |
| Database | Oracle Database |
| TTL / 메시지 | Redis |
| Frontend | React 19 · JavaScript(JSX) · Vite 8 |
| Node.js | Node.js 24 (개발 및 CI/CD 기준) |
| Package Manager | npm |

### 2. 인프라 준비

Oracle Database와 Redis를 실행하고 프로젝트에서 사용하는 DB 스키마 및 초기 데이터를 준비합니다. Redis 만료 이벤트를 수신할 수 있도록 DB 0과 keyevent expired 알림 설정을 확인합니다. 제공 소스의 리스너는 `__keyevent@0__:expired`를 구독합니다.

### 3. Backend 환경 설정

백엔드 저장소 루트에서 다음 환경 변수를 설정합니다. IDE Run Configuration 또는 운영체제 환경 변수를 사용할 수 있습니다.

```dotenv
DB_URL=jdbc:oracle:thin:@localhost:1521/FREEPDB1
DB_USERNAME=
DB_PASSWORD=
REDIS_HOST=localhost
REDIS_PORT=6379
JWT_SECRET=
JWT_EXPIRATION=3600000
TOSS_SECRET_KEY=
MAIL_USERNAME=
MAIL_PASSWORD=
GROQ_API_KEY=
FILE_UPLOAD_DIR=uploads
```

DB URL은 예시이며 실제 Oracle 서비스명 및 포트에 맞게 변경합니다. `application.properties`는 선택적으로 `application-secret.properties`를 불러오므로 메일 비밀번호 등 추가 비밀 설정은 로컬 비밀 설정 파일 또는 Spring 환경 변수(`SPRING_MAIL_PASSWORD` 등)로 관리합니다.

> 위 블록은 설정 예시입니다. 현재 소스에서 백엔드 `.env` 자동 로딩은 확인되지 않았으므로 `.env` 파일을 생성하는 것만으로 환경 변수가 적용된다고 가정하지 않습니다. 실제 비밀 키 및 계정은 Git에 커밋하지 않습니다.

### 4. Backend 실행

백엔드 저장소 루트(`pom.xml`이 있는 위치)에서 실행합니다.

```bash
mvnw.cmd spring-boot:run
```

macOS에서는 `./mvnw spring-boot:run`을 사용합니다.

기본 API 주소: `http://localhost:8080`

### 5. Frontend 환경 설정 및 실행

프론트엔드 저장소 루트(`package.json`이 있는 위치)에 `.env`를 생성합니다.

```dotenv
VITE_API_BASE_URL=http://localhost:8080
VITE_TOSS_CLIENT_KEY=
VITE_NAVER_MAP_CLIENT_ID=
```

```bash
npm ci
npm run dev
```

기본 접속 주소: `http://localhost:5173`

`VITE_` 환경 변수는 브라우저에 노출되므로 공개 가능한 클라이언트 키만 설정합니다. Toss Secret Key 등 서버 비밀 키는 백엔드에서만 관리합니다.

## CI/CD 및 배포
<img width="1310" height="547" alt="image" src="https://github.com/user-attachments/assets/7b4c23c2-687e-48a6-ace9-a4500225634c" />


| 구분 | 내용 |
| :--- | :--- |
| 배포 환경 | AWS EC2 (Ubuntu) |
| 웹 서버 | Nginx |
| 데이터베이스 | Oracle Database (Docker) |
| 캐시 및 만료 관리 | Redis (Docker) |
| CI/CD | GitHub Actions |
| 배포 방식 | SCP 파일 전송 및 자동 배포 |
| 서비스 URL | [POPQ 바로가기](http://56.155.59.237/) |
| 인프라 구성도 | [시스템 아키텍처 참고](#시스템-아키텍처) |

<br>

## 향후 개선 방향

POPQ의 실제 서비스 운영 및 비즈니스 완성도를 높이기 위해
다음과 같은 개선 방향을 고려하고 있습니다.

| **개선 항목** | **상세 내용** | **기대 효과** |
| :--- | :--- | :--- |
| 실결제 및 정산 | Toss Payments 실결제 전환 및 운영자별 매출 정산 기능 추가 | 상용 서비스 운영 기반 확보 |
| 입점 심사 | 사업자등록증 검증, 매니저 승인 절차 및 입점 수수료 모델 설계 | 입점 업체 신뢰성 및 수익 모델 확보 |
| 알림 기능 | 웨이팅 호출·예약 안내 알림 및 통합 알림 페이지 구현 | 사용자 편의성 향상 |
| 노쇼 정책 | 예약 후 미방문 사용자에 대한 이용 제한 및 패널티 정책 마련 | 예약 자원 낭비 방지 |
| 운영 안정성 | 장애 모니터링, 로그 수집 및 실제 트래픽을 고려한 추가 부하 테스트 | 장애 대응 및 서비스 안정성 강화 |
| 회원 등급 | 방문·구매 실적 기반 등급 산정 및 등급별 쿠폰·선예약 혜택 제공 | 재방문 및 구매 활성화 |

---

<div align="center">

**POPQ** · 팝업스토어 통합 플랫폼

</div>
