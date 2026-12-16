<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="예약 통계"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<div class="section-head">
    <h2 class="page-title">예약 통계</h2>
    <form method="get" action="${ctx}/admin/stats.do" class="search-bar">
        <select name="year">
            <c:forEach var="y" begin="${thisYear - 5}" end="${thisYear + 1}">
                <option value="${y}" ${y == year ? 'selected' : ''}>${y}년</option>
            </c:forEach>
        </select>
        <select name="month">
            <c:forEach var="m" begin="1" end="12">
                <option value="${m}" ${m == month ? 'selected' : ''}>${m}월</option>
            </c:forEach>
        </select>
        <button type="submit" class="btn btn-sm">조회</button>
    </form>
</div>

<div class="stat-cards">
    <div class="stat-card"><span>${year}년 ${month}월 전체 신청</span><strong><fmt:formatNumber value="${monthTotal}"/></strong></div>
    <div class="stat-card"><span>승인</span><strong><fmt:formatNumber value="${monthApproved}"/></strong></div>
    <div class="stat-card"><span>승인율</span>
        <strong><c:choose><c:when test="${monthTotal > 0}"><fmt:formatNumber value="${monthApproved * 100.0 / monthTotal}" maxFractionDigits="1"/>%</c:when><c:otherwise>-</c:otherwise></c:choose></strong>
    </div>
</div>

<section class="card">
    <h3>시설별 예약 현황 · 이용률 <span class="muted small">(${year}년 ${month}월 · 이용률 = 승인 이용시간 ÷ (13시간 × 해당 월 일수))</span></h3>
    <table class="table">
        <thead>
        <tr><th>시설</th><th>전체</th><th>대기</th><th>승인</th><th>반려</th><th>취소</th><th>승인 이용시간</th><th style="width:30%">이용률</th></tr>
        </thead>
        <tbody>
        <c:forEach var="s" items="${facilityStats}">
            <tr class="${s.useYn == 'N' ? 'row-disabled' : ''}">
                <td class="left"><c:out value="${s.facilityName}"/></td>
                <td><fmt:formatNumber value="${s.totalCount}"/></td>
                <td>${s.pendingCount}</td>
                <td>${s.approvedCount}</td>
                <td>${s.rejectedCount}</td>
                <td>${s.canceledCount}</td>
                <td><fmt:formatNumber value="${s.approvedHours}" maxFractionDigits="0"/>시간</td>
                <td>
                    <div class="bar"><div class="bar-fill" style="width:${s.utilization > 100 ? 100 : s.utilization}%"></div></div>
                    <span class="small">${s.utilization}%</span>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</section>

<section class="card">
    <h3>${year}년 월별 예약 건수</h3>
    <div class="month-chart">
        <c:forEach var="m" items="${monthlyStats}">
            <div class="month-col ${m.month == month ? 'current' : ''}" title="${m.month}월 : 전체 ${m.totalCount}건 / 승인 ${m.approvedCount}건">
                <span class="value"><fmt:formatNumber value="${m.totalCount}"/></span>
                <div class="col-bar" style="height:${m.barPercent}%"></div>
                <span class="label">${m.month}월</span>
            </div>
        </c:forEach>
    </div>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
