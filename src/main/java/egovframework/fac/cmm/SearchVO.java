package egovframework.fac.cmm;

import java.io.Serializable;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;

/** 검색·페이징 공통 VO */
public class SearchVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 현재 페이지 */
    private int pageIndex = 1;
    /** 페이지당 게시물 수 */
    private int pageUnit = 10;
    /** 하단 페이지 번호 개수 */
    private int pageSize = 10;
    /** LIMIT 시작 위치 */
    private int firstIndex = 0;
    /** LIMIT 개수 */
    private int recordCountPerPage = 10;

    private String searchCondition = "";
    private String searchKeyword = "";

    /**
     * 전체 건수를 받아 PaginationInfo 를 만들고, LIMIT 값(firstIndex, recordCountPerPage)을 세팅한다.
     * 목록 쿼리 실행 전에 count 를 먼저 구하고 호출한다.
     */
    public PaginationInfo buildPagination(int totalCount) {
        PaginationInfo info = new PaginationInfo();
        info.setCurrentPageNo(pageIndex);
        info.setRecordCountPerPage(pageUnit);
        info.setPageSize(pageSize);
        info.setTotalRecordCount(totalCount);

        // 마지막 페이지보다 큰 번호로 들어오면 마지막 페이지로 보정
        int lastPage = Math.max(1, info.getTotalPageCount());
        if (pageIndex > lastPage) {
            pageIndex = lastPage;
            info.setCurrentPageNo(pageIndex);
        }
        this.firstIndex = info.getFirstRecordIndex();
        this.recordCountPerPage = info.getRecordCountPerPage();
        return info;
    }

    public int getPageIndex() { return pageIndex; }
    public void setPageIndex(int pageIndex) { this.pageIndex = Math.max(1, pageIndex); }
    public int getPageUnit() { return pageUnit; }
    public void setPageUnit(int pageUnit) { this.pageUnit = Math.min(100, Math.max(1, pageUnit)); }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public int getFirstIndex() { return firstIndex; }
    public void setFirstIndex(int firstIndex) { this.firstIndex = firstIndex; }
    public int getRecordCountPerPage() { return recordCountPerPage; }
    public void setRecordCountPerPage(int recordCountPerPage) { this.recordCountPerPage = recordCountPerPage; }
    public String getSearchCondition() { return searchCondition; }
    public void setSearchCondition(String searchCondition) { this.searchCondition = searchCondition; }
    public String getSearchKeyword() { return searchKeyword; }
    public void setSearchKeyword(String searchKeyword) {
        this.searchKeyword = searchKeyword == null ? "" : searchKeyword.trim();
    }
}
