package com.clubmanagement.application.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.common.db.DBConnection;

public class MemberApplicationDAO {

    private static final String BASE_SELECT = """
            SELECT a.MemberApplicationID, a.StudentCode, a.FullName, a.ClassName,
                   a.Faculty, a.BirthDate, a.ContactEmail, a.Phone, a.Note,
                   a.StudentCardImageUrl, a.Status, a.SubmittedAt, a.ReviewedAt,
                   a.ReviewedByUserID, a.ReviewNote,
                   u.Email AS ReviewerEmail
            FROM memberapplications a
            LEFT JOIN users u ON a.ReviewedByUserID = u.UserID
            """;

    public int insert(MemberApplication app) throws SQLException {
        String sql = """
                INSERT INTO memberapplications (
                    StudentCode, FullName, ClassName, Faculty, BirthDate,
                    ContactEmail, Phone, Note, StudentCardImageUrl, Status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, app.getStudentCode().trim());
            ps.setString(2, app.getFullName().trim());
            ps.setString(3, trimToNull(app.getClassName()));
            ps.setString(4, app.getFaculty().trim());
            ps.setDate(5, Date.valueOf(app.getBirthDate()));
            ps.setString(6, app.getContactEmail().trim());
            ps.setString(7, trimToNull(app.getPhone()));
            ps.setString(8, trimToNull(app.getNote()));
            ps.setString(9, trimToNull(app.getStudentCardImageUrl()));
            ps.setString(10, MemberApplication.STATUS_PENDING);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    app.setMemberApplicationId(generatedId);
                    return generatedId;
                }
            }
        }

        throw new SQLException("Khong the lay MemberApplicationID sau khi nop ho so");
    }

    public MemberApplication findById(int applicationId) throws SQLException {
        if (applicationId <= 0) {
            return null;
        }

        String sql = BASE_SELECT + " WHERE a.MemberApplicationID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public MemberApplication findByIdForUpdate(Connection conn, int applicationId) throws SQLException {
        String sql = BASE_SELECT + " WHERE a.MemberApplicationID = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<MemberApplication> findByStatus(String status) throws SQLException {
        boolean filterByStatus = status != null
                && !status.isBlank()
                && !"All".equalsIgnoreCase(status.trim());

        String sql = filterByStatus
                ? BASE_SELECT + " WHERE a.Status = ? ORDER BY a.SubmittedAt DESC"
                : BASE_SELECT + " ORDER BY a.SubmittedAt DESC";

        List<MemberApplication> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (filterByStatus) {
                ps.setString(1, status.trim());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean existsPendingByStudentCodeOrEmail(String studentCode, String contactEmail)
            throws SQLException {
        String sql = """
                SELECT 1
                FROM memberapplications
                WHERE Status = ? AND (StudentCode = ? OR ContactEmail = ?)
                LIMIT 1
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, MemberApplication.STATUS_PENDING);
            ps.setString(2, studentCode != null ? studentCode.trim() : "");
            ps.setString(3, contactEmail != null ? contactEmail.trim() : "");

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean reject(int applicationId, int reviewerUserId, String reviewNote) throws SQLException {
        String sql = """
                UPDATE memberapplications
                SET Status = ?, ReviewedAt = NOW(), ReviewedByUserID = ?, ReviewNote = ?
                WHERE MemberApplicationID = ? AND Status = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, MemberApplication.STATUS_REJECTED);
            ps.setInt(2, reviewerUserId);
            ps.setString(3, trimToNull(reviewNote));
            ps.setInt(4, applicationId);
            ps.setString(5, MemberApplication.STATUS_PENDING);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean approve(Connection conn, int applicationId, int reviewerUserId, String reviewNote)
            throws SQLException {
        String sql = """
                UPDATE memberapplications
                SET Status = ?, ReviewedAt = NOW(), ReviewedByUserID = ?, ReviewNote = ?
                WHERE MemberApplicationID = ? AND Status = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, MemberApplication.STATUS_APPROVED);
            ps.setInt(2, reviewerUserId);
            ps.setString(3, trimToNull(reviewNote));
            ps.setInt(4, applicationId);
            ps.setString(5, MemberApplication.STATUS_PENDING);
            return ps.executeUpdate() > 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM memberapplications WHERE Status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private MemberApplication mapRow(ResultSet rs) throws SQLException {
        MemberApplication app = new MemberApplication();
        app.setMemberApplicationId(rs.getInt("MemberApplicationID"));
        app.setStudentCode(rs.getString("StudentCode"));
        app.setFullName(rs.getString("FullName"));
        app.setClassName(rs.getString("ClassName"));
        app.setFaculty(rs.getString("Faculty"));

        Date birthDate = rs.getDate("BirthDate");
        if (birthDate != null) {
            app.setBirthDate(birthDate.toLocalDate());
        }

        app.setContactEmail(rs.getString("ContactEmail"));
        app.setPhone(rs.getString("Phone"));
        app.setNote(rs.getString("Note"));
        app.setStudentCardImageUrl(rs.getString("StudentCardImageUrl"));
        app.setStatus(rs.getString("Status"));

        Timestamp submittedAt = rs.getTimestamp("SubmittedAt");
        if (submittedAt != null) {
            app.setSubmittedAt(submittedAt.toLocalDateTime());
        }

        Timestamp reviewedAt = rs.getTimestamp("ReviewedAt");
        if (reviewedAt != null) {
            app.setReviewedAt(reviewedAt.toLocalDateTime());
        }

        int reviewerId = rs.getInt("ReviewedByUserID");
        if (!rs.wasNull()) {
            app.setReviewedByUserId(reviewerId);
        }

        app.setReviewNote(rs.getString("ReviewNote"));
        app.setReviewerEmail(rs.getString("ReviewerEmail"));
        return app;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
