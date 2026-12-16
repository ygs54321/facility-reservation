package egovframework.fac.admin.service.impl;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import egovframework.fac.admin.service.FacilityStatVO;
import egovframework.fac.admin.service.MonthlyStatVO;
import egovframework.fac.admin.service.StatsService;
import egovframework.fac.reservation.service.ReservationPolicy;

@Service("statsService")
public class StatsServiceImpl extends EgovAbstractServiceImpl implements StatsService {

    @Resource(name = "statsMapper")
    private StatsMapper statsMapper;

    @Override
    public List<FacilityStatVO> selectFacilityStats(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        List<FacilityStatVO> list = statsMapper.selectFacilityStats(ym.atDay(1).toString(), ym.atEndOfMonth().toString());

        double capacityHours = (double) ReservationPolicy.OPERATING_HOURS * ym.lengthOfMonth();
        for (FacilityStatVO s : list) {
            double rate = s.getApprovedHours() / capacityHours * 100;
            s.setUtilization(Math.round(rate * 10) / 10.0); // 소수 첫째 자리
        }
        return list;
    }

    @Override
    public List<MonthlyStatVO> selectMonthlyStats(int year) {
        List<MonthlyStatVO> months = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            months.add(new MonthlyStatVO(m));
        }
        for (MonthlyStatVO row : statsMapper.selectMonthlyStats(year + "-01-01", year + "-12-31")) {
            months.set(row.getMonth() - 1, row);
        }
        int max = 0;
        for (MonthlyStatVO m : months) {
            max = Math.max(max, m.getTotalCount());
        }
        for (MonthlyStatVO m : months) {
            m.setBarPercent(max == 0 ? 0 : (int) Math.round(m.getTotalCount() * 100.0 / max));
        }
        return months;
    }
}
