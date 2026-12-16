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
import egovframework.fac.member.service.MemberService;
import egovframework.fac.member.service.MemberVO;

@Controller
public class MemberController {

    @Resource(name = "memberService")
    private MemberService memberService;

    @GetMapping("/member/join.do")
    public String joinForm(@ModelAttribute("member") MemberVO member) {
        return "member/join";
    }

    @PostMapping("/member/join.do")
    public String join(@ModelAttribute("member") MemberVO member, Model model, RedirectAttributes ra) {
        try {
            memberService.join(member);
        } catch (BizException e) {
            member.setPassword(null);
            member.setPasswordConfirm(null);
            model.addAttribute("errorMessage", e.getMessage());
            return "member/join";
        }
        ra.addFlashAttribute("msg", "회원가입이 완료되었습니다. 로그인해 주세요.");
        return "redirect:/member/login.do";
    }

    /** 아이디 중복 확인 (AJAX) */
    @GetMapping("/member/checkId.do")
    @ResponseBody
    public Map<String, Boolean> checkId(@RequestParam String loginId) {
        return Collections.singletonMap("available", memberService.isLoginIdAvailable(loginId));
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
