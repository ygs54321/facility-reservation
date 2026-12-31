<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<%-- 1단계. 필수·선택을 나누고 항목마다 따로 동의받는다. 동의 결과는 세션에 보관한다 (MemberController) --%>
<c:set var="pageTitle" value="회원가입 - 약관 동의"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>회원가입</h2>
    <c:set var="joinStep" value="1"/>
    <%@ include file="/WEB-INF/jsp/member/joinSteps.jsp" %>

    <form method="post" action="${ctx}/member/joinAgree.do" id="agreeForm" class="form" autocomplete="off" novalidate>
        <div class="agree-all">
            <label class="check"><input type="checkbox" id="agreeAll"> <strong>모두 동의합니다. (선택 항목 포함)</strong></label>
        </div>

        <div class="agree-box">
            <label class="check"><input type="checkbox" name="agreeAge" value="true" class="agree-item" data-required="true">
                [필수] 만 14세 이상입니다.</label>
            <div class="agree-text">만 14세 미만은 법정대리인의 동의가 필요하므로 이 사이트에서는 가입할 수 없습니다.</div>

            <label class="check"><input type="checkbox" name="agreeTerms" value="true" class="agree-item" data-required="true">
                [필수] 이용약관에 동의합니다.</label>
            <div class="agree-text" tabindex="0">
                <p><strong>제1조 (목적)</strong> 이 약관은 공공시설 예약·신청 관리 시스템 '광주한곳'(이하 '사이트')의 이용 조건과 절차, 회원과 사이트의 권리·의무를 정합니다. 이 사이트는 포트폴리오용 시연 사이트이며, 실제 시설 예약은 이루어지지 않습니다.</p>
                <p><strong>제2조 (회원가입)</strong> 가입을 원하는 사람은 이 약관에 동의하고 이메일 인증을 마친 뒤 가입합니다. 이메일 1개로 1개의 계정을 만들 수 있습니다.</p>
                <p><strong>제3조 (회원의 의무)</strong> 회원은 다음 행위를 해서는 안 됩니다.</p>
                <ol>
                    <li>다른 사람의 정보나 거짓 정보로 가입하거나 예약하는 행위</li>
                    <li>계정을 다른 사람에게 빌려주거나 넘기는 행위</li>
                    <li>이용할 의사 없이 반복해서 예약하는 등 다른 회원의 이용을 방해하는 행위</li>
                    <li>사이트의 정상적인 운영을 방해하는 행위</li>
                </ol>
                <p><strong>제4조 (예약)</strong> 예약은 관리자 승인 후 확정되며, 회원은 이용 시작 전까지 [내 예약]에서 취소할 수 있습니다.</p>
                <p><strong>제5조 (이용 제한)</strong> 제3조를 위반하면 예약이 반려되거나 이용이 제한될 수 있습니다.</p>
                <p><strong>제6조 (탈퇴)</strong> 회원은 언제든지 [내 정보] → [회원 탈퇴]에서 탈퇴할 수 있습니다. 탈퇴하면 아직 이용하지 않은 예약은 취소되고 개인정보는 바로 삭제됩니다.</p>
                <p><strong>제7조 (약관 변경)</strong> 약관을 바꿀 때는 적용일 7일 전부터 공지사항에 알립니다.</p>
            </div>

            <label class="check"><input type="checkbox" name="agreePrivacy" value="true" class="agree-item" data-required="true">
                [필수] 개인정보 수집·이용에 동의합니다.</label>
            <div class="agree-text agree-full">
                <table class="agree-table">
                    <tr><th>수집 항목</th><td>아이디, 비밀번호, 이름, 이메일, 인증 요청 IP 주소</td></tr>
                    <tr><th>수집·이용 목적</th><td>회원 식별, 이메일 본인 확인, 부정 가입 방지, 예약 접수·관리</td></tr>
                    <tr><th>보유·이용 기간</th><td><strong>회원 탈퇴 시까지</strong> (이메일 인증 기록과 IP 주소는 24시간이 지난 뒤 다음 인증 요청 때 삭제)</td></tr>
                </table>
                <p>동의를 거부할 권리가 있으나, 거부하면 회원으로 가입할 수 없습니다.</p>
            </div>

            <label class="check"><input type="checkbox" name="agreePhone" value="true" class="agree-item">
                [선택] 휴대폰 번호 수집·이용에 동의합니다.</label>
            <div class="agree-text agree-full">
                <table class="agree-table">
                    <tr><th>수집 항목</th><td>휴대폰 번호</td></tr>
                    <tr><th>수집·이용 목적</th><td>예약 신청서의 연락처 자동 입력</td></tr>
                    <tr><th>보유·이용 기간</th><td><strong>회원 탈퇴 시까지</strong></td></tr>
                </table>
                <p>동의를 거부할 권리가 있으며, 거부해도 휴대폰 번호 없이 가입할 수 있습니다.</p>
            </div>
        </div>

        <button type="submit" class="btn btn-block mt">다음</button>
    </form>
    <p class="center mt muted">이미 회원이신가요? <a href="${ctx}/member/login.do">로그인</a></p>
</section>

<script>
(function () {
    var all = document.getElementById('agreeAll');
    var items = Array.prototype.slice.call(document.querySelectorAll('.agree-item'));
    function sync() { all.checked = items.every(function (c) { return c.checked; }); }
    all.addEventListener('change', function () { items.forEach(function (c) { c.checked = all.checked; }); });
    items.forEach(function (c) { c.addEventListener('change', sync); });
    // 뒤로 가기로 돌아왔을 때 브라우저가 예전 체크 상태를 되살리지 않게, 화면이 보일 때마다 모두 푼다
    window.addEventListener('pageshow', function () {
        all.checked = false;
        items.forEach(function (c) { c.checked = false; });
    });

    document.getElementById('agreeForm').addEventListener('submit', function (e) {
        var missing = items.filter(function (c) { return c.dataset.required && !c.checked; })[0];
        if (missing) { e.preventDefault(); alert('필수 약관에 모두 동의해야 다음으로 넘어갈 수 있습니다.'); missing.focus(); }
    });
})();
</script>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
