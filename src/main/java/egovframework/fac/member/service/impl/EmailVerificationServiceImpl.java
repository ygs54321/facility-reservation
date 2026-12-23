package egovframework.fac.member.service.impl;

import java.security.SecureRandom;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.MailSendService;
import egovframework.fac.cmm.MailTemplate;
import egovframework.fac.member.service.EmailPurpose;
import egovframework.fac.member.service.EmailVerificationService;
import egovframework.fac.member.service.EmailVerificationVO;
import egovframework.fac.member.service.MemberVO;

/**
 * 이메일 인증번호 (회원가입·아이디 찾기·비밀번호 찾기).
 * 일부러 @Transactional 을 쓰지 않는다 : 번호가 틀려 예외를 던질 때 입력 횟수 증가까지 롤백되면 횟수 제한이 무력해진다.
 */
@Service("emailVerificationService")
public class EmailVerificationServiceImpl extends EgovAbstractServiceImpl implements EmailVerificationService {

    private static final int HOUR = 60 * 60;
    private static final int DAY = 24 * HOUR;
    /** 같은 이메일로 하루에 보낼 수 있는 횟수 */
    private static final int MAX_PER_EMAIL_DAY = 10;
    /** 같은 IP 에서 한 시간에 요청할 수 있는 횟수 (여러 주소로 메일을 뿌리는 악용 방지) */
    private static final int MAX_PER_IP_HOUR = 20;

    private final SecureRandom random = new SecureRandom();
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Resource(name = "emailVerificationMapper")
    private EmailVerificationMapper verificationMapper;

    @Resource(name = "memberMapper")
    private MemberMapper memberMapper;

    @Resource(name = "mailSendService")
    private MailSendService mailSendService;

    @Override
    public void sendCode(EmailPurpose purpose, String rawEmail, String loginId, String requestIp) {
        String email = MemberVO.normalizeEmail(rawEmail);
        if (email == null) {
            throw new BizException(MemberVO.EMAIL_GUIDE);
        }
        MemberVO member = memberMapper.selectMemberByEmail(email);
        if (purpose == EmailPurpose.JOIN && member != null) {
            throw new BizException("이미 가입된 이메일입니다.");
        }
        if (verificationMapper.countByEmail(purpose, email, RESEND_SECONDS) > 0) {
            throw new BizException("인증번호는 1분에 한 번만 받을 수 있습니다. 잠시 후 다시 시도해 주세요.");
        }
        if (verificationMapper.countByEmail(null, email, DAY) >= MAX_PER_EMAIL_DAY
                || verificationMapper.countByIp(requestIp, HOUR) >= MAX_PER_IP_HOUR) {
            throw new BizException("인증번호 요청 횟수를 초과했습니다. 나중에 다시 시도해 주세요.");
        }
        verificationMapper.deleteOld();

        String code = String.format("%06d", random.nextInt(1_000_000));
        EmailVerificationVO v = new EmailVerificationVO();
        v.setPurpose(purpose);
        v.setEmail(email);
        v.setCodeHash(encoder.encode(code));
        v.setRequestIp(requestIp);
        verificationMapper.insertVerification(v, VALID_SECONDS);
        // 찾기에서 가입 정보와 다르면 기록만 남기고 메일은 보내지 않는다 (횟수 제한도 똑같이 걸려 가입 여부를 추측할 수 없다)
        if (purpose != EmailPurpose.JOIN && (member == null
                || (purpose == EmailPurpose.RESET_PW && !member.getLoginId().equals(loginId == null ? null : loginId.trim())))) {
            egovLogger.info("{} : 가입 정보와 일치하지 않아 인증번호를 보내지 않았습니다.", purpose.getLabel());
            return;
        }
        try {
            String label = purpose.getLabel();
            int minutes = VALID_SECONDS / 60;
            String expire = MailTemplate.expireText(VALID_SECONDS);
            mailSendService.send(email, "[광주한곳] " + label + " 인증번호",
                    label + " 인증번호는 " + code + " 입니다.\n\n"
                            + minutes + "분 안에 " + label + " 화면에 입력해 주세요. (" + expire + ")\n"
                            + "본인이 요청하지 않았다면 이 메일을 무시하셔도 됩니다.",
                    MailTemplate.verificationCode(label, code, expire, minutes));
        } catch (BizException e) {
            verificationMapper.deleteVerification(v.getVerificationId()); // 못 보냈으면 바로 다시 요청할 수 있게
            throw e;
        }
    }

    @Override
    public String verify(EmailPurpose purpose, String rawEmail, String code) {
        String email = MemberVO.normalizeEmail(rawEmail);
        EmailVerificationVO v = email == null ? null : verificationMapper.selectLatest(purpose, email);
        if (v == null) {
            throw new BizException("먼저 인증번호를 받아 주세요.");
        }
        if (code == null || !code.trim().matches("[0-9]{6}")) {
            throw new BizException("인증번호 6자리를 숫자로 입력해 주세요.");
        }
        if (verificationMapper.increaseAttempt(v.getVerificationId(), MAX_ATTEMPTS) == 0) {
            throw new BizException("인증번호가 만료되었거나 입력 횟수(" + MAX_ATTEMPTS + "회)를 넘었습니다. 인증번호를 다시 받아 주세요.");
        }
        if (!encoder.matches(code.trim(), v.getCodeHash())) {
            throw new BizException("인증번호가 일치하지 않습니다.");
        }
        if (verificationMapper.markVerified(v.getVerificationId()) == 0) {
            throw new BizException("이미 사용한 인증번호입니다. 인증번호를 다시 받아 주세요.");
        }
        return email;
    }

    @Override
    public boolean isDevMode() {
        return mailSendService.isDevMode();
    }
}
