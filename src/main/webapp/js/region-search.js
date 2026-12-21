/**
 * 지역(동) 선택 드롭다운에 검색칸을 붙인다. (화면 : common/regionSelect.jsp)
 *  - 원래의 <select> 는 숨겨 두고 값 전송에만 쓴다. 스크립트가 꺼져 있으면 <select> 가 그대로 보인다.
 *  - 한글을 자모로 풀어 비교하므로 입력 중인 글자(풍아 → 풍암동)와 초성(ㅍㅇ → 풍암동)으로도 찾는다.
 */
(function () {
    var select = document.getElementById('region');
    if (!select) return;

    /* ---------- 한글 비교 ---------- */
    var CHO = 'ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ'.split('');
    var JUNG = 'ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ'.split('');
    var JONG = ',ㄱ,ㄲ,ㄱㅅ,ㄴ,ㄴㅈ,ㄴㅎ,ㄷ,ㄹ,ㄹㄱ,ㄹㅁ,ㄹㅂ,ㄹㅅ,ㄹㅌ,ㄹㅍ,ㄹㅎ,ㅁ,ㅂ,ㅂㅅ,ㅅ,ㅆ,ㅇ,ㅈ,ㅊ,ㅋ,ㅌ,ㅍ,ㅎ'.split(',');
    var DOUBLE_VOWEL = { 'ㅘ': 'ㅗㅏ', 'ㅙ': 'ㅗㅐ', 'ㅚ': 'ㅗㅣ', 'ㅝ': 'ㅜㅓ', 'ㅞ': 'ㅜㅔ', 'ㅟ': 'ㅜㅣ', 'ㅢ': 'ㅡㅣ' };
    // 초성만 이어 치면 한글 입력기가 합쳐 버리는 글자 (ㄱㅅ → ㄳ)
    var MERGED = { 'ㄳ': 'ㄱㅅ', 'ㄵ': 'ㄴㅈ', 'ㄶ': 'ㄴㅎ', 'ㄺ': 'ㄹㄱ', 'ㄻ': 'ㄹㅁ', 'ㄼ': 'ㄹㅂ', 'ㄽ': 'ㄹㅅ', 'ㄾ': 'ㄹㅌ', 'ㄿ': 'ㄹㅍ', 'ㅀ': 'ㄹㅎ', 'ㅄ': 'ㅂㅅ' };

    function convert(text, choOnly) {
        return text.replace(/\s/g, '').split('').map(function (ch) {
            var code = ch.charCodeAt(0) - 0xAC00;
            if (code < 0 || code > 11171) return MERGED[ch] || ch;
            var cho = CHO[Math.floor(code / 588)];
            if (choOnly) return cho;
            var jung = JUNG[Math.floor(code % 588 / 28)];
            return cho + (DOUBLE_VOWEL[jung] || jung) + JONG[code % 28];
        }).join('');
    }

    /* ---------- 화면 만들기 ---------- */
    function el(tag, className, attrs) {
        var node = document.createElement(tag);
        node.className = className;
        Object.keys(attrs || {}).forEach(function (k) { node.setAttribute(k, attrs[k]); });
        return node;
    }

    var box = el('div', 'region-box');
    var button = el('button', 'region-button', { type: 'button', id: 'regionButton', 'aria-haspopup': 'listbox', 'aria-expanded': 'false' });
    var panel = el('div', 'region-panel');
    // name 이 없으므로 검색어는 서버로 전송되지 않는다
    var input = el('input', 'region-input', {
        type: 'text', placeholder: '동 이름 검색 (예: 풍암)', autocomplete: 'off', role: 'combobox',
        'aria-label': '동 이름 검색', 'aria-autocomplete': 'list', 'aria-expanded': 'true', 'aria-controls': 'regionList'
    });
    var list = el('div', 'region-list', { id: 'regionList', role: 'listbox', 'aria-label': '지역' });
    var empty = el('p', 'region-empty', { role: 'status' });
    panel.hidden = true;

    var items = [];
    var groups = [];
    var chosen = select.options[select.selectedIndex];

    function addItem(option, parent, groupName) {
        var node = el('div', 'region-item', { role: 'option', id: 'regionItem' + items.length, 'aria-selected': String(option === chosen) });
        node.textContent = option.text;
        parent.appendChild(node);
        var name = option.value || option.text;
        var item = { node: node, value: option.value, jamo: convert(name), cho: convert(name, true) };
        node.addEventListener('click', function () { choose(item); });
        items.push(item);
        return item;
    }

    Array.prototype.forEach.call(select.children, function (child) {
        if (child.tagName !== 'OPTGROUP') { addItem(child, list); return; }
        var group = el('div', 'region-group', { role: 'group', 'aria-label': child.label });
        var title = el('div', 'region-group-title', { 'aria-hidden': 'true' });
        title.textContent = child.label;
        group.appendChild(title);
        list.appendChild(group);
        groups.push({ node: group, items: Array.prototype.map.call(child.children, function (o) { return addItem(o, group); }) });
    });

    // 우산동처럼 여러 구에 있는 동이 있으므로 고른 뒤에는 "구 동" 으로 보여 준다
    button.textContent = select.value || chosen.text;
    panel.appendChild(input);
    panel.appendChild(list);
    panel.appendChild(empty);
    box.appendChild(button);
    box.appendChild(panel);
    select.parentNode.insertBefore(box, select);
    select.hidden = true;
    var label = document.querySelector('label[for="region"]');
    if (label) label.htmlFor = 'regionButton';

    /* ---------- 동작 ---------- */
    var active = null;

    function visibleItems() {
        return items.filter(function (i) { return !i.node.hidden; });
    }

    function setActive(item) {
        if (active) active.node.classList.remove('active');
        active = item || null;
        if (!active) { input.removeAttribute('aria-activedescendant'); return; }
        active.node.classList.add('active');
        input.setAttribute('aria-activedescendant', active.node.id);
        // 목록 안에서만 스크롤한다 (페이지는 움직이지 않게)
        var top = active.node.offsetTop, bottom = top + active.node.offsetHeight;
        if (top < list.scrollTop + 30) list.scrollTop = top - 30;
        else if (bottom > list.scrollTop + list.clientHeight) list.scrollTop = bottom - list.clientHeight;
    }

    function filter() {
        var word = input.value.trim();
        var choOnly = /^[ㄱ-ㅎ\d\s]*[ㄱ-ㅎ][ㄱ-ㅎ\d\s]*$/.test(word);
        var key = convert(word);
        items.forEach(function (i) {
            i.node.hidden = key !== '' && (choOnly ? i.cho : i.jamo).indexOf(key) < 0;
        });
        groups.forEach(function (g) {
            g.node.hidden = g.items.every(function (i) { return i.node.hidden; });
        });
        var shown = visibleItems();
        list.hidden = shown.length === 0;
        empty.hidden = shown.length > 0;
        empty.textContent = shown.length ? '' : '\u2018' + word + '\u2019에 맞는 동이 없습니다.';
        list.scrollTop = 0;
        setActive(key ? shown[0] : items.filter(function (i) { return i.value === select.value; })[0]);
    }

    function open() {
        panel.hidden = false;
        button.setAttribute('aria-expanded', 'true');
        input.value = '';
        filter();
        input.focus();
    }

    function close(returnFocus) {
        panel.hidden = true;
        button.setAttribute('aria-expanded', 'false');
        if (returnFocus) button.focus();
    }

    function choose(item) {
        select.value = item.value;
        close(true);
        select.form.submit();
    }

    button.addEventListener('click', function () { if (panel.hidden) open(); else close(); });
    button.addEventListener('keydown', function (e) {
        if (e.key === 'ArrowDown' && panel.hidden) { e.preventDefault(); open(); }
    });
    input.addEventListener('input', filter);
    input.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            // 한글 조합을 끝내는 Enter 는 선택으로 보지 않는다
            if (!e.isComposing && active) choose(active);
        } else if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
            e.preventDefault();
            if (e.isComposing) return;
            var shown = visibleItems();
            var next = shown.indexOf(active) + (e.key === 'ArrowDown' ? 1 : -1);
            if (shown.length) setActive(shown[Math.max(0, Math.min(shown.length - 1, next))]);
        } else if (e.key === 'Escape') {
            e.preventDefault();
            close(true);
        }
    });
    document.addEventListener('mousedown', function (e) { if (!box.contains(e.target)) close(); });
    box.addEventListener('focusout', function (e) { if (e.relatedTarget && !box.contains(e.relatedTarget)) close(); });
})();
