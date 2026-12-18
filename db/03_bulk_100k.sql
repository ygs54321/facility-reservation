-- =========================================================
-- 성능 테스트용 예약 데이터 10만 건 생성 (MySQL 8.x 재귀 CTE)
--  - 시설 5개 x 하루 13개 시간대(09~22시) 를 순서대로 채워서
--    "같은 시설·같은 시간 중복 예약"이 생기지 않도록 만든다.
--  - 2022-01-01 부터 약 1,539일치 (2026-03 경까지) → 실제 신규 예약과 겹치지 않음
--  - 상태 : 승인 70% / 반려 10% / 취소 20% (지난 예약이라 대기 상태는 없음)
-- 실행 전: 01_schema.sql, 02_data.sql 실행
-- =========================================================
USE facility_db;

SET SESSION cte_max_recursion_depth = 100001;

INSERT INTO RESERVATION
    (facility_id, member_id, use_date, start_time, end_time, purpose, status, reject_reason, created_at, approved_at)
WITH RECURSIVE seq (n) AS (
    SELECT 0
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 99999
)
SELECT
    (n % 5) + 1                                                      AS facility_id,
    (n % 5) + 2                                                      AS member_id,   -- 일반회원 2~6번
    DATE_ADD('2022-01-01', INTERVAL FLOOR(n / 65) DAY)               AS use_date,
    MAKETIME(9 + FLOOR(n / 5) % 13, 0, 0)                            AS start_time,
    MAKETIME(10 + FLOOR(n / 5) % 13, 0, 0)                           AS end_time,
    CONCAT('대량 테스트 예약 #', n)                                   AS purpose,
    CASE
        WHEN n % 10 < 7 THEN 'APPROVED'
        WHEN n % 10 = 7 THEN 'REJECTED'
        ELSE 'CANCELED'   -- 모두 지난 날짜이므로 '대기(PENDING)'는 만들지 않는다
    END                                                              AS status,
    CASE WHEN n % 10 = 7 THEN '테스트 반려' END                       AS reject_reason,
    DATE_SUB(DATE_ADD('2022-01-01', INTERVAL FLOOR(n / 65) DAY), INTERVAL 3 DAY) AS created_at,
    CASE WHEN n % 10 IN (0,1,2,3,4,5,6,7)
         THEN DATE_SUB(DATE_ADD('2022-01-01', INTERVAL FLOOR(n / 65) DAY), INTERVAL 2 DAY)
    END                                                              AS approved_at
FROM seq;

ANALYZE TABLE RESERVATION;
SELECT COUNT(*) AS total_reservations FROM RESERVATION;
