package com.tour.controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.tour.dao.MemberDAO;
import com.tour.dto.MemberDTO;
import com.tour.util.SecurityUtil;
import com.tour.util.ValidationUtil;
import com.tour.util.WebUtil;

@WebServlet("/login.do")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final MemberDAO memberDAO = new MemberDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String id = WebUtil.trim(req.getParameter("memberId"));
        String pw = req.getParameter("memberPw"); // 비밀번호는 trim 하지 않는다

        // 서버 측 입력 검증 (JS 검증을 우회한 요청 방어)
        if (!ValidationUtil.isValidId(id) || !ValidationUtil.isValidPw(pw)) {
            WebUtil.alertAndGo(resp, "아이디는 영문/숫자, 비밀번호는 영문/숫자/특수기호만 입력할 수 있습니다.", "login.jsp");
            return;
        }

        try {
            MemberDTO member = memberDAO.findById(id);

            // 1) 아이디가 존재하지 않음
            if (member == null) {
                WebUtil.alertAndGo(resp, "회원이 존재하지 않습니다.", "login.jsp");
                return;
            }
            // 2) 비밀번호 불일치 (암호화 후 비교)
            if (!SecurityUtil.matches(pw, member.getMemberPw())) {
                WebUtil.alertAndGo(resp, "아이디 혹은 비밀번호가 틀렸습니다.", "login.jsp");
                return;
            }

            // 3) 로그인 성공: 기존 세션 폐기 후 새 세션 발급 (세션 고정 공격 방지)
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            member.setMemberPw(null); // 세션에 해시값을 남기지 않는다
            session.setAttribute("loginMember", member);
            session.setMaxInactiveInterval(30 * 60);

            resp.sendRedirect(req.getContextPath() + "/first.jsp");

        } catch (SQLException e) {
            e.printStackTrace();
            WebUtil.alertAndGo(resp, "서버 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.", "login.jsp");
        }
    }
}
