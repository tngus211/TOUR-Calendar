package com.tour.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.tour.dao.MemberDAO;
import com.tour.dto.MemberDTO;
import com.tour.util.SecurityUtil;
import com.tour.util.ValidationUtil;
import com.tour.util.WebUtil;

@WebServlet("/signup.do")
public class SignUpServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final int PW_MIN_LENGTH = 4;
    private final MemberDAO memberDAO = new MemberDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/signfor.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String name = WebUtil.trim(req.getParameter("memberName"));
        String id = WebUtil.trim(req.getParameter("memberId"));
        String pw = req.getParameter("memberPw");

        if (name.isEmpty() || name.length() > 50) {
            WebUtil.alertAndGo(resp, "이름을 1~50자로 입력해 주세요.", "signfor.jsp");
            return;
        }
        if (!ValidationUtil.isValidId(id)) {
            WebUtil.alertAndGo(resp, "아이디는 영문(대소문자)과 숫자만 입력할 수 있습니다.", "signfor.jsp");
            return;
        }
        if (!ValidationUtil.isValidPw(pw)) {
            WebUtil.alertAndGo(resp, "비밀번호는 영문, 숫자, 특수기호만 입력할 수 있습니다.", "signfor.jsp");
            return;
        }
        if (pw.length() < PW_MIN_LENGTH) {
            WebUtil.alertAndGo(resp, "비밀번호는 " + PW_MIN_LENGTH + "자 이상이어야 합니다.", "signfor.jsp");
            return;
        }

        try {
            if (memberDAO.existsById(id)) {
                WebUtil.alertAndGo(resp, "이미 사용 중인 아이디입니다.", "signfor.jsp");
                return;
            }

            MemberDTO m = new MemberDTO();
            m.setMemberId(id);
            m.setMemberName(name);
            m.setMemberPw(SecurityUtil.encryptSHA256(pw)); // 평문 대신 암호화된 문자열 저장
            memberDAO.insert(m);

            WebUtil.alertAndGo(resp, "회원가입이 완료되었습니다. 로그인해 주세요.", "login.jsp");

        } catch (SQLIntegrityConstraintViolationException e) {
            // existsById 확인 직후 동시에 같은 아이디로 가입한 경우
            WebUtil.alertAndGo(resp, "이미 사용 중인 아이디입니다.", "signfor.jsp");
        } catch (SQLException e) {
            e.printStackTrace();
            WebUtil.alertAndGo(resp, "서버 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.", "signfor.jsp");
        }
    }
}
