/**
 * 로그인/회원가입 입력 검증 (실시간 차단 + 제출 시 최종 검증)
 *  - ID : 영어(대소문자) + 숫자만
 *  - PW : 영어(대소문자) + 숫자 + 특수기호만 (한글/공백 차단)
 * 서버(ValidationUtil)에서도 동일한 규칙으로 다시 검증한다.
 */
const TourValidate = (function () {
    'use strict';

    const ID_REGEX = /^[a-zA-Z0-9]+$/;
    const PW_REGEX = /^[a-zA-Z0-9!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]+$/;

    const ID_INVALID_CHARS = /[^a-zA-Z0-9]/g;
    const PW_INVALID_CHARS = /[^a-zA-Z0-9!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/g;

    const ID_MESSAGE = '아이디는 영문(대소문자)과 숫자만 입력할 수 있습니다.';
    const PW_MESSAGE = '비밀번호는 영문, 숫자, 특수기호만 입력할 수 있습니다. (한글/공백 불가)';

    function bind(input, msgEl, invalidChars, message) {
        if (!input) return;
        let composing = false;   // 한글 IME 조합 중에는 지우지 않고, 조합이 끝난 뒤 검사

        function check() {
            const cleaned = input.value.replace(invalidChars, '');
            if (cleaned !== input.value) {
                input.value = cleaned;
                if (msgEl) msgEl.textContent = message;
            } else if (msgEl) {
                msgEl.textContent = '';
            }
        }

        input.addEventListener('compositionstart', function () { composing = true; });
        input.addEventListener('compositionend', function () { composing = false; check(); });
        input.addEventListener('input', function () { if (!composing) check(); });
    }

    return {
        ID_MESSAGE: ID_MESSAGE,
        PW_MESSAGE: PW_MESSAGE,
        isValidId: function (v) { return ID_REGEX.test(v); },
        isValidPw: function (v) { return PW_REGEX.test(v); },
        bindId: function (input, msgEl) { bind(input, msgEl, ID_INVALID_CHARS, ID_MESSAGE); },
        bindPw: function (input, msgEl) { bind(input, msgEl, PW_INVALID_CHARS, PW_MESSAGE); }
    };
})();
