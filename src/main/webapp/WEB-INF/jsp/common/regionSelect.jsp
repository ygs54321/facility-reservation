<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 동 선택 드롭다운. 포함하기 전에 regionAction(이동할 주소)을 c:set 으로 지정한다 --%>
<form method="get" action="${regionAction}" class="region-filter" id="searchForm">
    <%-- 페이지를 나누는 화면에서만 : common.js 의 goPage 가 값을 바꾼다 --%>
    <c:if test="${not empty paginationInfo}"><input type="hidden" name="pageIndex" value="1"></c:if>
    <label for="region">지역</label>
    <select id="region" name="region" onchange="this.form.submit()">
        <option value="">광주 전체</option>
        <c:forEach var="g" items="${regionGroups}">
            <optgroup label="${g.key}">
                <c:forEach var="d" items="${g.value}">
                    <c:set var="rv" value="${g.key} ${d}"/>
                    <option value="${rv}" ${rv == region ? 'selected' : ''}>${d}<c:if test="${not empty regionCounts[rv]}"> (${regionCounts[rv]})</c:if></option>
                </c:forEach>
            </optgroup>
        </c:forEach>
    </select>
    <c:if test="${not empty paginationInfo}"><span class="muted">총 <strong>${paginationInfo.totalRecordCount}</strong>곳</span></c:if>
    <noscript><button type="submit" class="btn btn-sm">조회</button></noscript>
</form>
<%-- 드롭다운에 동 이름 검색칸을 붙인다 --%>
<script src="${ctx}/js/region-search.js?v=${assetVer}"></script>
