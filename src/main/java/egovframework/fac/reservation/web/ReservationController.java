package egovframework.fac.reservation.web;

import java.time.LocalDate;

import javax.annotation.Resource;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.LoginUser;
import egovframework.fac.facility.service.FacilityService;
import egovframework.fac.facility.service.FacilityVO;
import egovframework.fac.member.service.MemberService;
import egovframework.fac.reservation.service.ReservationPolicy;
import egovframework.fac.reservation.service.ReservationSearchVO;
import egovframework.fac.reservation.service.ReservationService;
import egovframework.fac.reservation.service.ReservationStatus;
import egovframework.fac.reservation.service.ReservationVO;

/** 사용자 : 예약 신청 / 내 예약 (LoginInterceptor 적용 구간) */
@Controller
public class ReservationController {

    @Resource(name = "reservationService")
    private ReservationService reservationService;

    @Resource(name = "facilityService")
    private FacilityService facilityService;

    @Resource(name = "memberService")
    private MemberService memberService;

    @GetMapping("/reservation/form.do")
    public String form(@RequestParam Long facilityId,
                       @RequestParam(required = false) String useDate,
                       @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, Model model) {
        FacilityVO facility = facilityService.selectFacility(facilityId);
        if (!facility.isActive()) {
            throw new BizException("현재 예약을 받지 않는 시설입니다.");
        }
        LocalDate today = LocalDate.now();
        model.addAttribute("facility", facility);
        model.addAttribute("useDate", useDate != null ? useDate : today.toString());
        model.addAttribute("minDate", today.toString());
        model.addAttribute("maxDate", today.plusDays(ReservationPolicy.MAX_DAYS_AHEAD).toString());
        model.addAttribute("maxHours", ReservationPolicy.MAX_HOURS);
        // 오류로 되돌아온 경우엔 입력값(flash)을 그대로 두고, 처음이면 회원 연락처로 채운다
        if (!model.containsAttribute("contactPhone")) {
            model.addAttribute("contactPhone", memberService.selectPhone(user.getMemberId()));
        }
        return "reservation/form";
    }

    @PostMapping("/reservation/apply.do")
    public String apply(@ModelAttribute ReservationVO reservation,
                        @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, RedirectAttributes ra) {
        reservation.setMemberId(user.getMemberId()); // 신청자는 항상 세션 기준 (파라미터 조작 방지)
        try {
            reservationService.applyReservation(reservation);
        } catch (BizException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            ra.addFlashAttribute("purpose", reservation.getPurpose());
            ra.addFlashAttribute("headCount", reservation.getHeadCount());
            ra.addFlashAttribute("groupName", reservation.getGroupName());
            ra.addFlashAttribute("contactPhone", reservation.getContactPhone());
            ra.addAttribute("facilityId", reservation.getFacilityId());
            ra.addAttribute("useDate", reservation.getUseDate());
            return "redirect:/reservation/form.do";
        }
        ra.addFlashAttribute("msg", "예약 신청이 접수되었습니다. 관리자 승인 후 확정됩니다.");
        return "redirect:/mypage/reservations.do";
    }

    @GetMapping("/mypage/reservations.do")
    public String myReservations(@ModelAttribute("searchVO") ReservationSearchVO searchVO,
                                 @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, Model model) {
        searchVO.setMemberId(user.getMemberId());
        searchVO.setSearchKeyword(null); // 내 예약에서는 신청자 검색 불필요
        searchVO.setFacilityId(null);

        PaginationInfo paginationInfo = searchVO.buildPagination(reservationService.selectReservationCount(searchVO));
        model.addAttribute("reservationList", reservationService.selectReservationList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        model.addAttribute("statusList", ReservationStatus.values());
        return "mypage/reservations";
    }

    @PostMapping("/mypage/cancel.do")
    public String cancel(@RequestParam Long reservationId,
                         @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, RedirectAttributes ra) {
        try {
            reservationService.cancelReservation(reservationId, user.getMemberId());
            ra.addFlashAttribute("msg", "예약을 취소했습니다.");
        } catch (BizException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/mypage/reservations.do";
    }
}
