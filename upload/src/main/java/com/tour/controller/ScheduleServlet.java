package com.tour.controller;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.tour.dao.ScheduleDAO;
import com.tour.dao.SpotDAO;
import com.tour.dto.MemberDTO;
import com.tour.dto.ScheduleDTO;
import com.tour.util.WebUtil;

/** schedule.jsp : 여행 일정 / 즐겨찾기 CRUD (로그인 필수, 항상 본인 데이터만 처리) */
@WebServlet("/schedule.do")
public class ScheduleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final SpotDAO spotDAO = new SpotDAO();

    // ------------------------------ Read ------------------------------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        MemberDTO member = WebUtil.getLoginMember(req);
        if (member == null) {
            WebUtil.alertAndGo(resp, "로그인이 필요한 기능입니다.", "login.jsp");
            return;
        }

        boolean favOnly = "Y".equals(req.getParameter("fav"));
        try {
            List<ScheduleDTO> schedules = scheduleDAO.findByMember(member.getMemberNo(), favOnly);
            req.setAttribute("schedules", schedules);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("schedules", Collections.emptyList());
            req.setAttribute("errorMsg", "일정을 불러오지 못했습니다. DB 연결 정보를 확인하세요.");
        }
        req.setAttribute("favOnly", favOnly);
        req.setAttribute("loaded", Boolean.TRUE);
        req.getRequestDispatcher("/schedule.jsp").forward(req, resp);
    }

    // ------------------- Create / Update / Delete -------------------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        MemberDTO member = WebUtil.getLoginMember(req);
        if (member == null) {
            WebUtil.alertAndGo(resp, "로그인이 필요한 기능입니다.", "login.jsp");
            return;
        }

        String action = WebUtil.trim(req.getParameter("action"));
        String message;
        try {
            switch (action) {
                case "add":
                    message = add(req, member);
                    break;
                case "update":
                    message = update(req, member);
                    break;
                case "toggleFav":
                    message = toggleFav(req, member);
                    break;
                case "delete":
                    message = delete(req, member);
                    break;
                default:
                    message = "잘못된 요청입니다.";
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            message = "입력값이 올바르지 않습니다. 날짜와 항목을 다시 확인해 주세요.";
        } catch (SQLException e) {
            e.printStackTrace();
            message = "처리 중 DB 오류가 발생했습니다.";
        }

        WebUtil.flash(req.getSession(), message);
        resp.sendRedirect(req.getContextPath() + "/schedule.do"); // PRG 패턴: 새로고침 시 중복 등록 방지
    }

    private String add(HttpServletRequest req, MemberDTO member) throws SQLException {
        int spotId = Integer.parseInt(req.getParameter("spotId"));
        Date visitDate = Date.valueOf(LocalDate.parse(WebUtil.trim(req.getParameter("visitDate"))));
        String memo = cutMemo(req.getParameter("memo"));

        if (spotDAO.findById(spotId) == null) {
            return "존재하지 않는 관광지/축제입니다.";
        }

        ScheduleDTO s = new ScheduleDTO();
        s.setMemberNo(member.getMemberNo());
        s.setSpotId(spotId);
        s.setVisitDate(visitDate);
        s.setMemo(memo);
        s.setFavorite("Y".equals(req.getParameter("favorite")));
        scheduleDAO.insert(s);
        return "일정에 담았습니다.";
    }

    private String update(HttpServletRequest req, MemberDTO member) throws SQLException {
        int scheduleId = Integer.parseInt(req.getParameter("scheduleId"));
        Date visitDate = Date.valueOf(LocalDate.parse(WebUtil.trim(req.getParameter("visitDate"))));
        String memo = cutMemo(req.getParameter("memo"));
        boolean favorite = "Y".equals(req.getParameter("favorite"));

        int rows = scheduleDAO.update(scheduleId, member.getMemberNo(), visitDate, memo, favorite);
        return rows > 0 ? "일정을 수정했습니다." : "수정할 일정을 찾을 수 없습니다.";
    }

    private String toggleFav(HttpServletRequest req, MemberDTO member) throws SQLException {
        int scheduleId = Integer.parseInt(req.getParameter("scheduleId"));
        int rows = scheduleDAO.toggleFavorite(scheduleId, member.getMemberNo());
        return rows > 0 ? "즐겨찾기 상태를 변경했습니다." : "일정을 찾을 수 없습니다.";
    }

    private String delete(HttpServletRequest req, MemberDTO member) throws SQLException {
        int scheduleId = Integer.parseInt(req.getParameter("scheduleId"));
        int rows = scheduleDAO.delete(scheduleId, member.getMemberNo());
        return rows > 0 ? "일정을 삭제했습니다." : "삭제할 일정을 찾을 수 없습니다.";
    }

    private String cutMemo(String memo) {
        String m = WebUtil.trim(memo);
        return m.length() > 255 ? m.substring(0, 255) : m;
    }
}