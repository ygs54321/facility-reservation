<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="hero">
    <h1>우리 동네 공공시설, 온라인으로 간편하게 예약하세요</h1>
    <p>주민센터 회의실·체육관·강의실의 빈 시간을 확인하고 바로 신청할 수 있습니다.</p>
    <a class="btn btn-lg" href="${ctx}/facility/list.do">시설 둘러보기</a>
</section>

<%-- #facilities : 동을 고르면 화면이 맨 위가 아니라 시설 목록 위치로 돌아온다 --%>
<section id="facilities">
    <c:url var="allUrl" value="/facility/list.do"><c:if test="${not empty region}"><c:param name="region" value="${region}"/></c:if></c:url>
    <div class="section-head">
        <h2>예약 가능한 시설</h2>
        <a href="${fn:escapeXml(allUrl)}">${empty region ? '전체 보기' : '더보기'} &rsaquo;</a>
    </div>
    <c:set var="regionAction" value="${ctx}/main.do#facilities"/>
    <%@ include file="/WEB-INF/jsp/common/regionSelect.jsp" %>
    <div class="facility-grid">
        <c:forEach var="f" items="${facilityList}">
            <a class="facility-card" href="${ctx}/facility/detail.do?facilityId=${f.facilityId}">
                <img src="${ctx}/facility/image.do?facilityId=${f.facilityId}" alt="<c:out value='${f.name}'/>" loading="lazy">
                <div class="body">
                    <h3><c:out value="${f.name}"/></h3>
                    <p class="muted"><c:out value="${f.location}"/></p>
                    <p class="muted">수용 <fmt:formatNumber value="${f.capacity}"/>명</p>
                </div>
            </a>
        </c:forEach>
        <c:if test="${empty facilityList}">
            <p class="empty">${empty region ? '등록된' : region.concat('에는 아직 등록된')} 시설이 없습니다.</p>
        </c:if>
    </div>
</section>

<div class="two-col">
    <section class="card">
        <div class="section-head">
            <h2>공지사항</h2>
            <a href="${ctx}/board/notice/list.do">더보기 &rsaquo;</a>
        </div>
        <ul class="simple-list">
            <c:forEach var="b" items="${noticeList}">
                <li><a href="${ctx}/board/notice/view.do?boardId=${b.boardId}"><c:if test="${b.pinned}"><span class="badge-pin">주요</span> </c:if><c:out value="${b.title}"/></a><span class="muted">${b.createdAt}</span></li>
            </c:forEach>
            <c:if test="${empty noticeList}"><li class="muted">등록된 공지가 없습니다.</li></c:if>
        </ul>
    </section>
    <section class="card">
        <div class="section-head">
            <h2>문의게시판</h2>
            <a href="${ctx}/board/qna/list.do">더보기 &rsaquo;</a>
        </div>
        <ul class="simple-list">
            <c:forEach var="b" items="${qnaList}">
                <li><a href="${ctx}/board/qna/view.do?boardId=${b.boardId}"><c:out value="${b.title}"/></a><span class="muted">${b.createdAt}</span></li>
            </c:forEach>
            <c:if test="${empty qnaList}"><li class="muted">등록된 문의가 없습니다.</li></c:if>
        </ul>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
