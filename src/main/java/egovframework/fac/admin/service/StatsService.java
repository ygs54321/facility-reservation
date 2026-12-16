package egovframework.fac.admin.service;

import java.util.List;

public interface StatsService {

    /** 시설별 예약 건수·이용률 (해당 연·월) */
    List<FacilityStatVO> selectFacilityStats(int year, int month);

    /** 1~12월 예약 건수 (비어 있는 달은 0 으로 채움) */
    List<MonthlyStatVO> selectMonthlyStats(int year);
}
