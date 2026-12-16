<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="pageTitle" value="시설 관리"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<div class="section-head">
    <h2 class="page-title">시설 관리</h2>
    <a class="btn" href="${ctx}/admin/facility/form.do">+ 시설 등록</a>
</div>

<table class="table">
    <thead>
    <tr><th>번호</th><th>사진</th><th>시설명</th><th>위치</th><th>수용 인원</th><th>사용</th><th>관리</th></tr>
    </thead>
    <tbody>
    <c:forEach var="f" items="${facilityList}">
        <tr class="${f.active ? '' : 'row-disabled'}">
            <td>${f.facilityId}</td>
            <td><img class="thumb" src="${ctx}/facility/image.do?facilityId=${f.facilityId}" alt=""></td>
            <td class="left"><c:out value="${f.name}"/></td>
            <td class="left"><c:out value="${f.location}"/></td>
            <td><fmt:formatNumber value="${f.capacity}"/>명</td>
            <td>${f.active ? '사용' : '<span class="muted">사용 안 함</span>'}</td>
            <td class="nowrap">
                <a class="btn btn-sm btn-light" href="${ctx}/admin/facility/form.do?facilityId=${f.facilityId}">수정</a>
                <form method="post" action="${ctx}/admin/facility/delete.do" class="inline"
                      onsubmit="return confirm('삭제하시겠습니까?\n예약 이력이 있으면 삭제 대신 사용 안 함으로 변경됩니다.');">
                    <input type="hidden" name="facilityId" value="${f.facilityId}">
                    <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty facilityList}">
        <tr><td colspan="7" class="empty">등록된 시설이 없습니다.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
