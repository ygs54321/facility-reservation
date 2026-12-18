/**
 * 시설 상세 : 월별 예약 현황 달력
 *  - GET /api/facilities/{id}/calendar?month=yyyy-MM (JSON)
 *  - 예약가능 / 대기접수 날짜를 누르면 해당 날짜로 예약 신청 화면 이동
 */
(function () {
    var root = document.getElementById('facilityCalendar');
    if (!root) { return; }

    var facilityId = root.getAttribute('data-facility-id');
    var reserveUrl = root.getAttribute('data-reserve-url');
    var titleEl = root.querySelector('.fcal-title');
    var bodyEl = root.querySelector('tbody');
    var msgEl = root.querySelector('.fcal-msg');

    var LABEL = { AVAILABLE: '예약가능', PENDING: '대기접수', FULL: '예약불가' };

    if (root.getAttribute('data-active') !== 'true') {
        root.querySelector('.fcal-table').style.display = 'none';
        root.querySelector('.fcal-head').style.display = 'none';
        msgEl.textContent = '현재 예약을 받지 않는 시설입니다.';
        return;
    }

    var now = new Date();
    var year = now.getFullYear();
    var month = now.getMonth() + 1; // 1~12

    function pad(n) { return (n < 10 ? '0' : '') + n; }

    function load() {
        var ym = year + '-' + pad(month);
        titleEl.textContent = year + '년 ' + pad(month) + '월';
        msgEl.textContent = '불러오는 중…';
        bodyEl.innerHTML = '';

        fetch(CTX + '/api/facilities/' + facilityId + '/calendar?month=' + ym, { headers: { 'Accept': 'application/json' } })
            .then(function (res) {
                return res.json().then(function (body) {
                    if (!res.ok) { throw new Error(body.message || '달력을 불러오지 못했습니다.'); }
                    return body;
                });
            })
            .then(function (data) {
                msgEl.textContent = '';
                render(data);
            })
            .catch(function (err) { msgEl.textContent = err.message; });
    }

    function render(data) {
        var days = data.days;
        // 1일의 요일 : dayOfWeek 1=월 ... 7=일 → 일요일 시작 달력의 칸 번호(0~6)
        var offset = days[0].dayOfWeek % 7;
        var cells = [];
        var i;
        for (i = 0; i < offset; i++) { cells.push(null); }
        days.forEach(function (d) { cells.push(d); });
        while (cells.length % 7 !== 0) { cells.push(null); }

        for (i = 0; i < cells.length; i += 7) {
            var tr = document.createElement('tr');
            for (var j = 0; j < 7; j++) {
                tr.appendChild(cell(cells[i + j], j, data.today));
            }
            bodyEl.appendChild(tr);
        }
    }

    function cell(d, col, today) {
        var td = document.createElement('td');
        if (col === 0) { td.classList.add('sun'); }
        if (col === 6) { td.classList.add('sat'); }
        if (!d) { td.classList.add('empty'); return td; }

        if (d.date === today) { td.classList.add('today'); }
        if (d.status === 'PAST' || d.status === 'NOT_OPEN') { td.classList.add('disabled'); }

        var num = document.createElement('div');
        num.className = 'fcal-day' + (d.holiday ? ' holiday' : '');
        num.textContent = pad(d.day);
        td.appendChild(num);

        if (d.holiday) {
            var h = document.createElement('div');
            h.className = 'fcal-holiday';
            h.textContent = d.holiday;
            h.title = d.holiday;
            td.appendChild(h);
        }

        if (LABEL[d.status]) {
            var clickable = d.status !== 'FULL';
            var badge = document.createElement(clickable ? 'a' : 'span');
            badge.className = 'fcal-chip st-' + d.status;
            badge.textContent = LABEL[d.status];
            if (clickable) {
                badge.href = reserveUrl + d.date;
                badge.title = d.date + ' 예약 신청 (잔여 ' + d.free + '시간)';
            }
            td.appendChild(badge);

            var info = document.createElement('div');
            info.className = 'fcal-info';
            info.textContent = '잔여 ' + d.free + '/' + d.total;
            if (d.pending) { info.title = '승인 대기 ' + d.pending + '건'; }
            td.appendChild(info);
        } else if (d.status === 'NOT_OPEN') {
            td.title = '아직 신청 기간이 아닙니다.';
        }
        return td;
    }

    root.querySelectorAll('.fcal-nav').forEach(function (btn) {
        btn.addEventListener('click', function () {
            month += parseInt(btn.getAttribute('data-move'), 10);
            if (month < 1) { month = 12; year--; }
            if (month > 12) { month = 1; year++; }
            load();
        });
    });

    load();
})();
