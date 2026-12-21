<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/common/taglibs.jsp" %>
<c:set var="isEdit" value="${not empty board.boardId}"/>
<c:set var="pageTitle" value="${boardType.title} ${isEdit ? '수정' : '글쓰기'}"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<c:set var="base" value="${ctx}/board/${boardType.path}"/>

<h2 class="page-title">${boardType.title} ${isEdit ? '수정' : '글쓰기'}</h2>

<section class="card">
    <form method="post" action="${base}/${isEdit ? 'update' : 'write'}.do" enctype="multipart/form-data" class="form" id="boardForm">
        <c:if test="${isEdit}">
            <input type="hidden" name="boardId" value="${board.boardId}">
        </c:if>

        <label for="title">제목 <em>*</em></label>
        <input type="text" id="title" name="title" value="<c:out value='${board.title}'/>" maxlength="200" required>

        <c:if test="${boardType.code == 'NOTICE' and loginUser.admin}">
            <label class="inline pin-check"><input type="checkbox" name="pinnedYn" value="Y" ${board.pinned ? 'checked' : ''}>
                주요 공지로 목록 맨 위에 고정</label>
        </c:if>

        <label for="content">내용 <em>*</em></label>
        <textarea id="content" name="content" rows="14" required><c:out value="${board.content}"/></textarea>

        <c:if test="${isEdit and not empty board.files}">
            <label>기존 첨부파일 <span class="muted small">(체크하면 삭제)</span></label>
            <ul class="file-list">
                <c:forEach var="f" items="${board.files}">
                    <li><label class="inline"><input type="checkbox" name="deleteFileIds" value="${f.fileId}">
                        <c:out value="${f.originalName}"/> <span class="muted small">(${f.fileSizeText})</span></label></li>
                </c:forEach>
            </ul>
        </c:if>

        <label for="uploadFiles">첨부파일 <span class="muted small">(최대 ${boardType.maxFiles}개, 파일당 10MB · jsp/exe 등 실행 파일 불가)</span></label>
        <p class="hint muted">본문에 <code>{{img:1}}</code> 처럼 쓰면 첫 번째 첨부 이미지가 그 위치에 보입니다. (jpg·png·gif)</p>
        <input type="file" id="uploadFiles" name="uploadFiles" multiple>

        <div class="mt form-actions">
            <c:choose>
                <c:when test="${isEdit}"><a class="btn btn-light" href="${base}/view.do?boardId=${board.boardId}">취소</a></c:when>
                <c:otherwise><a class="btn btn-light" href="${base}/list.do">취소</a></c:otherwise>
            </c:choose>
            <button type="submit" class="btn">${isEdit ? '수정' : '등록'}</button>
        </div>
    </form>
</section>

<script>
document.getElementById('boardForm').addEventListener('submit', function (e) {
    var files = document.getElementById('uploadFiles').files;
    for (var i = 0; i < files.length; i++) {
        if (files[i].size > 10 * 1024 * 1024) {
            e.preventDefault();
            alert('파일당 10MB 까지 올릴 수 있습니다: ' + files[i].name);
            return;
        }
    }
    if (!document.getElementById('title').value.trim() || !document.getElementById('content').value.trim()) {
        e.preventDefault();
        alert('제목과 내용을 입력해 주세요.');
    }
});
</script>
<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
