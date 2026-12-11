package com.clubmanagement.common.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.dao.MemberApplicationDAO;
import com.clubmanagement.common.db.DBConnection;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.dao.MemberDAO;

public class DashboardDAO {

    private final MemberDAO memberDAO = new MemberDAO();
    private final MemberApplicationDAO applicationDAO = new MemberApplicationDAO();

    public int countTotalMembers() throws SQLException {
        return memberDAO.countAll();
    }

    public int countActiveMembers() throws SQLException {
        return memberDAO.countByStatus(Member.STATUS_ACTIVE);
    }

    public int countPendingApplications() throws SQLException {
        return applicationDAO.countByStatus(MemberApplication.STATUS_PENDING);
    }

    public int countOpenActivities() throws SQLException {
        return executeCount("SELECT COUNT(*) FROM activities WHERE Status = 'Open'");
    }

    public int countTotalPosts() throws SQLException {
        return executeCount("SELECT COUNT(*) FROM posts");
    }

    private int executeCount(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
