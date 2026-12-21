package egovframework.fac.member.service;

/** 이메일 인증번호의 용도. 용도가 다르면 번호를 섞어 쓸 수 없다. */
public enum EmailPurpose {

    JOIN("회원가입"),
    FIND_ID("아이디 찾기"),
    RESET_PW("비밀번호 찾기");

    private final String label;

    EmailPurpose(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
