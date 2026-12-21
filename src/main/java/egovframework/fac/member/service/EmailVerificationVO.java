package egovframework.fac.member.service;

import java.io.Serializable;

/** 이메일 인증번호 발송 1건 */
public class EmailVerificationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long verificationId;
    private EmailPurpose purpose;
    private String email;
    private String codeHash;
    private String requestIp;

    public Long getVerificationId() { return verificationId; }
    public void setVerificationId(Long verificationId) { this.verificationId = verificationId; }
    public EmailPurpose getPurpose() { return purpose; }
    public void setPurpose(EmailPurpose purpose) { this.purpose = purpose; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCodeHash() { return codeHash; }
    public void setCodeHash(String codeHash) { this.codeHash = codeHash; }
    public String getRequestIp() { return requestIp; }
    public void setRequestIp(String requestIp) { this.requestIp = requestIp; }
}
