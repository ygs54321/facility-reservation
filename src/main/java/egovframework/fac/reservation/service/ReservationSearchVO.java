package egovframework.fac.reservation.service;

import egovframework.fac.cmm.SearchVO;

/** 예약 목록 검색 조건 (내 예약 / 관리자 목록 / 엑셀 공용) */
public class ReservationSearchVO extends SearchVO {

    private static final long serialVersionUID = 1L;

    /** 내 예약 조회 시 세션의 회원번호 (화면에서 받지 않음) */
    private Long memberId;
    private Long facilityId;
    private String status;
    /** yyyy-MM-dd */
    private String fromDate;
    /** yyyy-MM-dd */
    private String toDate;
    /** 정렬 : upcoming(이용일 가까운 순) / recent(최근 신청 순, 기본) */
    private String sortOrder;

    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public Long getFacilityId() { return facilityId; }
    public void setFacilityId(Long facilityId) { this.facilityId = facilityId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }
    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }
}
