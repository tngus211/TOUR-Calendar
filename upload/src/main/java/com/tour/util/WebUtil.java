package com.tour.util;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.tour.dto.MemberDTO;

/** 서블릿 공통 도우미 (alert 출력, 로그인 회원 조회, 1회성 안내 메시지) */
public final class WebUtil {

    private WebUtil() {}

    /** JavaScript alert 를 띄운 뒤 지정한 주소로 이동 */
    public static void alertAndGo(HttpServletResponse resp, String message, String url) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"></head><body><script>");
        out.println("alert('" + escapeJs(message) + "');");
        out.println("location.href='" + escapeJs(url) + "';");
        out.println("</script></body></html>");
        out.flush();
    }

    /** JavaScript 문자열 리터럴 안에 안전하게 넣기 위한 이스케이프 */
    public static String escapeJs(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '\'': sb.append("\\'"); break;
                case '"': sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': break;
                case '<': sb.append("\\u003c"); break;
                case '>': sb.append("\\u003e"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    /** 세션에 로그인한 회원이 있으면 반환, 없으면 null */
    public static MemberDTO getLoginMember(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        Object o = session.getAttribute("loginMember");
        return (o instanceof MemberDTO) ? (MemberDTO) o : null;
    }

    /** 다음 화면 상단에 1회 표시할 안내 메시지 (Header.jsp 에서 출력 후 제거) */
    public static void flash(HttpSession session, String message) {
        session.setAttribute("flashMsg", message);
    }
}
