<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="예약 신청"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<h2 class="page-title">예약 신청 · <c:out value="${facility.name}"/></h2>

<section class="card">
    <form method="post" action="${ctx}/reservation/apply.do" id="reserveForm" class="form">
        <input type="hidden" name="facilityId" id="facilityId" value="${facility.facilityId}">
        <input type="hidden" name="startTime" id="startTime">
        <input type="hidden" name="endTime" id="endTime">

        <label for="useDate">이용일</label>
        <input type="date" id="useDate" name="useDate" value="<c:out value='${useDate}'/>"
               min="${minDate}" max="${maxDate}" required>

        <label>시간 선택 <span class="muted small">(시작 시간과 끝 시간을 차례로 누르세요 · 최대 ${maxHours}시간)</span></label>
        <div id="slotGrid" class="slot-grid" data-max-hours="${maxHours}">
            <p class="muted">불러오는 중…</p>
        </div>
        <div class="slot-legend">
            <span><i class="lg lg-free"></i>예약 가능</span>
            <span><i class="lg lg-selected"></i>선택</span>
            <span><i class="lg lg-reserved"></i>예약됨</span>
            <span><i class="lg lg-past"></i>지난 시간</span>
        </div>
        <p id="selectedText" class="selected-text">선택한 시간이 없습니다.</p>

        <label for="purpose">사용 목적 <em>*</em></label>
        <textarea id="purpose" name="purpose" rows="3" maxlength="200" required
                  placeholder="예) 주민자치위원회 정기회의 (15명)"><c:out value="${purpose}"/></textarea>

        <div class="mt">
            <a class="btn btn-light" href="${ctx}/facility/detail.do?facilityId=${facility.facilityId}">취소</a>
            <button type="submit" class="btn">신청하기</button>
        </div>
    </form>
</section>

<script src="${ctx}/js/reservation.js"></script>
<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
