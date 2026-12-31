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

        <h3 class="form-step"><span>1</span>이용 일시</h3>

        <label for="useDate">이용일 <em>*</em></label>
        <input type="date" id="useDate" name="useDate" value="<c:out value='${useDate}'/>"
               min="${minDate}" max="${maxDate}" required>

        <label>시간 선택 <em>*</em> <span class="muted small">(시작 시간과 끝 시간을 차례로 누르세요 · 최대 ${maxHours}시간)</span></label>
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

        <h3 class="form-step"><span>2</span>신청 정보</h3>

        <div class="form-grid">
            <div>
                <label for="headCount">이용 인원 <em>*</em> <span class="muted small">(최대 ${facility.capacity}명)</span></label>
                <input type="number" id="headCount" name="headCount" min="1" max="${facility.capacity}"
                       value="<c:out value='${headCount}'/>" placeholder="예) 15" required>
            </div>
            <div>
                <label for="groupName">단체명 <span class="muted small">(개인 이용이면 비워 두세요)</span></label>
                <input type="text" id="groupName" name="groupName" maxlength="100"
                       value="<c:out value='${groupName}'/>" placeholder="예) 풍암동 배드민턴 동호회">
            </div>
            <div>
                <label for="contactPhone">연락처 <em>*</em></label>
                <input type="tel" id="contactPhone" name="contactPhone" maxlength="13" required
                       pattern="0\d{1,2}-?\d{3,4}-?\d{4}" placeholder="010-1234-5678"
                       value="<c:out value='${contactPhone}'/>">
                <p class="hint muted">승인·반려 안내를 받을 번호입니다. (회원 정보의 번호로 미리 채워 둠)</p>
            </div>
        </div>

        <label for="purpose">사용 목적 <em>*</em></label>
        <textarea id="purpose" name="purpose" rows="3" maxlength="200" required
                  placeholder="예) 주민자치위원회 정기회의"><c:out value="${purpose}"/></textarea>

        <h3 class="form-step"><span>3</span>약관 동의</h3>

        <div class="agree-all">
            <label class="check"><input type="checkbox" id="agreeAll"> <strong>아래 내용에 모두 동의합니다.</strong></label>
        </div>

        <div class="agree-box">
            <label class="check"><input type="checkbox" name="agreeRules" value="true" class="agree-item">
                [필수] 시설 이용 수칙에 동의합니다.</label>
            <div class="agree-text" tabindex="0">
                <ol>
                    <li>신청 후 관리자 승인이 있어야 예약이 확정됩니다. 승인 전에는 시설을 이용할 수 없습니다.</li>
                    <li>이용 시간은 준비·정리 시간을 포함하며, 종료 시각까지 원상 복구 후 퇴실해야 합니다.</li>
                    <li>신청 인원을 넘겨 이용하거나, 승인받은 목적 외로 이용할 수 없습니다.</li>
                    <li>시설 내 흡연·음주·취사 및 영리 목적의 행사(입장료 징수, 물품 판매 등)는 금지됩니다.</li>
                    <li>시설물·장비를 파손한 경우 원상 복구 또는 배상 책임이 있습니다.</li>
                    <li>이용하지 않게 되면 이용 시작 전까지 [마이페이지 &gt; 내 예약]에서 반드시 취소해 주세요.
                        무단 불참이 반복되면 예약이 제한될 수 있습니다.</li>
                    <li>시설 점검·공공 행사 등 불가피한 사정이 생기면 승인된 예약도 취소 또는 변경될 수 있습니다.</li>
                </ol>
            </div>

            <label class="check"><input type="checkbox" name="agreePrivacy" value="true" class="agree-item">
                [필수] 개인정보 수집·이용에 동의합니다.</label>
            <div class="agree-text" tabindex="0">
                <table class="agree-table">
                    <tr><th>수집 항목</th><td>신청자 이름, 연락처, 단체명, 이용 인원</td></tr>
                    <tr><th>수집·이용 목적</th><td>시설 예약 접수·승인 처리, 예약 관련 안내 연락, 이용 통계</td></tr>
                    <tr><th>보유·이용 기간</th><td>이용일로부터 1년 후 파기 (관계 법령에 따로 정한 경우 그 기간)</td></tr>
                </table>
                <p>위 개인정보 수집·이용에 동의하지 않을 권리가 있으나, 동의하지 않으면 시설 예약을 신청할 수 없습니다.</p>
            </div>
        </div>

        <div class="mt form-actions">
            <a class="btn btn-light" href="${ctx}/facility/detail.do?facilityId=${facility.facilityId}">취소</a>
            <button type="submit" class="btn">신청하기</button>
        </div>
    </form>
</section>

<script src="${ctx}/js/reservation.js?v=${assetVer}"></script>
<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
