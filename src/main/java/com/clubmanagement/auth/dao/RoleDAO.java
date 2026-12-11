package com.clubmanagement.auth.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.clubmanagement.auth.bean.Role;
import com.clubmanagement.common.db.DBConnection;

public class RoleDAO {

    public List<Role> findAll() throws SQLException {
        String sql = """
                SELECT RoleID, RoleName, Description
                FROM roles
                ORDER BY RoleID ASC
                """;

        List<Role> roles = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                roles.add(mapRow(rs));
            }
        }
        return roles;
    }

    public Role findById(int roleId) throws SQLException {
        if (roleId <= 0) {
            throw new IllegalArgumentException("RoleID khong hop le");
        }

        String sql = """
                SELECT RoleID, RoleName, Description
                FROM roles
                WHERE RoleID = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Role findByName(String roleName) throws SQLException {
        if (roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("RoleName khong duoc de trong");
        }

        String sql = """
                SELECT RoleID, RoleName, Description
                FROM roles
                WHERE RoleName = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roleName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Role mapRow(ResultSet rs) throws SQLException {
        return new Role(
                rs.getInt("RoleID"),
                rs.getString("RoleName"),
                rs.getString("Description"));
    }
}
