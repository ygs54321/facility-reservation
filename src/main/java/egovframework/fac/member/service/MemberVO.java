package egovframework.fac.member.service;

import java.io.Serializable;
import java.util.Locale;
import java.util.regex.Pattern;

public class MemberVO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String EMAIL_GUIDE = "이메일 주소를 올바르게 입력해 주세요. (예: name@example.com)";
    private static final Pattern EMAIL =
            Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)*\\.[a-z]{2,}$");
    private static final int EMAIL_MAX = 100;

    private Long memberId;
    private String loginId;
    private String password;
    private String passwordConfirm;
    private String name;
    private String phone;
    private String role;
    private String createdAt;
    private String email;
    private int authVersion;

    /* 약관 동의 체크박스 (DB 에는 agreed_at, phone_agreed_at 으로 동의 일시만 남김) */
    private boolean agreeAge;
    private boolean agreeTerms;
    private boolean agreePrivacy;
    private boolean agreePhone;

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPasswordConfirm() { return passwordConfirm; }
    public void setPasswordConfirm(String passwordConfirm) { this.passwordConfirm = passwordConfirm; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public int getAuthVersion() { return authVersion; }
    public void setAuthVersion(int authVersion) { this.authVersion = authVersion; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isAgreeAge() { return agreeAge; }
    public void setAgreeAge(boolean agreeAge) { this.agreeAge = agreeAge; }
    public boolean isAgreeTerms() { return agreeTerms; }
    public void setAgreeTerms(boolean agreeTerms) { this.agreeTerms = agreeTerms; }
    public boolean isAgreePrivacy() { return agreePrivacy; }
    public void setAgreePrivacy(boolean agreePrivacy) { this.agreePrivacy = agreePrivacy; }
    public boolean isAgreePhone() { return agreePhone; }
    public void setAgreePhone(boolean agreePhone) { this.agreePhone = agreePhone; }

    /** 앞뒤 공백을 없애고 소문자로 맞춘 이메일. 형식이 틀리면 null */
    public static String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String v = email.trim().toLowerCase(Locale.ROOT);
        return v.length() <= EMAIL_MAX && EMAIL.matcher(v).matches() ? v : null;
    }
}
