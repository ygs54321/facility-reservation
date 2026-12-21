-- =========================================================
-- 공공시설 예약·신청 관리 시스템 : 스키마 (MySQL 8.x)
-- =========================================================
CREATE DATABASE IF NOT EXISTS facility_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE facility_db;

DROP TABLE IF EXISTS ATTACH_FILE;
DROP TABLE IF EXISTS BOARD;
DROP TABLE IF EXISTS RESERVATION;
DROP TABLE IF EXISTS FACILITY;
DROP TABLE IF EXISTS EMAIL_VERIFICATION;
DROP TABLE IF EXISTS MEMBER;

CREATE TABLE MEMBER (
    member_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '회원 번호',
    login_id    VARCHAR(30)  NOT NULL                COMMENT '로그인 아이디',
    password    VARCHAR(100) NOT NULL                COMMENT 'BCrypt 해시',
    name        VARCHAR(30)  NOT NULL                COMMENT '이름',
    phone       VARCHAR(20)                          COMMENT '연락처',
    email       VARCHAR(100)                         COMMENT '인증된 이메일 (소문자, 초기 데이터는 NULL)',
    role        VARCHAR(10)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    agreed_at       DATETIME                         COMMENT '필수 약관(만 14세 이상·이용약관·개인정보) 동의 일시',
    phone_agreed_at DATETIME                         COMMENT '휴대폰 번호 수집(선택) 동의 일시',
    auth_version    INT          NOT NULL DEFAULT 0  COMMENT '비밀번호 변경·탈퇴 때 1 증가 (예전 로그인 차단)',
    withdrawn_at    DATETIME                         COMMENT '탈퇴 일시 (개인정보는 삭제하고 행만 남김)',
    PRIMARY KEY (member_id),
    UNIQUE KEY uk_member_login_id (login_id),
    UNIQUE KEY uk_member_email (email)
) ENGINE=InnoDB COMMENT='회원';

CREATE TABLE EMAIL_VERIFICATION (
    verification_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT '발송 번호',
    purpose         VARCHAR(10)  NOT NULL DEFAULT 'JOIN' COMMENT '용도 JOIN/FIND_ID/RESET_PW',
    email           VARCHAR(100) NOT NULL                COMMENT '받는 이메일 (소문자)',
    code_hash       VARCHAR(100) NOT NULL                COMMENT '인증번호 BCrypt 해시',
    request_ip      VARCHAR(45)  NOT NULL                COMMENT '요청 IP (발송 횟수 제한용)',
    attempt_count   INT          NOT NULL DEFAULT 0      COMMENT '입력 횟수',
    created_at      DATETIME     NOT NULL                COMMENT '발송 일시',
    expires_at      DATETIME     NOT NULL                COMMENT '만료 일시',
    verified_at     DATETIME                             COMMENT '인증 완료 일시',
    PRIMARY KEY (verification_id),
    KEY idx_email_verification_email (email, created_at),
    KEY idx_email_verification_ip (request_ip, created_at)
) ENGINE=InnoDB COMMENT='이메일 인증번호 (24시간 보관)';

CREATE TABLE FACILITY (
    facility_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT '시설 번호',
    name        VARCHAR(100) NOT NULL                COMMENT '시설명',
    district    VARCHAR(10)  NOT NULL                COMMENT '구 (예: 서구)',
    dong        VARCHAR(20)  NOT NULL                COMMENT '행정동 (예: 풍암동)',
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
