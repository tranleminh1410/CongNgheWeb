package com.clubmanagement.member.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.db.DBConnection;
import com.clubmanagement.member.bean.Member;

public class MemberDAO {

    private static final String BASE_SELECT = """
            SELECT m.MemberID, m.UserID, m.StudentCode, m.FullName, m.ClassName,
                   m.Faculty, m.Position, m.Status, m.JoinDate, m.BirthDate,
                   m.Department, m.DisplayOrder, m.ContactEmail, m.AvatarUrl,
                   u.Email, u.Phone, u.IsActive, r.RoleName
            FROM members m
            INNER JOIN users u ON m.UserID = u.UserID
            INNER JOIN roles r ON u.RoleID = r.RoleID
            """;

    private final UserDAO userDAO = new UserDAO();

    public Member findById(int memberId) throws SQLException {
        if (memberId <= 0) {
            return null;
        }

        String sql = BASE_SELECT + " WHERE m.MemberID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Member findByUserId(int userId) throws SQLException {
        if (userId <= 0) {
            return null;
        }

        String sql = BASE_SELECT + " WHERE m.UserID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Member findByStudentCode(String studentCode) throws SQLException {
        if (studentCode == null || studentCode.isBlank()) {
            return null;
        }

        String sql = BASE_SELECT + " WHERE m.StudentCode = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByStudentCode(String studentCode) throws SQLException {
        if (studentCode == null || studentCode.isBlank()) {
            return false;
        }
        try (Connection conn = DBConnection.getConnection()) {
            return existsByStudentCode(conn, studentCode);
        }
    }

    public boolean existsByStudentCode(Connection conn, String studentCode) throws SQLException {
        if (studentCode == null || studentCode.isBlank()) {
            return false;
        }

        String sql = "SELECT 1 FROM members WHERE StudentCode = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByStudentCodeExcludingMember(String studentCode, int excludeMemberId)
            throws SQLException {
        if (studentCode == null || studentCode.isBlank()) {
            return false;
        }

        String sql = "SELECT 1 FROM members WHERE StudentCode = ? AND MemberID <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentCode.trim());
            ps.setInt(2, excludeMemberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Member> search(String keyword, String faculty, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append(" AND (m.FullName LIKE ? OR m.StudentCode LIKE ? OR u.Email LIKE ? OR m.ContactEmail LIKE ?)");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (faculty != null && !faculty.isBlank() && !"All".equalsIgnoreCase(faculty.trim())) {
            sql.append(" AND m.Faculty = ?");
            params.add(faculty.trim());
        }

        if (status != null && !status.isBlank() && !"All".equalsIgnoreCase(status.trim())) {
            sql.append(" AND m.Status = ?");
            params.add(status.trim());
        }

        sql.append(" ORDER BY m.DisplayOrder ASC, m.MemberID DESC");

        List<Member> members = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(mapRow(rs));
                }
            }
        }
        return members;
    }

