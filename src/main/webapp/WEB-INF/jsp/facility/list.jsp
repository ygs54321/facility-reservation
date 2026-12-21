<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="시설 안내"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<h2 class="page-title">시설 안내·예약</h2>

<c:set var="regionAction" value="${ctx}/facility/list.do"/>
<%@ include file="/WEB-INF/jsp/common/regionSelect.jsp" %>

<div class="facility-grid">
    <c:forEach var="f" items="${facilityList}">
        <div class="facility-card facility-card-col">
            <a href="${ctx}/facility/detail.do?facilityId=${f.facilityId}">
                <img src="${ctx}/facility/image.do?facilityId=${f.facilityId}" alt="<c:out value='${f.name}'/>" loading="lazy">
            </a>
            <div class="body">
                <h3><a href="${ctx}/facility/detail.do?facilityId=${f.facilityId}"><c:out value="${f.name}"/></a></h3>
                <p class="muted"><c:out value="${f.location}"/></p>
                <p class="muted">수용 인원 <fmt:formatNumber value="${f.capacity}"/>명</p>
                <%-- 버튼 줄은 카드 맨 아래에 고정 (이름이 두 줄이어도 위치가 같도록) --%>
                <div class="card-actions">
                    <a class="btn btn-sm" href="${ctx}/reservation/form.do?facilityId=${f.facilityId}">예약하기</a>
                    <a class="btn btn-sm btn-light" href="${ctx}/facility/detail.do?facilityId=${f.facilityId}">자세히 보기</a>
                </div>
            </div>
        </div>
    </c:forEach>
</div>
<c:if test="${empty facilityList}">
    <p class="empty">${empty region ? '현재' : region.concat('에는 아직')} 예약 가능한 시설이 없습니다.</p>
</c:if>

<%@ include file="/WEB-INF/jsp/common/paging.jsp" %>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
