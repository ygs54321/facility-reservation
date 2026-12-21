<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="isEdit" value="${not empty facility.facilityId}"/>
<c:set var="pageTitle" value="${isEdit ? '시설 수정' : '시설 등록'}"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>

<h2 class="page-title">${pageTitle}</h2>

<section class="card">
    <form method="post" action="${ctx}/admin/facility/save.do" enctype="multipart/form-data" class="form">
        <c:if test="${isEdit}">
            <input type="hidden" name="facilityId" value="${facility.facilityId}">
        </c:if>

        <label for="name">시설명 <em>*</em></label>
        <input type="text" id="name" name="name" value="<c:out value='${facility.name}'/>" maxlength="100" required>

        <label for="region">동 <em>*</em> <span class="muted small">(메인·시설 안내 화면의 지역 선택에 쓰입니다)</span></label>
        <select id="region" name="region" required>
            <option value="">동을 선택하세요</option>
            <c:forEach var="g" items="${regionGroups}">
                <optgroup label="${g.key}">
                    <c:forEach var="d" items="${g.value}">
                        <c:set var="rv" value="${g.key} ${d}"/>
                        <option value="${rv}" ${rv == facility.region ? 'selected' : ''}>${d}</option>
                    </c:forEach>
                </optgroup>
            </c:forEach>
        </select>

        <label for="location">위치 <em>*</em></label>
        <input type="text" id="location" name="location" value="<c:out value='${facility.location}'/>" maxlength="200"
               placeholder="예) 행복동 주민센터 3층" required>

        <label for="capacity">수용 인원 <em>*</em></label>
        <input type="number" id="capacity" name="capacity" value="${facility.capacity}" min="1" max="10000" required>

        <label for="description">설명</label>
        <textarea id="description" name="description" rows="6"><c:out value="${facility.description}"/></textarea>

        <label for="imageFile">사진 <span class="muted small">(jpg, png, gif, webp)</span></label>
        <c:if test="${isEdit and not empty facility.imagePath}">
            <div class="mb">
                <img class="thumb-lg" src="${ctx}/facility/image.do?facilityId=${facility.facilityId}" alt="현재 사진">
                <label class="inline"><input type="checkbox" name="removeImage" value="true"> 현재 사진 삭제</label>
            </div>
        </c:if>
        <input type="file" id="imageFile" name="imageFile" accept=".jpg,.jpeg,.png,.gif,.webp">

        <label>사용 여부</label>
        <div>
            <label class="inline"><input type="radio" name="useYn" value="Y" ${facility.useYn != 'N' ? 'checked' : ''}> 사용 (예약 받음)</label>
            <label class="inline"><input type="radio" name="useYn" value="N" ${facility.useYn == 'N' ? 'checked' : ''}> 사용 안 함</label>
        </div>

        <div class="mt">
            <a class="btn btn-light" href="${ctx}/admin/facility/list.do">목록</a>
            <button type="submit" class="btn">${isEdit ? '수정' : '등록'}</button>
        </div>
    </form>
</section>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
