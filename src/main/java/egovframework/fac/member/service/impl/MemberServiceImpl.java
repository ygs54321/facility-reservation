package egovframework.fac.member.service.impl;

import java.util.regex.Pattern;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.LoginUser;
import egovframework.fac.member.service.MemberService;
import egovframework.fac.member.service.MemberVO;
import egovframework.fac.reservation.service.impl.ReservationMapper;

@Service("memberService")
public class MemberServiceImpl extends EgovAbstractServiceImpl implements MemberService {

    private static final Pattern LOGIN_ID = Pattern.compile("^[a-z0-9]{4,20}$");
    /** 8~20자, 영문+특수문자 포함, 공백 없음 (화면의 js/password-check.js 와 같은 규칙) */
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\\s])\\S{8,20}$");
    /** 휴대폰 번호, 하이픈 없이 숫자만 (01012345678) */
    private static final Pattern PHONE = Pattern.compile("^01\\d{8,9}$");

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Resource(name = "memberMapper")
    private MemberMapper memberMapper;

    @Resource(name = "reservationMapper")
    private ReservationMapper reservationMapper;

    @Override
    @Transactional
    public void join(MemberVO member, String verifiedEmail) {
        validate(member);
        // 화면의 확인만 믿지 않는다 : 이 세션에서 인증을 마친 이메일인지 서버에서 다시 확인
        if (!member.getEmail().equals(verifiedEmail)) {
            throw new BizException("이메일 인증을 완료해 주세요.");
        }
        if (memberMapper.countByLoginId(member.getLoginId()) > 0) {
            throw new BizException("이미 사용 중인 아이디입니다.");
        }
        if (memberMapper.countByEmail(member.getEmail()) > 0) {
            throw new BizException("이미 가입된 이메일입니다.");
        }
        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setRole(LoginUser.ROLE_USER); // 가입 경로로는 관리자 권한을 받을 수 없다
        try {
            memberMapper.insertMember(member);
        } catch (DuplicateKeyException e) { // 동시에 같은 아이디·이메일로 가입한 경우 (UNIQUE 제약)
            throw new BizException("이미 사용 중인 아이디 또는 이메일입니다.");
        }
    }

    @Override
    public boolean isLoginIdAvailable(String loginId) {
        return loginId != null && LOGIN_ID.matcher(loginId).matches()
                && memberMapper.countByLoginId(loginId) == 0;
    }

    @Override
    public String selectPhone(Long memberId) {
        return memberId == null ? null : memberMapper.selectPhone(memberId);
    }

    @Override
    public LoginUser login(String loginId, String rawPassword) {
        MemberVO m = StringUtils.hasText(loginId) ? memberMapper.selectMemberByLoginId(loginId.trim()) : null;
        // 아이디 없음 / 비밀번호 틀림을 구분하지 않는다 (계정 존재 여부 노출 방지)
        if (m == null || rawPassword == null || !passwordEncoder.matches(rawPassword, m.getPassword())) {
            throw new BizException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        return new LoginUser(m.getMemberId(), m.getLoginId(), m.getName(), m.getRole(), m.getAuthVersion());
    }

    @Override
    public boolean isLoginValid(LoginUser user) {
        Integer version = memberMapper.selectAuthVersion(user.getMemberId());
        return version != null && version == user.getAuthVersion();
    }

    @Override
    public MemberVO selectMember(Long memberId) {
        return memberMapper.selectMember(memberId);
    }

    @Override
    public MemberVO selectMemberByEmail(String email) {
        MemberVO member = memberMapper.selectMemberByEmail(email);
        if (member == null) {
            throw new BizException("가입된 회원 정보를 찾을 수 없습니다.");
        }
        return member;
    }

    @Override
    @Transactional
    public void resetPassword(Long memberId, String password, String passwordConfirm) {
        validatePassword(password, passwordConfirm);
        if (memberMapper.updatePassword(memberId, passwordEncoder.encode(password)) == 0) {
            throw new BizException("가입된 회원 정보를 찾을 수 없습니다.");
        }
    }

    @Override
    public int countUpcomingReservations(Long memberId) {
        return reservationMapper.countUpcomingByMember(memberId);
    }

    @Override
    @Transactional
    public void withdraw(Long memberId, String rawPassword) {
        MemberVO member = memberMapper.selectMemberForUpdate(memberId);
        if (member == null) {
            throw new BizException("이미 탈퇴한 회원입니다.");
        }
        if (LoginUser.ROLE_ADMIN.equals(member.getRole())) {
            throw new BizException("관리자 계정은 탈퇴할 수 없습니다.");
        }
        if (rawPassword == null || !passwordEncoder.matches(rawPassword, member.getPassword())) {
            throw new BizException("비밀번호가 올바르지 않습니다.");
        }
        reservationMapper.cancelUpcomingByMember(memberId);
        memberMapper.withdrawMember(memberId);
    }

    private static void validatePassword(String password, String passwordConfirm) {
        if (password == null || !PASSWORD.matcher(password).matches()) {
            throw new BizException("비밀번호는 8~20자의 영문, 특수문자를 함께 사용해 주세요. (공백 불가)");
        }
        if (!password.equals(passwordConfirm)) {
            throw new BizException("비밀번호가 일치하지 않습니다.");
        }
    }

    private void validate(MemberVO m) {
        if (m.getLoginId() == null || !LOGIN_ID.matcher(m.getLoginId().trim()).matches()) {
            throw new BizException("아이디는 영문 소문자·숫자 4~20자로 입력해 주세요.");
        }
        m.setLoginId(m.getLoginId().trim());
        validatePassword(m.getPassword(), m.getPasswordConfirm());
        if (!StringUtils.hasText(m.getName()) || m.getName().trim().length() > 30) {
            throw new BizException("이름을 30자 이내로 입력해 주세요.");
        }
        m.setName(m.getName().trim());
        if (StringUtils.hasText(m.getPhone())) {
            if (!PHONE.matcher(m.getPhone().trim()).matches()) {
                throw new BizException("휴대폰 번호를 - 없이 숫자만 입력해 주세요. (예: 01012345678)");
            }
            m.setPhone(m.getPhone().trim());
            if (!m.isAgreePhone()) {
                throw new BizException("휴대폰 번호를 저장하려면 [선택] 휴대폰 번호 수집·이용에 동의해 주세요. 동의하지 않으면 번호를 지우고 가입할 수 있습니다.");
            }
        } else {
            m.setPhone(null);
        }
        m.setEmail(MemberVO.normalizeEmail(m.getEmail()));
        if (m.getEmail() == null) {
            throw new BizException(MemberVO.EMAIL_GUIDE);
        }
        if (!m.isAgreeAge() || !m.isAgreeTerms() || !m.isAgreePrivacy()) {
            throw new BizException("필수 약관에 모두 동의해야 가입할 수 있습니다.");
        }
    }
}
