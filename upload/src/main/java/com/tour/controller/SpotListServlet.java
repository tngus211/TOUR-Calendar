package com.tour.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

/** main.jsp : 날씨 연동 추천 + 지역/구분/테마/상태/키워드 검색 + 정렬 + 페이징 */
@WebServlet("/spots.do")
public class SpotListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 12;
    private final SpotDAO spotDAO = new SpotDAO();
    private final WeatherDAO weatherDAO = new WeatherDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // ---- 파라미터 정규화 (허용된 값만 통과) ----
        String area = req.getParameter("area");
        if (area == null) {
            area = "1"; // 처음 접속하면 서울
        } else if (!"ALL".equals(area) && !AreaUtil.isValidCode(area)) {
            area = "ALL";
        }
        String type = pick(req.getParameter("type"), "ALL", "SPOT", "FESTIVAL");
        String theme = pick(req.getParameter("theme"), "ALL", "INDOOR", "OUTDOOR");
        String status = pick(req.getParameter("status"), "ALL", "ONGOING", "UPCOMING", "ENDED");
        String sort = pick(req.getParameter("sort"), "recommend", "latest", "name", "deadline");
        boolean fit = "Y".equals(req.getParameter("fit"));
        String q = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        if (q.length() > 50) q = q.substring(0, 50);

        int page = 1;
        try {
            page = Math.max(1, Integer.parseInt(req.getParameter("page")));
        } catch (NumberFormatException e) {
            page = 1;
        }

        try {
            // ---- 날씨 기반 추천 유형 결정 ----
            WeatherDTO weather = "ALL".equals(area) ? null : weatherDAO.findByAreaCode(area);
            String recommendedType = (weather == null) ? null : weather.getRecommendedType();

            // "날씨 맞춤만 보기"를 켜면 추천 유형으로 테마를 고정
            String themeFilter = theme;
            if (fit && recommendedType != null) {
                themeFilter = recommendedType;
            }

            int total = spotDAO.count(area, type, themeFilter, status, q);
            int totalPages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
            if (page > totalPages) page = totalPages;

            List<SpotDTO> spots = spotDAO.search(area, type, themeFilter, status, q, sort,
                    recommendedType, (page - 1) * PAGE_SIZE, PAGE_SIZE);

            // 추천 배지 표시용 플래그
            if (recommendedType != null) {
                for (SpotDTO s : spots) {
                    s.setRecommended(recommendedType.equals(s.getSpotType()));
                }
            }

            Map<String, String> f = new LinkedHashMap<>();
            f.put("area", area);
            f.put("type", type);
            f.put("theme", theme);
            f.put("status", status);
            f.put("sort", sort);
            f.put("fit", fit ? "Y" : "");
            f.put("q", q);

            req.setAttribute("spots", spots);
            req.setAttribute("weather", weather);
            req.setAttribute("recommendedType", recommendedType);
            req.setAttribute("f", f);
            req.setAttribute("curPage", page);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("totalCount", total);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("spots", Collections.emptyList());
            req.setAttribute("f", defaultFilter());
            req.setAttribute("curPage", 1);
            req.setAttribute("totalPages", 1);
            req.setAttribute("totalCount", 0);
            req.setAttribute("errorMsg", "데이터를 불러오지 못했습니다. DB 연결 정보(DBUtil)와 테이블 생성 여부를 확인하세요.");
        }

        req.setAttribute("areas", AreaUtil.getAll());
        req.setAttribute("loaded", Boolean.TRUE);
        req.getRequestDispatcher("/main.jsp").forward(req, resp);
    }

    /** value 가 허용 목록에 있으면 그대로, 아니면 첫 번째 값(기본값) */
    private String pick(String value, String... allowed) {
        for (String a : allowed) {
            if (a.equals(value)) return value;
        }
        return allowed[0];
    }

    private Map<String, String> defaultFilter() {
        Map<String, String> f = new LinkedHashMap<>();
        f.put("area", "ALL");
        f.put("type", "ALL");
        f.put("theme", "ALL");
        f.put("status", "ALL");
        f.put("sort", "recommend");
        f.put("fit", "");
        f.put("q", "");
        return f;
    }
}