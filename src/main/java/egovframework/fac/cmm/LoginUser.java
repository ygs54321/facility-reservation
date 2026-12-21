package egovframework.fac.cmm;

import java.io.Serializable;

/** 세션에 저장하는 로그인 사용자 정보 (비밀번호 등 민감 정보는 넣지 않는다) */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String SESSION_KEY = "loginUser";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";

    private final Long memberId;
    private final String loginId;
    private final String name;
    private final String role;
    /** 로그인 당시의 MEMBER.auth_version. 비밀번호 변경·탈퇴 때 올라가므로 다르면 예전 로그인이다 */
    private final int authVersion;

    public LoginUser(Long memberId, String loginId, String name, String role, int authVersion) {
        this.memberId = memberId;
        this.loginId = loginId;
        this.name = name;
        this.role = role;
        this.authVersion = authVersion;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public Long getMemberId() { return memberId; }
    public String getLoginId() { return loginId; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public int getAuthVersion() { return authVersion; }
}
