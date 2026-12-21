<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 회원가입 진행 표시. 포함하기 전에 joinStep(1~3)을 c:set 으로 지정한다 --%>
<ol class="join-steps">
    <li class="${joinStep == 1 ? 'current' : 'done'}" ${joinStep == 1 ? 'aria-current="step"' : ''}><span>1</span> 약관 동의</li>
    <li class="${joinStep == 2 ? 'current' : joinStep > 2 ? 'done' : ''}" ${joinStep == 2 ? 'aria-current="step"' : ''}><span>2</span> 정보 입력</li>
    <li class="${joinStep == 3 ? 'current' : ''}" ${joinStep == 3 ? 'aria-current="step"' : ''}><span>3</span> 가입 완료</li>
</ol>
