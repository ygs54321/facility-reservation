package egovframework.fac.member.web;

import java.util.Collections;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.LoginUser;
import egovframework.fac.member.service.EmailPurpose;
import egovframework.fac.member.service.EmailVerificationService;
import egovframework.fac.member.service.MemberService;
import egovframework.fac.member.service.MemberVO;

@Controller
public class MemberController {

    /** 이 세션에서 인증을 마친 이메일 (다른 사람이 인증한 이메일로는 가입할 수 없게 세션에 둔다) */
    private static final String VERIFIED_EMAIL = "verifiedEmail";
    /** 1단계 동의 결과. 필수 약관에 모두 동의해야 생기고, 값은 휴대폰 번호 수집(선택) 동의 여부 */
    private static final String JOIN_AGREED_PHONE = "joinAgreedPhone";

    @Resource(name = "memberService")
    private MemberService memberService;

    @Resource(name = "emailVerificationService")
    private EmailVerificationService emailVerificationService;

    /* ---------- 회원가입 : 1 약관 동의 → 2 정보 입력 → 3 가입 완료 ---------- */

    /** 1단계 화면 */
    @GetMapping("/member/join.do")
    public String joinAgreeForm(HttpSession session, Model model) {
        Boolean agreedPhone = (Boolean) session.getAttribute(JOIN_AGREED_PHONE);
        model.addAttribute("agreed", agreedPhone != null);
        model.addAttribute("agreedPhone", agreedPhone);
        return "member/joinAgree";
    }

    @PostMapping("/member/joinAgree.do")
    public String joinAgree(@RequestParam(defaultValue = "false") boolean agreeAge,
                            @RequestParam(defaultValue = "false") boolean agreeTerms,
                            @RequestParam(defaultValue = "false") boolean agreePrivacy,
                            @RequestParam(defaultValue = "false") boolean agreePhone,
                            HttpSession session, RedirectAttributes ra) {
        if (!agreeAge || !agreeTerms || !agreePrivacy) {
            session.removeAttribute(JOIN_AGREED_PHONE);
            ra.addFlashAttribute("errorMessage", "필수 약관에 모두 동의해야 가입할 수 있습니다.");
            return "redirect:/member/join.do";
        }
        session.setAttribute(JOIN_AGREED_PHONE, agreePhone);
        return "redirect:/member/joinForm.do";
    }

    /** 2단계 화면. 약관 동의를 건너뛰면 1단계로 보낸다 */
    @GetMapping("/member/joinForm.do")
    public String joinForm(@ModelAttribute("member") MemberVO member, HttpSession session,
                           Model model, RedirectAttributes ra) {
        Boolean agreedPhone = (Boolean) session.getAttribute(JOIN_AGREED_PHONE);
        if (agreedPhone == null) {
            return backToAgree(ra);
        }
        model.addAttribute("agreedPhone", agreedPhone);
        return "member/join";
    }

    @PostMapping("/member/join.do")
    public String join(@ModelAttribute("member") MemberVO member, HttpSession session,
                       Model model, RedirectAttributes ra) {
        Boolean agreedPhone = (Boolean) session.getAttribute(JOIN_AGREED_PHONE);
        if (agreedPhone == null) {
            return backToAgree(ra);
        }
        // 동의 여부는 요청 값이 아니라 1단계에서 세션에 남긴 결과를 쓴다
        member.setAgreeAge(true);
        member.setAgreeTerms(true);
        member.setAgreePrivacy(true);
        member.setAgreePhone(agreedPhone);
        try {
            memberService.join(member, (String) session.getAttribute(VERIFIED_EMAIL));
        } catch (BizException e) {
            member.setPassword(null);
            member.setPasswordConfirm(null);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("agreedPhone", agreedPhone);
            return "member/join";
        }
        session.removeAttribute(VERIFIED_EMAIL);
        session.removeAttribute(JOIN_AGREED_PHONE);
        ra.addFlashAttribute("joinedLoginId", member.getLoginId());
        ra.addFlashAttribute("joinedName", member.getName());
        return "redirect:/member/joinDone.do";
    }

    /** 3단계 화면. 가입 직후에만 볼 수 있다 (새로고침하면 로그인 화면으로) */
    @GetMapping("/member/joinDone.do")
    public String joinDone(Model model) {
        return model.containsAttribute("joinedLoginId") ? "member/joinDone" : "redirect:/member/login.do";
    }

    private static String backToAgree(RedirectAttributes ra) {
        ra.addFlashAttribute("errorMessage", "약관 동의를 먼저 진행해 주세요.");
        return "redirect:/member/join.do";
    }

    /** 아이디 중복 확인 (AJAX) */
    @GetMapping("/member/checkId.do")
    @ResponseBody
    public Map<String, Boolean> checkId(@RequestParam String loginId) {
        return Collections.singletonMap("available", memberService.isLoginIdAvailable(loginId));
    }

    /** 이메일 인증번호 발송 (AJAX) */
    @PostMapping("/member/email/send.do")
    @ResponseBody
    public Map<String, Object> sendEmailCode(@RequestParam String email, HttpServletRequest request) {
        return EmailCodeResponse.send(emailVerificationService, EmailPurpose.JOIN, email, null, request);
    }

    /** 이메일 인증번호 확인 (AJAX) */
    @PostMapping("/member/email/verify.do")
    @ResponseBody
    public Map<String, Object> verifyEmailCode(@RequestParam String email, @RequestParam String code, HttpSession session) {
        try {
            session.setAttribute(VERIFIED_EMAIL, emailVerificationService.verify(EmailPurpose.JOIN, email, code));
        } catch (BizException e) {
            return EmailCodeResponse.of(false, e.getMessage());
        }
        return EmailCodeResponse.of(true, "이메일 인증이 완료되었습니다.");
    }

    @GetMapping("/member/login.do")
    public String loginForm(@RequestParam(required = false) String redirect, Model model) {
        model.addAttribute("redirect", redirect);
        return "member/login";
    }

    @PostMapping("/member/login.do")
    public String login(@RequestParam String loginId, @RequestParam String password,
                        @RequestParam(required = false) String redirect,
                        HttpServletRequest request, Model model) {
        LoginUser user;
        try {
            user = memberService.login(loginId, password);
        } catch (BizException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("loginId", loginId);
            model.addAttribute("redirect", redirect);
            return "member/login";
        }
        // 세션 고정 공격 방지 : 로그인 시 세션을 새로 발급
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute(LoginUser.SESSION_KEY, user);

        // 외부 사이트로 보내는 Open Redirect 방지 : 내부 경로만 허용
        if (redirect != null && redirect.startsWith("/") && !redirect.startsWith("//") && !redirect.contains("\\")) {
            return "redirect:" + redirect;
        }
        return user.isAdmin() ? "redirect:/admin/reservation/list.do" : "redirect:/main.do";
    }

    @GetMapping("/member/logout.do")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/main.do";
    }
}
