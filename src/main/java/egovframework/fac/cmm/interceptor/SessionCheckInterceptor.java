package egovframework.fac.cmm.interceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.HandlerInterceptor;

import egovframework.fac.cmm.LoginUser;
import egovframework.fac.member.service.MemberService;

/**
 * 탈퇴하거나 비밀번호를 바꾼 회원의 예전 로그인(다른 기기 포함)을 끊는다.
 * 로그인할 때의 auth_version 이 DB 값과 다르면 세션을 없애고 로그아웃 상태로 계속 진행한다.
 */
public class SessionCheckInterceptor implements HandlerInterceptor {

    @Resource(name = "memberService")
    private MemberService memberService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        HttpSession session = request.getSession(false);
        LoginUser user = session == null ? null : (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        if (user != null && !memberService.isLoginValid(user)) {
            session.invalidate();
        }
        return true;
    }
}
