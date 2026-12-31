<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="비밀번호 찾기"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>비밀번호 찾기</h2>
    <c:choose>
        <c:when test="${resetReady}">
            <%-- 2단계 : 이메일 인증을 마친 뒤 --%>
            <p class="muted">새로 사용할 비밀번호를 입력해 주세요. 변경하면 다른 기기의 로그인은 모두 풀립니다.</p>
            <form method="post" action="${ctx}/member/resetPassword.do" class="form" id="resetForm" novalidate>
                <label for="password">새 비밀번호 <em>*</em></label>
                <div class="pw-wrap with-level">
                    <input type="password" id="password" name="password" maxlength="20"
                           placeholder="영문+특수문자 포함 8~20자" autocomplete="new-password" required autofocus>
                    <span class="pw-level" id="pwLevel" aria-live="polite"></span>
                </div>
                <p class="hint" id="pwMsg"></p>

                <label for="passwordConfirm">새 비밀번호 확인 <em>*</em></label>
                <div class="pw-wrap">
                    <input type="password" id="passwordConfirm" name="passwordConfirm" maxlength="20" autocomplete="new-password" required>
                </div>
                <p class="hint" id="pwConfirmMsg"></p>

                <button type="submit" class="btn btn-block mt">비밀번호 변경</button>
            </form>
            <p class="center mt muted"><a href="${ctx}/member/findPassword.do?restart=true">다른 계정으로 다시 찾기</a></p>

            <script src="${ctx}/js/form-check.js?v=${assetVer}"></script>
            <script>
            (function () { // 회원가입과 같은 방식 : 칸을 벗어날 때 검사, 결과는 칸 아래 문구
                var $ = function (id) { return document.getElementById(id); };
                var validate = FormCheck.password($('password'), $('passwordConfirm'), $('pwMsg'), $('pwConfirmMsg'), $('pwLevel'));
                document.getElementById('resetForm').addEventListener('submit', function (e) {
                    var bad = validate();
                    if (bad) { e.preventDefault(); bad.focus(); }
                });
            })();
            </script>
        </c:when>
        <c:otherwise>
            <%-- 1단계 : 본인 확인. 비밀번호는 암호화해 저장하므로 알려 줄 수 없고 새로 정한다 --%>
            <p class="muted">비밀번호는 암호화해 저장하므로 알려 드릴 수 없습니다. 이메일 인증을 하면 새로 정할 수 있습니다.</p>
            <form class="form" onsubmit="return false">
                <label for="loginId">아이디 <em>*</em></label>
                <input type="text" id="loginId" maxlength="20" autocomplete="username" required autofocus>

                <c:set var="emailApi" value="/member/findPassword"/>
                <c:set var="emailExtra" value="loginId"/>
                <%@ include file="/WEB-INF/jsp/member/emailVerify.jsp" %>
            </form>
            <p class="center mt muted"><a href="${ctx}/member/login.do">로그인</a> | <a href="${ctx}/member/findId.do">아이디 찾기</a></p>
            <p class="center muted small">테스트 계정(admin, user1~5)은 등록된 이메일이 없어 찾을 수 없습니다.</p>

            <script src="${ctx}/js/email-verify.js?v=${assetVer}"></script>
            <script>
            // 인증 결과는 서버 세션에 있으므로 화면을 다시 열면 2단계가 나온다
            document.getElementById('email').addEventListener('emailverified', function () {
                location.replace(CTX + '/member/findPassword.do');
            });
            </script>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
