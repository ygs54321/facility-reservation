<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="${board.title}"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<c:set var="base" value="${ctx}/board/${boardType.path}"/>

<h2 class="page-title">${boardType.title}</h2>

<article class="card board-view">
    <header>
        <h3><c:out value="${board.title}"/></h3>
        <p class="muted">
            <c:out value="${board.writerName}"/> · ${board.createdAt} · 조회 <fmt:formatNumber value="${board.viewCount}"/>
        </p>
    </header>

    <%-- XSS 방지 : c:out 으로 이스케이프, 줄바꿈은 CSS(pre-wrap)로 표시 --%>
    <div class="content pre-wrap"><c:out value="${board.content}"/></div>

    <c:if test="${not empty board.files}">
        <ul class="file-list">
            <c:forEach var="f" items="${board.files}">
                <li><a href="${ctx}/board/file/download.do?fileId=${f.fileId}">📎 <c:out value="${f.originalName}"/></a>
                    <span class="muted small">(${f.fileSizeText})</span></li>
            </c:forEach>
        </ul>
    </c:if>
</article>

<div class="btn-row">
    <form method="get" action="${base}/list.do">
        <input type="hidden" name="pageIndex" value="${searchVO.pageIndex}">
        <input type="hidden" name="searchCondition" value="<c:out value='${searchVO.searchCondition}'/>">
        <input type="hidden" name="searchKeyword" value="<c:out value='${searchVO.searchKeyword}'/>">
        <button type="submit" class="btn btn-light">목록</button>
    </form>
    <c:if test="${canModify}">
        <a class="btn" href="${base}/editForm.do?boardId=${board.boardId}">수정</a>
        <form method="post" action="${base}/delete.do" onsubmit="return confirm('삭제하시겠습니까? 첨부파일도 함께 삭제됩니다.');">
            <input type="hidden" name="boardId" value="${board.boardId}">
            <button type="submit" class="btn btn-danger">삭제</button>
        </form>
    </c:if>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
