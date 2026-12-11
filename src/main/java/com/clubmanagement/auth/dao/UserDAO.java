package com.clubmanagement.auth.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import com.clubmanagement.auth.bean.AccountStatus;
import com.clubmanagement.auth.bean.LoginCandidate;
import com.clubmanagement.auth.bean.User;
import com.clubmanagement.common.db.DBConnection;

public class UserDAO {

    /**
     * Tim trang thai tai khoan theo UserID.
     */
    public AccountStatus findAccountStatusByUserId(int userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("UserID khong hop le");
        }

        String sql = """
                SELECT u.UserID, u.IsActive, r.RoleName
                FROM users u
                INNER JOIN roles r ON u.RoleID = r.RoleID
                WHERE u.UserID = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new AccountStatus(
                            resultSet.getInt("UserID"),
                            resultSet.getBoolean("IsActive"),
                            resultSet.getString("RoleName"));
                }
            }
        }

        return null;
    }

    /**
     * Tim tai khoan theo UserID.
     */
    public User findById(int userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("UserID khong hop le");
        }

        String sql = """
                SELECT UserID, RoleID, Email, PasswordHash,
                       Phone, IsActive, CreatedAt, UpdatedAt, AvatarUrl
                FROM users
                WHERE UserID = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    /**
     * Tim tai khoan theo email.
     */
    public User findByEmail(String email) throws SQLException {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email khong duoc de trong");
        }

        String sql = """
                SELECT UserID, RoleID, Email, PasswordHash,
                       Phone, IsActive, CreatedAt, UpdatedAt, AvatarUrl
                FROM users
                WHERE Email = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email.trim());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    /**
     * Tim tai khoan dang hoat dong theo Email hoac MSSV (StudentCode) de dang nhap.
     */
    public LoginCandidate findLoginCandidate(String identifier) throws SQLException {
        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        String trimmed = identifier.trim();
        String sql = """
                SELECT u.UserID, u.RoleID, u.Email, u.PasswordHash,
                       u.Phone, u.IsActive, u.CreatedAt, u.UpdatedAt,
                       u.AvatarUrl AS UserAvatarUrl,
                       r.RoleName,
                       m.MemberID, m.StudentCode, m.FullName,
                       m.AvatarUrl AS MemberAvatarUrl
                FROM users u
                INNER JOIN roles r ON u.RoleID = r.RoleID
                LEFT JOIN members m ON m.UserID = u.UserID
                WHERE (u.Email = ? OR m.StudentCode = ?) AND u.IsActive = 1
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, trimmed);
            statement.setString(2, trimmed);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("UserID"));
                    user.setRoleId(rs.getInt("RoleID"));
                    user.setEmail(rs.getString("Email"));
                    user.setPasswordHash(rs.getString("PasswordHash"));
                    user.setPhone(rs.getString("Phone"));
                    user.setActive(rs.getBoolean("IsActive"));

                    Timestamp createdAt = rs.getTimestamp("CreatedAt");
                    if (createdAt != null) {
                        user.setCreatedAt(createdAt.toLocalDateTime());
                    }
                    Timestamp updatedAt = rs.getTimestamp("UpdatedAt");
                    if (updatedAt != null) {
                        user.setUpdatedAt(updatedAt.toLocalDateTime());
                    }
                    user.setAvatarUrl(rs.getString("UserAvatarUrl"));

                    LoginCandidate candidate = new LoginCandidate();
                    candidate.setUser(user);
                    candidate.setRoleName(rs.getString("RoleName"));

                    int memberIdVal = rs.getInt("MemberID");
                    if (!rs.wasNull()) {
                        candidate.setMemberId(memberIdVal);
                    }

                    candidate.setStudentCode(rs.getString("StudentCode"));

                    String fullName = rs.getString("FullName");
                    candidate.setFullName(
                            (fullName != null && !fullName.isBlank()) ? fullName : user.getEmail());

                    String memberAvatar = rs.getString("MemberAvatarUrl");
                    candidate.setAvatarUrl(
                            (memberAvatar != null && !memberAvatar.isBlank())
                                    ? memberAvatar
                                    : user.getAvatarUrl());

                    return candidate;
                }
            }
        }

        return null;
    }

    public boolean existsByEmail(String email) throws SQLException {
        if (email == null || email.isBlank()) {
            return false;
        }
        try (Connection conn = DBConnection.getConnection()) {
            return existsByEmail(conn, email);
        }
    }

    public boolean existsByEmail(Connection conn, String email) throws SQLException {
        if (email == null || email.isBlank()) {
            return false;
        }

        String sql = "SELECT 1 FROM users WHERE Email = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Them moi tai khoan trong mot Connection (ho tro Transaction) va tra ve UserID vua sinh.
     */
    public int insert(Connection conn, User user) throws SQLException {
        String sql = """
                INSERT INTO users (RoleID, Email, PasswordHash, Phone, IsActive, AvatarUrl)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, user.getRoleId());
            ps.setString(2, user.getEmail().trim());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getPhone());
            ps.setBoolean(5, user.isActive());
            ps.setString(6, user.getAvatarUrl());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    user.setUserId(generatedId);
                    return generatedId;
                }
            }
        }

        throw new SQLException("Khong the lay UserID sau khi tao tai khoan");
    }

    public boolean updatePasswordHash(int userId, String newPasswordHash) throws SQLException {
        String sql = """
                UPDATE users
                SET PasswordHash = ?, UpdatedAt = NOW()
                WHERE UserID = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePhone(int userId, String phone) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return updatePhone(conn, userId, phone);
        }
    }

    public boolean updatePhone(Connection conn, int userId, String phone) throws SQLException {
        String sql = """
                UPDATE users
                SET Phone = ?, UpdatedAt = NOW()
                WHERE UserID = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean setActive(Connection conn, int userId, boolean active) throws SQLException {
        String sql = """
                UPDATE users
                SET IsActive = ?, UpdatedAt = NOW()
                WHERE UserID = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("UserID"));
        user.setRoleId(rs.getInt("RoleID"));
        user.setEmail(rs.getString("Email"));
        user.setPasswordHash(rs.getString("PasswordHash"));
        user.setPhone(rs.getString("Phone"));
        user.setActive(rs.getBoolean("IsActive"));

        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("UpdatedAt");
        if (updatedAt != null) {
            user.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        user.setAvatarUrl(rs.getString("AvatarUrl"));
        return user;
    }
}
