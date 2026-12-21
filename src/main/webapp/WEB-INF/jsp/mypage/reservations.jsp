<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="내 예약"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<h2 class="page-title">내 예약</h2>

<form id="searchForm" method="get" action="${ctx}/mypage/reservations.do" class="search-bar">
    <input type="hidden" name="pageIndex" value="${searchVO.pageIndex}">
    <select name="status" onchange="goPage(1)">
        <option value="">전체 상태</option>
        <c:forEach var="s" items="${statusList}">
            <option value="${s}" ${searchVO.status == s.name() ? 'selected' : ''}>${s.label}</option>
        </c:forEach>
    </select>
    <span class="muted">총 <strong>${paginationInfo.totalRecordCount}</strong>건</span>
</form>

<%-- table-cards : 휴대폰에서는 한 줄을 카드 한 장으로 보여 주고 data-label 이 항목 이름이 된다 --%>
<table class="table table-cards">
    <thead>
    <tr>
        <th>번호</th><th>시설</th><th>이용일</th><th>시간</th><th>사용 목적</th><th>상태</th><th>신청일</th><th></th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="r" items="${reservationList}">
        <tr>
            <td data-label="번호">${r.reservationId}</td>
            <td class="left card-title"><c:out value="${r.facilityName}"/></td>
            <td data-label="이용일">${r.useDate}</td>
            <td data-label="시간">${r.startTime}&nbsp;~ ${r.endTime}</td>
            <td class="left" data-label="사용 목적"><div><c:out value="${r.purpose}"/>
                <c:if test="${not empty r.headCount}"><div class="muted small"><c:out value="${empty r.groupName ? '개인' : r.groupName}"/> · ${r.headCount}명</div></c:if>
                <c:if test="${r.status == 'REJECTED'}">
                    <div class="reject-reason">반려 사유 : <c:out value="${r.rejectReason}"/></div>
                </c:if></div>
            </td>
            <td data-label="상태"><span class="badge badge-${r.status}">${r.statusLabel}</span></td>
            <td data-label="신청일">${fn:substring(r.createdAt, 0, 10)}</td>
            <td class="card-action">
                <c:if test="${r.cancelable}">
                    <form method="post" action="${ctx}/mypage/cancel.do" onsubmit="return confirm('예약을 취소하시겠습니까?');">
                        <input type="hidden" name="reservationId" value="${r.reservationId}">
                        <button type="submit" class="btn btn-sm btn-danger">취소</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty reservationList}">
        <tr><td colspan="8" class="empty">예약 내역이 없습니다. <a href="${ctx}/facility/list.do">시설 예약하러 가기</a></td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/jsp/common/paging.jsp" %>
<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