    public List<String> findDistinctFaculties() throws SQLException {
        String sql = """
                SELECT DISTINCT Faculty
                FROM members
                WHERE Faculty IS NOT NULL AND Faculty <> ''
                ORDER BY Faculty ASC
                """;

        List<String> faculties = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                faculties.add(rs.getString("Faculty"));
            }
        }
        return faculties;
    }

    /**
     * Them moi ho so thanh vien trong mot Connection (ho tro Transaction) va tra ve MemberID.
     */
    public int insert(Connection conn, Member member) throws SQLException {
        String sql = """
                INSERT INTO members (
                    UserID, StudentCode, FullName, ClassName, Faculty,
                    Position, Status, BirthDate, Department, DisplayOrder,
                    ContactEmail, AvatarUrl
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, member.getUserId());
            ps.setString(2, trimToNull(member.getStudentCode()));
            ps.setString(3, member.getFullName().trim());
            ps.setString(4, trimToNull(member.getClassName()));
            ps.setString(5, trimToNull(member.getFaculty()));
            ps.setString(6, trimToNull(member.getPosition()));
            ps.setString(7, (member.getStatus() == null || member.getStatus().isBlank())
                    ? Member.STATUS_ACTIVE
                    : member.getStatus().trim());

            if (member.getBirthDate() != null) {
                ps.setDate(8, Date.valueOf(member.getBirthDate()));
            } else {
                ps.setNull(8, Types.DATE);
            }

            ps.setString(9, trimToNull(member.getDepartment()));
            ps.setInt(10, member.getDisplayOrder());
            ps.setString(11, trimToNull(member.getContactEmail()));
            ps.setString(12, trimToNull(member.getAvatarUrl()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    member.setMemberId(generatedId);
                    return generatedId;
                }
            }
        }

        throw new SQLException("Khong the lay MemberID sau khi tao thanh vien");
    }

    /**
     * Admin them moi thanh vien kem tai khoan trong 1 JDBC Transaction.
     */
    public int createMemberWithUser(User user, Member member) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                if (userDAO.existsByEmail(conn, user.getEmail())) {
                    throw new IllegalStateException("Email da ton tai trong he thong");
                }
                if (member.getStudentCode() != null && !member.getStudentCode().isBlank()
                        && existsByStudentCode(conn, member.getStudentCode())) {
                    throw new IllegalStateException("MSSV da ton tai trong he thong");
                }

                int userId = userDAO.insert(conn, user);
                member.setUserId(userId);
                int memberId = insert(conn, member);

                conn.commit();
                return memberId;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    /**
     * Admin cap nhat thong tin thanh vien, chuc vu, ban, trang thai va dong bo users.Phone / IsActive.
     */
    public boolean updateByAdmin(Member member, String phone) throws SQLException {
        String sql = """
                UPDATE members
                SET StudentCode = ?, FullName = ?, ClassName = ?, Faculty = ?,
                    Position = ?, Status = ?, BirthDate = ?, Department = ?,
                    DisplayOrder = ?, ContactEmail = ?, AvatarUrl = ?
                WHERE MemberID = ?
                """;

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                boolean updated;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, trimToNull(member.getStudentCode()));
                    ps.setString(2, member.getFullName().trim());
                    ps.setString(3, trimToNull(member.getClassName()));
                    ps.setString(4, trimToNull(member.getFaculty()));
                    ps.setString(5, trimToNull(member.getPosition()));
                    ps.setString(6, member.getStatus());

                    if (member.getBirthDate() != null) {
                        ps.setDate(7, Date.valueOf(member.getBirthDate()));
                    } else {
                        ps.setNull(7, Types.DATE);
                    }

                    ps.setString(8, trimToNull(member.getDepartment()));
                    ps.setInt(9, member.getDisplayOrder());
                    ps.setString(10, trimToNull(member.getContactEmail()));
                    ps.setString(11, trimToNull(member.getAvatarUrl()));
                    ps.setInt(12, member.getMemberId());

                    updated = ps.executeUpdate() > 0;
                }

                if (updated && member.getUserId() > 0) {
                    userDAO.updatePhone(conn, member.getUserId(), trimToNull(phone));
                    boolean shouldBeActive = !Member.STATUS_INACTIVE.equalsIgnoreCase(member.getStatus());
                    userDAO.setActive(conn, member.getUserId(), shouldBeActive);
                }

                conn.commit();
                return updated;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    /**
     * Nguoi dung cap nhat thong tin co ban trong Ho so ca nhan (/profile).
     */
    public boolean updateProfile(
            int userId,
            String fullName,
            String className,
            String faculty,
            LocalDate birthDate,
            String contactEmail,
            String phone) throws SQLException {

        String sql = """
                UPDATE members
                SET FullName = ?, ClassName = ?, Faculty = ?, BirthDate = ?, ContactEmail = ?
                WHERE UserID = ?
                """;

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                boolean updated;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, fullName.trim());
                    ps.setString(2, trimToNull(className));
                    ps.setString(3, trimToNull(faculty));
                    if (birthDate != null) {
                        ps.setDate(4, Date.valueOf(birthDate));
                    } else {
                        ps.setNull(4, Types.DATE);
                    }
                    ps.setString(5, trimToNull(contactEmail));
                    ps.setInt(6, userId);

                    updated = ps.executeUpdate() > 0;
                }

                userDAO.updatePhone(conn, userId, trimToNull(phone));
                conn.commit();
                return updated;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    /**
     * Xoa mem thanh vien: cap nhat members.Status = 'Inactive' va users.IsActive = 0
     * trong 1 JDBC Transaction (khong dung DELETE tranh loi khoa ngoai).
     */
    public boolean softDelete(int memberId) throws SQLException {
        if (memberId <= 0) {
            return false;
        }

        String findUserSql = "SELECT UserID FROM members WHERE MemberID = ? FOR UPDATE";
        String deactivateMemberSql = "UPDATE members SET Status = ? WHERE MemberID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                Integer userId = null;
                try (PreparedStatement ps = conn.prepareStatement(findUserSql)) {
                    ps.setInt(1, memberId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            userId = rs.getInt("UserID");
                        }
                    }
                }

                if (userId == null) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement(deactivateMemberSql)) {
                    ps.setString(1, Member.STATUS_INACTIVE);
                    ps.setInt(2, memberId);
                    ps.executeUpdate();
                }

                userDAO.setActive(conn, userId, false);
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM members";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM members WHERE Status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        Member member = new Member();
        member.setMemberId(rs.getInt("MemberID"));
        member.setUserId(rs.getInt("UserID"));
        member.setStudentCode(rs.getString("StudentCode"));
        member.setFullName(rs.getString("FullName"));
        member.setClassName(rs.getString("ClassName"));
        member.setFaculty(rs.getString("Faculty"));
        member.setPosition(rs.getString("Position"));
        member.setStatus(rs.getString("Status"));

        Timestamp joinDate = rs.getTimestamp("JoinDate");
        if (joinDate != null) {
            member.setJoinDate(joinDate.toLocalDateTime());
        }

        Date birthDate = rs.getDate("BirthDate");
        if (birthDate != null) {
            member.setBirthDate(birthDate.toLocalDate());
        }

        member.setDepartment(rs.getString("Department"));
        member.setDisplayOrder(rs.getInt("DisplayOrder"));
        member.setContactEmail(rs.getString("ContactEmail"));
        member.setAvatarUrl(rs.getString("AvatarUrl"));

        member.setEmail(rs.getString("Email"));
        member.setPhone(rs.getString("Phone"));
        member.setUserActive(rs.getBoolean("IsActive"));
        member.setRoleName(rs.getString("RoleName"));
        return member;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static void rollbackQuietly(Connection conn, Throwable original) {
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            original.addSuppressed(rollbackEx);
        }
    }

    private static void restoreAutoCommitQuietly(Connection conn, boolean originalAutoCommit) {
        try {
            conn.setAutoCommit(originalAutoCommit);
        } catch (SQLException ignored) {
            // Khong che lap ngoai le chinh
        }
    }
}
