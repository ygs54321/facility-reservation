<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="안내"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%-- header.jsp 가 errorMessage 를 상단 알림으로 이미 보여주므로 여기서는 기본 문구만 --%>
<section class="card center">
    <h2>요청을 처리할 수 없습니다</h2>
    <c:choose>
        <c:when test="${requestScope['javax.servlet.error.status_code'] == 404}">
            <p>요청하신 페이지를 찾을 수 없습니다.</p>
        </c:when>
        <c:when test="${requestScope['javax.servlet.error.status_code'] == 403}">
            <p>접근 권한이 없습니다.</p>
        </c:when>
        <c:when test="${empty errorMessage}">
            <p>일시적인 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.</p>
        </c:when>
    </c:choose>
    <p class="mt">
        <a class="btn btn-light" href="javascript:history.back()">이전 화면</a>
        <a class="btn" href="${ctx}/main.do">메인으로</a>
    </p>
</section>
<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
