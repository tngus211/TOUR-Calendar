package com.tour.util;

import java.util.regex.Pattern;

/** 서버 측 입력 검증 (JavaScript 검증과 동일한 규칙) */
public final class ValidationUtil {

    /** ID: 영어(대소문자) + 숫자만 */
    private static final Pattern ID_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$");

    /** PW: 영어(대소문자) + 숫자 + 특수기호만 (한글/공백 불가) */
    private static final Pattern PW_PATTERN =
            Pattern.compile("^[a-zA-Z0-9!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]+$");

    private ValidationUtil() {}

    public static boolean isValidId(String id) {
        return id != null && id.length() <= 50 && ID_PATTERN.matcher(id).matches();
    }

    public static boolean isValidPw(String pw) {
        return pw != null && pw.length() <= 50 && PW_PATTERN.matcher(pw).matches();
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
