package com.clubmanagement.post.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.common.bo.ActionResult;
import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.common.upload.ImageUploadUtil;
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
    private static final String INVALID_UPLOAD = "__INVALID_UPLOAD__";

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
        String coverImageUrl = resolveCoverImage(request, session, null);
        if (INVALID_UPLOAD.equals(coverImageUrl)) {
            return;
        }

        ActionResult result = postBO.create(
                trimParam(request.getParameter("title")),
                trimParam(request.getParameter("category")),
                trimParam(request.getParameter("summary")),
                trimParam(request.getParameter("content")),
                trimParam(request.getParameter("tags")),
                trimParam(request.getParameter("status")),
                "1".equals(request.getParameter("pinned")),
                coverImageUrl,
                adminUserId);
        applyFlash(session, result);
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
        String coverImageUrl = resolveCoverImage(request, session, fallbackCover);
        if (INVALID_UPLOAD.equals(coverImageUrl)) {
            return;
        }

        ActionResult result = postBO.update(
                postId,
                trimParam(request.getParameter("title")),
                trimParam(request.getParameter("category")),
                trimParam(request.getParameter("summary")),
                trimParam(request.getParameter("content")),
                trimParam(request.getParameter("tags")),
                trimParam(request.getParameter("status")),
                "1".equals(request.getParameter("pinned")),
                coverImageUrl);
        applyFlash(session, result);
    }

    private void handleTogglePin(HttpServletRequest request, HttpSession session) throws SQLException {
        int postId;
        try {
            postId = Integer.parseInt(trimParam(request.getParameter("postId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã bài viết không hợp lệ.");
            return;
        }
        applyFlash(session, postBO.togglePin(postId, "1".equals(request.getParameter("pinned"))));
    }

    private void handleDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int postId;
        try {
            postId = Integer.parseInt(trimParam(request.getParameter("postId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã bài viết không hợp lệ.");
            return;
        }
        applyFlash(session, postBO.delete(postId));
    }

    private static String resolveCoverImage(HttpServletRequest request, HttpSession session, String fallbackUrl)
            throws IOException, ServletException {
        Part coverPart = request.getPart("coverImageFile");
        if (coverPart != null && coverPart.getSize() > 0) {
            try {
                return ImageUploadUtil.saveImage(coverPart, "posts", request.getContextPath());
            } catch (IllegalArgumentException e) {
                session.setAttribute(FLASH_ERROR, e.getMessage());
                return INVALID_UPLOAD;
            }
        }
        return fallbackUrl;
    }

    private static void applyFlash(HttpSession session, ActionResult result) {
        session.setAttribute(result.success() ? FLASH_SUCCESS : FLASH_ERROR, result.message());
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
