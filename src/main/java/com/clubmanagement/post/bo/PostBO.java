package com.clubmanagement.post.bo;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.clubmanagement.common.bo.ActionResult;
import com.clubmanagement.post.bean.Post;
import com.clubmanagement.post.dao.PostDAO;

public class PostBO {

    private static final Set<String> VALID_STATUSES = Set.of(Post.STATUS_PUBLISHED, Post.STATUS_DRAFT);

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

    public Post findPublishedDetailAndIncrementView(int postId) throws SQLException {
        Post detailPost = postDAO.findById(postId);
        if (detailPost != null && Post.STATUS_PUBLISHED.equalsIgnoreCase(detailPost.getStatus())) {
            postDAO.incrementViewCount(postId);
            detailPost.setViewCount(detailPost.getViewCount() + 1);
            return detailPost;
        }
        return null;
    }

    public ActionResult create(
            String title,
            String category,
            String summary,
            String content,
            String tags,
            String status,
            boolean pinned,
            String coverImageUrl,
            int adminUserId) throws SQLException {

        ValidationOutcome outcome = validateAndBuild(
                title, category, summary, content, tags, status, pinned, coverImageUrl);
        if (outcome.error != null) {
            return ActionResult.fail(outcome.error);
        }

        Post post = outcome.post;
        post.setCreateBy(Integer.valueOf(adminUserId));
        postDAO.create(post);
        return ActionResult.ok("Đã đăng bài viết \"" + post.getTitle() + "\" thành công.");
    }

    public ActionResult update(
            int postId,
            String title,
            String category,
            String summary,
            String content,
            String tags,
            String status,
            boolean pinned,
            String coverImageUrl) throws SQLException {

        ValidationOutcome outcome = validateAndBuild(
                title, category, summary, content, tags, status, pinned, coverImageUrl);
        if (outcome.error != null) {
            return ActionResult.fail(outcome.error);
        }

        Post post = outcome.post;
        post.setPostId(postId);
        if (postDAO.update(post)) {
            return ActionResult.ok("Đã cập nhật bài viết #" + postId + " thành công.");
        }
        return ActionResult.fail("Không tìm thấy bài viết cần cập nhật.");
    }

    public ActionResult togglePin(int postId, boolean pinned) throws SQLException {
        if (postDAO.togglePin(postId, pinned)) {
            return ActionResult.ok(
                    pinned ? "Đã ghim bài viết #" + postId + " lên đầu." : "Đã bỏ ghim bài viết #" + postId + ".");
        }
        return ActionResult.fail("Không thể cập nhật trạng thái ghim.");
    }

    public ActionResult delete(int postId) throws SQLException {
        if (postDAO.delete(postId)) {
            return ActionResult.ok("Đã xóa bài viết #" + postId + " thành công.");
        }
        return ActionResult.fail("Không tìm thấy bài viết để xóa.");
    }

    private ValidationOutcome validateAndBuild(
            String title,
            String category,
            String summary,
            String content,
            String tags,
            String status,
            boolean pinned,
            String coverImageUrl) {

        if (title == null || title.isEmpty() || category == null || category.isEmpty()
                || content == null || content.isEmpty()) {
            return new ValidationOutcome(null, "Vui lòng nhập đầy đủ Tiêu đề, Danh mục và Nội dung.");
        }
        if (category.length() > 100) {
            return new ValidationOutcome(null, "Danh mục không được vượt quá 100 ký tự.");
        }
        if (tags != null && tags.length() > 500) {
            return new ValidationOutcome(null, "Tags không được vượt quá 500 ký tự.");
        }

        String normalizedStatus = (status == null || status.isEmpty()) ? Post.STATUS_PUBLISHED : status;
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            return new ValidationOutcome(null, "Trạng thái bài viết không hợp lệ.");
        }

        Post post = new Post();
        post.setTitle(title);
        post.setCategory(category);
        post.setSummary((summary == null || summary.isEmpty()) ? null : summary);
        post.setContent(content);
        post.setTags((tags == null || tags.isEmpty()) ? null : tags);
        post.setCoverImageUrl(coverImageUrl);
        post.setStatus(normalizedStatus);
        post.setPinned(pinned);
        post.setReadTime(estimateReadTime(content));
        return new ValidationOutcome(post, null);
    }

    private static int estimateReadTime(String content) {
        if (content == null || content.isBlank()) {
            return 1;
        }
        int words = content.trim().split("\\s+").length;
        return Math.max(1, (words + 199) / 200);
    }

    private record ValidationOutcome(Post post, String error) {
    }
}
