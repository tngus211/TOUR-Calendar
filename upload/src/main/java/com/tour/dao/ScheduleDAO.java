package com.tour.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tour.dto.ScheduleDTO;
import com.tour.dto.WeatherDTO;
import com.tour.util.AreaUtil;
import com.tour.util.DBUtil;

public class ScheduleDAO {

    /** Create : 일정 등록 */
    public int insert(ScheduleDTO s) throws SQLException {
        String sql = "INSERT INTO travel_schedule (member_no, spot_id, visit_date, memo, is_favorite) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getMemberNo());
            ps.setInt(2, s.getSpotId());
            ps.setDate(3, s.getVisitDate());
            ps.setString(4, s.getMemo());
            ps.setBoolean(5, s.isFavorite());
            return ps.executeUpdate();
        }
    }

    /** Read : 내 일정 목록 (방문일 오름차순, 관광지 + 지역 날씨 조인) */
    public List<ScheduleDTO> findByMember(int memberNo, boolean favoriteOnly) throws SQLException {
        String sql = "SELECT s.schedule_id, s.member_no, s.visit_date, s.memo, s.is_favorite, "
                + "t.spot_id, t.content_id, t.title, t.area_code, t.addr, t.image_url, t.content_type, t.spot_type, "
                + "t.event_start_date, t.event_end_date, "
                + "w.weather_id, w.area_name, w.nx, w.ny, w.temperature, w.sky_condition, w.pop, w.is_outdoor_good, w.updated_at "
                + "FROM travel_schedule s "
                + "JOIN tourist_spots t ON s.spot_id = t.spot_id "
                + "LEFT JOIN weather_info w ON t.area_code = w.area_code "
                + "WHERE s.member_no = ? "
                + (favoriteOnly ? "AND s.is_favorite = TRUE " : "")
                + "ORDER BY s.visit_date ASC, s.schedule_id ASC";
        List<ScheduleDTO> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ScheduleDTO sc = new ScheduleDTO();
                    sc.setScheduleId(rs.getInt("schedule_id"));
                    sc.setMemberNo(rs.getInt("member_no"));
                    sc.setVisitDate(rs.getDate("visit_date"));
                    sc.setMemo(rs.getString("memo"));
                    sc.setFavorite(rs.getBoolean("is_favorite"));
                    sc.setSpot(SpotDAO.map(rs));
                    sc.setSpotId(sc.getSpot().getSpotId());

                    int weatherId = rs.getInt("weather_id");
                    if (!rs.wasNull()) {
                        WeatherDTO w = new WeatherDTO();
                        w.setWeatherId(weatherId);
                        w.setAreaCode(sc.getSpot().getAreaCode());
                        w.setAreaName(rs.getString("area_name") != null
                                ? rs.getString("area_name") : AreaUtil.getName(sc.getSpot().getAreaCode()));
                        w.setNx(rs.getInt("nx"));
                        w.setNy(rs.getInt("ny"));
                        w.setTemperature(rs.getDouble("temperature"));
                        w.setSkyCondition(rs.getString("sky_condition"));
                        w.setPop(rs.getInt("pop"));
                        w.setOutdoorGood(rs.getBoolean("is_outdoor_good"));
                        w.setUpdatedAt(rs.getTimestamp("updated_at"));
                        sc.setWeather(w);
                    }
                    list.add(sc);
                }
            }
        }
        return list;
    }

    /** Update : 방문일/메모/즐겨찾기 수정 (본인 일정만) */
    public int update(int scheduleId, int memberNo, Date visitDate, String memo, boolean favorite) throws SQLException {
        String sql = "UPDATE travel_schedule SET visit_date = ?, memo = ?, is_favorite = ? "
                + "WHERE schedule_id = ? AND member_no = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, visitDate);
            ps.setString(2, memo);
            ps.setBoolean(3, favorite);
            ps.setInt(4, scheduleId);
            ps.setInt(5, memberNo);
            return ps.executeUpdate();
        }
    }

    /** 즐겨찾기 토글 (본인 일정만) */
    public int toggleFavorite(int scheduleId, int memberNo) throws SQLException {
        String sql = "UPDATE travel_schedule SET is_favorite = NOT is_favorite WHERE schedule_id = ? AND member_no = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            ps.setInt(2, memberNo);
            return ps.executeUpdate();
        }
    }

    /** Delete : 일정 삭제 (본인 일정만) */
    public int delete(int scheduleId, int memberNo) throws SQLException {
        String sql = "DELETE FROM travel_schedule WHERE schedule_id = ? AND member_no = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            ps.setInt(2, memberNo);
            return ps.executeUpdate();
        }
    }
}
