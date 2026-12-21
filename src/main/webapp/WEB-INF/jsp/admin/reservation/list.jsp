<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="예약 관리"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<h2 class="page-title">예약 관리</h2>

<form id="searchForm" method="get" action="${ctx}/admin/reservation/list.do" class="search-bar wrap">
    <input type="hidden" name="pageIndex" value="${searchVO.pageIndex}">
    <select name="facilityId">
        <option value="">전체 시설</option>
        <c:forEach var="f" items="${facilityList}">
            <option value="${f.facilityId}" ${searchVO.facilityId == f.facilityId ? 'selected' : ''}><c:out value="${f.name}"/></option>
        </c:forEach>
    </select>
    <select name="status">
        <option value="">전체 상태</option>
        <c:forEach var="s" items="${statusList}">
            <option value="${s}" ${searchVO.status == s.name() ? 'selected' : ''}>${s.label}</option>
        </c:forEach>
    </select>
    <input type="date" name="fromDate" value="<c:out value='${searchVO.fromDate}'/>" title="이용일 시작">
    ~
    <input type="date" name="toDate" value="<c:out value='${searchVO.toDate}'/>" title="이용일 끝">
    <select name="searchCondition">
        <option value="name"    ${searchVO.searchCondition == 'name'    ? 'selected' : ''}>신청자</option>
        <option value="loginId" ${searchVO.searchCondition == 'loginId' ? 'selected' : ''}>아이디</option>
        <option value="purpose" ${searchVO.searchCondition == 'purpose' ? 'selected' : ''}>사용 목적</option>
    </select>
    <input type="text" name="searchKeyword" value="<c:out value='${searchVO.searchKeyword}'/>" placeholder="검색어" maxlength="50">
    <select name="sortOrder" title="정렬" onchange="this.form.pageIndex.value=1;this.form.submit()">
        <option value="upcoming" ${searchVO.sortOrder != 'recent' ? 'selected' : ''}>이용일 가까운 순</option>
        <option value="recent"   ${searchVO.sortOrder == 'recent' ? 'selected' : ''}>최근 신청 순</option>
    </select>
    <button type="submit" class="btn btn-sm" onclick="this.form.pageIndex.value=1">검색</button>
    <button type="button" class="btn btn-sm btn-excel" onclick="downloadExcel()">엑셀 다운로드</button>
</form>

<p class="muted">총 <strong><fmt:formatNumber value="${paginationInfo.totalRecordCount}"/></strong>건</p>

<table class="table">
    <thead>
    <tr><th>번호</th><th>시설</th><th>신청자</th><th>이용일</th><th>시간</th><th>사용 목적</th><th>상태</th><th>신청일시</th><th>처리</th></tr>
    </thead>
    <tbody>
    <c:forEach var="r" items="${reservationList}">
        <tr>
            <td>${r.reservationId}</td>
            <td class="left"><c:out value="${r.facilityName}"/></td>
            <td><c:out value="${r.memberName}"/><div class="muted small"><c:out value="${r.loginId}"/></div>
                <div class="muted small nowrap"><c:out value="${empty r.contactPhone ? r.phone : r.contactPhone}"/></div></td>
            <td class="nowrap">${r.useDate}</td>
            <td class="nowrap">${r.startTime} ~ ${r.endTime}</td>
            <td class="left"><c:out value="${r.purpose}"/>
                <c:if test="${not empty r.headCount}"><div class="muted small"><c:out value="${empty r.groupName ? '개인' : r.groupName}"/> · ${r.headCount}명</div></c:if>
                <c:if test="${not empty r.rejectReason}"><div class="reject-reason">반려 사유 : <c:out value="${r.rejectReason}"/></div></c:if>
            </td>
            <td><span class="badge badge-${r.status}">${r.statusLabel}</span>
                <c:if test="${not empty r.approvedAt}"><div class="muted small">${r.approvedAt}</div></c:if>
            </td>
            <td class="small">${r.createdAt}</td>
            <td class="nowrap">
                <c:if test="${r.status == 'PENDING'}">
                    <form method="post" action="${ctx}/admin/reservation/approve.do" class="inline"
                          onsubmit="return confirm('예약 #${r.reservationId} 을(를) 승인하시겠습니까?');">
                        <input type="hidden" name="reservationId" value="${r.reservationId}">
                        <input type="hidden" name="returnQuery" class="return-query">
                        <button type="submit" class="btn btn-sm">승인</button>
                    </form>
                    <button type="button" class="btn btn-sm btn-danger" onclick="openReject(${r.reservationId})">반려</button>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty reservationList}">
        <tr><td colspan="9" class="empty">조건에 맞는 예약이 없습니다.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/jsp/common/paging.jsp" %>

<!-- 반려 사유 입력 -->
<dialog id="rejectDialog" class="dialog">
    <form method="post" action="${ctx}/admin/reservation/reject.do" id="rejectForm">
        <h3>예약 반려 <span id="rejectTitle" class="muted"></span></h3>
        <input type="hidden" name="reservationId" id="rejectId">
        <input type="hidden" name="returnQuery" class="return-query">
        <label for="rejectReason">반려 사유 <em>*</em></label>
        <textarea id="rejectReason" name="rejectReason" rows="4" maxlength="200" required
                  placeholder="예) 해당 일자 시설 정기 점검으로 이용 불가"></textarea>
        <div class="mt right">
            <button type="button" class="btn btn-light" onclick="document.getElementById('rejectDialog').close()">닫기</button>
            <button type="submit" class="btn btn-danger">반려</button>
        </div>
    </form>
</dialog>

<script>
// 승인/반려 후 보던 목록(검색조건·페이지)으로 돌아오기 위해 현재 쿼리스트링을 함께 전송
document.querySelectorAll('.return-query').forEach(function (el) {
    el.value = location.search.replace(/^\?/, '');
});

function openReject(id) {
    document.getElementById('rejectId').value = id;
    document.getElementById('rejectTitle').textContent = '#' + id;
    document.getElementById('rejectReason').value = '';
    document.getElementById('rejectDialog').showModal();
}

document.getElementById('rejectForm').addEventListener('submit', function (e) {
    if (!document.getElementById('rejectReason').value.trim()) {
        e.preventDefault();
        alert('반려 사유를 입력해 주세요.');
    }
});

// 현재 검색 조건 그대로 엑셀 다운로드 (페이지 번호는 제외)
function downloadExcel() {
    var params = new URLSearchParams(new FormData(document.getElementById('searchForm')));
    params.delete('pageIndex');
    location.href = CTX + '/admin/reservation/excel.do?' + params.toString();
}
</script>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
