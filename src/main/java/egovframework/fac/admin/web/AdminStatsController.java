package egovframework.fac.admin.web;

import java.time.LocalDate;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.fac.admin.service.FacilityStatVO;
import egovframework.fac.admin.service.StatsService;

/** 관리자 : 시설별·월별 예약 통계 */
@Controller
public class AdminStatsController {

    @Resource(name = "statsService")
    private StatsService statsService;

    @GetMapping("/admin/stats.do")
    public String stats(@RequestParam(required = false) Integer year,
                        @RequestParam(required = false) Integer month, Model model) {
        LocalDate today = LocalDate.now();
        int y = (year == null || year < 2000 || year > 2100) ? today.getYear() : year;
        int m = (month == null || month < 1 || month > 12) ? today.getMonthValue() : month;

        List<FacilityStatVO> facilityStats = statsService.selectFacilityStats(y, m);
        int total = 0;
        int approved = 0;
        for (FacilityStatVO s : facilityStats) {
            total += s.getTotalCount();
            approved += s.getApprovedCount();
        }

        model.addAttribute("year", y);
        model.addAttribute("month", m);
        model.addAttribute("facilityStats", facilityStats);
        model.addAttribute("monthlyStats", statsService.selectMonthlyStats(y));
        model.addAttribute("monthTotal", total);
        model.addAttribute("monthApproved", approved);
        model.addAttribute("thisYear", today.getYear());
        return "admin/stats";
    }
}
