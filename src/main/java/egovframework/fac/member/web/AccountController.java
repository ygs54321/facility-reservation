package egovframework.fac.member.web;

import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.LoginUser;
import egovframework.fac.member.service.EmailPurpose;
import egovframework.fac.member.service.EmailVerificationService;
import egovframework.fac.member.service.MemberService;
import egovframework.fac.member.service.MemberVO;

/** 아이디 찾기, 비밀번호 찾기(재설정), 내 정보, 회원 탈퇴 */
@Controller
public class AccountController {

    /** 비밀번호를 다시 정할 수 있는 회원 번호와 만료 시각 (이메일 인증을 마친 세션에만 있다) */
    private static final String RESET_MEMBER_ID = "resetMemberId";
    private static final String RESET_EXPIRES_AT = "resetExpiresAt";
    private static final long RESET_VALID_MS = 10 * 60 * 1000L;

    @Resource(name = "memberService")
    private MemberService memberService;

    @Resource(name = "emailVerificationService")
    private EmailVerificationService emailVerificationService;

    /* ---------- 아이디 찾기 ---------- */

    @GetMapping("/member/findId.do")
    public String findIdForm() {
        return "member/findId";
    }

    @PostMapping("/member/findId/send.do")
    @ResponseBody
    public Map<String, Object> sendFindIdCode(@RequestParam String email, HttpServletRequest request) {
        return EmailCodeResponse.send(emailVerificationService, EmailPurpose.FIND_ID, email, null, request);
    }

    @PostMapping("/member/findId/verify.do")
    @ResponseBody
    public Map<String, Object> verifyFindIdCode(@RequestParam String email, @RequestParam String code) {
        try {
            MemberVO member = memberService.selectMemberByEmail(
                    emailVerificationService.verify(EmailPurpose.FIND_ID, email, code));
            Map<String, Object> result = EmailCodeResponse.of(true, "이메일 인증이 완료되었습니다.");
            result.put("loginId", member.getLoginId());
            result.put("createdAt", member.getCreatedAt());
            return result;
        } catch (BizException e) {
            return EmailCodeResponse.of(false, e.getMessage());
        }
    }

    /* ---------- 비밀번호 찾기 : 이메일 인증 → 새 비밀번호 ---------- */

    @GetMapping("/member/findPassword.do")
    public String findPasswordForm(@RequestParam(defaultValue = "false") boolean restart, HttpSession session, Model model) {
        if (restart) {
            clearReset(session);
        }
        model.addAttribute("resetReady", resetMemberId(session) != null);
        return "member/findPassword";
    }

    @PostMapping("/member/findPassword/send.do")
    @ResponseBody
    public Map<String, Object> sendResetCode(@RequestParam String loginId, @RequestParam String email,
                                             HttpServletRequest request) {
        return EmailCodeResponse.send(emailVerificationService, EmailPurpose.RESET_PW, email, loginId, request);
    }

    @PostMapping("/member/findPassword/verify.do")
    @ResponseBody
    public Map<String, Object> verifyResetCode(@RequestParam String loginId, @RequestParam String email,
                                               @RequestParam String code, HttpSession session) {
        try {
            MemberVO member = memberService.selectMemberByEmail(
                    emailVerificationService.verify(EmailPurpose.RESET_PW, email, code));
            if (!member.getLoginId().equals(loginId.trim())) { // 번호를 받은 뒤 아이디 칸을 바꾼 경우
                return EmailCodeResponse.of(false, "아이디와 이메일이 일치하지 않습니다. 인증번호를 다시 받아 주세요.");
            }
            session.setAttribute(RESET_MEMBER_ID, member.getMemberId());
            session.setAttribute(RESET_EXPIRES_AT, System.currentTimeMillis() + RESET_VALID_MS);
            return EmailCodeResponse.of(true, "이메일 인증이 완료되었습니다.");
        } catch (BizException e) {
            return EmailCodeResponse.of(false, e.getMessage());
        }
    }

    @PostMapping("/member/resetPassword.do")
    public String resetPassword(@RequestParam String password, @RequestParam String passwordConfirm,
                                HttpSession session, Model model, RedirectAttributes ra) {
        Long memberId = resetMemberId(session);
        if (memberId == null) {
            ra.addFlashAttribute("errorMessage", "인증 시간이 지났습니다. 이메일 인증을 다시 해 주세요.");
            return "redirect:/member/findPassword.do";
        }
        try {
            memberService.resetPassword(memberId, password, passwordConfirm);
        } catch (BizException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("resetReady", true);
            return "member/findPassword";
        }
        clearReset(session);
        ra.addFlashAttribute("msg", "비밀번호를 변경했습니다. 새 비밀번호로 로그인해 주세요.");
        return "redirect:/member/login.do";
    }

    private static Long resetMemberId(HttpSession session) {
        Long expiresAt = (Long) session.getAttribute(RESET_EXPIRES_AT);
        if (expiresAt == null || expiresAt < System.currentTimeMillis()) {
            clearReset(session);
            return null;
        }
        return (Long) session.getAttribute(RESET_MEMBER_ID);
    }

    private static void clearReset(HttpSession session) {
        session.removeAttribute(RESET_MEMBER_ID);
        session.removeAttribute(RESET_EXPIRES_AT);
    }

    /* ---------- 내 정보 / 회원 탈퇴 (로그인 필요 : LoginInterceptor) ---------- */

    @GetMapping("/mypage/info.do")
    public String info(@SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, Model model) {
        model.addAttribute("member", memberService.selectMember(user.getMemberId()));
        return "mypage/info";
    }

    @GetMapping("/mypage/withdraw.do")
    public String withdrawForm(@SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, Model model) {
        model.addAttribute("upcomingCount", memberService.countUpcomingReservations(user.getMemberId()));
        return "mypage/withdraw";
    }

    @PostMapping("/mypage/withdraw.do")
    public String withdraw(@RequestParam String password, @RequestParam(defaultValue = "false") boolean agree,
                           @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user,
                           HttpSession session, RedirectAttributes ra) {
        try {
            if (!agree) {
                throw new BizException("탈퇴 안내를 확인하고 동의해 주세요.");
            }
            memberService.withdraw(user.getMemberId(), password);
        } catch (BizException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/mypage/withdraw.do";
        }
        session.invalidate();
        ra.addFlashAttribute("msg", "회원 탈퇴가 완료되었습니다. 이용해 주셔서 감사합니다.");
        return "redirect:/main.do";
    }
}
