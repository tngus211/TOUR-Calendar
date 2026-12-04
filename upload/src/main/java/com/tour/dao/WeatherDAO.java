package com.tour.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.tour.dto.WeatherDTO;
import com.tour.util.DBUtil;

public class WeatherDAO {

    private static final String COLS =
            "weather_id, area_code, area_name, nx, ny, temperature, sky_condition, pop, is_outdoor_good, updated_at";

    private WeatherDTO map(ResultSet rs) throws SQLException {
        WeatherDTO w = new WeatherDTO();
        w.setWeatherId(rs.getInt("weather_id"));
        w.setAreaCode(rs.getString("area_code"));
        w.setAreaName(rs.getString("area_name"));
        w.setNx(rs.getInt("nx"));
        w.setNy(rs.getInt("ny"));
        w.setTemperature(rs.getDouble("temperature"));
        w.setSkyCondition(rs.getString("sky_condition"));
        w.setPop(rs.getInt("pop"));
        w.setOutdoorGood(rs.getBoolean("is_outdoor_good"));
        w.setUpdatedAt(rs.getTimestamp("updated_at"));
        return w;
    }

    public WeatherDTO findByAreaCode(String areaCode) throws SQLException {
        String sql = "SELECT " + COLS + " FROM weather_info WHERE area_code = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, areaCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** 날씨 데이터가 저장된 모든 지역 (지역코드 숫자순) */
    public List<WeatherDTO> findAll() throws SQLException {
        String sql = "SELECT " + COLS + " FROM weather_info ORDER BY CAST(area_code AS UNSIGNED)";
        List<WeatherDTO> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    /** 지역코드가 이미 있으면 UPDATE, 없으면 INSERT */
    public int upsert(WeatherDTO w) throws SQLException {
        String sql = "INSERT INTO weather_info (area_code, area_name, nx, ny, temperature, sky_condition, pop, is_outdoor_good) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE area_name = VALUES(area_name), nx = VALUES(nx), ny = VALUES(ny), "
                + "temperature = VALUES(temperature), "
                + "sky_condition = VALUES(sky_condition), pop = VALUES(pop), "
                + "is_outdoor_good = VALUES(is_outdoor_good), updated_at = CURRENT_TIMESTAMP";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, w.getAreaCode());
            ps.setString(2, w.getAreaName());
            ps.setInt(3, w.getNx());
            ps.setInt(4, w.getNy());
            ps.setDouble(5, w.getTemperature());
            ps.setString(6, w.getSkyCondition());
            ps.setInt(7, w.getPop());
            ps.setBoolean(8, w.isOutdoorGood());
            return ps.executeUpdate();
        }
    }
}
