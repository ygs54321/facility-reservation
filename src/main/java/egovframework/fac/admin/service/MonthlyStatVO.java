package egovframework.fac.admin.service;

import java.io.Serializable;

/** 월별 예약 건수 */
public class MonthlyStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int month;
    private int totalCount;
    private int approvedCount;
    /** 막대 그래프 길이(%) : 해당 연도 최대 건수 대비 */
    private int barPercent;

    public MonthlyStatVO() {
    }

    public MonthlyStatVO(int month) {
        this.month = month;
    }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
    public int getApprovedCount() { return approvedCount; }
    public void setApprovedCount(int approvedCount) { this.approvedCount = approvedCount; }
    public int getBarPercent() { return barPercent; }
    public void setBarPercent(int barPercent) { this.barPercent = barPercent; }
}
