package egovframework.fac.member.service;

import egovframework.fac.cmm.LoginUser;

public interface MemberService {

    /** 회원가입 (비밀번호는 BCrypt 로 암호화해 저장) */
    void join(MemberVO member);

    /** 아이디 사용 가능 여부 */
    boolean isLoginIdAvailable(String loginId);

    /** 로그인 성공 시 세션에 넣을 사용자 정보, 실패 시 BizException */
    LoginUser login(String loginId, String rawPassword);
}
