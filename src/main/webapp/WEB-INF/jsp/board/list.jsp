<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="${boardType.title}"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<c:set var="base" value="${ctx}/board/${boardType.path}"/>

<h2 class="page-title">${boardType.title}</h2>

<form id="searchForm" method="get" action="${base}/list.do" class="search-bar search-bar-board">
    <input type="hidden" name="pageIndex" value="${searchVO.pageIndex}">
    <span class="muted">총 <strong><fmt:formatNumber value="${paginationInfo.totalRecordCount + fn:length(pinnedList)}"/></strong>건</span>
    <div class="spacer"></div>
    <select name="searchCondition">
        <option value="title"   ${searchVO.searchCondition == 'title'   ? 'selected' : ''}>제목</option>
        <option value="content" ${searchVO.searchCondition == 'content' ? 'selected' : ''}>내용</option>
        <option value="all"     ${searchVO.searchCondition == 'all'     ? 'selected' : ''}>제목+내용</option>
        <option value="writer"  ${searchVO.searchCondition == 'writer'  ? 'selected' : ''}>작성자</option>
    </select>
    <input type="text" name="searchKeyword" value="<c:out value='${searchVO.searchKeyword}'/>" placeholder="검색어" maxlength="50">
    <button type="submit" class="btn btn-sm" onclick="this.form.pageIndex.value=1">검색</button>
</form>

<table class="table table-board">
    <colgroup><col style="width:80px"><col><col style="width:110px"><col style="width:110px"><col style="width:80px"></colgroup>
    <thead><tr><th>번호</th><th>제목</th><th>작성자</th><th>작성일</th><th>조회</th></tr></thead>
    <tbody>
    <%-- 상단 고정(주요 공지) : 검색하지 않을 때 모든 페이지 맨 위 --%>
    <c:forEach var="b" items="${pinnedList}">
        <tr class="row-pinned">
            <td><span class="badge-pin">주요</span></td>
            <td class="left">
                <a href="${base}/view.do?boardId=${b.boardId}"><c:out value="${b.title}"/></a>
                <c:if test="${b.fileCount > 0}"><span class="clip" title="첨부 ${b.fileCount}개">📎</span></c:if>
            </td>
            <td><c:out value="${b.writerName}"/></td>
            <td>${b.createdAt}</td>
            <td class="views"><fmt:formatNumber value="${b.viewCount}"/></td>
        </tr>
    </c:forEach>
    <c:forEach var="b" items="${boardList}" varStatus="st">
        <tr>
            <%-- 화면 번호 : 전체건수 - (페이지-1)*페이지당건수 - 순번 --%>
            <td>${paginationInfo.totalRecordCount - (paginationInfo.currentPageNo - 1) * paginationInfo.recordCountPerPage - st.index}</td>
            <td class="left">
                <%-- c:url + c:param : 검색어를 URL 인코딩해서 상세 → 목록 복귀 시 검색조건 유지 --%>
                <c:url var="viewUrl" value="/board/${boardType.path}/view.do">
                    <c:param name="boardId" value="${b.boardId}"/>
                    <c:param name="pageIndex" value="${searchVO.pageIndex}"/>
                    <c:param name="searchCondition" value="${searchVO.searchCondition}"/>
                    <c:param name="searchKeyword" value="${searchVO.searchKeyword}"/>
                </c:url>
                <a href="${fn:escapeXml(viewUrl)}"><c:out value="${b.title}"/></a>
                <c:if test="${b.fileCount > 0}"><span class="clip" title="첨부 ${b.fileCount}개">📎</span></c:if>
            </td>
            <td><c:out value="${b.writerName}"/></td>
            <td>${b.createdAt}</td>
            <td class="views"><fmt:formatNumber value="${b.viewCount}"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty boardList and empty pinnedList}">
        <tr><td colspan="5" class="empty">게시글이 없습니다.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/jsp/common/paging.jsp" %>

<c:if test="${not empty loginUser and (!boardType.adminOnlyWrite or loginUser.admin)}">
    <div class="right"><a class="btn" href="${base}/writeForm.do">글쓰기</a></div>
</c:if>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
