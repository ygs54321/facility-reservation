package egovframework.fac.member.service.impl;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.fac.member.service.MemberVO;

@Mapper("memberMapper")
public interface MemberMapper {

    MemberVO selectMemberByLoginId(String loginId);

    String selectPhone(Long memberId);

    int countByLoginId(String loginId);

    int countByEmail(String email);

    /** 비밀번호 제외 */
    MemberVO selectMember(Long memberId);

    MemberVO selectMemberByEmail(String email);

    /** 탈퇴했거나 없는 회원이면 null */
    Integer selectAuthVersion(Long memberId);

    /** 탈퇴 처리용 행 잠금 */
    MemberVO selectMemberForUpdate(Long memberId);

    int updatePassword(@Param("memberId") Long memberId, @Param("password") String password);

    int withdrawMember(Long memberId);

    int insertMember(MemberVO member);
}
