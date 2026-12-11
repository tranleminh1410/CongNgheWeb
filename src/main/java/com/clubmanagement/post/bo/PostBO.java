package com.clubmanagement.post.bo;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.bo.BusinessException;
import com.clubmanagement.common.upload.ImageUploadUtil;
import com.clubmanagement.post.bean.Post;
import com.clubmanagement.post.dao.PostDAO;

import jakarta.servlet.http.Part;

public class PostBO {

    private static final Set<String> VALID_STATUSES = Set.of(Post.STATUS_PUBLISHED, Post.STATUS_DRAFT);

    public static class Form {

        private int postId;
        private String title;
        private String category;
        private String summary;
        private String content;
        private String tags;
        private String status;
        private boolean pinned;
        private Part coverPart;
        private String contextPath;
        private String existingCoverUrl;

        public int getPostId() {
            return postId;
        }

        public void setPostId(int postId) {
            this.postId = postId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getTags() {
            return tags;
        }

        public void setTags(String tags) {
            this.tags = tags;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public boolean isPinned() {
            return pinned;
        }

        public void setPinned(boolean pinned) {
            this.pinned = pinned;
        }

        public Part getCoverPart() {
            return coverPart;
        }

        public void setCoverPart(Part coverPart) {
            this.coverPart = coverPart;
        }

        public String getContextPath() {
            return contextPath;
        }

        public void setContextPath(String contextPath) {
            this.contextPath = contextPath;
        }

        public String getExistingCoverUrl() {
            return existingCoverUrl;
        }

        public void setExistingCoverUrl(String existingCoverUrl) {
            this.existingCoverUrl = existingCoverUrl;
        }
    }

    private final PostDAO postDAO = new PostDAO();

    public List<Post> search(String keyword, String category, String status) throws SQLException {
        return postDAO.search(keyword, category, status);
    }

    public List<String> findDistinctCategories(boolean publishedOnly) throws SQLException {
        return postDAO.findDistinctCategories(publishedOnly);
    }

    public Post findById(int postId) throws SQLException {
        return postDAO.findById(postId);
    }

    public Post findPublishedDetail(int postId) throws SQLException {
        Post post = postDAO.findById(postId);
        if (post == null || !Post.STATUS_PUBLISHED.equalsIgnoreCase(post.getStatus())) {
            return null;
        }
        postDAO.incrementViewCount(postId);
        post.setViewCount(post.getViewCount() + 1);
        return post;
    }

    public Post create(Form form, int adminUserId) throws SQLException, BusinessException, IOException {
        Post post = validate(form);
        post.setCreateBy(Integer.valueOf(adminUserId));
        postDAO.create(post);
        return post;
    }

    public BoResult update(Form form) throws SQLException, BusinessException, IOException {
        Post existing = postDAO.findById(form.getPostId());
        if (existing == null) {
            return BoResult.error("Không tìm thấy bài viết cần cập nhật.");
        }

        Post post = validate(form);
        post.setPostId(form.getPostId());

        if (!postDAO.update(post)) {
            return BoResult.error("Không tìm thấy bài viết cần cập nhật.");
        }
        return BoResult.ok("Đã cập nhật bài viết #" + form.getPostId() + " thành công.");
    }

    public BoResult togglePin(int postId, boolean pinned) throws SQLException {
        if (!postDAO.togglePin(postId, pinned)) {
            return BoResult.error("Không thể cập nhật trạng thái ghim.");
        }
        return BoResult.ok(pinned
                ? "Đã ghim bài viết #" + postId + " lên đầu."
                : "Đã bỏ ghim bài viết #" + postId + ".");
    }

    public BoResult delete(int postId) throws SQLException {
        if (!postDAO.delete(postId)) {
            return BoResult.error("Không tìm thấy bài viết để xóa.");
        }
        return BoResult.ok("Đã xóa bài viết #" + postId + " thành công.");
    }

    private Post validate(Form form) throws BusinessException, IOException {
        String title = trim(form.getTitle());
        String category = trim(form.getCategory());
        String summary = trim(form.getSummary());
        String content = trim(form.getContent());
        String tags = trim(form.getTags());
        String status = trim(form.getStatus());

        if (title.isEmpty() || category.isEmpty() || content.isEmpty()) {
            throw new BusinessException("Vui lòng nhập đầy đủ Tiêu đề, Danh mục và Nội dung.");
        }
        if (category.length() > 100) {
            throw new BusinessException("Danh mục không được vượt quá 100 ký tự.");
        }
        if (tags.length() > 500) {
            throw new BusinessException("Tags không được vượt quá 500 ký tự.");
        }

        String normalizedStatus = status.isEmpty() ? Post.STATUS_PUBLISHED : status;
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new BusinessException("Trạng thái bài viết không hợp lệ.");
        }

        String coverImageUrl = form.getExistingCoverUrl();
        Part coverPart = form.getCoverPart();
        if (coverPart != null && coverPart.getSize() > 0) {
            try {
                coverImageUrl = ImageUploadUtil.saveImage(coverPart, "posts", form.getContextPath());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(e.getMessage());
            }
        }

        Post post = new Post();
        post.setTitle(title);
        post.setCategory(category);
        post.setSummary(summary.isEmpty() ? null : summary);
        post.setContent(content);
        post.setTags(tags.isEmpty() ? null : tags);
        post.setCoverImageUrl(coverImageUrl);
        post.setStatus(normalizedStatus);
        post.setPinned(form.isPinned());
        post.setReadTime(estimateReadTime(content));
        return post;
    }

    private static int estimateReadTime(String content) {
        if (content == null || content.isBlank()) {
            return 1;
        }
        int words = content.trim().split("\\s+").length;
        return Math.max(1, (words + 199) / 200);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
