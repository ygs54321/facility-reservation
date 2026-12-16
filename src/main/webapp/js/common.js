/** 공통 페이징 : #searchForm 의 검색 조건을 유지한 채 페이지 이동 */
function goPage(pageNo) {
    var form = document.getElementById('searchForm');
    if (!form) { return; }
    form.pageIndex.value = pageNo;
    form.submit();
}

/* 성공 알림은 4초 뒤 자동으로 닫기 */
document.addEventListener('DOMContentLoaded', function () {
    var ok = document.querySelector('.alert-success');
    if (ok) {
        setTimeout(function () { ok.style.display = 'none'; }, 4000);
    }
});
