package com.clubmanagement.post.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.common.upload.ImageUploadUtil;
import com.clubmanagement.post.bean.Post;
import com.clubmanagement.post.dao.PostDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/admin/posts")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
public class AdminPostServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String FLASH_SUCCESS = "adminPostFlashSuccess";
    private static final String FLASH_ERROR = "adminPostFlashError";
    private static final Set<String> VALID_STATUSES = Set.of(Post.STATUS_PUBLISHED, Post.STATUS_DRAFT);

    private final PostDAO postDAO = new PostDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object success = session.getAttribute(FLASH_SUCCESS);
            if (success != null) {
                request.setAttribute("success", success);
                session.removeAttribute(FLASH_SUCCESS);
            }
            Object error = session.getAttribute(FLASH_ERROR);
            if (error != null) {
                request.setAttribute("error", error);
                session.removeAttribute(FLASH_ERROR);
            }
        }

        String q = trimParam(request.getParameter("q"));
        String category = trimParam(request.getParameter("category"));
        String status = trimParam(request.getParameter("status"));
        String editIdParam = trimParam(request.getParameter("editId"));

        try {
            List<Post> posts = postDAO.search(q, category, status);
            List<String> categories = postDAO.findDistinctCategories(false);

            if (!editIdParam.isEmpty()) {
                try {
                    int editId = Integer.parseInt(editIdParam);
                    Post editPost = postDAO.findById(editId);
                    if (editPost != null) {
                        request.setAttribute("editPost", editPost);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            request.setAttribute("posts", posts);
            request.setAttribute("categories", categories);
            request.setAttribute("q", q);
            request.setAttribute("selectedCategory", category);
            request.setAttribute("selectedStatus", status);
            request.setAttribute("activeAdminMenu", "posts");

            request.getRequestDispatcher("/WEB-INF/views/admin/posts.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai trang quan ly bai viet", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Integer adminUserId = (session != null) ? (Integer) session.getAttribute(SessionUser.ATTR_USER_ID) : null;
        if (adminUserId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = trimParam(request.getParameter("action"));

        try {
            switch (action) {
                case "create" -> handleCreate(request, session, adminUserId);
                case "update" -> handleUpdate(request, session);
                case "togglePin" -> handleTogglePin(request, session);
                case "delete" -> handleDelete(request, session);
                default -> session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat bai viet", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/posts");
    }

    private void handleCreate(HttpServletRequest request, HttpSession session, int adminUserId)
            throws SQLException, IOException, ServletException {
        Post post = parseAndValidatePost(request, session, null);
        if (post == null) {
            return;
        }
        post.setCreateBy(Integer.valueOf(adminUserId));

        postDAO.create(post);
        session.setAttribute(FLASH_SUCCESS, "Đã đăng bài viết \"" + post.getTitle() + "\" thành công.");
    }

    private void handleUpdate(HttpServletRequest request, HttpSession session)
            throws SQLException, IOException, ServletException {
        int postId;
        try {
            postId = Integer.parseInt(trimParam(request.getParameter("postId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã bài viết không hợp lệ.");
            return;
        }

        Post existing = postDAO.findById(postId);
        if (existing == null) {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy bài viết cần cập nhật.");
            return;
        }

        String fallbackCover = "1".equals(request.getParameter("removeCoverImage"))
                ? null
                : existing.getCoverImageUrl();

        Post post = parseAndValidatePost(request, session, fallbackCover);
        if (post == null) {
            return;
        }
        post.setPostId(postId);

        if (postDAO.update(post)) {
            session.setAttribute(FLASH_SUCCESS, "Đã cập nhật bài viết #" + postId + " thành công.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy bài viết cần cập nhật.");
        }
    }

    private Post parseAndValidatePost(
            HttpServletRequest request,
            HttpSession session,
            String existingCoverUrl) throws IOException, ServletException {
        String title = trimParam(request.getParameter("title"));
        String category = trimParam(request.getParameter("category"));
        String summary = trimParam(request.getParameter("summary"));
        String content = trimParam(request.getParameter("content"));
        String tags = trimParam(request.getParameter("tags"));
        String status = trimParam(request.getParameter("status"));
        boolean pinned = "1".equals(request.getParameter("pinned"));

        if (title.isEmpty() || category.isEmpty() || content.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Vui lòng nhập đầy đủ Tiêu đề, Danh mục và Nội dung.");
            return null;
        }
        if (category.length() > 100) {
            session.setAttribute(FLASH_ERROR, "Danh mục không được vượt quá 100 ký tự.");
            return null;
        }
        if (tags.length() > 500) {
            session.setAttribute(FLASH_ERROR, "Tags không được vượt quá 500 ký tự.");
            return null;
        }

        String normalizedStatus = status.isEmpty() ? Post.STATUS_PUBLISHED : status;
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            session.setAttribute(FLASH_ERROR, "Trạng thái bài viết không hợp lệ.");
            return null;
        }

        String coverImageUrl = existingCoverUrl;
        Part coverPart = request.getPart("coverImageFile");
        if (coverPart != null && coverPart.getSize() > 0) {
            try {
                coverImageUrl = ImageUploadUtil.saveImage(coverPart, "posts", request.getContextPath());
            } catch (IllegalArgumentException e) {
                session.setAttribute(FLASH_ERROR, e.getMessage());
                return null;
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
        post.setPinned(pinned);
        post.setReadTime(estimateReadTime(content));
        return post;
    }

    private void handleTogglePin(HttpServletRequest request, HttpSession session) throws SQLException {
        int postId;
        try {
            postId = Integer.parseInt(trimParam(request.getParameter("postId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã bài viết không hợp lệ.");
            return;
        }

        boolean pinned = "1".equals(request.getParameter("pinned"));
        if (postDAO.togglePin(postId, pinned)) {
            session.setAttribute(FLASH_SUCCESS,
                    pinned ? "Đã ghim bài viết #" + postId + " lên đầu." : "Đã bỏ ghim bài viết #" + postId + ".");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể cập nhật trạng thái ghim.");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int postId;
        try {
            postId = Integer.parseInt(trimParam(request.getParameter("postId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã bài viết không hợp lệ.");
            return;
        }

        if (postDAO.delete(postId)) {
            session.setAttribute(FLASH_SUCCESS, "Đã xóa bài viết #" + postId + " thành công.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy bài viết để xóa.");
        }
    }

    private static int estimateReadTime(String content) {
        if (content == null || content.isBlank()) {
            return 1;
        }
        int words = content.trim().split("\\s+").length;
        return Math.max(1, (words + 199) / 200);
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
