package com.clubmanagement.activity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.common.db.DBConnection;

public class ActivityDAO {

    private static final String BASE_SELECT = """
            SELECT a.ActivityID, a.ActivityName, a.Category, a.Description, a.Location, a.Status,
                   a.`time`, a.RegistrationOpenDate, a.RegistrationDeadLine,
                   a.CreateAt, a.MaxParticipants, a.CreateBy, a.CoverImageUrl,
                   COALESCE(m.FullName, u.Email) AS CreatorName,
                   (SELECT COUNT(*) FROM registrations r
                    WHERE r.ActivityID = a.ActivityID AND r.Status = ?) AS RegisteredCount
            FROM activities a
            LEFT JOIN users u ON a.CreateBy = u.UserID
            LEFT JOIN members m ON u.UserID = m.UserID
            """;

    public List<Activity> search(String keyword, String status) throws SQLException {
        return search(keyword, null, status);
    }

    public List<Activity> search(String keyword, String category, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE 1=1");

        List<Object> params = new ArrayList<>();
        params.add(Registration.STATUS_REGISTERED);

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            sql.append(" AND (a.ActivityName LIKE ? OR a.Location LIKE ? OR a.Description LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }

        if (category != null && !category.isBlank() && !"All".equalsIgnoreCase(category.trim())) {
            sql.append(" AND a.Category = ?");
            params.add(category.trim());
        }

        if (status != null && !status.isBlank() && !"All".equalsIgnoreCase(status.trim())) {
            sql.append(" AND a.Status = ?");
            params.add(status.trim());
        }

        sql.append(" ORDER BY CASE WHEN a.Status = 'Open' THEN 0 ELSE 1 END, a.`time` DESC, a.ActivityID DESC");

        List<Activity> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public List<Activity> findFeaturedOpen(int limit) throws SQLException {
        int safeLimit = Math.max(1, limit);
        String sql = BASE_SELECT
                + " WHERE a.Status = 'Open' ORDER BY a.`time` ASC, a.ActivityID DESC LIMIT ?";
        List<Activity> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Registration.STATUS_REGISTERED);
            ps.setInt(2, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public Activity findById(int activityId) throws SQLException {
        if (activityId <= 0) {
            return null;
        }

        String sql = BASE_SELECT + " WHERE a.ActivityID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, Registration.STATUS_REGISTERED);
            ps.setInt(2, activityId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int create(Activity activity, String coverImageUrl) throws SQLException {
        String insertSql = """
                INSERT INTO activities (
                    ActivityName, Category, Description, Location, Status, `time`,
                    RegistrationOpenDate, RegistrationDeadLine, MaxParticipants, CreateBy, CoverImageUrl
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, activity.getActivityName());
            ps.setString(2, (activity.getCategory() != null && !activity.getCategory().isBlank())
                    ? activity.getCategory()
                    : Activity.DEFAULT_CATEGORY);
            ps.setString(3, activity.getDescription());
            ps.setString(4, activity.getLocation());
            ps.setString(5, activity.getStatus() != null ? activity.getStatus() : Activity.STATUS_OPEN);
            ps.setTimestamp(6, Timestamp.valueOf(activity.getTime()));

            if (activity.getRegistrationOpenDate() != null) {
                ps.setTimestamp(7, Timestamp.valueOf(activity.getRegistrationOpenDate()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            if (activity.getRegistrationDeadline() != null) {
                ps.setTimestamp(8, Timestamp.valueOf(activity.getRegistrationDeadline()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }

            if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0) {
                ps.setInt(9, activity.getMaxParticipants());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            ps.setInt(10, activity.getCreateBy());

            String cleanCover = (coverImageUrl != null && !coverImageUrl.isBlank()) ? coverImageUrl.trim() : null;
            if (cleanCover != null) {
                ps.setString(11, cleanCover);
            } else {
                ps.setNull(11, Types.VARCHAR);
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Activity activity, String coverImageUrl) throws SQLException {
        String updateSql = """
                UPDATE activities
                SET ActivityName = ?, Category = ?, Description = ?, Location = ?, Status = ?,
                    `time` = ?, RegistrationOpenDate = ?, RegistrationDeadLine = ?,
                    MaxParticipants = ?, CoverImageUrl = ?
                WHERE ActivityID = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, activity.getActivityName());
            ps.setString(2, (activity.getCategory() != null && !activity.getCategory().isBlank())
                    ? activity.getCategory()
                    : Activity.DEFAULT_CATEGORY);
            ps.setString(3, activity.getDescription());
            ps.setString(4, activity.getLocation());
            ps.setString(5, activity.getStatus());
            ps.setTimestamp(6, Timestamp.valueOf(activity.getTime()));

            if (activity.getRegistrationOpenDate() != null) {
                ps.setTimestamp(7, Timestamp.valueOf(activity.getRegistrationOpenDate()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            if (activity.getRegistrationDeadline() != null) {
                ps.setTimestamp(8, Timestamp.valueOf(activity.getRegistrationDeadline()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }

            if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0) {
                ps.setInt(9, activity.getMaxParticipants());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            String cleanCover = (coverImageUrl != null && !coverImageUrl.isBlank()) ? coverImageUrl.trim() : null;
            if (cleanCover != null) {
                ps.setString(10, cleanCover);
            } else {
                ps.setNull(10, Types.VARCHAR);
            }

            ps.setInt(11, activity.getActivityId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int activityId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psReg = conn.prepareStatement("DELETE FROM registrations WHERE ActivityID = ?")) {
                    psReg.setInt(1, activityId);
                    psReg.executeUpdate();
                }
                try (PreparedStatement psAct = conn.prepareStatement("DELETE FROM activities WHERE ActivityID = ?")) {
                    psAct.setInt(1, activityId);
                    int affected = psAct.executeUpdate();
                    conn.commit();
                    return affected > 0;
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Activity mapRow(ResultSet rs) throws SQLException {
        Activity a = new Activity();
        a.setActivityId(rs.getInt("ActivityID"));
        a.setActivityName(rs.getString("ActivityName"));
        String cat = rs.getString("Category");
        a.setCategory((cat != null && !cat.isBlank()) ? cat : Activity.DEFAULT_CATEGORY);
        a.setDescription(rs.getString("Description"));
        a.setLocation(rs.getString("Location"));
        a.setStatus(rs.getString("Status"));

        Timestamp timeTs = rs.getTimestamp("time");
        if (timeTs != null) {
            a.setTime(timeTs.toLocalDateTime());
        }

        Timestamp openTs = rs.getTimestamp("RegistrationOpenDate");
        if (openTs != null) {
            a.setRegistrationOpenDate(openTs.toLocalDateTime());
        }

        Timestamp deadlineTs = rs.getTimestamp("RegistrationDeadLine");
        if (deadlineTs != null) {
            a.setRegistrationDeadline(deadlineTs.toLocalDateTime());
        }

        Timestamp createTs = rs.getTimestamp("CreateAt");
        if (createTs != null) {
            a.setCreateAt(createTs.toLocalDateTime());
        }

        int maxPart = rs.getInt("MaxParticipants");
        if (!rs.wasNull()) {
            a.setMaxParticipants(Integer.valueOf(maxPart));
        }

        a.setCreateBy(rs.getInt("CreateBy"));
        a.setCreatorName(rs.getString("CreatorName"));
        a.setRegisteredCount(rs.getInt("RegisteredCount"));
        a.setCoverImageUrl(rs.getString("CoverImageUrl"));
        return a;
    }
}
