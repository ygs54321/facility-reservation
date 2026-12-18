-- =========================================================
-- 공공시설 예약·신청 관리 시스템 : 스키마 (MySQL 8.x)
-- =========================================================
CREATE DATABASE IF NOT EXISTS facility_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE facility_db;

DROP TABLE IF EXISTS ATTACH_FILE;
DROP TABLE IF EXISTS BOARD;
DROP TABLE IF EXISTS RESERVATION;
DROP TABLE IF EXISTS FACILITY;
DROP TABLE IF EXISTS MEMBER;

CREATE TABLE MEMBER (
    member_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '회원 번호',
    login_id    VARCHAR(30)  NOT NULL                COMMENT '로그인 아이디',
    password    VARCHAR(100) NOT NULL                COMMENT 'BCrypt 해시',
    name        VARCHAR(30)  NOT NULL                COMMENT '이름',
    phone       VARCHAR(20)                          COMMENT '연락처',
    role        VARCHAR(10)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (member_id),
    UNIQUE KEY uk_member_login_id (login_id)
) ENGINE=InnoDB COMMENT='회원';

CREATE TABLE FACILITY (
    facility_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT '시설 번호',
    name        VARCHAR(100) NOT NULL                COMMENT '시설명',
    location    VARCHAR(200) NOT NULL                COMMENT '위치',
    capacity    INT          NOT NULL                COMMENT '수용 인원',
    description TEXT                                 COMMENT '설명',
    image_path  VARCHAR(200)                         COMMENT '저장된 이미지 파일명',
    use_yn      CHAR(1)      NOT NULL DEFAULT 'Y'    COMMENT '사용 여부',
    PRIMARY KEY (facility_id)
) ENGINE=InnoDB COMMENT='시설';

CREATE TABLE RESERVATION (
    reservation_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT '예약 번호',
    facility_id    BIGINT       NOT NULL                COMMENT '시설 번호',
    member_id      BIGINT       NOT NULL                COMMENT '신청자',
    use_date       DATE         NOT NULL                COMMENT '이용일',
    start_time     TIME         NOT NULL                COMMENT '시작 시각',
    end_time       TIME         NOT NULL                COMMENT '종료 시각',
    purpose        VARCHAR(200) NOT NULL                COMMENT '사용 목적',
    head_count     INT                                  COMMENT '이용 인원',
    group_name     VARCHAR(100)                         COMMENT '단체명(개인은 NULL)',
    contact_phone  VARCHAR(20)                          COMMENT '신청 연락처',
    agreed_at      DATETIME                             COMMENT '이용수칙·개인정보 동의 일시',
    status         VARCHAR(10)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/CANCELED',
    reject_reason  VARCHAR(200)                         COMMENT '반려 사유',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '신청 일시',
    approved_at    DATETIME                             COMMENT '승인/반려 처리 일시',
    PRIMARY KEY (reservation_id),
    CONSTRAINT fk_resv_facility FOREIGN KEY (facility_id) REFERENCES FACILITY (facility_id),
    CONSTRAINT fk_resv_member   FOREIGN KEY (member_id)   REFERENCES MEMBER (member_id),
    CONSTRAINT ck_resv_time     CHECK (start_time < end_time)
) ENGINE=InnoDB COMMENT='예약';
-- ※ 조회용 복합 인덱스(idx_resv_facility_date 등)는 04_index_test.sql 에서
--    "인덱스 전/후 비교" 후 생성합니다. 운영 반영 시에는 여기 함께 두면 됩니다.

CREATE TABLE BOARD (
    board_id    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '게시글 번호',
    board_type  VARCHAR(10)  NOT NULL                COMMENT 'NOTICE / QNA',
    title       VARCHAR(200) NOT NULL                COMMENT '제목',
    content     TEXT         NOT NULL                COMMENT '내용',
    writer_id   BIGINT       NOT NULL                COMMENT '작성자(member_id)',
    view_count  INT          NOT NULL DEFAULT 0      COMMENT '조회수',
    pinned_yn   CHAR(1)      NOT NULL DEFAULT 'N'    COMMENT '상단 고정(주요 공지) Y/N',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (board_id),
    KEY idx_board_type_id (board_type, board_id),
    CONSTRAINT fk_board_writer FOREIGN KEY (writer_id) REFERENCES MEMBER (member_id)
) ENGINE=InnoDB COMMENT='게시판(공지/문의)';

CREATE TABLE ATTACH_FILE (
    file_id       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '파일 번호',
    board_id      BIGINT       NOT NULL                COMMENT '게시글 번호',
    original_name VARCHAR(255) NOT NULL                COMMENT '원본 파일명',
    saved_name    VARCHAR(100) NOT NULL                COMMENT '서버 저장 파일명(UUID)',
    file_size     BIGINT       NOT NULL                COMMENT '파일 크기(byte)',
    PRIMARY KEY (file_id),
    CONSTRAINT fk_file_board FOREIGN KEY (board_id) REFERENCES BOARD (board_id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='첨부파일';
