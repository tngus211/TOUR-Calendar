package com.tour.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.tour.dto.MemberDTO;
import com.tour.util.DBUtil;

public class MemberDAO {

    /** 아이디로 회원 조회 (없으면 null) */
    public MemberDTO findById(String memberId) throws SQLException {
        String sql = "SELECT member_no, member_id, member_pw, member_name, created_at FROM member WHERE member_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    MemberDTO m = new MemberDTO();
                    m.setMemberNo(rs.getInt("member_no"));
                    m.setMemberId(rs.getString("member_id"));
                    m.setMemberPw(rs.getString("member_pw"));
                    m.setMemberName(rs.getString("member_name"));
                    m.setCreatedAt(rs.getTimestamp("created_at"));
                    return m;
                }
                return null;
            }
        }
    }

    public boolean existsById(String memberId) throws SQLException {
        String sql = "SELECT 1 FROM member WHERE member_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * 회원 저장. member_pw 에는 이미 암호화된 값이 들어 있어야 한다.
     * 아이디가 중복이면 SQLIntegrityConstraintViolationException 이 발생한다.
     */
    public int insert(MemberDTO m) throws SQLException {
        String sql = "INSERT INTO member (member_id, member_pw, member_name) VALUES (?, ?, ?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getMemberId());
            ps.setString(2, m.getMemberPw());
            ps.setString(3, m.getMemberName());
            return ps.executeUpdate();
        }
    }
}
