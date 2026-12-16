package egovframework.fac.cmm.interceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.HandlerInterceptor;

import egovframework.fac.cmm.LoginUser;

/** 로그인이 필요한 URL 접근 시 세션 확인 → 없으면 로그인 화면으로 (돌아올 주소 포함) */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(LoginUser.SESSION_KEY) != null) {
            return true;
        }
        String target = request.getRequestURI().substring(request.getContextPath().length());
        if ("GET".equalsIgnoreCase(request.getMethod()) && request.getQueryString() != null) {
            target += "?" + request.getQueryString();
        }
        // POST 요청은 돌아가도 재전송할 수 없으므로 메인으로
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            target = "/main.do";
        }
        response.sendRedirect(request.getContextPath() + "/member/login.do?redirect="
                + URLEncoder.encode(target, StandardCharsets.UTF_8.name()));
        return false;
    }
}
