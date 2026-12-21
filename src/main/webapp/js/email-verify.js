/**
 * 이메일 인증번호 받기·확인 (화면 : member/emailVerify.jsp, 회원가입·아이디 찾기·비밀번호 찾기 공용)
 * 인증되면 #email 에서 'emailverified' 이벤트가 발생하고 detail 에 서버 응답이 담긴다.
 */
(function () {
    var email = document.getElementById('email');
    var sendBtn = document.getElementById('btnSendCode');
    var row = document.getElementById('emailCodeRow');
    var code = document.getElementById('emailCode');
    var verifyBtn = document.getElementById('btnVerifyCode');
    var timerText = document.getElementById('emailTimer');
    var msg = document.getElementById('emailMsg');
    var timer = null;
    var expiresAt = 0;
    var resendAt = 0;

    /** 이메일과 함께, data-extra 로 지정한 칸(비밀번호 찾기의 아이디)도 보낸다 */
    function params(more) {
        var data = Object.assign({ email: email.value.trim() }, more);
        var extra = email.dataset.extra;
        if (extra) data[extra] = document.getElementById(extra).value.trim();
        return data;
    }

    function show(ok, text) {
        msg.className = 'hint ' + (ok ? 'ok' : 'error');
        msg.textContent = text;
    }

    function post(url, data) {
        return fetch(CTX + url, { method: 'POST', body: new URLSearchParams(data) }).then(function (res) {
            if (!res.ok) throw new Error(res.status);
            return res.json();
        });
    }

    function stopTimer() {
        clearInterval(timer);
        timer = null;
    }

    function tick() {
        var left = Math.max(0, Math.ceil((expiresAt - Date.now()) / 1000));
        var wait = Math.max(0, Math.ceil((resendAt - Date.now()) / 1000));
        timerText.textContent = Math.floor(left / 60) + ':' + String(left % 60).padStart(2, '0');
        sendBtn.disabled = wait > 0;
        sendBtn.textContent = wait > 0 ? '다시 받기 (' + wait + '초)' : '다시 받기';
        if (left === 0) {
            stopTimer();
            verifyBtn.disabled = true;
            show(false, '인증번호가 만료되었습니다. 다시 받아 주세요.');
        }
    }

    /** 처음 상태로 (이메일을 바꿀 때) */
    function reset() {
        stopTimer();
        email.dataset.verified = 'false';
        email.readOnly = false;
        row.hidden = true;
        code.value = '';
        sendBtn.disabled = false;
        sendBtn.textContent = '인증번호 받기';
        msg.textContent = '';
    }

    function setVerified(text) {
        stopTimer();
        email.dataset.verified = 'true';
        email.readOnly = true;
        row.hidden = true;
        sendBtn.disabled = false;
        sendBtn.textContent = '이메일 변경';
        show(true, text);
    }

    function send() {
        var extra = email.dataset.extra && document.getElementById(email.dataset.extra);
        if (extra && !extra.value.trim()) {
            show(false, '아이디를 입력해 주세요.');
            extra.focus();
            return;
        }
        if (!email.value.trim() || !email.checkValidity()) {
            show(false, '이메일 주소를 올바르게 입력해 주세요. (예: name@example.com)');
            email.focus();
            return;
        }
        stopTimer();
        email.readOnly = true; // 보내는 동안 주소가 바뀌지 않게
        sendBtn.disabled = true;
        verifyBtn.disabled = true;
        show(true, '인증번호를 보내는 중입니다.');
        post(email.dataset.api + '/send.do', params())
            .then(function (data) {
                show(data.ok, data.message);
                if (!data.ok) return;
                row.hidden = false;
                code.value = '';
                code.focus();
                expiresAt = Date.now() + data.validSeconds * 1000;
                resendAt = Date.now() + data.resendSeconds * 1000;
                timer = setInterval(tick, 1000);
            })
            .catch(function () { show(false, '인증번호를 요청하지 못했습니다. 잠시 후 다시 시도해 주세요.'); })
            .then(function () {
                email.readOnly = false;
                sendBtn.disabled = false;
                verifyBtn.disabled = false;
                if (timer) tick();
            });
    }

    function verify() {
        if (verifyBtn.disabled) return;
        if (!/^\d{6}$/.test(code.value.trim())) {
            show(false, '인증번호 6자리를 숫자로 입력해 주세요.');
            return;
        }
        verifyBtn.disabled = true;
        email.readOnly = true;
        post(email.dataset.api + '/verify.do', params({ code: code.value.trim() }))
            .then(function (data) {
                if (data.ok) {
                    setVerified(data.message);
                    email.dispatchEvent(new CustomEvent('emailverified', { detail: data }));
                    return;
                }
                email.readOnly = false;
                show(false, data.message);
            })
            .catch(function () {
                email.readOnly = false;
                show(false, '확인하지 못했습니다. 잠시 후 다시 시도해 주세요.');
            })
            .then(function () { verifyBtn.disabled = false; });
    }

    sendBtn.addEventListener('click', function () {
        if (email.dataset.verified === 'true') { reset(); email.focus(); } else { send(); }
    });
    verifyBtn.addEventListener('click', verify);
    code.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') { e.preventDefault(); verify(); } // 가입 폼이 바로 제출되지 않게
    });
    email.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') { e.preventDefault(); if (!sendBtn.disabled && !email.readOnly) send(); }
    });
    // 주소를 고치면 앞에서 받은 번호는 쓸 수 없으므로 처음부터 다시
    email.addEventListener('input', reset);

    if (email.dataset.verified === 'true') setVerified('이메일 인증이 완료되었습니다.');
})();
