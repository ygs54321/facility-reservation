# 광주한곳 — 공공시설 예약·신청 관리 시스템

> 광주에 있는 체육관, 회의실, 주민센터 같은 공공시설의 빈 시간을 보고 바로 예약할 수 있는 사이트입니다.
> 관리자는 들어온 신청을 승인하거나 반려합니다.

공공시설 예약 사이트는 겉으로 보면 "달력 보고 신청하면 끝"이라 단순해 보입니다. 그런데 막상 만들어 보면 고민할 게 꽤 많습니다. 두 사람이 같은 시간을 동시에 누르면 어떻게 되는지, 예약이 10만 건쯤 쌓이면 화면이 느려지지 않는지 같은 것들입니다. 이런 부분을 직접 부딪쳐 보면서 풀어 보고 싶어서 만든 개인 프로젝트입니다.

- **기간**: 2026.12.16 ~ 진행 중 (날짜별로 한 일은 [작업 기록](#작업-기록)에 있습니다)
- **인원**: 1명 (기획부터 DB, 화면까지 혼자)
- **기술**: 전자정부 표준프레임워크 4.2 (Spring MVC), JSP, MyBatis, MySQL 8

### 이런 걸 할 수 있어요
- **예약**: 달력에서 빈 날짜를 고르고 시간대를 선택하면 신청이 끝납니다. 두 사람이 같은 시간을 동시에 신청해도 한 명만 들어갑니다.
- **관리자**: 신청을 승인하거나 반려하고, 시설별 이용률 통계를 봅니다. 예약 목록은 10만 건이라도 엑셀로 내려받을 수 있습니다.
- **회원**: 이메일 인증으로 가입하고, 아이디와 비밀번호를 찾고, 탈퇴할 수 있습니다. 예약을 신청하거나 승인·반려·취소되면 메일로 알려 줍니다.
- **성능**: 예약 10만 건을 넣고 인덱스를 걸기 전과 후의 속도를 직접 재 봤습니다.

## 화면

| 메인 | 예약 달력 |
|---|---|
| ![메인 화면: 지역 선택과 예약 가능한 시설 목록](docs/images/01_main.jpg) | ![시설 상세 화면: 날짜별 예약가능·대기접수·예약불가를 표시한 월별 달력](docs/images/02_calendar.jpg) |
| **예약 신청** | **내 예약** |
| ![예약 신청 화면: 이용일과 시간대를 고르고 신청 정보를 입력](docs/images/03_reserve.jpg) | ![내 예약 화면: 승인·반려 상태와 반려 사유 확인, 예약 취소](docs/images/04_my_reservations.jpg) |
| **관리자 예약 승인** | **관리자 통계** |
| ![예약 관리 화면: 검색 조건과 승인·반려 버튼](docs/images/05_admin_approve.jpg) | ![예약 통계 화면: 월별 신청 건수와 시설별 이용률](docs/images/06_stats.jpg) |

<sub>화면에 나오는 회원과 예약은 시연용으로 넣은 데이터입니다. 통계 화면만 성능 테스트용 10만 건을 넣은 상태에서 찍었습니다.</sub>

## 사용한 기술

| 구분 | 내용 |
|---|---|
| 프레임워크 | 전자정부 표준프레임워크 4.2 (Spring 5.3 MVC) |
| 화면 | JSP, JSTL, HTML/CSS, 순수 JavaScript (fetch API) |
| 데이터 | MySQL 8, MyBatis 3.5 (`@Mapper` 인터페이스 + XML) |
| 그 밖에 | BCrypt (spring-security-crypto), Apache POI (SXSSF), Jackson |
| 구조 | Controller → Service(Impl) → Mapper(DAO) → DB |

공공기관 사이트에서 많이 쓰는 전자정부 프레임워크 구조를 그대로 따라 보려고 이 조합으로 골랐습니다.

## 만든 기능

### 사용자
1. **회원가입·로그인**
   - 가입은 약관 동의 → 정보 입력 → 완료의 3단계로 나눴습니다. 한 화면에 다 넣었더니 너무 길어서였습니다.
   - 이메일로 받은 인증번호를 넣어야 가입할 수 있습니다. 인증번호는 5분 동안만 쓸 수 있고, 다시 받기와 입력 횟수에 제한을 뒀습니다.
   - 비밀번호는 BCrypt로 암호화해 저장하고, 아이디 중복은 입력하는 자리에서 바로 확인합니다.
   - **아이디·비밀번호 찾기**도 이메일 인증을 거칩니다. 없는 이메일을 넣어도 "가입되지 않았다"고 알려 주지 않습니다. 그러면 남의 가입 여부를 떠볼 수 있기 때문입니다.
   - **회원 탈퇴**를 하면 남은 예약은 자동으로 취소되고 개인정보는 지워집니다. 이미 쓴 게시글과 지난 예약은 '탈퇴회원'으로 남깁니다.
2. **시설 보기**
   - 시설마다 위치, 수용 인원, 사진, 소개를 볼 수 있습니다.
   - 월별 달력에 날짜마다 예약가능·대기접수·예약불가가 표시되고, 공휴일도 나옵니다.
   - 광주 5개 구 96개 동 중에서 동네를 골라 볼 수 있습니다. 동 이름을 치거나 초성(예: ㅍㅇ → 풍암동)으로도 찾아집니다.
3. **예약 신청**: 날짜와 시간대를 고르고 이용 인원, 단체명, 연락처를 적은 뒤 이용 수칙과 개인정보 수집에 동의하면 신청됩니다.
4. **내 예약**: 대기, 승인, 반려, 취소 상태를 보고, 이용일 전이면 직접 취소할 수 있습니다. 반려되면 사유도 보입니다.
   - **예약 알림 메일**: 신청 접수, 승인, 반려, 취소 때마다 메일이 갑니다. 반려 메일에는 사유를, 취소 메일에는 '다시 예약하기' 버튼을 넣었습니다.
5. **공지사항·문의 게시판**: 검색, 페이징, 파일 여러 개 첨부, 중요 공지 상단 고정을 넣었습니다. 본문 중간에 이미지를 넣을 수 있게 해서, "예약 방법 안내" 공지는 화면 사진을 넣어 단계별로 설명했습니다.
6. **휴대폰 화면**: PC, 태블릿, 휴대폰 폭에 맞춰 배치가 바뀝니다. 휴대폰에서는 표가 좁아서 읽기 힘들어, 내 예약은 카드 모양으로, 게시판은 목록 모양으로 바꿔 보여 줍니다.

### 관리자
7. **시설 관리**: 등록, 수정, 삭제를 할 수 있습니다. 예약 이력이 있는 시설은 지우면 기록이 꼬여서, 삭제 대신 '사용 안 함'으로 돌립니다.
8. **예약 승인·반려**: 반려할 때는 사유를 꼭 적게 했습니다. 이용일이 가까운 순, 최근 신청 순으로 정렬할 수 있습니다.
9. **통계**: 시설별 신청 건수와 이용률, 월별 건수를 보여 줍니다.
10. **엑셀 다운로드**: 지금 검색한 조건 그대로 xlsx 파일로 내려받습니다.

### 그 밖에
11. **REST API**: 달력과 시간대는 화면에서 fetch로 불러옵니다.
    - `GET /api/facilities/{id}/slots?date=yyyy-MM-dd`: 그날 시간대별 예약 가능 여부
    - `GET /api/facilities/{id}/calendar?month=yyyy-MM`: 한 달 날짜별 상태, 남은 시간, 공휴일
12. **SQL 성능 비교**: 예약 10만 건으로 인덱스 전후를 비교했습니다. 자세한 결과는 [아래](#sql-최적화-인덱스-전후-비교)에 있습니다.

## 실행해 보기

### 1. DB 만들기 (MySQL 8)
```bash
mysql -u root -p < db/01_schema.sql     # 데이터베이스와 테이블
mysql -u root -p < db/02_data.sql       # 앱 접속 계정(facility)과 초기 데이터
mysql -u root -p < db/03_bulk_100k.sql  # (선택) 성능 테스트용 예약 10만 건
```

### 2. 사진 복사하기
앱은 업로드 폴더에서 사진을 읽습니다. 그래서 시설 사진과 공지에 들어간 화면 사진을 처음에 한 번 복사해 둬야 합니다.
```bat
xcopy db\sample-images\facility C:\facility-upload\facility\ /I /Y
xcopy db\sample-images\board C:\facility-upload\board\ /I /Y
```
사진 출처와 라이선스는 [db/sample-images/CREDITS.md](db/sample-images/CREDITS.md)에 정리해 뒀습니다.

### 3. 설정 확인
`src/main/resources/egovframework/egovProps/globals.properties`에서 아래 두 가지를 확인합니다.
- DB 접속 정보 (기본값 `facility` / `facility1234`)
- `Globals.fileStorePath`: 업로드 파일 폴더 (기본값 `C:/facility-upload`, 없으면 알아서 만듭니다)

### 4. 메일 설정 (안 해도 됩니다)
인증번호와 예약 알림을 실제 메일로 받아 보려면 **사용자 홈 폴더**(예: `C:\Users\내계정`)에 `facility-mail.properties` 파일을 만듭니다. 비밀번호가 실수로 저장소에 올라가지 않도록 일부러 프로젝트 밖에 두게 했습니다.
```properties
Mail.username=보내는주소@gmail.com
Mail.password=구글 앱 비밀번호 16자리
```
이 파일이 없으면 메일을 보내지 않고, 메일 내용(인증번호 등)을 서버 창에 찍어 줍니다. 메일 설정 없이도 가입까지 해 볼 수 있습니다.

### 5. 실행
```bash
mvn jetty:run
```
http://localhost:8080 으로 들어가면 됩니다. 포트를 바꾸려면 `mvn jetty:run -Djetty.port=8081`처럼 실행합니다.

전자정부 프레임워크 개발환경(eGovFrame IDE)을 쓴다면 **Import → Existing Maven Project**로 가져와서 Tomcat 9에 올려도 됩니다.

### 테스트 계정
| 구분 | 아이디 | 비밀번호 |
|---|---|---|
| 관리자 | admin | admin1234 |
| 일반 | user1 ~ user5 | user1234 |

### 시설 데이터에 대해
시설은 광주 96개 행정동에 실제로 있는 공공시설로 채웠습니다. 다만 실제 예약 접수와는 관계없는 시연용이고, 이용 규칙은 제가 만든 예시입니다.
- 1~5번(풍암동): 이름과 주소만 실제이고, 설명과 수용 인원은 예시입니다.
- 6~132번: 공공데이터포털의 [전국공공시설개방정보표준데이터](https://www.data.go.kr/data/15013117/standard.do)와 [주민센터 현황](https://www.data.go.kr/data/3082663/fileData.do)을 바탕으로 했습니다. 공개 자료에 없는 항목은 예시로 채웠습니다.
- 133~289번: 공공데이터포털의 [도서관](https://www.data.go.kr/data/15013109/standard.do), [도시공원](https://www.data.go.kr/data/15012890/standard.do), [박물관·미술관](https://www.data.go.kr/data/15017323/standard.do) 자료와 [광주시 공공체육시설](https://www.gwangju.go.kr/culture/contentsView.do?pageId=culture8), [OpenStreetMap](https://www.openstreetmap.org/copyright) 등을 참고했습니다. 시설별 출처는 설명에 적어 뒀습니다. 실제로 대관을 하는지는 확인하지 못했고, 수용 인원, 개방 시간, 휴관일, 부대시설, 이용료 중 공개 자료에 없는 것은 예시입니다.
- 사진: 그 장소의 실제 사진을 구하지 못한 곳은 같은 종류 시설의 대표 사진을 쓰고 설명에 표시했습니다. 저작자와 라이선스는 [CREDITS.md](db/sample-images/CREDITS.md)에 있습니다.

## 폴더 구조

```
src/main/java/egovframework/fac
├── cmm                     공통 (로그인 사용자, 검색·페이징, 파일 저장, 인터셉터, 예외 처리, 메일)
├── main/web                메인 화면
├── member                  회원가입·로그인·이메일 인증·탈퇴
├── facility                시설 조회 (사용자)
├── reservation             예약 신청·취소·내 예약, REST API
├── board                   공지사항·문의 게시판, 첨부파일
└── admin                   시설 관리, 예약 승인·반려·엑셀, 통계
    모듈마다 web(Controller) / service(Interface, VO) / service.impl(ServiceImpl, Mapper)

src/main/resources/egovframework
├── spring/context-*.xml    DataSource, MyBatis, 트랜잭션, 공통 설정
├── sqlmap/mappers/*.xml    MyBatis SQL
└── egovProps/globals.properties

src/main/webapp/WEB-INF
├── config/egovframework/springmvc/dispatcher-servlet.xml   Controller, ViewResolver, 인터셉터
└── jsp/                    화면

db/   01_schema · 02_data · 03_bulk_100k · 04_index_test
```

## 테이블 관계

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

## 신경 써서 만든 부분

### 1. 같은 시간에 두 명이 신청하면?
예약 사이트에서 가장 중요하다고 생각한 부분입니다. 코드는 `ReservationServiceImpl.applyReservation()`에 있습니다.

"신청 전에 겹치는 예약이 있는지 확인하고, 없으면 저장"만 하면 될 것 같지만, 두 사람이 거의 동시에 신청 버튼을 누르면, 둘 다 확인하는 순간에는 아직 비어 있어서 둘 다 저장돼 버립니다.

그래서 확인과 저장을 하나의 트랜잭션으로 묶고, 그 앞에서 시설 행을 잠갔습니다.
1. `SELECT ... FROM FACILITY WHERE facility_id = ? FOR UPDATE`로 시설 행을 잠급니다. 같은 시설에 들어오는 신청은 여기서 한 줄로 줄을 섭니다.
2. 겹치는 대기·승인 예약이 있는지 확인합니다.
3. 없을 때만 저장합니다.

시간이 겹치는지는 `시작1 < 끝2 AND 끝1 > 시작2`로 판단합니다. 그래서 10:00~12:00 예약이 있어도 12:00~13:00은 신청할 수 있습니다.

관리자 쪽도 똑같이 했습니다. 승인, 반려, 취소를 할 때 예약 행을 먼저 잠그고 상태를 확인하므로, 관리자 두 명이 같은 건을 동시에 눌러도 결과가 꼬이지 않습니다.

### 2. 보안
| 항목 | 이렇게 막았습니다 |
|---|---|
| 비밀번호 | BCrypt로 저장합니다. 로그인에 실패해도 "아이디가 없다"와 "비밀번호가 틀렸다"를 구분해서 알려 주지 않습니다. |
| 세션 | 로그인하면 세션을 새로 발급하고(세션 고정 방지), 쿠키는 HttpOnly로 둡니다. |
| 권한 | 인터셉터(`LoginInterceptor`, `AdminInterceptor`)로 한 번 막고, 서비스에서 작성자인지 한 번 더 확인합니다. |
| 값 조작 | 신청자 번호는 화면에서 받지 않고 항상 세션에서 꺼냅니다. 반려나 삭제도 서버에서 상태와 주인을 다시 확인합니다. |
| XSS | 화면 출력은 모두 `<c:out>`을 거칩니다. |
| SQL Injection | MyBatis에서 `#{}` 바인딩만 쓰고 `${}`는 쓰지 않았습니다. |
| 파일 업로드 | 웹 루트 밖에 랜덤(UUID) 이름으로 저장하고, 실행 파일 확장자는 막습니다. 다운로드할 때 파일 이름 형식도 확인해서 경로 조작을 막습니다. |
| 이동 주소 | 로그인 후 돌아갈 주소는 사이트 안쪽 경로(`/`로 시작)만 허용합니다. |

### 3. 10만 건 엑셀 다운로드
목록을 통째로 불러와서 엑셀을 만들면, 10만 건쯤 되면 서버 메모리가 버티기 어렵습니다. 그래서 두 가지 방법을 썼습니다.
- `SXSSFWorkbook(500)`: 엑셀 행을 메모리에 500줄만 두고, 나머지는 임시 파일로 내려 둡니다.
- MyBatis `ResultHandler`와 MySQL 스트리밍(`fetchSize=Integer.MIN_VALUE`): DB에서도 한 줄씩 받아서 바로 엑셀에 씁니다.

한글 파일 이름이 깨지지 않게 `Content-Disposition`에 `filename*=UTF-8''...` 형식도 넣었습니다.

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
날짜 조건을 `WHERE`에 두면 그달 예약이 없는 시설은 통계에서 아예 빠져 버립니다. 그래서 조건을 `ON`에 둬서 0건인 시설도 보이게 했습니다.

이용률은 `승인된 이용 시간 ÷ (하루 운영 13시간 × 그달 일수)`로 계산합니다.

### 5. 첨부파일과 트랜잭션
DB와 파일은 같이 롤백되지 않아서 따로 챙겼습니다.
- 글 저장 중에 오류가 나서 DB가 롤백되면, 방금 저장한 파일도 지웁니다 (`TransactionSynchronization.afterCompletion`).
- 글이나 첨부를 지울 때 실제 파일은 DB 커밋이 끝난 뒤에 지웁니다 (`afterCommit`). 순서가 반대면 DB는 롤백됐는데 파일만 사라질 수 있습니다.

### 6. 예약 알림 메일은 커밋된 뒤에
예약 처리와 메일 발송 순서도 신경 썼습니다.
- 메일은 DB 커밋이 끝난 뒤에만 보냅니다 (`afterCommit`). 처리 도중 오류로 롤백됐는데 "승인되었습니다" 메일이 먼저 나가 버리면 안 되기 때문입니다.
- 메일 서버 응답을 기다리느라 신청이나 승인 화면이 느려지지 않게 별도 스레드에서 보냅니다.
- 메일이 실패해도 예약 처리는 그대로 두고 기록만 남깁니다.
- 회원 탈퇴로 예약이 자동 취소될 때는 취소 메일을 보내지 않습니다.

## SQL 최적화 (인덱스 전·후 비교)

`db/03_bulk_100k.sql`로 예약 10만 건을 넣고, `db/04_index_test.sql`로 인덱스를 걸기 전과 후의 `EXPLAIN ANALYZE` 결과를 비교했습니다.

> 참고로 InnoDB는 FK 컬럼(facility_id, member_id)에 인덱스를 자동으로 만듭니다.
> 그래서 "전"에도 `facility_id` 인덱스는 이미 있는 상태입니다. 이 비교는 **복합 인덱스를 따로 만들면 얼마나 더 빨라지는지**를 본 것입니다.

| 쿼리 | 만든 인덱스 | 전 (type / rows / 시간) | 후 (type / rows / 시간) |
|---|---|---|---|
| Q1 예약 가능 시간 조회 | `(facility_id, use_date, status)` | ref / 20,001 / 27.9ms | range / 7 / 0.03ms |
| Q2 중복 예약 검사 | 〃 | ref / 20,001 / 27.8ms | range / 7 / 0.04ms |
| Q3 월별 시설 통계 | 〃 | ref / 100,005 / 154.5ms | range※ / 2,234 / 7.7ms |
| Q4 상태별 목록 페이징 | `(status)` | index / 100,005 / 39.9ms | ref / 2 / 0.02ms |

- **type**은 `EXPLAIN` 결과, **rows**는 `EXPLAIN ANALYZE`에서 예약 테이블을 실제로 읽은 행 수입니다. **시간**은 같은 쿼리를 11번 돌려서 첫 번째를 빼고 남은 10번의 중앙값입니다.
- ※ Q3는 `EXPLAIN`에 `ALL (Range checked for each record)`로 나옵니다. 시설마다 인덱스를 다시 고르는 방식이라 이렇게 보이고, 실제 실행 결과를 보면 시설별로 인덱스 범위 검색을 했습니다.
- 측정 환경: MySQL 8.4.11 (버퍼 풀 128MB), Intel i7-8550U, RAM 16GB, 예약 100,005건, 시설 289곳

**재 보고 알게 된 것**
- **Q1·Q2**는 시설 하나의 예약 20,001건을 다 읽고 거르던 것이, 그날의 대기·승인 예약 7건만 읽는 걸로 줄었습니다. 예약 화면을 열거나 신청할 때마다 도는 쿼리라 체감이 가장 큰 부분입니다.
- **Q3**는 전체를 읽던 것이 그달 2,234건만 읽게 되면서 약 20배 빨라졌습니다. 다만 시설 289곳을 하나씩 찾아가는 비용이 남아서, 다른 쿼리만큼 극적이지는 않습니다.
- **Q4**는 숫자만 보면 가장 극적인데, 측정 데이터에 대기 예약이 2건뿐이라 그렇습니다. 인덱스가 없으면 한 페이지(10건)를 못 채워서 테이블 끝까지 읽게 됩니다. 실제로 대기 예약이 많다면 차이는 이보다 작을 겁니다.

## 작업 방식 (Git)

```
작업 브랜치 → Pull Request → develop → Pull Request → main
```
1. 작업 하나마다 브랜치를 따로 만들었습니다. (기능은 `feature/`, 문서는 `docs/`)
2. PR에 무엇을 바꿨고 어떻게 확인했는지 적은 다음 `develop`에 합쳤습니다.
3. `develop`을 다시 PR로 `main`에 올리고, 다 쓴 작업 브랜치는 지웠습니다.

맨 처음 프로젝트 뼈대만 `main`에 바로 올렸고, 그 뒤로는 모두 이 순서를 지켰습니다. 지금까지의 기록은 [PR 목록](https://github.com/ygs54321/facility-reservation/pulls?q=is%3Apr)에서 볼 수 있습니다.

## 작업 기록

| 날짜 | 한 일 |
|---|---|
| 12.16 | 프로젝트 기본 구성 완료 (회원, 시설, 예약, 게시판, 관리자 승인·통계·엑셀) |
| 12.18 | 예약 신청서 항목·동의 체크 추가 완료, 예약 달력·주요 공지 상단 고정 추가 완료 |
| 12.21 | 광주 96개 동 공공시설 등록·사진 추가 완료 |
| 12.21 | 동네별 시설 조회, 이메일 인증 가입, 아이디·비밀번호 찾기, 회원 탈퇴 추가 완료 |
| 12.21 | 반응형 화면 수정 완료, PC·태블릿·휴대폰 폭에서 화면 깨짐 확인 완료 |
| 12.21 | 예약 10만 건으로 인덱스 전·후 속도 측정 완료 |
| 12.22 | 사이트 이름 '광주한곳'으로 변경 완료, 로고 적용 완료 |
| 12.23 | 인증번호 메일 디자인 수정 완료 (로고, 제목, 인증번호, 유효시간), 실제 메일 수신 확인 완료 |
| 12.23 | 탭 아이콘 수정 완료 (달력 + 초록 체크) |
| 12.23 | README 문장 수정 완료 |
| 12.30 | 예약 알림 메일(신청 접수·승인·반려·취소) 추가 완료 |
