package egovframework.fac.member.service;

import egovframework.fac.cmm.LoginUser;

public interface MemberService {

    /**
     * 회원가입 (비밀번호는 BCrypt 로 암호화해 저장)
     * @param verifiedEmail 이 세션에서 인증을 마친 이메일. 신청한 이메일과 다르면 BizException
     */
    void join(MemberVO member, String verifiedEmail);

    /** 아이디 사용 가능 여부 */
    boolean isLoginIdAvailable(String loginId);

    /** 회원 연락처 (예약 신청서 기본값) */
    String selectPhone(Long memberId);

    /** 로그인 성공 시 세션에 넣을 사용자 정보, 실패 시 BizException */
    LoginUser login(String loginId, String rawPassword);

    /** 로그인한 뒤 탈퇴하거나 비밀번호를 바꾸지 않았는지 */
    boolean isLoginValid(LoginUser user);

    /** 내 정보 (비밀번호 제외) */
    MemberVO selectMember(Long memberId);

    /** 인증을 마친 이메일의 회원. 없으면 BizException */
    MemberVO selectMemberByEmail(String email);

    /** 새 비밀번호 저장. 다른 기기의 로그인은 모두 풀린다 */
    void resetPassword(Long memberId, String password, String passwordConfirm);

    /** 아직 이용하지 않은 대기·승인 예약 수 */
    int countUpcomingReservations(Long memberId);

    /** 회원 탈퇴 : 남은 예약 취소 + 개인정보 삭제 */
    void withdraw(Long memberId, String rawPassword);
}
