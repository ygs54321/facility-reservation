<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="회원가입 - 정보 입력"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>회원가입</h2>
    <c:set var="joinStep" value="2"/>
    <%@ include file="/WEB-INF/jsp/member/joinSteps.jsp" %>

    <form method="post" action="${ctx}/member/join.do" id="joinForm" class="form" novalidate>
        <label for="loginId">아이디 <em>*</em></label>
        <div class="input-row">
            <input type="text" id="loginId" name="loginId" value="<c:out value='${member.loginId}'/>"
                   maxlength="20" placeholder="영문 소문자·숫자 4~20자" autocomplete="username" required>
            <button type="button" class="btn btn-light" id="btnCheckId">중복 확인</button>
        </div>
        <p class="hint" id="idCheckMsg"></p>

        <label for="password">비밀번호 <em>*</em></label>
        <input type="password" id="password" name="password" maxlength="20"
               placeholder="영문+숫자 포함 8~20자" autocomplete="new-password" required>

        <label for="passwordConfirm">비밀번호 확인 <em>*</em></label>
        <input type="password" id="passwordConfirm" name="passwordConfirm" maxlength="20" autocomplete="new-password" required>

        <label for="name">이름 <em>*</em></label>
        <input type="text" id="name" name="name" value="<c:out value='${member.name}'/>" maxlength="30" required>

        <c:set var="emailApi" value="/member/email"/>
        <%@ include file="/WEB-INF/jsp/member/emailVerify.jsp" %>

        <%-- 1단계에서 휴대폰 번호 수집(선택)에 동의한 경우에만 --%>
        <c:if test="${agreedPhone}">
            <label for="phone">휴대폰 <span class="muted small">(선택)</span></label>
            <input type="tel" id="phone" name="phone" value="<c:out value='${member.phone}'/>" placeholder="010-1234-5678" maxlength="13">
        </c:if>

        <button type="submit" class="btn btn-block mt">가입하기</button>
    </form>
    <p class="center mt"><a href="${ctx}/member/join.do">&lsaquo; 약관 동의로 돌아가기</a></p>
</section>

<script>
document.addEventListener('DOMContentLoaded', function () {
    var idChecked = false;
    var loginId = document.getElementById('loginId');
    var msg = document.getElementById('idCheckMsg');

    loginId.addEventListener('input', function () { idChecked = false; msg.textContent = ''; });

    document.getElementById('btnCheckId').addEventListener('click', function () {
        var v = loginId.value.trim();
        if (!/^[a-z0-9]{4,20}$/.test(v)) {
            msg.className = 'hint error';
            msg.textContent = '영문 소문자·숫자 4~20자로 입력해 주세요.';
            return;
        }
        fetch(CTX + '/member/checkId.do?loginId=' + encodeURIComponent(v))
            .then(function (res) { return res.json(); })
            .then(function (data) {
                idChecked = data.available;
                msg.className = data.available ? 'hint ok' : 'hint error';
                msg.textContent = data.available ? '사용할 수 있는 아이디입니다.' : '이미 사용 중인 아이디입니다.';
            });
    });

    document.getElementById('joinForm').addEventListener('submit', function (e) {
        var pw = document.getElementById('password').value;
        if (!idChecked) { e.preventDefault(); alert('아이디 중복 확인을 해 주세요.'); return; }
        if (!/^(?=.*[A-Za-z])(?=.*\d).{8,20}$/.test(pw)) { e.preventDefault(); alert('비밀번호는 영문과 숫자를 포함해 8~20자로 입력해 주세요.'); return; }
        if (pw !== document.getElementById('passwordConfirm').value) { e.preventDefault(); alert('비밀번호 확인이 일치하지 않습니다.'); return; }
        if (!document.getElementById('name').value.trim()) { e.preventDefault(); alert('이름을 입력해 주세요.'); return; }
        if (document.getElementById('email').dataset.verified !== 'true') { e.preventDefault(); alert('이메일 인증을 완료해 주세요.'); }
    });
});
</script>
<script src="${ctx}/js/email-verify.js?v=${assetVer}"></script>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
