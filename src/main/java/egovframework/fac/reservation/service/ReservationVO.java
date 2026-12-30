package egovframework.fac.reservation.service;

import java.io.Serializable;

public class ReservationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long reservationId;
    private Long facilityId;
    private Long memberId;
    /** yyyy-MM-dd */
    private String useDate;
    /** HH:mm */
    private String startTime;
    /** HH:mm */
    private String endTime;
    private String purpose;
    /** 이용 인원 (1 ~ 시설 수용 인원) */
    private Integer headCount;
    /** 단체명 (개인 이용이면 null) */
    private String groupName;
    /** 신청 연락처 (회원 정보와 다를 수 있음) */
    private String contactPhone;
    /** 이용 수칙·개인정보 수집 동의 일시 */
    private String agreedAt;
    private String status;
    private String rejectReason;
    private String createdAt;
    private String approvedAt;

    /* 조회용 (JOIN) */
    private String facilityName;
    private String memberName;
    private String loginId;
    private String phone;
    /** 알림 메일 받을 주소 (selectReservationForNotice 에서만 채움) */
    private String memberEmail;
    /** 사용자가 지금 취소할 수 있는지 (이용 시작 전 + 대기/승인) */
    private boolean cancelable;

    /* 신청서 동의 체크박스 (DB 에는 agreed_at 으로만 남김) */
    private boolean agreeRules;
    private boolean agreePrivacy;

    public String getStatusLabel() {
        return ReservationStatus.labelOf(status);
    }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public Long getFacilityId() { return facilityId; }
    public void setFacilityId(Long facilityId) { this.facilityId = facilityId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public String getUseDate() { return useDate; }
    public void setUseDate(String useDate) { this.useDate = useDate; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public Integer getHeadCount() { return headCount; }
    public void setHeadCount(Integer headCount) { this.headCount = headCount; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getAgreedAt() { return agreedAt; }
    public void setAgreedAt(String agreedAt) { this.agreedAt = agreedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getApprovedAt() { return approvedAt; }
    public void setApprovedAt(String approvedAt) { this.approvedAt = approvedAt; }
    public String getFacilityName() { return facilityName; }
    public void setFacilityName(String facilityName) { this.facilityName = facilityName; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getMemberEmail() { return memberEmail; }
    public void setMemberEmail(String memberEmail) { this.memberEmail = memberEmail; }
    public boolean isCancelable() { return cancelable; }
    public void setCancelable(boolean cancelable) { this.cancelable = cancelable; }
    public boolean isAgreeRules() { return agreeRules; }
    public void setAgreeRules(boolean agreeRules) { this.agreeRules = agreeRules; }
    public boolean isAgreePrivacy() { return agreePrivacy; }
    public void setAgreePrivacy(boolean agreePrivacy) { this.agreePrivacy = agreePrivacy; }
}
