<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="시설 안내"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<h2 class="page-title">시설 안내·예약</h2>

<div class="facility-grid">
    <c:forEach var="f" items="${facilityList}">
        <div class="facility-card">
            <a href="${ctx}/facility/detail.do?facilityId=${f.facilityId}">
                <img src="${ctx}/facility/image.do?facilityId=${f.facilityId}" alt="<c:out value='${f.name}'/>" loading="lazy">
            </a>
            <div class="body">
                <h3><a href="${ctx}/facility/detail.do?facilityId=${f.facilityId}"><c:out value="${f.name}"/></a></h3>
                <p class="muted"><c:out value="${f.location}"/></p>
                <p class="muted">수용 인원 <fmt:formatNumber value="${f.capacity}"/>명</p>
                <a class="btn btn-sm mt" href="${ctx}/reservation/form.do?facilityId=${f.facilityId}">예약하기</a>
            </div>
        </div>
    </c:forEach>
</div>
<c:if test="${empty facilityList}">
    <p class="empty">현재 예약 가능한 시설이 없습니다.</p>
</c:if>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
