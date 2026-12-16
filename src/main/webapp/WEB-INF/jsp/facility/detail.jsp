<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="${facility.name}"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card facility-detail">
    <img src="${ctx}/facility/image.do?facilityId=${facility.facilityId}" alt="<c:out value='${facility.name}'/>">
    <div>
        <h2><c:out value="${facility.name}"/>
            <c:if test="${!facility.active}"><span class="badge badge-CANCELED">예약 중지</span></c:if>
        </h2>
        <table class="table-info">
            <tr><th>위치</th><td><c:out value="${facility.location}"/></td></tr>
            <tr><th>수용 인원</th><td><fmt:formatNumber value="${facility.capacity}"/>명</td></tr>
            <tr><th>운영 시간</th><td>09:00 ~ 22:00 (1시간 단위, 최대 4시간)</td></tr>
        </table>
        <div class="pre-wrap mt"><c:out value="${facility.description}"/></div>
        <p class="mt">
            <a class="btn btn-light" href="${ctx}/facility/list.do">목록</a>
            <c:if test="${facility.active}">
                <a class="btn" href="${ctx}/reservation/form.do?facilityId=${facility.facilityId}">예약 신청</a>
            </c:if>
        </p>
    </div>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
