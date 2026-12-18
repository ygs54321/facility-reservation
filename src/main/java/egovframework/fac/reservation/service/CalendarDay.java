package egovframework.fac.reservation.service;

import java.io.Serializable;

/** 시설 예약 달력의 하루 (REST API 로 내려줌) */
public class CalendarDay implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 지난 날짜 (오늘이라도 남은 시간대가 모두 지났으면 PAST) */
    public static final String PAST = "PAST";
    /** 아직 신청 기간이 아님 (오늘 + MAX_DAYS_AHEAD 이후) */
    public static final String NOT_OPEN = "NOT_OPEN";
    /** 빈 시간이 있고 승인 대기 예약 없음 */
    public static final String AVAILABLE = "AVAILABLE";
    /** 빈 시간이 있지만 승인 대기 중인 신청이 있음 */
    public static final String PENDING = "PENDING";
    /** 빈 시간 없음 */
    public static final String FULL = "FULL";

    private final String date;
    private final int day;
    /** 1=월 ... 7=일 */
    private final int dayOfWeek;
    private final String holiday;
    private final String status;
    /** 신청 가능한 시간 수 */
    private final int free;
    /** 하루 전체 시간 수 */
    private final int total;
    /** 승인 대기 건수 */
    private final int pending;

    public CalendarDay(String date, int day, int dayOfWeek, String holiday,
                       String status, int free, int total, int pending) {
        this.date = date;
        this.day = day;
        this.dayOfWeek = dayOfWeek;
        this.holiday = holiday;
        this.status = status;
        this.free = free;
        this.total = total;
        this.pending = pending;
    }

    public String getDate() { return date; }
    public int getDay() { return day; }
    public int getDayOfWeek() { return dayOfWeek; }
    public String getHoliday() { return holiday; }
    public String getStatus() { return status; }
    public int getFree() { return free; }
    public int getTotal() { return total; }
    public int getPending() { return pending; }
}
