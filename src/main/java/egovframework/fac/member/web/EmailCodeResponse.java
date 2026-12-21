package egovframework.fac.member.web;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import egovframework.fac.cmm.BizException;
import egovframework.fac.member.service.EmailPurpose;
import egovframework.fac.member.service.EmailVerificationService;

/** 이메일 인증번호 AJAX 응답 (회원가입·아이디 찾기·비밀번호 찾기 공용, 화면 : js/email-verify.js) */
final class EmailCodeResponse {

    private EmailCodeResponse() { }

    static Map<String, Object> of(boolean ok, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("ok", ok);
        result.put("message", message);
        return result;
    }

    /** @param loginId 비밀번호 찾기에서만 사용, 나머지는 null */
    static Map<String, Object> send(EmailVerificationService service, EmailPurpose purpose,
                                    String email, String loginId, HttpServletRequest request) {
        try {
            service.sendCode(purpose, email, loginId, request.getRemoteAddr());
        } catch (BizException e) {
            return of(false, e.getMessage());
        }
        // 찾기에서는 가입 여부를 알려 주지 않는다
        String prefix = purpose == EmailPurpose.JOIN ? "" : "가입 정보와 일치하면 ";
        Map<String, Object> result = of(true, prefix + (service.isDevMode()
                ? "서버 창에 인증번호가 표시됩니다. (개발용 모드 : 메일을 보내지 않음)"
                : "인증번호를 보냈습니다. 메일이 없으면 스팸함도 확인해 주세요."));
        result.put("validSeconds", EmailVerificationService.VALID_SECONDS);
        result.put("resendSeconds", EmailVerificationService.RESEND_SECONDS);
        return result;
    }
}
