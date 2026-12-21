<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="회원가입 완료"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>회원가입</h2>
    <c:set var="joinStep" value="3"/>
    <%@ include file="/WEB-INF/jsp/member/joinSteps.jsp" %>

    <div class="find-result">
        <p><strong>가입이 완료되었습니다.</strong></p>
        <p><c:out value="${joinedName}"/>님, 환영합니다.<br>아이디 <b><c:out value="${joinedLoginId}"/></b> 로 로그인해 주세요.</p>
        <a class="btn btn-block" href="${ctx}/member/login.do">로그인하기</a>
    </div>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
