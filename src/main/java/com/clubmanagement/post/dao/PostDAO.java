package com.clubmanagement.post.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.clubmanagement.common.db.DBConnection;
import com.clubmanagement.post.bean.Post;

public class PostDAO {

    private static final String BASE_SELECT = """
            SELECT p.PostID, p.Title, p.Content, p.category, p.status,
                   p.createdDate, p.UpdateTime, p.Summary, p.Tags,
                   p.CoverImageUrl, p.IsPinned, p.ViewCount, p.ReadTime, p.CreateBy,
                   COALESCE(m.FullName, u.Email) AS AuthorName
            FROM posts p
            LEFT JOIN users u ON p.CreateBy = u.UserID
            LEFT JOIN members m ON u.UserID = m.UserID
            """;

    public List<Post> search(String keyword, String category, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE 1=1");

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            sql.append(" AND (p.Title LIKE ? OR p.Summary LIKE ? OR p.Content LIKE ? OR p.Tags LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        if (category != null && !category.isBlank()) {
            sql.append(" AND p.category = ?");
            params.add(category.trim());
        }

        if (status != null && !status.isBlank() && !"All".equalsIgnoreCase(status.trim())) {
            sql.append(" AND p.status = ?");
            params.add(status.trim());
        }

        sql.append(" ORDER BY p.IsPinned DESC, p.createdDate DESC, p.PostID DESC");

        List<Post> result = new ArrayList<>();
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

    public List<String> findDistinctCategories(boolean publishedOnly) throws SQLException {
        List<String> categories = new ArrayList<>();
        String sql = publishedOnly
                ? "SELECT DISTINCT category FROM posts WHERE status = 'Published' AND category IS NOT NULL AND category <> '' ORDER BY category ASC"
                : "SELECT DISTINCT category FROM posts WHERE category IS NOT NULL AND category <> '' ORDER BY category ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString(1));
            }
        }
        return categories;
    }

    public Post findById(int postId) throws SQLException {
        if (postId <= 0) {
            return null;
        }

        String sql = BASE_SELECT + " WHERE p.PostID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void incrementViewCount(int postId) throws SQLException {
        String sql = "UPDATE posts SET ViewCount = ViewCount + 1 WHERE PostID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.executeUpdate();
        }
    }

    public int create(Post post) throws SQLException {
        String sql = """
                INSERT INTO posts (
                    Title, Content, category, status, Summary, Tags,
                    CoverImageUrl, IsPinned, ReadTime, CreateBy
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setString(3, post.getCategory());
            ps.setString(4, post.getStatus() != null ? post.getStatus() : Post.STATUS_PUBLISHED);
            ps.setString(5, post.getSummary());
            ps.setString(6, post.getTags());
            ps.setString(7, post.getCoverImageUrl());
            ps.setBoolean(8, post.isPinned());
            ps.setInt(9, post.getReadTime() > 0 ? post.getReadTime() : 1);

            if (post.getCreateBy() != null && post.getCreateBy() > 0) {
                ps.setInt(10, post.getCreateBy());
            } else {
                ps.setNull(10, Types.INTEGER);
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

    public boolean update(Post post) throws SQLException {
        String sql = """
                UPDATE posts
                SET Title = ?, Content = ?, category = ?, status = ?,
                    UpdateTime = CURRENT_TIMESTAMP, Summary = ?, Tags = ?,
                    CoverImageUrl = ?, IsPinned = ?, ReadTime = ?
                WHERE PostID = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setString(3, post.getCategory());
            ps.setString(4, post.getStatus());
            ps.setString(5, post.getSummary());
            ps.setString(6, post.getTags());
            ps.setString(7, post.getCoverImageUrl());
            ps.setBoolean(8, post.isPinned());
            ps.setInt(9, post.getReadTime() > 0 ? post.getReadTime() : 1);
            ps.setInt(10, post.getPostId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean togglePin(int postId, boolean pinned) throws SQLException {
        String sql = "UPDATE posts SET IsPinned = ?, UpdateTime = CURRENT_TIMESTAMP WHERE PostID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, pinned);
            ps.setInt(2, postId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int postId) throws SQLException {
        String sql = "DELETE FROM posts WHERE PostID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            return ps.executeUpdate() > 0;
        }
    }

    private Post mapRow(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setPostId(rs.getInt("PostID"));
        p.setTitle(rs.getString("Title"));
        p.setContent(rs.getString("Content"));
        p.setCategory(rs.getString("category"));
        p.setStatus(rs.getString("status"));

        Timestamp createdTs = rs.getTimestamp("createdDate");
        if (createdTs != null) {
            p.setCreatedDate(createdTs.toLocalDateTime());
        }

        Timestamp updateTs = rs.getTimestamp("UpdateTime");
        if (updateTs != null) {
            p.setUpdateTime(updateTs.toLocalDateTime());
        }

        p.setSummary(rs.getString("Summary"));
        p.setTags(rs.getString("Tags"));
        p.setCoverImageUrl(rs.getString("CoverImageUrl"));
        p.setPinned(rs.getBoolean("IsPinned"));
        p.setViewCount(rs.getInt("ViewCount"));
        p.setReadTime(rs.getInt("ReadTime"));

        int createBy = rs.getInt("CreateBy");
        if (!rs.wasNull()) {
            p.setCreateBy(Integer.valueOf(createBy));
        }

        p.setAuthorName(rs.getString("AuthorName"));
        return p;
    }
}
