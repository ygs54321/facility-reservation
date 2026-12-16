package egovframework.fac.reservation.service;

/** 예약 운영 규칙 */
public final class ReservationPolicy {

    /** 운영 시작 시각 (09:00) */
    public static final int OPEN_HOUR = 9;
    /** 운영 종료 시각 (22:00) */
    public static final int CLOSE_HOUR = 22;
    /** 1회 최대 이용 시간 */
    public static final int MAX_HOURS = 4;
    /** 며칠 뒤까지 신청 가능한지 */
    public static final int MAX_DAYS_AHEAD = 60;

    /** 하루 운영 시간 (이용률 계산용) */
    public static final int OPERATING_HOURS = CLOSE_HOUR - OPEN_HOUR;

    private ReservationPolicy() {
    }
}
