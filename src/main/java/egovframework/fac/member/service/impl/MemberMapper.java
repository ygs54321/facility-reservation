package egovframework.fac.member.service.impl;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.fac.member.service.MemberVO;

@Mapper("memberMapper")
public interface MemberMapper {

    MemberVO selectMemberByLoginId(String loginId);

    int countByLoginId(String loginId);

    int insertMember(MemberVO member);
}
