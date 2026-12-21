<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="아이디 찾기"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>아이디 찾기</h2>
    <p class="muted">가입할 때 인증한 이메일로 아이디를 찾을 수 있습니다.</p>

    <form class="form" id="findForm" onsubmit="return false">
        <c:set var="emailApi" value="/member/findId"/>
        <%@ include file="/WEB-INF/jsp/member/emailVerify.jsp" %>
    </form>

    <div class="find-result" id="findResult" role="status" hidden>
        <p>회원님의 아이디는 <strong id="foundId"></strong> 입니다.</p>
        <p class="muted small">가입일 : <span id="foundDate"></span></p>
        <a class="btn btn-block" href="${ctx}/member/login.do">로그인하기</a>
    </div>

    <p class="center mt muted"><a href="${ctx}/member/login.do">로그인</a> | <a href="${ctx}/member/findPassword.do">비밀번호 찾기</a></p>
    <p class="center muted small">테스트 계정(admin, user1~5)은 등록된 이메일이 없어 찾을 수 없습니다.</p>
</section>

<script src="${ctx}/js/email-verify.js?v=${assetVer}"></script>
<script>
document.getElementById('email').addEventListener('emailverified', function (e) {
    document.getElementById('foundId').textContent = e.detail.loginId;
    document.getElementById('foundDate').textContent = e.detail.createdAt;
    document.getElementById('findForm').hidden = true;
    document.getElementById('findResult').hidden = false;
});
</script>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
