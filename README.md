# 공공시설 예약·신청 관리 시스템

> 광주 지역 공공시설의 빈 시간을 확인해 온라인으로 예약하고, 관리자가 승인·반려하는 웹 서비스

| 항목 | 내용 |
|---|---|
| 개발 기간 | 2026.12.16 ~ 2026.12.21 |
| 개발 인원 | 1명 (개인 프로젝트) |
| 주요 기술 | 전자정부 표준프레임워크 4.2 (Spring MVC), JSP, MyBatis, MySQL 8 |

**핵심 기능**
- **예약**: 월별 달력에서 빈 날짜를 고르고 시간대를 선택해 신청. 트랜잭션과 행 잠금으로 동시 신청까지 막는 중복 예약 방지
- **관리자**: 예약 승인·반려, 시설별 이용률 통계, 10만 건도 메모리에 모두 올리지 않는 엑셀 다운로드
- **회원**: 이메일 인증 가입, 아이디·비밀번호 찾기, 탈퇴 시 개인정보 삭제
- **SQL 최적화**: 예약 10만 건에서 복합 인덱스 적용 전·후를 `EXPLAIN ANALYZE`로 비교

## 화면

| 메인 | 예약 달력 |
|---|---|
| ![메인 화면: 지역 선택과 예약 가능한 시설 목록](docs/images/01_main.jpg) | ![시설 상세 화면: 날짜별 예약가능·대기접수·예약불가를 표시한 월별 달력](docs/images/02_calendar.jpg) |
| **예약 신청** | **내 예약** |
| ![예약 신청 화면: 이용일과 시간대를 고르고 신청 정보를 입력](docs/images/03_reserve.jpg) | ![내 예약 화면: 승인·반려 상태와 반려 사유 확인, 예약 취소](docs/images/04_my_reservations.jpg) |
| **관리자 예약 승인** | **관리자 통계** |
| ![예약 관리 화면: 검색 조건과 승인·반려 버튼](docs/images/05_admin_approve.jpg) | ![예약 통계 화면: 월별 신청 건수와 시설별 이용률](docs/images/06_stats.jpg) |

<sub>화면의 회원과 예약은 시연용 데이터입니다. 통계 화면은 성능 테스트용 10만 건을 넣은 상태입니다.</sub>

## 기술 스택

| 구분 | 내용 |
|---|---|
| 프레임워크 | 전자정부 표준프레임워크 4.2 (Spring 5.3 MVC) |
| 화면 | JSP, JSTL, HTML/CSS, Vanilla JavaScript (fetch API) |
| 데이터 | MySQL 8, MyBatis 3.5 (`@Mapper` 인터페이스 + XML) |
| 기타 | BCrypt (spring-security-crypto), Apache POI (SXSSF), Jackson |
| 구조 | Controller → Service(Impl) → Mapper(DAO) → DB |

## 기능

**사용자**
1. 회원가입(약관 동의 → 정보 입력 → 완료 3단계)·로그인: 세션 기반, BCrypt 비밀번호 암호화, 아이디 중복 확인(AJAX), **이메일 인증**(인증번호 5분 유효, 재발송·입력 횟수 제한), 필수·선택을 나눈 약관 동의
   - **아이디·비밀번호 찾기**: 이메일 인증 후 아이디 표시 / 새 비밀번호 설정 (가입 여부는 알려 주지 않음)
   - **회원 탈퇴**: 비밀번호 재확인 → 남은 예약 자동 취소, 개인정보 삭제(예약·게시글은 '탈퇴회원'으로 유지), 다른 기기 로그인 해제
2. 시설 목록·상세: 시설명, 위치, 수용 인원, 사진, **월별 예약 현황 달력**(예약가능·대기접수·예약불가, 공휴일 표시), **광주 행정동별 조회**(메인·시설 목록, 5개 구 96개 동, 동 이름·초성 검색)
3. 예약 신청: 날짜·시간대 선택, 신청서(이용 인원·단체명·연락처) + 필수 동의(이용 수칙·개인정보 수집), **중복 예약 차단**
4. 내 예약: 상태(대기·승인·반려·취소) 확인, 이용 전 취소
5. 공지사항·문의 게시판: 검색, 페이징, 다중 파일 첨부·다운로드, 주요 공지 상단 고정, 본문 속 이미지(`{{img:N}}`)
6. 반응형 화면: PC·태블릿·휴대폰 폭에 맞춰 배치 변경 (휴대폰에서는 내 예약이 카드, 게시판이 목록 형태로 바뀜)

**관리자**

