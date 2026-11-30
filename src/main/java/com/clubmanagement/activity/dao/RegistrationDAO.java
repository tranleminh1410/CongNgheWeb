package com.clubmanagement.activity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.common.db.DBConnection;

public class RegistrationDAO {

    public enum RegisterResult {
        SUCCESS,
        NOT_FOUND,
        NOT_OPEN,
        NOT_STARTED,
        DEADLINE_PASSED,
        ALREADY_REGISTERED,
        FULL
    }

    public Set<Integer> findActiveRegisteredActivityIdsByMember(int memberId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        if (memberId <= 0) {
            return ids;
        }

        String sql = "SELECT ActivityID FROM registrations WHERE MemberID = ? AND Status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setString(2, Registration.STATUS_REGISTERED);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(Integer.valueOf(rs.getInt("ActivityID")));
                }
            }
        }
        return ids;
    }

    public Registration findByMemberAndActivity(int memberId, int activityId) throws SQLException {
        if (memberId <= 0 || activityId <= 0) {
            return null;
        }

        String sql = """
                SELECT r.RegistrationID, r.MemberID, r.ActivityID, r.RegisterDate,
                       r.Status, r.IsAttended, r.AttendedAt, r.AttendedByUserID
                FROM registrations r
                WHERE r.MemberID = ? AND r.ActivityID = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setInt(2, activityId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Registration reg = new Registration();
                    reg.setRegistrationId(rs.getInt("RegistrationID"));
                    reg.setMemberId(rs.getInt("MemberID"));
                    reg.setActivityId(rs.getInt("ActivityID"));
                    Timestamp regTs = rs.getTimestamp("RegisterDate");
                    if (regTs != null) {
                        reg.setRegisterDate(regTs.toLocalDateTime());
                    }
                    reg.setStatus(rs.getString("Status"));
                    reg.setAttended(rs.getBoolean("IsAttended"));
                    Timestamp attTs = rs.getTimestamp("AttendedAt");
                    if (attTs != null) {
                        reg.setAttendedAt(attTs.toLocalDateTime());
                    }
                    int attBy = rs.getInt("AttendedByUserID");
                    if (!rs.wasNull()) {
                        reg.setAttendedByUserId(Integer.valueOf(attBy));
                    }
                    return reg;
                }
            }
        }
        return null;
    }

    public RegisterResult registerWithValidation(int memberId, int activityId) throws SQLException {
        String lockActivitySql = """
                SELECT Status, RegistrationOpenDate, RegistrationDeadLine, MaxParticipants
                FROM activities
                WHERE ActivityID = ?
                FOR UPDATE
                """;
        String checkRegSql = """
                SELECT Status
                FROM registrations
                WHERE MemberID = ? AND ActivityID = ?
                FOR UPDATE
                """;
        String countSql = """
                SELECT COUNT(*)
                FROM registrations
                WHERE ActivityID = ? AND Status = ?
                """;
        String upsertSql = """
                INSERT INTO registrations (
                    MemberID, ActivityID, RegisterDate, Status, IsAttended, AttendedAt, AttendedByUserID
                ) VALUES (?, ?, CURRENT_TIMESTAMP, ?, 0, NULL, NULL)
                ON DUPLICATE KEY UPDATE
                    Status = VALUES(Status),
                    RegisterDate = CURRENT_TIMESTAMP,
                    IsAttended = 0,
                    AttendedAt = NULL,
                    AttendedByUserID = NULL
                """;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            boolean committed = false;
            try {
                String status;
                LocalDateTime openDate = null;
                LocalDateTime deadline = null;
                Integer maxParticipants = null;

                try (PreparedStatement ps = conn.prepareStatement(lockActivitySql)) {
                    ps.setInt(1, activityId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return RegisterResult.NOT_FOUND;
                        }
                        status = rs.getString("Status");
                        Timestamp openTs = rs.getTimestamp("RegistrationOpenDate");
                        if (openTs != null) {
                            openDate = openTs.toLocalDateTime();
                        }
                        Timestamp deadlineTs = rs.getTimestamp("RegistrationDeadLine");
                        if (deadlineTs != null) {
                            deadline = deadlineTs.toLocalDateTime();
                        }
                        int maxPart = rs.getInt("MaxParticipants");
                        if (!rs.wasNull() && maxPart > 0) {
                            maxParticipants = Integer.valueOf(maxPart);
                        }
                    }
                }

                if (!Activity.STATUS_OPEN.equalsIgnoreCase(status)) {
                    return RegisterResult.NOT_OPEN;
                }

                LocalDateTime now = LocalDateTime.now();
                if (openDate != null && now.isBefore(openDate)) {
                    return RegisterResult.NOT_STARTED;
                }
                if (deadline != null && now.isAfter(deadline)) {
                    return RegisterResult.DEADLINE_PASSED;
                }

                try (PreparedStatement ps = conn.prepareStatement(checkRegSql)) {
                    ps.setInt(1, memberId);
                    ps.setInt(2, activityId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && Registration.STATUS_REGISTERED.equalsIgnoreCase(rs.getString("Status"))) {
                            return RegisterResult.ALREADY_REGISTERED;
                        }
                    }
                }

                if (maxParticipants != null) {
                    try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                        ps.setInt(1, activityId);
                        ps.setString(2, Registration.STATUS_REGISTERED);
                        try (ResultSet rs = ps.executeQuery()) {
                            int currentCount = rs.next() ? rs.getInt(1) : 0;
                            if (currentCount >= maxParticipants) {
                                return RegisterResult.FULL;
                            }
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
                    ps.setInt(1, memberId);
                    ps.setInt(2, activityId);
                    ps.setString(3, Registration.STATUS_REGISTERED);
                    ps.executeUpdate();
                }

                conn.commit();
                committed = true;
                return RegisterResult.SUCCESS;
            } finally {
                if (!committed) {
                    try {
                        conn.rollback();
                    } catch (SQLException ignored) {
                    }
                }
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean cancelRegistration(int memberId, int activityId) throws SQLException {
        String sql = """
                UPDATE registrations
                SET Status = ?
                WHERE MemberID = ? AND ActivityID = ? AND Status = ? AND IsAttended = 0
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Registration.STATUS_CANCELLED);
            ps.setInt(2, memberId);
            ps.setInt(3, activityId);
            ps.setString(4, Registration.STATUS_REGISTERED);
            return ps.executeUpdate() > 0;
        }
    }

    public int countAllByActivityId(int activityId) throws SQLException {
        if (activityId <= 0) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM registrations WHERE ActivityID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Registration> findByActivityId(int activityId) throws SQLException {
        List<Registration> list = new ArrayList<>();
        if (activityId <= 0) {
            return list;
        }

        String sql = """
                SELECT r.RegistrationID, r.MemberID, r.ActivityID, r.RegisterDate,
                       r.Status, r.IsAttended, r.AttendedAt, r.AttendedByUserID,
                       m.StudentCode, m.FullName, m.ClassName, m.Faculty,
                       COALESCE(m.ContactEmail, u.Email) AS ContactEmail,
                       u.Phone
                FROM registrations r
                INNER JOIN members m ON r.MemberID = m.MemberID
                INNER JOIN users u ON m.UserID = u.UserID
                WHERE r.ActivityID = ?
                ORDER BY CASE WHEN r.Status = ? THEN 0 ELSE 1 END, r.RegisterDate ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            ps.setString(2, Registration.STATUS_REGISTERED);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Registration reg = new Registration();
                    reg.setRegistrationId(rs.getInt("RegistrationID"));
                    reg.setMemberId(rs.getInt("MemberID"));
                    reg.setActivityId(rs.getInt("ActivityID"));
                    Timestamp regTs = rs.getTimestamp("RegisterDate");
                    if (regTs != null) {
                        reg.setRegisterDate(regTs.toLocalDateTime());
                    }
                    reg.setStatus(rs.getString("Status"));
                    reg.setAttended(rs.getBoolean("IsAttended"));
                    Timestamp attTs = rs.getTimestamp("AttendedAt");
                    if (attTs != null) {
                        reg.setAttendedAt(attTs.toLocalDateTime());
                    }
                    int attBy = rs.getInt("AttendedByUserID");
                    if (!rs.wasNull()) {
                        reg.setAttendedByUserId(Integer.valueOf(attBy));
                    }
                    reg.setStudentCode(rs.getString("StudentCode"));
                    reg.setFullName(rs.getString("FullName"));
                    reg.setClassName(rs.getString("ClassName"));
                    reg.setFaculty(rs.getString("Faculty"));
                    reg.setContactEmail(rs.getString("ContactEmail"));
                    reg.setPhone(rs.getString("Phone"));
                    list.add(reg);
                }
            }
        }
        return list;
    }

    public List<Registration> findByMemberId(int memberId) throws SQLException {
        List<Registration> list = new ArrayList<>();
        if (memberId <= 0) {
            return list;
        }

        String sql = """
                SELECT r.RegistrationID, r.MemberID, r.ActivityID, r.RegisterDate,
                       r.Status, r.IsAttended, r.AttendedAt, r.AttendedByUserID,
                       a.ActivityName, a.`time` AS ActivityTime, a.Location AS ActivityLocation
                FROM registrations r
                INNER JOIN activities a ON r.ActivityID = a.ActivityID
                WHERE r.MemberID = ?
                ORDER BY a.`time` DESC, r.RegisterDate DESC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Registration reg = new Registration();
                    reg.setRegistrationId(rs.getInt("RegistrationID"));
                    reg.setMemberId(rs.getInt("MemberID"));
                    reg.setActivityId(rs.getInt("ActivityID"));
                    Timestamp regTs = rs.getTimestamp("RegisterDate");
                    if (regTs != null) {
                        reg.setRegisterDate(regTs.toLocalDateTime());
                    }
                    reg.setStatus(rs.getString("Status"));
                    reg.setAttended(rs.getBoolean("IsAttended"));
                    Timestamp attTs = rs.getTimestamp("AttendedAt");
                    if (attTs != null) {
                        reg.setAttendedAt(attTs.toLocalDateTime());
                    }
                    int attBy = rs.getInt("AttendedByUserID");
                    if (!rs.wasNull()) {
                        reg.setAttendedByUserId(Integer.valueOf(attBy));
                    }
                    reg.setActivityName(rs.getString("ActivityName"));
                    Timestamp actTs = rs.getTimestamp("ActivityTime");
                    if (actTs != null) {
                        reg.setActivityTime(actTs.toLocalDateTime());
                    }
                    reg.setActivityLocation(rs.getString("ActivityLocation"));
                    list.add(reg);
                }
            }
        }
        return list;
    }

    public boolean updateAttendance(int registrationId, int activityId, boolean attended, int adminUserId)
            throws SQLException {
        String sql = """
                UPDATE registrations
                SET IsAttended = ?,
                    AttendedAt = ?,
                    AttendedByUserID = ?
                WHERE RegistrationID = ? AND ActivityID = ? AND Status = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, attended);
            if (attended) {
                ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                ps.setInt(3, adminUserId);
            } else {
                ps.setNull(2, Types.TIMESTAMP);
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, registrationId);
            ps.setInt(5, activityId);
            ps.setString(6, Registration.STATUS_REGISTERED);
            return ps.executeUpdate() > 0;
        }
    }

    public int updateAllAttendance(int activityId, boolean attended, int adminUserId) throws SQLException {
        if (activityId <= 0) {
            return 0;
        }
        String sql = """
                UPDATE registrations
                SET IsAttended = ?,
                    AttendedAt = ?,
                    AttendedByUserID = ?
                WHERE ActivityID = ? AND Status = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, attended);
            if (attended) {
                ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                ps.setInt(3, adminUserId);
            } else {
                ps.setNull(2, Types.TIMESTAMP);
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, activityId);
            ps.setString(5, Registration.STATUS_REGISTERED);
            return ps.executeUpdate();
        }
    }
}
