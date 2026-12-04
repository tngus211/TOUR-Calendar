package com.tour.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.tour.dao.SpotDAO;
import com.tour.dao.WeatherDAO;
import com.tour.dto.SpotDTO;
import com.tour.dto.WeatherDTO;
import com.tour.util.AreaUtil;

/** first.jsp 에 필요한 데이터(날씨 카드 + 랜덤 진행/예정 축제)를 바인딩 */
@WebServlet("/first.do")
public class FirstServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String DEFAULT_AREA = "1"; // 서울
    private final WeatherDAO weatherDAO = new WeatherDAO();
    private final SpotDAO spotDAO = new SpotDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String area = req.getParameter("area");
        if (!AreaUtil.isValidCode(area)) {
            area = DEFAULT_AREA;
        }

        try {
            List<WeatherDTO> weatherList = weatherDAO.findAll();
            WeatherDTO weather = weatherDAO.findByAreaCode(area);
            // 선택한 지역 날씨가 없으면 저장된 첫 번째 지역으로 대체
            if (weather == null && !weatherList.isEmpty()) {
                weather = weatherList.get(0);
            }
            List<SpotDTO> festivals = spotDAO.findRandomActiveFestivals(3);

            req.setAttribute("weatherList", weatherList);
            req.setAttribute("weather", weather);
            req.setAttribute("festivals", festivals);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("weatherList", Collections.emptyList());
            req.setAttribute("festivals", Collections.emptyList());
            req.setAttribute("errorMsg", "데이터를 불러오지 못했습니다. DB 연결 정보(DBUtil)와 테이블 생성 여부를 확인하세요.");
        }

        req.setAttribute("loaded", Boolean.TRUE);
        req.getRequestDispatcher("/first.jsp").forward(req, resp);
    }
}
