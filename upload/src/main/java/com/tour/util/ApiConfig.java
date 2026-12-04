package com.tour.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * config.properties 로더.
 * API 키 / End Point / DB 접속 정보를 소스 코드가 아닌 외부 설정 파일에서 읽어 온다.
 * (config.properties 는 .gitignore 로 Git 에서 제외되므로 키가 GitHub 에 올라가지 않는다)
 */
public final class ApiConfig {

    private static final String FILE_NAME = "config.properties";
    private static final String PLACEHOLDER_PREFIX = "YOUR_";

    private static Properties props;   // 최초 사용 시 1회 로딩

    private ApiConfig() {}

    private static synchronized Properties load() {
        if (props != null) return props;

        // 클래스패스(WEB-INF/classes)에서 config.properties 를 찾는다
        InputStream in = ApiConfig.class.getClassLoader().getResourceAsStream(FILE_NAME);
        if (in == null) {
            throw new IllegalStateException(FILE_NAME + " 파일을 찾을 수 없습니다. "
                    + "src/main/resources/config.properties.example 을 복사해 config.properties 를 만든 뒤 "
                    + "값을 채우고, 프로젝트를 Maven > Update Project 해 주세요.");
        }
        Properties p = new Properties();
        try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            throw new IllegalStateException(FILE_NAME + " 를 읽는 중 오류가 발생했습니다: " + e.getMessage(), e);
        }
        props = p;
        return props;
    }

    /** 값 조회 (없으면 null). 앞뒤 공백은 제거한다. */
    public static String get(String key) {
        String v = load().getProperty(key);
        return v == null ? null : v.trim();
    }

    /** 필수 값 조회: 없거나 비어 있으면 IllegalStateException */
    public static String getRequired(String key) {
        String v = get(key);
        if (v == null || v.isEmpty()) {
            throw new IllegalStateException(FILE_NAME + " 에 '" + key + "' 값이 없습니다.");
        }
        return v;
    }

    /** 키가 실제 값으로 채워져 있는지 (비어 있거나 YOUR_API_KEY_HERE 같은 자리표시자면 false) */
    public static boolean isConfigured(String key) {
        String v = get(key);
        return v != null && !v.isEmpty() && !v.startsWith(PLACEHOLDER_PREFIX);
    }
}
