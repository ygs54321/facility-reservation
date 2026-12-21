package egovframework.fac.member.service;

public interface EmailVerificationService {

    /** 인증번호 유효 시간(초) */
    int VALID_SECONDS = 300;
    /** 재발송 대기 시간(초) */
    int RESEND_SECONDS = 60;
    /** 인증번호 1개당 입력 가능 횟수 */
    int MAX_ATTEMPTS = 5;

    /**
     * 인증번호를 만들어 메일로 보낸다. 보낼 수 없으면 BizException.
     * 아이디·비밀번호 찾기에서 가입 정보와 다르면 메일만 보내지 않고 똑같이 끝낸다. (가입 여부를 알려 주지 않기 위해)
     * @param loginId 비밀번호 찾기에서만 사용, 나머지는 null
     */
    void sendCode(EmailPurpose purpose, String email, String loginId, String requestIp);

    /** 인증번호를 확인하고 인증된 이메일(소문자)을 돌려준다. 틀리거나 만료되면 BizException */
    String verify(EmailPurpose purpose, String email, String code);

    /** 개발용 모드(인증번호를 서버 창에 표시) 여부 */
    boolean isDevMode();
}
