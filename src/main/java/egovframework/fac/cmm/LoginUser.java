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

    public LoginUser(Long memberId, String loginId, String name, String role) {
        this.memberId = memberId;
        this.loginId = loginId;
        this.name = name;
        this.role = role;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public Long getMemberId() { return memberId; }
    public String getLoginId() { return loginId; }
    public String getName() { return name; }
    public String getRole() { return role; }
}
