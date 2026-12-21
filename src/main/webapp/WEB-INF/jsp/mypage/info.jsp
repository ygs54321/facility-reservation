<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="내 정보"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>내 정보</h2>
    <table class="agree-table info-table">
        <tr><th>아이디</th><td><c:out value="${member.loginId}"/></td></tr>
        <tr><th>이름</th><td><c:out value="${member.name}"/></td></tr>
        <tr><th>이메일</th><td><c:out value="${member.email}" default="등록된 이메일 없음"/></td></tr>
        <tr><th>휴대폰</th><td><c:out value="${member.phone}" default="등록된 번호 없음"/></td></tr>
        <tr><th>가입일</th><td><c:out value="${member.createdAt}"/></td></tr>
    </table>
    <a class="btn btn-block mt" href="${ctx}/mypage/reservations.do">내 예약 보기</a>
    <c:if test="${not loginUser.admin}">
        <p class="center mt small"><a class="muted" href="${ctx}/mypage/withdraw.do">회원 탈퇴</a></p>
    </c:if>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
