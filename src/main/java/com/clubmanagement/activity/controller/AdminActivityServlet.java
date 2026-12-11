package com.clubmanagement.activity.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.bo.ActivityBO;
import com.clubmanagement.activity.bo.RegistrationBO;
import com.clubmanagement.activity.bo.RegistrationBO.ActivityStats;
import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.bo.BusinessException;
import com.clubmanagement.common.session.SessionUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/admin/activities")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
public class AdminActivityServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String FLASH_SUCCESS = "adminActivityFlashSuccess";
    private static final String FLASH_ERROR = "adminActivityFlashError";

    private final ActivityBO activityBO = new ActivityBO();
    private final RegistrationBO registrationBO = new RegistrationBO();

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
        String regActivityIdParam = trimParam(request.getParameter("regActivityId"));

        try {
            List<Activity> activities = activityBO.search(q, category, status);

            if (!editIdParam.isEmpty()) {
                try {
                    int editId = Integer.parseInt(editIdParam);
                    Activity editActivity = activityBO.findById(editId);
                    if (editActivity != null) {
                        request.setAttribute("editActivity", editActivity);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            if (!regActivityIdParam.isEmpty()) {
                try {
                    int regActId = Integer.parseInt(regActivityIdParam);
                    Activity regActivity = activityBO.findById(regActId);
                    if (regActivity != null) {
                        List<Registration> registrations = registrationBO.findByActivityId(regActId);
                        ActivityStats stats = registrationBO.statsOf(registrations);

                        request.setAttribute("regActivity", regActivity);
                        request.setAttribute("registrations", registrations);
                        request.setAttribute("activeRegCount", Long.valueOf(stats.getActiveRegCount()));
                        request.setAttribute("attendedCount", Long.valueOf(stats.getAttendedCount()));
                        request.setAttribute("attendanceRate", Long.valueOf(stats.getAttendanceRate()));
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            request.setAttribute("activities", activities);
            request.setAttribute("q", q);
            request.setAttribute("selectedCategory", category);
            request.setAttribute("selectedStatus", status);
            request.setAttribute("activeAdminMenu", "activities");

            request.getRequestDispatcher("/WEB-INF/views/admin/activities.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai trang quan ly hoat dong", e);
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
                case "delete" -> handleDelete(request, session);
                case "toggleAttendance" -> {
                    int regActivityId = handleToggleAttendance(request, session, adminUserId);
                    if (regActivityId > 0) {
                        response.sendRedirect(request.getContextPath() + "/admin/activities?regActivityId=" + regActivityId);
                        return;
                    }
                }
                case "attendAll" -> {
                    int regActivityId = handleBulkAttendance(request, session, adminUserId, true);
                    if (regActivityId > 0) {
                        response.sendRedirect(request.getContextPath() + "/admin/activities?regActivityId=" + regActivityId);
                        return;
                    }
                }
                case "resetAttendance" -> {
                    int regActivityId = handleBulkAttendance(request, session, adminUserId, false);
                    if (regActivityId > 0) {
                        response.sendRedirect(request.getContextPath() + "/admin/activities?regActivityId=" + regActivityId);
                        return;
                    }
                }
                default -> session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat hoat dong", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/activities");
    }

    private void handleCreate(HttpServletRequest request, HttpSession session, int adminUserId)
            throws SQLException, IOException, ServletException {
        ActivityBO.Form form = buildForm(request, null);
        try {
            Activity activity = activityBO.create(form, adminUserId);
            session.setAttribute(FLASH_SUCCESS,
                    "Đã tạo hoạt động \"" + activity.getActivityName() + "\" thành công.");
        } catch (BusinessException e) {
            session.setAttribute(FLASH_ERROR, e.getMessage());
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpSession session)
            throws SQLException, IOException, ServletException {
        int activityId;
        try {
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            return;
        }

        Activity existing = activityBO.findById(activityId);
        if (existing == null) {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy hoạt động cần cập nhật.");
            return;
        }

        String fallbackCover = "1".equals(request.getParameter("removeCoverImage"))
                ? null
                : existing.getCoverImageUrl();

        ActivityBO.Form form = buildForm(request, fallbackCover);
        try {
            BoResult result = activityBO.update(activityId, form);
            session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
        } catch (BusinessException e) {
            session.setAttribute(FLASH_ERROR, e.getMessage());
        }
    }

    private ActivityBO.Form buildForm(HttpServletRequest request, String existingCoverUrl)
            throws IOException, ServletException {
        ActivityBO.Form form = new ActivityBO.Form();
        form.setActivityName(request.getParameter("activityName"));
        form.setCategory(request.getParameter("category"));
        form.setLocation(request.getParameter("location"));
        form.setDescription(request.getParameter("description"));
        form.setStatus(request.getParameter("status"));
        form.setTimeRaw(request.getParameter("time"));
        form.setOpenDateRaw(request.getParameter("registrationOpenDate"));
        form.setDeadlineRaw(request.getParameter("registrationDeadline"));
        form.setMaxParticipantsRaw(request.getParameter("maxParticipants"));
        form.setExistingCoverUrl(existingCoverUrl);
        form.setContextPath(request.getContextPath());

        Part coverPart = request.getPart("coverImageFile");
        form.setCoverPart(coverPart);
        return form;
    }

    private void handleDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int activityId;
        try {
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            return;
        }

        BoResult result = activityBO.delete(activityId);
        session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
    }

    private int handleToggleAttendance(HttpServletRequest request, HttpSession session, int adminUserId)
            throws SQLException {
        int registrationId;
        int activityId;
        try {
            registrationId = Integer.parseInt(trimParam(request.getParameter("registrationId")));
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Thông tin điểm danh không hợp lệ.");
            return 0;
        }

        boolean attended = "1".equals(request.getParameter("attended"));
        BoResult result = registrationBO.markAttendance(registrationId, activityId, attended, adminUserId);
        session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
        return activityId;
    }

    private int handleBulkAttendance(HttpServletRequest request, HttpSession session, int adminUserId, boolean attended)
            throws SQLException {
        int activityId;
        try {
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            return 0;
        }

        BoResult result = registrationBO.markAllAttendance(activityId, attended, adminUserId);
        session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
        return activityId;
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
