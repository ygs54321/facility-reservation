<%@ page pageEncoding="UTF-8" %>
<%-- 사용법: 각 화면 맨 위에서 taglibs.jsp → (pageTitle 설정) → header.jsp 순서로 include --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="loginUser" value="${sessionScope.loginUser}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:if test="${not empty pageTitle}"><c:out value="${pageTitle}"/> | </c:if>공공시설 예약</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <script>var CTX = '${ctx}';</script>
    <script src="${ctx}/js/common.js" defer></script>
</head>
<body>
<header class="site-header">
    <div class="inner">
        <a class="logo" href="${ctx}/main.do">공공시설 <strong>예약</strong></a>
        <nav class="gnb">
            <a href="${ctx}/facility/list.do">시설 안내·예약</a>
            <a href="${ctx}/board/notice/list.do">공지사항</a>
            <a href="${ctx}/board/qna/list.do">문의게시판</a>
            <c:if test="${not empty loginUser}">
                <a href="${ctx}/mypage/reservations.do">내 예약</a>
            </c:if>
            <c:if test="${loginUser.admin}">
                <span class="gnb-admin">
                    <a href="${ctx}/admin/reservation/list.do">예약관리</a>
                    <a href="${ctx}/admin/facility/list.do">시설관리</a>
                    <a href="${ctx}/admin/stats.do">통계</a>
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
                    <span><strong><c:out value="${loginUser.name}"/></strong>님<c:if test="${loginUser.admin}"> (관리자)</c:if></span>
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