7. 시설 관리: 등록·수정·삭제 (예약 이력이 있으면 삭제 대신 '사용 안 함' 처리)
8. 예약 승인·반려: 반려 사유 입력, 이용일 가까운 순 / 최근 신청 순 정렬
9. 통계: 시설별 건수·이용률, 월별 건수 (JOIN, GROUP BY)
10. 엑셀 다운로드: 검색 조건 그대로 xlsx로 내려받기

**추가**

11. REST API (화면에서 fetch로 호출)
    - `GET /api/facilities/{id}/slots?date=yyyy-MM-dd` : 하루 시간대별 예약 가능 여부
    - `GET /api/facilities/{id}/calendar?month=yyyy-MM` : 월 달력 날짜별 상태·잔여 시간·공휴일
12. SQL 최적화: 예약 10만 건으로 인덱스 생성 전·후 비교 (`db/04_index_test.sql`)

## 실행 방법

### 1. DB 준비 (MySQL 8)
```bash
mysql -u root -p < db/01_schema.sql     # 데이터베이스·테이블 생성
mysql -u root -p < db/02_data.sql       # 앱 접속 계정(facility) + 초기 데이터
mysql -u root -p < db/03_bulk_100k.sql  # (선택) 성능 테스트용 예약 10만 건
```

### 2. 시설 사진·공지 이미지 복사
초기 데이터의 시설 사진은 `db/sample-images/facility/`, 예약 방법 안내 공지의 화면 사진은 `db/sample-images/board/` 에 있습니다. 앱은 업로드 폴더에서 사진을 읽으므로 한 번 복사해 둡니다.
```bat
xcopy db\sample-images\facility C:\facility-upload\facility\ /I /Y
xcopy db\sample-images\board C:\facility-upload\board\ /I /Y
```
사진 출처와 라이선스는 [db/sample-images/CREDITS.md](db/sample-images/CREDITS.md) 를 참고하세요.

### 3. 설정 확인
`src/main/resources/egovframework/egovProps/globals.properties`
- DB 접속 정보 (기본값: `facility` / `facility1234`)
- `Globals.fileStorePath`: 업로드 파일 저장 폴더 (기본값 `C:/facility-upload`, 없으면 자동 생성)

### 4. 메일 설정 (선택)
회원가입 인증번호를 실제 메일로 보내려면 **사용자 홈 폴더**(예: `C:\Users\내계정`)에 `facility-mail.properties` 파일을 만듭니다. 비밀번호가 저장소에 올라가지 않도록 프로젝트 밖에 둡니다.
```properties
Mail.username=보내는주소@gmail.com
Mail.password=구글 앱 비밀번호 16자리
```
파일이 없거나 비어 있으면 개발용 모드로 동작해, 메일을 보내지 않고 인증번호를 서버 창에 표시합니다.

### 5. 실행
```bash
mvn jetty:run
```
→ http://localhost:8080 접속

다른 포트로 실행하려면 `mvn jetty:run -Djetty.port=8081`

또는 전자정부 표준프레임워크 개발환경(eGovFrame IDE)에서 **Import → Existing Maven Project**로 가져온 다음 Tomcat 9에 올려도 됩니다.

### 테스트 계정
| 구분 | 아이디 | 비밀번호 |
|---|---|---|
| 관리자 | admin | admin1234 |
| 일반 | user1 ~ user5 | user1234 |

