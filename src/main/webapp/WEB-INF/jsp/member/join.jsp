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
        <div class="pw-wrap with-level">
            <input type="password" id="password" name="password" maxlength="20"
                   placeholder="영문+특수문자 포함 8~20자" autocomplete="new-password" required>
            <span class="pw-level" id="pwLevel" aria-live="polite"></span>
        </div>
        <p class="hint" id="pwMsg"></p>

        <label for="passwordConfirm">비밀번호 확인 <em>*</em></label>
        <div class="pw-wrap">
            <input type="password" id="passwordConfirm" name="passwordConfirm" maxlength="20" autocomplete="new-password" required>
        </div>
        <p class="hint" id="pwConfirmMsg"></p>

        <label for="name">이름 <em>*</em></label>
        <input type="text" id="name" name="name" value="<c:out value='${member.name}'/>" maxlength="30" autocomplete="name" required>
        <p class="hint" id="nameMsg"></p>

        <c:set var="emailApi" value="/member/email"/>
        <%@ include file="/WEB-INF/jsp/member/emailVerify.jsp" %>

        <%-- 1단계에서 휴대폰 번호 수집(선택)에 동의한 경우에만 --%>
        <c:if test="${agreedPhone}">
            <label for="phone">휴대폰 <span class="muted small">(선택)</span></label>
            <input type="tel" id="phone" name="phone" value="<c:out value='${member.phone}'/>" placeholder="01012345678 (- 없이 숫자만)"
                   maxlength="11" inputmode="numeric" autocomplete="tel">
            <p class="hint" id="phoneMsg"></p>
        </c:if>

        <button type="submit" class="btn btn-block mt">가입하기</button>
    </form>
    <p class="center mt"><a href="${ctx}/member/join.do">&lsaquo; 약관 동의로 돌아가기</a></p>
</section>

<script src="${ctx}/js/form-check.js?v=${assetVer}"></script>
<script src="${ctx}/js/email-verify.js?v=${assetVer}"></script>
<script>
/* 네이버 가입 화면처럼 칸을 벗어날 때 검사하고, 결과는 칸 아래 문구로 보여 준다 */
(function () {
    var $ = function (id) { return document.getElementById(id); };
    var show = FormCheck.show;
    var REQUIRED = FormCheck.REQUIRED;

    /* ---------- 아이디 : 칸을 벗어나면 형식만 확인, 중복 여부는 [중복 확인]을 눌렀을 때만 알려 준다 ---------- */
    var loginId = $('loginId');
    var idMsg = $('idCheckMsg');
    var idChecked = false;   // 지금 입력된 아이디가 사용 가능으로 확인됐는지
    var idPending = null;    // 확인 중인 아이디 (버튼을 여러 번 눌러도 한 번만 묻게)

    function idFormatError(v) {
        if (!v) { return REQUIRED; }
        return /^[a-z0-9]{4,20}$/.test(v) ? '' : '4~20자의 영문 소문자, 숫자만 사용할 수 있습니다.';
    }

    /** 칸을 벗어날 때 : 빈칸·형식만 검사 (사용 가능 안내는 남겨 둔다) */
    function checkIdFormat() {
        var err = idFormatError(loginId.value.trim());
        if (err) {
            show(idMsg, err);
        } else if (idMsg.classList.contains('error') && !idPending) {
            show(idMsg, '');
        }
    }

    /** [중복 확인] 버튼 : 형식이 맞으면 서버에 사용 가능 여부를 묻는다 */
    function checkId() {
        var v = loginId.value.trim();
        var err = idFormatError(v);
        if (err) { show(idMsg, err); return; }
        if (idPending === v) { return; }
        idPending = v;
        fetch(CTX + '/member/checkId.do?loginId=' + encodeURIComponent(v))
            .then(function (res) { return res.json(); })
            .then(function (data) {
                if (loginId.value.trim() !== v) { return; } // 확인하는 사이에 아이디를 바꾼 경우
                idChecked = data.available;
                show(idMsg, data.available ? '사용할 수 있는 아이디입니다.' : '이미 사용 중인 아이디입니다.', data.available);
            })
            .catch(function () { show(idMsg, '중복 확인을 하지 못했습니다. 잠시 후 다시 시도해 주세요.'); })
            .then(function () { idPending = null; });
    }

    loginId.addEventListener('input', function () {
        idChecked = false;
        if (idMsg.textContent) { show(idMsg, idFormatError(loginId.value.trim())); }
    });
    loginId.addEventListener('blur', checkIdFormat);
    $('btnCheckId').addEventListener('click', checkId);

    /* ---------- 비밀번호 / 이름 / 이메일 / 휴대폰 ---------- */
    var checkPassword = FormCheck.password($('password'), $('passwordConfirm'), $('pwMsg'), $('pwConfirmMsg'), $('pwLevel'));

    var checkName = FormCheck.field($('name'), $('nameMsg'), function (v) {
        return v.trim() ? '' : REQUIRED;
    });

    var email = $('email');
    var emailMsg = $('emailMsg');
    var checkEmail = FormCheck.field(email, emailMsg, function (v) {
        if (!v.trim()) { return REQUIRED; }
        return email.checkValidity() ? '' : '이메일 주소를 올바르게 입력해 주세요. (예: name@example.com)';
    });

    var phone = $('phone'); // 휴대폰 번호 수집에 동의하지 않았으면 칸이 없다
    var checkPhone = function () { return null; };
    if (phone) {
        phone.addEventListener('input', function () { // 하이픈·공백은 입력하는 대로 지운다
            var digits = phone.value.replace(/\D/g, '').slice(0, 11);
            if (digits !== phone.value) { phone.value = digits; }
        });
        checkPhone = FormCheck.field(phone, $('phoneMsg'), function (v) {
            return !v || /^01\d{8,9}$/.test(v) ? '' : '형식에 맞지 않는 번호입니다. - 없이 숫자만 입력해 주세요. (예: 01012345678)';
        });
    }

    /* ---------- 가입하기 : 모든 칸을 한 번 더 검사하고, 처음 틀린 칸으로 이동 ---------- */
    $('joinForm').addEventListener('submit', function (e) {
        var bad = [];

        var idErr = idFormatError(loginId.value.trim());
        if (idErr) {
            show(idMsg, idErr);
            bad.push(loginId);
        } else if (!idChecked) {
            if (!idMsg.classList.contains('error')) { show(idMsg, '아이디 중복 확인을 해 주세요.'); }
            bad.push(loginId);
        }
        bad.push(checkPassword());
        bad.push(checkName());

        var emailBad = checkEmail();
        if (!emailBad && email.dataset.verified !== 'true') {
            show(emailMsg, '이메일 인증을 완료해 주세요.');
            emailBad = email;
        }
        bad.push(emailBad);
        bad.push(checkPhone());

        var first = bad.filter(Boolean)[0];
        if (first) {
            e.preventDefault();
            first.focus();
        }
    });
})();
</script>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
