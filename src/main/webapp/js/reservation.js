/**
 * 예약 신청 화면
 *  - 날짜가 바뀌면 REST API(/api/facilities/{id}/slots?date=) 를 호출해 시간대 버튼을 그린다.
 *  - 시작 시간 → 끝 시간 순서로 눌러 연속된 구간을 선택한다.
 *  - 최종 중복 검사는 서버(트랜잭션 + 행 잠금)에서 다시 한다. 화면 검사는 편의용.
 */
(function () {
    var facilityId = document.getElementById('facilityId').value;
    var dateInput = document.getElementById('useDate');
    var grid = document.getElementById('slotGrid');
    var maxHours = parseInt(grid.getAttribute('data-max-hours'), 10);
    var selectedText = document.getElementById('selectedText');
    var startInput = document.getElementById('startTime');
    var endInput = document.getElementById('endTime');

    var slots = [];
    var startIdx = -1;
    var endIdx = -1;

    function loadSlots() {
        resetSelection();
        if (!dateInput.value) {
            grid.innerHTML = '<p class="muted">날짜를 선택해 주세요.</p>';
            return;
        }
        grid.innerHTML = '<p class="muted">불러오는 중…</p>';

        fetch(CTX + '/api/facilities/' + facilityId + '/slots?date=' + encodeURIComponent(dateInput.value), {
            headers: { 'Accept': 'application/json' }
        })
            .then(function (res) {
                return res.json().then(function (body) {
                    if (!res.ok) { throw new Error(body.message || '시간 정보를 불러오지 못했습니다.'); }
                    return body;
                });
            })
            .then(function (data) {
                slots = data.slots;
                render();
            })
            .catch(function (err) {
                grid.innerHTML = '';
                var p = document.createElement('p');
                p.className = 'hint error';
                p.textContent = err.message;
                grid.appendChild(p);
            });
    }

    function render() {
        grid.innerHTML = '';
        slots.forEach(function (s, i) {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'slot';
            btn.textContent = s.start + ' ~ ' + s.end;
            if (!s.available) {
                btn.disabled = true;
                btn.classList.add(s.reason === 'PAST' ? 'past' : 'reserved');
                btn.title = s.reason === 'PAST' ? '지난 시간' : '이미 예약된 시간';
            } else if (startIdx >= 0 && i >= startIdx && i <= (endIdx >= 0 ? endIdx : startIdx)) {
                btn.classList.add('selected');
            }
            btn.addEventListener('click', function () { onSlotClick(i); });
            grid.appendChild(btn);
        });
        updateSelection();
    }

    function onSlotClick(i) {
        // 처음 선택 / 이미 구간이 완성된 상태 / 앞쪽을 누른 경우 → 새 시작점
        if (startIdx < 0 || endIdx >= 0 || i < startIdx) {
            startIdx = i;
            endIdx = -1;
        } else {
            // 시작~끝 사이에 예약 불가 시간이 끼어 있으면 안 됨
            for (var k = startIdx; k <= i; k++) {
                if (!slots[k].available) {
                    alert('선택한 구간 중간에 예약할 수 없는 시간이 있습니다.');
                    return;
                }
            }
            if (i - startIdx + 1 > maxHours) {
                alert('1회 최대 ' + maxHours + '시간까지 신청할 수 있습니다.');
                return;
            }
            endIdx = i;
        }
        render();
    }

    function updateSelection() {
        if (startIdx < 0) {
            startInput.value = '';
            endInput.value = '';
            selectedText.textContent = '선택한 시간이 없습니다.';
            return;
        }
        var last = endIdx >= 0 ? endIdx : startIdx;
        startInput.value = slots[startIdx].start;
        endInput.value = slots[last].end;
        selectedText.textContent = '선택 : ' + dateInput.value + ' ' + startInput.value + ' ~ ' + endInput.value
            + ' (' + (last - startIdx + 1) + '시간)';
    }

    function resetSelection() {
        startIdx = -1;
        endIdx = -1;
        startInput.value = '';
        endInput.value = '';
    }

    dateInput.addEventListener('change', loadSlots);

    document.getElementById('reserveForm').addEventListener('submit', function (e) {
        if (!startInput.value || !endInput.value) {
            e.preventDefault();
            alert('이용 시간을 선택해 주세요.');
            return;
        }
        if (!document.getElementById('purpose').value.trim()) {
            e.preventDefault();
            alert('사용 목적을 입력해 주세요.');
        }
    });

    loadSlots();
})();
