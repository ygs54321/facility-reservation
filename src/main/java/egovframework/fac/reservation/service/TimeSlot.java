package egovframework.fac.reservation.service;

import java.io.Serializable;

/** REST API 로 내려주는 1시간 단위 시간대 */
public class TimeSlot implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String start;
    private final String end;
    private final boolean available;
    /** 불가 사유 : RESERVED(예약됨) / PAST(지난 시간) / null */
    private final String reason;

    public TimeSlot(String start, String end, boolean available, String reason) {
        this.start = start;
        this.end = end;
        this.available = available;
        this.reason = reason;
    }

    public String getStart() { return start; }
    public String getEnd() { return end; }
    public boolean isAvailable() { return available; }
    public String getReason() { return reason; }
}
