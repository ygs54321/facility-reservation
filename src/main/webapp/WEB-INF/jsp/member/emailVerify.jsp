<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 이메일 인증 입력 칸 (회원가입·아이디 찾기·비밀번호 찾기 공용, 동작 : js/email-verify.js)
     포함하기 전에 emailApi(주소 앞부분), 필요하면 emailExtra(함께 보낼 입력 칸 id)를 c:set 으로 지정한다 --%>
<label for="email">이메일 <em>*</em></label>
<div class="input-row">
    <input type="email" id="email" name="email" value="<c:out value='${member.email}'/>" maxlength="100"
           placeholder="name@example.com" autocomplete="email" required
           data-api="${emailApi}" data-extra="${emailExtra}"
           data-verified="${not empty member.email and member.email == sessionScope.verifiedEmail}">
    <button type="button" class="btn btn-light" id="btnSendCode">인증번호 받기</button>
</div>
<div class="input-row email-code" id="emailCodeRow" hidden>
    <input type="text" id="emailCode" inputmode="numeric" maxlength="6" placeholder="인증번호 6자리"
           aria-label="인증번호 6자리" autocomplete="one-time-code">
    <span class="email-timer" id="emailTimer"></span>
    <button type="button" class="btn btn-light" id="btnVerifyCode">확인</button>
</div>
<p class="hint" id="emailMsg" role="status"></p>
