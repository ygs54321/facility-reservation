<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="회원 탈퇴"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<section class="card narrow">
    <h2>회원 탈퇴</h2>
    <c:choose>
        <c:when test="${loginUser.admin}">
            <p>관리자 계정은 탈퇴할 수 없습니다.</p>
        </c:when>
        <c:otherwise>
            <div class="agree-text agree-full">
                <ul>
                    <li>이름·이메일·휴대폰 번호와 비밀번호를 바로 삭제하며, <strong>되돌릴 수 없습니다.</strong></li>
                    <li>아직 이용하지 않은 예약 <strong>${upcomingCount}건</strong>은 자동으로 취소됩니다.</li>
                    <li>이미 이용한 예약 기록과 신청서 연락처는 예약할 때 동의한 기간(이용일로부터 1년) 동안 보관합니다.</li>
                    <li>문의게시판에 쓴 글은 남고 작성자는 '탈퇴회원'으로 표시됩니다. 지우려면 탈퇴하기 전에 삭제해 주세요.</li>
                </ul>
            </div>
            <form method="post" action="${ctx}/mypage/withdraw.do" class="form"
                  onsubmit="return confirm('정말 탈퇴하시겠습니까? 되돌릴 수 없습니다.');">
                <label for="password">비밀번호 확인 <em>*</em></label>
                <input type="password" id="password" name="password" maxlength="20" autocomplete="current-password" required>
                <label class="check mt"><input type="checkbox" name="agree" value="true" required> 안내를 확인했으며 탈퇴에 동의합니다.</label>
                <button type="submit" class="btn btn-danger btn-block mt">회원 탈퇴</button>
            </form>
        </c:otherwise>
    </c:choose>
    <p class="center mt"><a href="${ctx}/mypage/info.do">내 정보로 돌아가기</a></p>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
