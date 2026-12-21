<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="${facility.name}"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card facility-detail">
    <div class="facility-side">
        <img src="${ctx}/facility/image.do?facilityId=${facility.facilityId}" alt="<c:out value='${facility.name}'/>">

        <%-- 예약 현황 달력 : /api/facilities/{id}/calendar 를 fetch 로 불러와 그린다 (facility-calendar.js) --%>
        <div id="facilityCalendar" class="fcal"
             data-facility-id="${facility.facilityId}" data-active="${facility.active}"
             data-reserve-url="${ctx}/reservation/form.do?facilityId=${facility.facilityId}&amp;useDate=">
            <div class="fcal-head">
                <button type="button" class="fcal-nav" data-move="-1" aria-label="이전 달">&lsaquo;</button>
                <strong class="fcal-title"></strong>
                <button type="button" class="fcal-nav" data-move="1" aria-label="다음 달">&rsaquo;</button>
            </div>
            <table class="fcal-table">
                <thead>
                <tr><th class="sun">일</th><th>월</th><th>화</th><th>수</th><th>목</th><th>금</th><th class="sat">토</th></tr>
                </thead>
                <tbody></tbody>
            </table>
            <p class="fcal-msg muted small"></p>
            <div class="fcal-legend">
                <span class="fcal-chip st-AVAILABLE">예약가능</span>
                <span class="fcal-chip st-PENDING">대기접수</span>
                <span class="fcal-chip st-FULL">예약불가</span>
                <a class="fcal-chip fcal-list" href="${ctx}/facility/list.do">목록</a>
            </div>
            <p class="muted small fcal-help">예약가능·대기접수 날짜를 누르면 신청 화면으로 이동합니다. 대기접수는 승인 대기 중인 신청이 있는 날입니다.</p>
        </div>
    </div>
    <div class="facility-info">
        <h2><c:out value="${facility.name}"/>
            <c:if test="${!facility.active}"><span class="badge badge-CANCELED">예약 중지</span></c:if>
        </h2>
        <table class="table-info">
            <tr><th>위치</th><td><c:out value="${facility.location}"/></td></tr>
            <tr><th>수용 인원</th><td><fmt:formatNumber value="${facility.capacity}"/>명</td></tr>
            <tr><th>운영 시간</th><td>09:00 ~ 22:00 (1시간 단위, 최대 4시간)</td></tr>
        </table>
        <div class="pre-wrap mt"><c:out value="${facility.description}"/></div>
        <p class="mt form-actions">
            <a class="btn btn-light" href="${ctx}/facility/list.do">목록</a>
            <c:if test="${facility.active}">
                <a class="btn" href="${ctx}/reservation/form.do?facilityId=${facility.facilityId}">예약 신청</a>
            </c:if>
        </p>
    </div>
</section>

<script src="${ctx}/js/facility-calendar.js?v=${assetVer}"></script>
<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
