package com.tour.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 비밀번호 SHA-256 암호화 유틸.
 * 저장 형식: "솔트(hex 32자)$해시(hex 64자)"  → member_pw VARCHAR(255)에 충분히 들어감.
 * 같은 비밀번호라도 가입할 때마다 해시값이 달라지며(솔트), 해시를 10,000번 반복해 무차별 대입을 어렵게 한다.
 */
public final class SecurityUtil {

    private static final int SALT_BYTES = 16;
    private static final int ITERATIONS = 10_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SecurityUtil() {}

    /** 평문 비밀번호 → "솔트$SHA-256 해시" 문자열 (회원가입 시 사용) */
    public static String encryptSHA256(String plain) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return toHex(salt) + "$" + hash(plain, salt);
    }

    /** 입력한 평문 비밀번호가 DB에 저장된 값과 일치하는지 검사 (로그인 시 사용) */
    public static boolean matches(String plain, String stored) {
        if (plain == null || stored == null) return false;
        int idx = stored.indexOf('$');
        if (idx <= 0) return false;
        try {
            byte[] salt = fromHex(stored.substring(0, idx));
            String expected = stored.substring(idx + 1);
            String actual = hash(plain, salt);
            // 타이밍 공격 방지를 위한 상수 시간 비교
            return MessageDigest.isEqual(
                    actual.getBytes(StandardCharsets.UTF_8),
                    expected.getBytes(StandardCharsets.UTF_8));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String hash(String plain, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            for (int i = 1; i < ITERATIONS; i++) {
                digest = md.digest(digest);   // digest() 호출 후 내부 상태는 자동 초기화됨
            }
            return toHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 알고리즘을 사용할 수 없습니다.", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        if (hex.length() % 2 != 0) throw new NumberFormatException("odd length");
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
