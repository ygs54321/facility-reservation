package egovframework.fac.admin.service;

import java.io.Serializable;

/** 시설별 예약 통계 (선택한 연·월 기준) */
public class FacilityStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long facilityId;
    private String facilityName;
    private String useYn;
    private int totalCount;
    private int pendingCount;
    private int approvedCount;
    private int rejectedCount;
    private int canceledCount;
    /** 승인된 예약의 이용 시간 합계 */
    private double approvedHours;
    /** 이용률(%) = 승인 이용시간 / (하루 운영시간 x 해당 월 일수) x 100 */
    private double utilization;

    public Long getFacilityId() { return facilityId; }
    public void setFacilityId(Long facilityId) { this.facilityId = facilityId; }
    public String getFacilityName() { return facilityName; }
    public void setFacilityName(String facilityName) { this.facilityName = facilityName; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
    public int getPendingCount() { return pendingCount; }
    public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }
    public int getApprovedCount() { return approvedCount; }
    public void setApprovedCount(int approvedCount) { this.approvedCount = approvedCount; }
    public int getRejectedCount() { return rejectedCount; }
    public void setRejectedCount(int rejectedCount) { this.rejectedCount = rejectedCount; }
    public int getCanceledCount() { return canceledCount; }
    public void setCanceledCount(int canceledCount) { this.canceledCount = canceledCount; }
    public double getApprovedHours() { return approvedHours; }
    public void setApprovedHours(double approvedHours) { this.approvedHours = approvedHours; }
    public double getUtilization() { return utilization; }
    public void setUtilization(double utilization) { this.utilization = utilization; }
}
