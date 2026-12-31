/*
 * 입력 칸 검사 (회원가입, 비밀번호 재설정 공용)
 * 네이버 가입 화면처럼 칸을 벗어날 때 검사하고, 결과는 팝업 대신 칸 아래 문구로 보여 준다.
 * 경고가 한 번 뜬 칸은 고치는 대로 다시 검사해 문구를 바꾼다.
 */
var FormCheck = (function () {
    var REQUIRED = '필수 정보입니다.';
    /* 서버(MemberServiceImpl.PASSWORD)와 같은 규칙: 영문과 특수문자를 포함해 8~20자, 공백 없음 */
    var PW_RULE = /^(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\s])\S{8,20}$/;
    var PW_TEXT = '8~20자의 영문, 특수문자를 함께 사용해 주세요. (공백 불가)';
    var PW_MISMATCH = '비밀번호가 일치하지 않습니다.';

    /** text 가 비어 있으면 문구를 지운다. ok 면 초록, 아니면 빨강 */
    function show(msg, text, ok) {
        msg.className = text ? 'hint ' + (ok ? 'ok' : 'error') : 'hint';
        msg.textContent = text || '';
    }

    /**
     * check(값) 은 문제가 없으면 '' 를, 있으면 경고 문구를 돌려준다.
     * 돌려주는 함수를 부르면 바로 검사하고, 문제가 있으면 그 칸을, 없으면 null 을 돌려준다.
     */
    function field(input, msg, check) {
        function run() {
            var err = check(input.value);
            if (err) {
                show(msg, err);
            } else if (msg.classList.contains('error')) {
                show(msg, ''); // 초록 안내(인증 완료 등)는 남겨 둔다
            }
            return err ? input : null;
        }
        input.addEventListener('blur', run);
        input.addEventListener('input', function () {
            if (msg.classList.contains('error') && msg.textContent) { run(); }
        });
        return run;
    }

    /** 비밀번호 안전도: 규칙에 맞지 않으면 사용불가, 맞으면 섞은 문자 종류와 길이로 보통/안전 */
    function passwordLevel(v) {
        if (!v) { return null; }
        if (!PW_RULE.test(v)) { return { text: '사용불가', cls: 'bad' }; }
        var kinds = [/[a-z]/, /[A-Z]/, /\d/, /[^A-Za-z0-9\s]/].filter(function (r) { return r.test(v); }).length;
        return kinds >= 3 && v.length >= 10 ? { text: '안전', cls: 'good' } : { text: '보통', cls: 'mid' };
    }

    /** 비밀번호 + 비밀번호 확인. 돌려주는 함수는 두 칸을 모두 검사하고 먼저 고칠 칸을 돌려준다 */
    function password(pw, confirm, pwMsg, confirmMsg, levelEl) {
        var checkPw = field(pw, pwMsg, function (v) {
            return !v ? REQUIRED : (PW_RULE.test(v) ? '' : PW_TEXT);
        });
        var checkConfirm = field(confirm, confirmMsg, function (v) {
            return !v ? REQUIRED : (v === pw.value ? '' : PW_MISMATCH);
        });

        function updateLevel() {
            if (!levelEl) { return; }
            var level = passwordLevel(pw.value);
            levelEl.textContent = level ? level.text : '';
            levelEl.className = 'pw-level' + (level ? ' ' + level.cls : '');
        }
        pw.addEventListener('input', function () {
            updateLevel();
            if (confirm.value) { checkConfirm(); } // 확인까지 입력한 뒤 비밀번호를 고친 경우
        });
        updateLevel();

        return function () {
            var a = checkPw();
            var b = checkConfirm();
            return a || b;
        };
    }

    /* ---------- 눈 표시 : .pw-wrap 안의 비밀번호 칸 오른쪽 끝에 붙여, 누르면 입력한 글자를 보여 준다 ---------- */
    var ICON_OPEN = '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2" '
        + 'stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">'
        + '<path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7S1 12 1 12z"/><circle cx="12" cy="12" r="3"/></svg>';
    var ICON_SHUT = ICON_OPEN.replace('</svg>', '<line x1="3" y1="3" x2="21" y2="21"/></svg>');

    function addEye(wrap) {
        var input = wrap.querySelector('input');
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'pw-toggle';
        function render(visible) {
            input.type = visible ? 'text' : 'password';
            btn.innerHTML = visible ? ICON_OPEN : ICON_SHUT;
            btn.setAttribute('aria-pressed', String(visible));
            btn.setAttribute('aria-label', visible ? '비밀번호 숨기기' : '비밀번호 보기');
            btn.title = visible ? '비밀번호 숨기기' : '비밀번호 보기';
        }
        // 누를 때 칸에서 커서가 빠지지 않게 (빠지면 칸을 벗어난 것으로 보고 검사 문구가 뜬다)
        btn.addEventListener('mousedown', function (e) { e.preventDefault(); });
        btn.addEventListener('click', function () { render(input.type === 'password'); });
        // 보이게 둔 채 제출해도 브라우저가 비밀번호로 저장하도록 보내기 직전에 다시 가린다
        if (input.form) { input.form.addEventListener('submit', function () { render(false); }); }
        render(false);
        wrap.appendChild(btn);
    }
    Array.prototype.forEach.call(document.querySelectorAll('.pw-wrap'), addEye);

    return { REQUIRED: REQUIRED, show: show, field: field, password: password };
})();
