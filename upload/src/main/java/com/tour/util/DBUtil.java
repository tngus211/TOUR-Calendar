package com.tour.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC MySQL 커넥션 유틸.
 * 접속 정보(db.url / db.username / db.password)는 config.properties 에서 읽는다.
 */
public final class DBUtil {

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC 드라이버를 찾을 수 없습니다. pom.xml 의존성을 확인하세요.", e);
        }
    }

    private DBUtil() {}

    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(
                    ApiConfig.getRequired("db.url"),
                    ApiConfig.getRequired("db.username"),
                    ApiConfig.get("db.password") == null ? "" : ApiConfig.get("db.password"));
        } catch (IllegalStateException e) {
            // 설정 파일 문제도 SQLException 으로 바꿔서 서블릿의 기존 예외 처리(화면 안내)가 동작하게 한다
            throw new SQLException(e.getMessage(), e);
        }
    }
}
