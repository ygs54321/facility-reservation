-- =========================================================
-- 초기 데이터
--   관리자 : admin / admin1234
--   일반   : user1 ~ user5 / user1234
-- (비밀번호는 BCrypt 해시로 저장)
-- =========================================================
USE facility_db;

-- 앱 접속용 계정 (globals.properties 와 동일하게)
CREATE USER IF NOT EXISTS 'facility'@'localhost' IDENTIFIED BY 'facility1234';
GRANT SELECT, INSERT, UPDATE, DELETE ON facility_db.* TO 'facility'@'localhost';
FLUSH PRIVILEGES;

INSERT INTO MEMBER (member_id, login_id, password, name, phone, role) VALUES
 (1, 'admin', '$2a$10$YkjAcl2rCmfswbhJAMW/IOF6EW44NJWhaIvdmr8sVTrAsp7dbpM4q', '관리자', '02-123-4567', 'ADMIN'),
 (2, 'user1', '$2a$10$WDKDQVyXzA4u/T5xc5PFAurls60UnWP2MEJPKqOhnOsN4cRzr7fVS', '김민준', '010-1111-2222', 'USER'),
 (3, 'user2', '$2a$10$WDKDQVyXzA4u/T5xc5PFAurls60UnWP2MEJPKqOhnOsN4cRzr7fVS', '이서연', '010-2222-3333', 'USER'),
 (4, 'user3', '$2a$10$WDKDQVyXzA4u/T5xc5PFAurls60UnWP2MEJPKqOhnOsN4cRzr7fVS', '박지호', '010-3333-4444', 'USER'),
 (5, 'user4', '$2a$10$WDKDQVyXzA4u/T5xc5PFAurls60UnWP2MEJPKqOhnOsN4cRzr7fVS', '최수아', '010-4444-5555', 'USER'),
 (6, 'user5', '$2a$10$WDKDQVyXzA4u/T5xc5PFAurls60UnWP2MEJPKqOhnOsN4cRzr7fVS', '정도윤', '010-5555-6666', 'USER');

INSERT INTO FACILITY (facility_id, name, location, capacity, description, use_yn) VALUES
 (1, '행복동 주민센터 대회의실', '행복동 주민센터 3층', 40,
  '빔프로젝터, 무선 마이크 2대, 화이트보드 구비.\n주민자치 회의, 동아리 모임 등에 이용할 수 있습니다.', 'Y'),
 (2, '행복동 주민센터 소회의실', '행복동 주민센터 2층', 12,
  'TV 모니터(HDMI) 구비. 소규모 회의·스터디에 적합합니다.', 'Y'),
 (3, '구민체육관 다목적 코트', '구민체육센터 1층', 100,
  '배드민턴 4면 / 농구 1면 / 배구 1면 전환 가능.\n실내화 착용 필수, 개인 장비 지참.', 'Y'),
 (4, '평생학습관 강의실 A', '평생학습관 4층', 30,
  '전자칠판, 노트북 대여 가능(사전 요청). 강좌·세미나용.', 'Y'),
 (5, '평생학습관 요리실습실', '평생학습관 지하 1층', 20,
  '조리대 5개, 오븐 2대. 사용 후 정리 정돈 및 쓰레기 분리배출 필수.', 'Y');

INSERT INTO BOARD (board_type, title, content, writer_id, view_count, created_at) VALUES
 ('NOTICE', '공공시설 온라인 예약 서비스 오픈 안내',
  '주민 여러분 안녕하세요.\n이제 주민센터·체육관·평생학습관 시설을 온라인으로 예약하실 수 있습니다.\n신청 후 관리자 승인이 완료되면 예약이 확정됩니다.', 1, 52, NOW() - INTERVAL 10 DAY),
 ('NOTICE', '예약 이용 수칙 안내',
  '1. 예약은 1시간 단위, 1회 최대 4시간까지 신청할 수 있습니다.\n2. 이용 시작 전까지 마이페이지에서 직접 취소할 수 있습니다.\n3. 무단 불참이 반복되면 이용이 제한될 수 있습니다.', 1, 31, NOW() - INTERVAL 7 DAY),
 ('NOTICE', '구민체육관 바닥 보수 공사에 따른 이용 제한',
  '구민체육관 다목적 코트 바닥 보수 공사로 공사 기간 중 예약이 반려될 수 있습니다. 양해 부탁드립니다.', 1, 18, NOW() - INTERVAL 2 DAY),
 ('QNA', '회의실에 노트북도 대여되나요?',
  '대회의실 예약했는데 노트북 대여도 가능한지 궁금합니다.', 2, 9, NOW() - INTERVAL 5 DAY),
 ('QNA', '단체 예약 시 4시간 넘게 쓸 수 있나요?',
  '동아리 행사로 하루 종일 쓰고 싶은데 방법이 있을까요?', 3, 6, NOW() - INTERVAL 1 DAY);

-- 화면 확인용 예약 (오늘 기준 며칠 뒤)
INSERT INTO RESERVATION (facility_id, member_id, use_date, start_time, end_time, purpose, status, reject_reason, created_at, approved_at) VALUES
 (1, 2, CURDATE() + INTERVAL 1 DAY, '10:00', '12:00', '주민자치위원회 정기회의', 'APPROVED', NULL, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 1 DAY),
 (1, 3, CURDATE() + INTERVAL 1 DAY, '14:00', '16:00', '독서 동아리 모임', 'PENDING', NULL, NOW() - INTERVAL 1 DAY, NULL),
 (3, 4, CURDATE() + INTERVAL 2 DAY, '19:00', '21:00', '배드민턴 동호회 정기 운동', 'PENDING', NULL, NOW(), NULL),
 (4, 2, CURDATE() + INTERVAL 3 DAY, '13:00', '15:00', '스마트폰 활용 교육', 'REJECTED', '해당 일자 강의실 정기 점검', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY),
 (2, 5, CURDATE() + INTERVAL 4 DAY, '09:00', '10:00', '스터디 모임', 'CANCELED', NULL, NOW() - INTERVAL 2 DAY, NULL);
