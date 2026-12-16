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
    private String status;
    private String rejectReason;
    private String createdAt;
    private String approvedAt;

    /* 조회용 (JOIN) */
    private String facilityName;
    private String memberName;
    private String loginId;
    private String phone;
    /** 사용자가 지금 취소할 수 있는지 (이용 시작 전 + 대기/승인) */
    private boolean cancelable;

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
    public boolean isCancelable() { return cancelable; }
    public void setCancelable(boolean cancelable) { this.cancelable = cancelable; }
}
