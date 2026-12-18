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

@Service("memberService")
public class MemberServiceImpl extends EgovAbstractServiceImpl implements MemberService {

    private static final Pattern LOGIN_ID = Pattern.compile("^[a-z0-9]{4,20}$");
    /** 8~20자, 영문+숫자 포함 */
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,20}$");
    private static final Pattern PHONE = Pattern.compile("^01[0-9]-?\\d{3,4}-?\\d{4}$");

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Resource(name = "memberMapper")
    private MemberMapper memberMapper;

    @Override
    @Transactional
    public void join(MemberVO member) {
        validate(member);
        if (memberMapper.countByLoginId(member.getLoginId()) > 0) {
            throw new BizException("이미 사용 중인 아이디입니다.");
        }
        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setRole(LoginUser.ROLE_USER); // 가입 경로로는 관리자 권한을 받을 수 없다
        try {
            memberMapper.insertMember(member);
        } catch (DuplicateKeyException e) { // 동시에 같은 아이디로 가입한 경우 (UNIQUE 제약)
            throw new BizException("이미 사용 중인 아이디입니다.");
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
        return new LoginUser(m.getMemberId(), m.getLoginId(), m.getName(), m.getRole());
    }

    private void validate(MemberVO m) {
        if (m.getLoginId() == null || !LOGIN_ID.matcher(m.getLoginId().trim()).matches()) {
            throw new BizException("아이디는 영문 소문자·숫자 4~20자로 입력해 주세요.");
        }
        m.setLoginId(m.getLoginId().trim());
        if (m.getPassword() == null || !PASSWORD.matcher(m.getPassword()).matches()) {
            throw new BizException("비밀번호는 영문과 숫자를 포함해 8~20자로 입력해 주세요.");
        }
        if (!m.getPassword().equals(m.getPasswordConfirm())) {
            throw new BizException("비밀번호 확인이 일치하지 않습니다.");
        }
        if (!StringUtils.hasText(m.getName()) || m.getName().trim().length() > 30) {
            throw new BizException("이름을 30자 이내로 입력해 주세요.");
        }
        m.setName(m.getName().trim());
        if (StringUtils.hasText(m.getPhone())) {
            if (!PHONE.matcher(m.getPhone().trim()).matches()) {
                throw new BizException("휴대폰 번호 형식이 올바르지 않습니다. (예: 010-1234-5678)");
            }
            m.setPhone(m.getPhone().trim());
        } else {
            m.setPhone(null);
        }
    }
}
