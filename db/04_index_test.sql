-- =========================================================
-- SQL 최적화 : 인덱스 생성 전/후 조회 속도 비교
--  1) 03_bulk_100k.sql 로 10만 건 넣은 상태에서 실행
--  2) 각 쿼리를 EXPLAIN ANALYZE 로 실행 → "actual time", "rows" 비교
--     (접근 방식 type 은 EXPLAIN ANALYZE 대신 EXPLAIN 으로 실행하면 나온다)
--  3) 측정 결과 : README 의 "SQL 최적화 (인덱스 전·후 비교)"
--
-- ※ InnoDB 는 FK(facility_id, member_id) 에 단일 컬럼 인덱스를 자동 생성한다.
--    그래서 "인덱스 전"도 facility_id 인덱스는 이미 있는 상태이며,
--    아래 복합 인덱스가 그보다 얼마나 나은지를 비교하는 것이 핵심이다.
-- =========================================================
USE facility_db;

-- 결과 캐시 영향을 줄이기 위해 (MySQL 8 은 쿼리 캐시 없음) 같은 쿼리를 11번 돌려 첫 번째를 뺀 중앙값을 본다.

-- ---------------------------------------------------------
-- [BEFORE] 현재 인덱스 확인
-- ---------------------------------------------------------
SHOW INDEX FROM RESERVATION;

-- Q1. 예약 가능 시간 조회 (REST API /api/facilities/{id}/slots 가 매번 실행하는 쿼리)
EXPLAIN ANALYZE
SELECT TIME_FORMAT(start_time, '%H:%i'), TIME_FORMAT(end_time, '%H:%i')
  FROM RESERVATION
 WHERE facility_id = 3
   AND use_date = '2024-06-15'
   AND status IN ('PENDING', 'APPROVED');

-- Q2. 중복 예약 검사 (예약 신청 시 실행)
EXPLAIN ANALYZE
SELECT COUNT(*)
  FROM RESERVATION
 WHERE facility_id = 3
   AND use_date = '2024-06-15'
   AND status IN ('PENDING', 'APPROVED')
   AND start_time < '15:00'
   AND end_time   > '13:00';

-- Q3. 관리자 통계 : 월별 시설별 예약 건수 (JOIN + GROUP BY)
EXPLAIN ANALYZE
SELECT f.facility_id, f.name, COUNT(r.reservation_id) AS cnt
  FROM FACILITY f
  LEFT JOIN RESERVATION r
         ON r.facility_id = f.facility_id
        AND r.use_date BETWEEN '2024-06-01' AND '2024-06-30'
 GROUP BY f.facility_id, f.name;

-- Q4. 관리자 예약 목록 : 상태 필터 + 최신순 페이징
EXPLAIN ANALYZE
SELECT reservation_id, use_date, status
  FROM RESERVATION
 WHERE status = 'PENDING'
 ORDER BY reservation_id DESC
 LIMIT 0, 10;

-- ---------------------------------------------------------
-- 인덱스 생성
-- ---------------------------------------------------------
-- Q1·Q2·Q3 : 시설 + 이용일 로 범위를 좁히는 쿼리 → (facility_id, use_date) 선두
--            status 까지 포함해 테이블 접근 전에 인덱스에서 거른다.
CREATE INDEX idx_resv_facility_date ON RESERVATION (facility_id, use_date, status);
-- Q4 : 상태별 목록. InnoDB 보조 인덱스는 PK 를 포함하므로 ORDER BY reservation_id 정렬이 생략된다.
CREATE INDEX idx_resv_status ON RESERVATION (status);
-- 월별 통계(시설 무관) 용
CREATE INDEX idx_resv_use_date ON RESERVATION (use_date);

ANALYZE TABLE RESERVATION;

-- ---------------------------------------------------------
-- [AFTER] 동일 쿼리 재실행 후 비교
-- ---------------------------------------------------------
SHOW INDEX FROM RESERVATION;

EXPLAIN ANALYZE
SELECT TIME_FORMAT(start_time, '%H:%i'), TIME_FORMAT(end_time, '%H:%i')
  FROM RESERVATION
 WHERE facility_id = 3
   AND use_date = '2024-06-15'
   AND status IN ('PENDING', 'APPROVED');

EXPLAIN ANALYZE
SELECT COUNT(*)
  FROM RESERVATION
 WHERE facility_id = 3
   AND use_date = '2024-06-15'
   AND status IN ('PENDING', 'APPROVED')
   AND start_time < '15:00'
   AND end_time   > '13:00';

EXPLAIN ANALYZE
SELECT f.facility_id, f.name, COUNT(r.reservation_id) AS cnt
  FROM FACILITY f
  LEFT JOIN RESERVATION r
         ON r.facility_id = f.facility_id
        AND r.use_date BETWEEN '2024-06-01' AND '2024-06-30'
 GROUP BY f.facility_id, f.name;

EXPLAIN ANALYZE
SELECT reservation_id, use_date, status
  FROM RESERVATION
 WHERE status = 'PENDING'
 ORDER BY reservation_id DESC
 LIMIT 0, 10;

-- 다시 "전" 상태로 돌리고 싶을 때
--  복합 인덱스가 생기면 FK 용 자동 인덱스(fk_resv_facility)는 사라지므로, 먼저 다시 만들어야 복합 인덱스를 지울 수 있다. (SHOW INDEX 에 이미 있으면 생략)
-- CREATE INDEX fk_resv_facility ON RESERVATION (facility_id);
-- DROP INDEX idx_resv_facility_date ON RESERVATION;
-- DROP INDEX idx_resv_status       ON RESERVATION;
-- DROP INDEX idx_resv_use_date     ON RESERVATION;