> 시설은 광주 96개 행정동의 실제 공공시설입니다. 실제 예약 접수와는 관련이 없는 시연용 등록이며, 이용 규칙은 예시입니다.
> - 1~5번(풍암동): 이름·주소만 실제이고 설명과 수용 인원은 예시
> - 6~132번: 공공데이터포털 [전국공공시설개방정보표준데이터](https://www.data.go.kr/data/15013117/standard.do), [주민센터 현황](https://www.data.go.kr/data/3082663/fileData.do) 기준. 공개 자료에 없는 항목은 예시로 작성
> - 133~289번: 공공데이터포털 [도서관](https://www.data.go.kr/data/15013109/standard.do)·[도시공원](https://www.data.go.kr/data/15012890/standard.do)·[박물관·미술관](https://www.data.go.kr/data/15017323/standard.do), [광주시 공공체육시설](https://www.gwangju.go.kr/culture/contentsView.do?pageId=culture8), [OpenStreetMap](https://www.openstreetmap.org/copyright) 등 기준(시설별 출처는 설명에 표시). 대관 여부는 확인되지 않았고, 공개 자료에 없는 수용 인원·개방 시간·휴관일·부대시설·이용료는 예시로 작성
> - 사진: 실제 장소 사진이 없는 곳은 같은 종류 시설의 대표 이미지이며 설명에 표시. 저작자·라이선스는 [CREDITS.md](db/sample-images/CREDITS.md)

## 프로젝트 구조

```
src/main/java/egovframework/fac
├── cmm                     공통 (세션 사용자, 검색·페이징 VO, 파일 저장, 인터셉터, 예외 처리)
├── main/web                메인 화면
├── member                  회원가입·로그인
├── facility                시설 조회 (사용자)
├── reservation             예약 신청·취소·내 예약, REST API
├── board                   공지사항·문의 게시판, 첨부파일
└── admin                   시설 관리, 예약 승인·반려·엑셀, 통계
    각 모듈: web(Controller) / service(Interface, VO) / service.impl(ServiceImpl, Mapper)

src/main/resources/egovframework
├── spring/context-*.xml    Root Context (DataSource, MyBatis, Transaction, 공통)
├── sqlmap/mappers/*.xml    MyBatis SQL
└── egovProps/globals.properties

src/main/webapp/WEB-INF
├── config/egovframework/springmvc/dispatcher-servlet.xml   Controller, ViewResolver, 인터셉터
└── jsp/                    화면

db/   01_schema · 02_data · 03_bulk_100k · 04_index_test
```

## ERD

```
MEMBER 1 ──< RESERVATION >── 1 FACILITY
MEMBER 1 ──< BOARD 1 ──< ATTACH_FILE (ON DELETE CASCADE)
```
| 테이블 | 주요 컬럼 |
|---|---|
| MEMBER | member_id, login_id(UNIQUE), password(BCrypt), name, phone, role(USER/ADMIN), created_at |
| FACILITY | facility_id, name, location, capacity, description, image_path, use_yn |
| RESERVATION | reservation_id, facility_id(FK), member_id(FK), use_date, start_time, end_time, purpose, status, reject_reason, created_at, approved_at |
| BOARD | board_id, board_type(NOTICE/QNA), title, content, writer_id(FK), view_count, created_at |
| ATTACH_FILE | file_id, board_id(FK), original_name, saved_name(UUID), file_size |

## 핵심 구현 포인트

### 1. 중복 예약 방지 (동시성까지)
`ReservationServiceImpl.applyReservation()`
- 시간 겹침 조건: 두 구간 `[s1, e1)`, `[s2, e2)`가 겹치려면 `s1 < e2 AND e1 > s2`
  (10:00~12:00 예약이 있어도 12:00~13:00은 신청 가능)
- **화면 검사만으로는 부족합니다.** 두 사람이 같은 시간을 동시에 신청하면 둘 다 "비어 있음"으로 보일 수 있습니다.
  그래서 하나의 트랜잭션 안에서
  1. `SELECT ... FROM FACILITY WHERE facility_id = ? FOR UPDATE`로 시설 행을 잠가 같은 시설에 대한 신청을 한 줄로 세우고
  2. 겹치는 대기·승인 예약이 있는지 검사한 다음
  3. 없을 때만 INSERT 합니다.
- 승인·반려·취소도 예약 행을 `FOR UPDATE`로 잠근 뒤 상태를 확인하므로, 관리자 두 명이 동시에 처리해도 결과가 꼬이지 않습니다.

### 2. 보안
| 항목 | 처리 |
|---|---|
| 비밀번호 | BCrypt 해시 저장, 로그인 실패 메시지에서 아이디 존재 여부를 드러내지 않음 |
| 세션 | 로그인할 때 세션을 새로 발급(세션 고정 방지), HttpOnly 쿠키 |
| 권한 | `LoginInterceptor`, `AdminInterceptor` + 서비스 단에서 작성자·소유자 재확인 |
| 파라미터 조작 | 신청자 `member_id`는 항상 세션 값 사용, 반려·삭제는 서버에서 상태·소유자 검사 |
| XSS | 출력은 모두 `<c:out>`, 본문 줄바꿈은 CSS `pre-wrap` |
| SQL Injection | MyBatis `#{}` 바인딩만 사용 (`${}` 미사용) |
| 파일 업로드 | 웹 루트 밖에 UUID 이름으로 저장, 실행 파일 확장자 차단, 저장 파일명 패턴 검증(경로 조작 방지) |
| Open Redirect | 로그인 후 이동 주소는 내부 경로(`/`로 시작)만 허용 |

### 3. 대용량 엑셀 다운로드
- `SXSSFWorkbook(500)`: 메모리에는 500행만 두고 나머지는 임시 파일로 내림
- MyBatis `ResultHandler` + MySQL 스트리밍(`fetchSize=Integer.MIN_VALUE`): 10만 건을 List로 한꺼번에 올리지 않음
- 한글 파일명: `Content-Disposition: attachment; filename*=UTF-8''...`

### 4. 통계 SQL
```sql
SELECT f.facility_id, f.name,
       COUNT(r.reservation_id)            AS total_count,
       SUM(r.status = 'APPROVED')         AS approved_count,
       SUM(CASE WHEN r.status = 'APPROVED'
                THEN TIME_TO_SEC(TIMEDIFF(r.end_time, r.start_time)) / 3600 END) AS approved_hours
  FROM FACILITY f
  LEFT JOIN RESERVATION r
         ON r.facility_id = f.facility_id
        AND r.use_date BETWEEN ? AND ?     -- WHERE가 아니라 ON에 둬야 0건인 시설도 나온다
 GROUP BY f.facility_id, f.name;
```
이용률 = 승인된 이용 시간 ÷ (운영 13시간 × 해당 월 일수)

### 5. 첨부파일과 트랜잭션
- DB가 롤백되면 방금 저장한 파일을 삭제 (`TransactionSynchronization.afterCompletion`)
- 게시글·첨부 삭제 시 실제 파일은 **커밋된 뒤에만** 삭제 (`afterCommit`)

## SQL 최적화 (인덱스 전·후 비교)

`db/03_bulk_100k.sql`로 10만 건을 넣고 `db/04_index_test.sql`을 실행해 `EXPLAIN ANALYZE` 결과를 비교합니다.

> InnoDB는 FK 컬럼(facility_id, member_id)에 인덱스를 자동으로 만듭니다.
> 그래서 "인덱스 전"에도 `facility_id` 단일 인덱스는 있고, 이 비교는 **복합 인덱스가 단일 FK 인덱스보다 얼마나 나은지**를 보는 것입니다.

| 쿼리 | 사용한 인덱스 | 전 (type / rows / 시간) | 후 (type / rows / 시간) |
|---|---|---|---|
| Q1 예약 가능 시간 조회 | `(facility_id, use_date, status)` | ref / 20,001 / 27.9ms | range / 7 / 0.03ms |
| Q2 중복 예약 검사 | 〃 | ref / 20,001 / 27.8ms | range / 7 / 0.04ms |
| Q3 월별 시설 통계 | 〃 | ref / 100,005 / 154.5ms | range※ / 2,234 / 7.7ms |
| Q4 상태별 목록 페이징 | `(status)` | index / 100,005 / 39.9ms | ref / 2 / 0.02ms |

- **type**은 `EXPLAIN`, **rows**는 `EXPLAIN ANALYZE`에서 예약 테이블을 실제로 읽은 행 수, **시간**은 같은 쿼리를 11번 실행해 첫 번째를 뺀 10번의 중앙값입니다.
- ※ Q3의 `EXPLAIN`에는 `ALL (Range checked for each record)`로 나옵니다. 시설마다 인덱스를 다시 고르는 방식이며, 실행 결과에서는 시설별로 인덱스 범위 검색(Index range scan)을 했습니다.
- 측정 환경: MySQL 8.4.11 (버퍼 풀 128MB), Intel i7-8550U, RAM 16GB, 예약 100,005건·시설 289곳

**결과**
- **Q1·Q2**: 시설 하나의 예약 20,001건을 모두 읽고 거르던 것이, 그날의 대기·승인 예약 7건만 읽는 것으로 줄었습니다. 시설 예약 화면을 열거나 신청할 때마다 실행되는 쿼리라 효과가 가장 큽니다.
- **Q3**: 전체 예약을 읽던 것이 해당 월의 2,234건만 읽게 되어 약 20배 빨라졌습니다. 시설 289곳을 하나씩 조회하는 비용이 남아 다른 쿼리보다 개선 폭이 작습니다.
- **Q4**: 측정 데이터에 대기 예약이 2건뿐이라, 인덱스가 없으면 10건을 채우지 못하고 테이블 전체를 읽습니다. 대기 예약이 많으면 차이는 이보다 줄어듭니다.

## Git 브랜치 전략

```
작업 브랜치 → Pull Request → develop → Pull Request → main
```
1. 작업 단위로 브랜치를 만들어 커밋합니다. (기능은 `feature/`, 문서는 `docs/`)
2. PR에 바뀐 점과 확인한 내용을 적고 `develop`에 병합합니다.
3. `develop`을 `main`에 PR로 병합하고, 끝난 작업 브랜치는 삭제합니다.

처음 프로젝트 구성만 `main`에 바로 올렸고, 이후 변경은 모두 이 순서를 따랐습니다. ([PR 목록](https://github.com/ygs54321/facility-reservation/pulls?q=is%3Apr))

## 더 해볼 것
- CSRF 토큰 (Spring Security 도입 또는 세션 토큰 인터셉터)
- 예약 승인·반려 시 문자/메일 알림
- 정기 예약(매주 같은 시간), 휴관일 관리
- JUnit + MockMvc 테스트
