<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="로그인"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>로그인</h2>
    <form method="post" action="${ctx}/member/login.do" class="form">
        <input type="hidden" name="redirect" value="<c:out value='${redirect}'/>">

        <label for="loginId">아이디</label>
        <input type="text" id="loginId" name="loginId" value="<c:out value='${loginId}'/>" autocomplete="username" required autofocus>

        <label for="password">비밀번호</label>
        <input type="password" id="password" name="password" autocomplete="current-password" required>

        <button type="submit" class="btn btn-block mt">로그인</button>
    </form>
    <p class="center mt"><a href="${ctx}/member/findId.do">아이디 찾기</a> <span class="muted">|</span> <a href="${ctx}/member/findPassword.do">비밀번호 찾기</a></p>
    <p class="center muted">아직 회원이 아니신가요? <a href="${ctx}/member/join.do">회원가입</a></p>
    <p class="center muted small">테스트 계정 : admin / admin1234 (관리자), user1 / user1234 (일반)</p>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
