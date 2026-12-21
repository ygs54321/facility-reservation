<%@ page pageEncoding="UTF-8" %>
<%--
    공통 페이징 : 표준프레임워크 PaginationInfo(${paginationInfo}) 사용
    호출하는 화면에 id="searchForm" 폼과 name="pageIndex" hidden 이 있어야 한다.
    → 검색 조건을 유지한 채 페이지만 바꿔 제출 (common.js 의 goPage)
    class="far" : 현재 페이지에서 먼 번호. 휴대폰에서는 숨긴다
--%>
<c:if test="${paginationInfo.totalRecordCount > 0}">
<nav class="paging">
    <c:if test="${paginationInfo.currentPageNo > 1}">
        <a href="#" onclick="goPage(1);return false;" title="처음">&laquo;</a>
    </c:if>
    <c:if test="${paginationInfo.firstPageNoOnPageList > 1}">
        <a href="#" onclick="goPage(${paginationInfo.firstPageNoOnPageList - 1});return false;" title="이전">&lsaquo;</a>
    </c:if>
    <c:forEach var="p" begin="${paginationInfo.firstPageNoOnPageList}" end="${paginationInfo.lastPageNoOnPageList}">
        <c:choose>
            <c:when test="${p == paginationInfo.currentPageNo}"><strong>${p}</strong></c:when>
            <c:otherwise><a href="#" class="${p < paginationInfo.currentPageNo - 2 or p > paginationInfo.currentPageNo + 2 ? 'far' : ''}" onclick="goPage(${p});return false;">${p}</a></c:otherwise>
        </c:choose>
    </c:forEach>
    <c:if test="${paginationInfo.lastPageNoOnPageList < paginationInfo.totalPageCount}">
        <a href="#" onclick="goPage(${paginationInfo.lastPageNoOnPageList + 1});return false;" title="다음">&rsaquo;</a>
    </c:if>
    <c:if test="${paginationInfo.currentPageNo < paginationInfo.totalPageCount}">
        <a href="#" onclick="goPage(${paginationInfo.totalPageCount});return false;" title="마지막">&raquo;</a>
    </c:if>
</nav>
</c:if>
