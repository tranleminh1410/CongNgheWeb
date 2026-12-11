package com.clubmanagement.post.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.bo.BusinessException;
import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.post.bean.Post;
import com.clubmanagement.post.bo.PostBO;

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

    private final PostBO postBO = new PostBO();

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
            List<Post> posts = postBO.search(q, category, status);
            List<String> categories = postBO.findDistinctCategories(false);

            if (!editIdParam.isEmpty()) {
                try {
                    int editId = Integer.parseInt(editIdParam);
                    Post editPost = postBO.findById(editId);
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
        PostBO.Form form = buildForm(request, null);
        try {
            Post post = postBO.create(form, adminUserId);
            session.setAttribute(FLASH_SUCCESS,
                    "Đã đăng bài viết \"" + post.getTitle() + "\" thành công.");
        } catch (BusinessException e) {
            session.setAttribute(FLASH_ERROR, e.getMessage());
        }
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

        Post existing = postBO.findById(postId);
        if (existing == null) {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy bài viết cần cập nhật.");
            return;
        }

        String fallbackCover = "1".equals(request.getParameter("removeCoverImage"))
                ? null
                : existing.getCoverImageUrl();

        PostBO.Form form = buildForm(request, fallbackCover);
        form.setPostId(postId);

        try {
            BoResult result = postBO.update(form);
            session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
        } catch (BusinessException e) {
            session.setAttribute(FLASH_ERROR, e.getMessage());
        }
    }

    private PostBO.Form buildForm(HttpServletRequest request, String existingCoverUrl)
            throws IOException, ServletException {
        PostBO.Form form = new PostBO.Form();
        form.setTitle(request.getParameter("title"));
        form.setCategory(request.getParameter("category"));
        form.setSummary(request.getParameter("summary"));
        form.setContent(request.getParameter("content"));
        form.setTags(request.getParameter("tags"));
        form.setStatus(request.getParameter("status"));
        form.setPinned("1".equals(request.getParameter("pinned")));
        form.setExistingCoverUrl(existingCoverUrl);
        form.setContextPath(request.getContextPath());

        Part coverPart = request.getPart("coverImageFile");
        form.setCoverPart(coverPart);
        return form;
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
        BoResult result = postBO.togglePin(postId, pinned);
        session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
    }

    private void handleDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int postId;
        try {
            postId = Integer.parseInt(trimParam(request.getParameter("postId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã bài viết không hợp lệ.");
            return;
        }

        BoResult result = postBO.delete(postId);
        session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
