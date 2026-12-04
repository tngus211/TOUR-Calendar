package com.tour.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tour.dto.SpotDTO;
import com.tour.util.DBUtil;

public class SpotDAO {

    private static final String COLS =
            "spot_id, content_id, title, area_code, addr, image_url, content_type, spot_type, event_start_date, event_end_date";

    /** ResultSet → SpotDTO (ScheduleDAO 의 조인 조회에서도 재사용) */
    static SpotDTO map(ResultSet rs) throws SQLException {
        SpotDTO s = new SpotDTO();
        s.setSpotId(rs.getInt("spot_id"));
        s.setContentId(rs.getString("content_id"));
        s.setTitle(rs.getString("title"));
        s.setAreaCode(rs.getString("area_code"));
        s.setAddr(rs.getString("addr"));
        s.setImageUrl(rs.getString("image_url"));
        s.setContentType(rs.getString("content_type"));
        s.setSpotType(rs.getString("spot_type"));
        s.setEventStartDate(rs.getDate("event_start_date"));
        s.setEventEndDate(rs.getDate("event_end_date"));
        return s;
    }

    public SpotDTO findById(int spotId) throws SQLException {
        String sql = "SELECT " + COLS + " FROM tourist_spots WHERE spot_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, spotId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * 외부 API에서 가져온 목록을 저장한다. content_id 가 이미 있으면 UPDATE, 없으면 INSERT.
     * @return int[]{신규 건수, 갱신 건수}
     */
    public int[] upsertAll(List<SpotDTO> list) throws SQLException {
        String sql = "INSERT INTO tourist_spots (content_id, title, area_code, addr, image_url, content_type, spot_type, "
                + "event_start_date, event_end_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE title = VALUES(title), area_code = VALUES(area_code), addr = VALUES(addr), "
                + "image_url = VALUES(image_url), content_type = VALUES(content_type), spot_type = VALUES(spot_type), "
                + "event_start_date = VALUES(event_start_date), event_end_date = VALUES(event_end_date)";
        int inserted = 0;
        int updated = 0;
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (SpotDTO s : list) {
                ps.setString(1, s.getContentId());
                ps.setString(2, s.getTitle());
                ps.setString(3, s.getAreaCode());
                ps.setString(4, s.getAddr());
                ps.setString(5, s.getImageUrl());
                ps.setString(6, s.getContentType());
                ps.setString(7, s.getSpotType());
                ps.setDate(8, s.getEventStartDate());
                ps.setDate(9, s.getEventEndDate());
                int r = ps.executeUpdate();
                if (r == 1) inserted++;        // MySQL: 신규 INSERT = 1
                else if (r == 2) updated++;    // MySQL: 값이 바뀐 UPDATE = 2
            }
        }
        return new int[] { inserted, updated };
    }

    /** 첫 화면용: 진행 중이거나 곧 개최될 축제 중 랜덤 N개 */
    public List<SpotDTO> findRandomActiveFestivals(int limit) throws SQLException {
        String sql = "SELECT " + COLS + " FROM tourist_spots "
                + "WHERE content_type = 'FESTIVAL' "
                + "AND (CURDATE() BETWEEN event_start_date AND event_end_date OR event_start_date >= CURDATE()) "
                + "ORDER BY RAND() LIMIT ?";
        List<SpotDTO> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    // ------------------------------------------------------------------
    // 검색 / 필터 / 정렬
    // ------------------------------------------------------------------

    /** WHERE 절을 만들고 바인딩할 값을 params 에 채운다. (사용자 입력은 모두 ? 로만 들어간다) */
    private String buildWhere(String areaCode, String contentType, String theme, String status,
                              String keyword, List<Object> params) {
        List<String> cond = new ArrayList<>();

        if (areaCode != null && !areaCode.isEmpty() && !"ALL".equals(areaCode)) {
            cond.add("area_code = ?");
            params.add(areaCode);
        }
        if ("SPOT".equals(contentType) || "FESTIVAL".equals(contentType)) {
            cond.add("content_type = ?");
            params.add(contentType);
        }
        if ("INDOOR".equals(theme) || "OUTDOOR".equals(theme)) {
            cond.add("spot_type = ?");
            params.add(theme);
        }
        if ("ONGOING".equals(status)) {
            cond.add("(content_type = 'FESTIVAL' AND CURDATE() BETWEEN event_start_date AND event_end_date)");
        } else if ("UPCOMING".equals(status)) {
            cond.add("(content_type = 'FESTIVAL' AND event_start_date > CURDATE())");
        } else if ("ENDED".equals(status)) {
            cond.add("(content_type = 'FESTIVAL' AND event_end_date < CURDATE())");
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim()
                    .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            cond.add("(title LIKE ? OR addr LIKE ?)");
            params.add(like);
            params.add(like);
        }
        return cond.isEmpty() ? "" : " WHERE " + String.join(" AND ", cond);
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    public int count(String areaCode, String contentType, String theme, String status, String keyword)
            throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM tourist_spots" + buildWhere(areaCode, contentType, theme, status, keyword, params);
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * @param sort        recommend(날씨추천순) / latest(최신순) / name(이름순) / deadline(마감임박순)
     * @param preferType  날씨 기반 우선 노출 유형(INDOOR/OUTDOOR). null 이면 우선순위 없음
     */
    public List<SpotDTO> search(String areaCode, String contentType, String theme, String status,
                                String keyword, String sort, String preferType, int offset, int limit)
            throws SQLException {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM tourist_spots");
        sql.append(buildWhere(areaCode, contentType, theme, status, keyword, params));

        // ORDER BY 는 화이트리스트 방식으로만 조립 (SQL Injection 방지)
        sql.append(" ORDER BY ");
        String latest = "COALESCE(event_start_date, DATE(created_at)) DESC, spot_id DESC";
        if ("name".equals(sort)) {
            sql.append("title ASC");
        } else if ("deadline".equals(sort)) {
            sql.append("(event_end_date IS NULL OR event_end_date < CURDATE()) ASC, event_end_date ASC, title ASC");
        } else if ("latest".equals(sort)) {
            sql.append(latest);
        } else {   // recommend
            if (preferType != null) {
                sql.append("(spot_type = ?) DESC, ");
                params.add(preferType);
            }
            sql.append(latest);
        }
        sql.append(" LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<SpotDTO> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }
}
