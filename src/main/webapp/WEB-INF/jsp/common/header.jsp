<%@ page pageEncoding="UTF-8" %>
<%-- 사용법: 각 화면 맨 위에서 taglibs.jsp → (pageTitle 설정) → header.jsp 순서로 include --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="loginUser" value="${sessionScope.loginUser}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:if test="${not empty pageTitle}"><c:out value="${pageTitle}"/> | </c:if>광주한곳</title>
    <%-- CSS/JS 를 고치면 assetVer 를 올려서 브라우저가 예전 파일을 쓰지 않게 함 --%>
    <c:set var="assetVer" value="20261223-1"/>
    <link rel="icon" href="${ctx}/images/favicon.ico?v=${assetVer}" sizes="any">
    <link rel="icon" type="image/png" href="${ctx}/images/favicon-32.png?v=${assetVer}">
    <link rel="apple-touch-icon" href="${ctx}/images/apple-touch-icon.png?v=${assetVer}">
    <link rel="stylesheet" href="${ctx}/css/style.css?v=${assetVer}">
    <script>var CTX = '${ctx}';</script>
    <script src="${ctx}/js/common.js?v=${assetVer}" defer></script>
</head>
<body>
<header class="site-header${loginUser.admin ? ' is-admin' : ''}">
    <div class="inner">
        <a class="logo" href="${ctx}/main.do"><img src="${ctx}/images/logo.png?v=${assetVer}" alt="광주한곳" width="133" height="72"></a>
        <%--
            현재 메뉴 표시 : 컨트롤러 → JSP 로 forward 되므로 원래 요청 주소는 javax.servlet.forward.request_uri 에 있다.
            주소 앞부분으로 어떤 메뉴에 있는지 판단해 class="active" 를 붙인다.
        --%>
        <c:set var="curUri" value="${not empty requestScope['javax.servlet.forward.request_uri']
                                     ? requestScope['javax.servlet.forward.request_uri']
                                     : pageContext.request.requestURI}"/>
        <c:set var="curPath" value="${fn:substring(curUri, fn:length(ctx), fn:length(curUri))}"/>
        <nav class="gnb">
            <a href="${ctx}/facility/list.do"
               class="${fn:startsWith(curPath, '/facility/') or fn:startsWith(curPath, '/reservation/') ? 'active' : ''}">시설 안내·예약</a>
            <a href="${ctx}/board/notice/list.do"
               class="${fn:startsWith(curPath, '/board/notice/') ? 'active' : ''}">공지사항</a>
            <a href="${ctx}/board/qna/list.do"
               class="${fn:startsWith(curPath, '/board/qna/') ? 'active' : ''}">문의게시판</a>
            <c:if test="${not empty loginUser}">
                <a href="${ctx}/mypage/reservations.do"
                   class="${fn:startsWith(curPath, '/mypage/reservations') ? 'active' : ''}">내 예약</a>
            </c:if>
            <c:if test="${loginUser.admin}">
                <span class="gnb-admin">
                    <a href="${ctx}/admin/reservation/list.do"
                       class="${fn:startsWith(curPath, '/admin/reservation/') ? 'active' : ''}">예약관리</a>
                    <a href="${ctx}/admin/facility/list.do"
                       class="${fn:startsWith(curPath, '/admin/facility/') ? 'active' : ''}">시설관리</a>
                    <a href="${ctx}/admin/stats.do"
                       class="${fn:startsWith(curPath, '/admin/stats') ? 'active' : ''}">통계</a>
                </span>
            </c:if>
        </nav>
        <div class="user-menu">
            <c:choose>
                <c:when test="${empty loginUser}">
                    <a href="${ctx}/member/login.do">로그인</a>
                    <a class="btn btn-sm" href="${ctx}/member/join.do">회원가입</a>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/mypage/info.do" title="내 정보"><strong><c:out value="${loginUser.name}"/></strong>님<c:if test="${loginUser.admin}"> (관리자)</c:if></a>
                    <a href="${ctx}/member/logout.do">로그아웃</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
<main class="container">
<c:if test="${not empty msg}">
    <div class="alert alert-success"><c:out value="${msg}"/></div>
</c:if>
<c:if test="${not empty errorMessage}">
    <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
</c:if>
