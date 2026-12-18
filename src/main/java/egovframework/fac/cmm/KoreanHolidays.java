package egovframework.fac.cmm;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 달력 표시용 공휴일.
 *  - 양력 고정 공휴일은 매년 자동 적용
 *  - 음력 공휴일(설날·부처님오신날·추석)과 선거일은 연도별로 등록
 *  - 대체공휴일은 아직 반영하지 않음 (실서비스라면 공공데이터포털 특일 정보 API 연동 권장)
 */
public final class KoreanHolidays {

    private static final Map<String, String> FIXED = new HashMap<>();
    private static final Map<String, String> BY_DATE = new HashMap<>();

    static {
        FIXED.put("01-01", "신정");
        FIXED.put("03-01", "삼일절");
        FIXED.put("05-05", "어린이날");
        FIXED.put("06-06", "현충일");
        FIXED.put("08-15", "광복절");
        FIXED.put("10-03", "개천절");
        FIXED.put("10-09", "한글날");
        FIXED.put("12-25", "성탄절");

        // 2026
        BY_DATE.put("2026-02-16", "설날 연휴");
        BY_DATE.put("2026-02-17", "설날");
        BY_DATE.put("2026-02-18", "설날 연휴");
        BY_DATE.put("2026-05-24", "부처님오신날");
        BY_DATE.put("2026-06-03", "지방선거");
        BY_DATE.put("2026-09-24", "추석 연휴");
        BY_DATE.put("2026-09-25", "추석");
        BY_DATE.put("2026-09-26", "추석 연휴");
        // 2027
        BY_DATE.put("2027-02-06", "설날 연휴");
        BY_DATE.put("2027-02-07", "설날");
        BY_DATE.put("2027-02-08", "설날 연휴");
        BY_DATE.put("2027-05-13", "부처님오신날");
        BY_DATE.put("2027-09-14", "추석 연휴");
        BY_DATE.put("2027-09-15", "추석");
        BY_DATE.put("2027-09-16", "추석 연휴");
    }

    private KoreanHolidays() {
    }

    /** 공휴일 이름, 아니면 null */
    public static String nameOf(LocalDate date) {
        String name = BY_DATE.get(date.toString());
        return name != null ? name : FIXED.get(date.toString().substring(5));
    }
}
