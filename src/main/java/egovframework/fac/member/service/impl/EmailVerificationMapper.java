package egovframework.fac.member.service.impl;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.fac.member.service.EmailPurpose;
import egovframework.fac.member.service.EmailVerificationVO;

@Mapper("emailVerificationMapper")
public interface EmailVerificationMapper {

    /** 최근 seconds 초 동안 이 이메일로 요청한 횟수 (purpose 가 null 이면 모든 용도) */
    int countByEmail(@Param("purpose") EmailPurpose purpose, @Param("email") String email, @Param("seconds") int seconds);

    /** 최근 seconds 초 동안 이 IP 가 요청한 횟수 */
    int countByIp(@Param("requestIp") String requestIp, @Param("seconds") int seconds);

    int insertVerification(@Param("v") EmailVerificationVO verification, @Param("validSeconds") int validSeconds);

    int deleteVerification(Long verificationId);

    /** 24시간이 지난 기록 삭제 */
    int deleteOld();

    /** 이 이메일·용도로 가장 최근에 보낸 1건 */
    EmailVerificationVO selectLatest(@Param("purpose") EmailPurpose purpose, @Param("email") String email);

    /** 입력 횟수 1 증가. 만료·횟수 초과·사용 완료면 0 */
    int increaseAttempt(@Param("verificationId") Long verificationId, @Param("maxAttempts") int maxAttempts);

    /** 사용 완료 처리. 이미 쓴 번호면 0 */
    int markVerified(Long verificationId);
}
