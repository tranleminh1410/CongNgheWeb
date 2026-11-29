package com.clubmanagement.activity.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.dao.ActivityDAO;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.common.session.SessionUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/activities")
public class AdminActivityServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String FLASH_SUCCESS = "adminActivityFlashSuccess";
    private static final String FLASH_ERROR = "adminActivityFlashError";

    private final ActivityDAO activityDAO = new ActivityDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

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
        String status = trimParam(request.getParameter("status"));
        String editIdParam = trimParam(request.getParameter("editId"));
        String regActivityIdParam = trimParam(request.getParameter("regActivityId"));

        try {
            List<Activity> activities = activityDAO.search(q, status);

            if (!editIdParam.isEmpty()) {
                try {
                    int editId = Integer.parseInt(editIdParam);
                    Activity editActivity = activityDAO.findById(editId);
                    if (editActivity != null) {
                        request.setAttribute("editActivity", editActivity);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            if (!regActivityIdParam.isEmpty()) {
                try {
                    int regActId = Integer.parseInt(regActivityIdParam);
                    Activity regActivity = activityDAO.findById(regActId);
                    if (regActivity != null) {
                        List<Registration> registrations = registrationDAO.findByActivityId(regActId);
                        request.setAttribute("regActivity", regActivity);
                        request.setAttribute("registrations", registrations);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            request.setAttribute("activities", activities);
            request.setAttribute("q", q);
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
                case "changeStatus" -> handleChangeStatus(request, session);
                case "delete" -> handleDelete(request, session);
                case "toggleAttendance" -> {
                    int regActivityId = handleToggleAttendance(request, session, adminUserId);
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

    private void handleCreate(HttpServletRequest request, HttpSession session, int adminUserId) throws SQLException {
        String name = trimParam(request.getParameter("activityName"));
        String location = trimParam(request.getParameter("location"));
        String description = trimParam(request.getParameter("description"));
        String status = trimParam(request.getParameter("status"));
        String timeRaw = trimParam(request.getParameter("time"));
        String openDateRaw = trimParam(request.getParameter("registrationOpenDate"));
        String deadlineRaw = trimParam(request.getParameter("registrationDeadline"));
        String maxParticipantsRaw = trimParam(request.getParameter("maxParticipants"));
        String coverImageUrl = trimParam(request.getParameter("coverImageUrl"));

        if (name.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Tên hoạt động không được để trống.");
            return;
        }

        LocalDateTime time = parseDateTime(timeRaw);
        if (time == null) {
            session.setAttribute(FLASH_ERROR, "Thời gian tổ chức không hợp lệ.");
            return;
        }

        LocalDateTime openDate = parseDateTime(openDateRaw);
        LocalDateTime deadline = parseDateTime(deadlineRaw);
        if (openDate != null && deadline != null && deadline.isBefore(openDate)) {
            session.setAttribute(FLASH_ERROR, "Hạn chót đăng ký phải sau ngày mở đăng ký.");
            return;
        }

        Integer maxParticipants = parsePositiveInt(maxParticipantsRaw);

        Activity activity = new Activity();
        activity.setActivityName(name);
        activity.setLocation(location.isEmpty() ? null : location);
        activity.setDescription(description.isEmpty() ? null : description);
        activity.setStatus(status.isEmpty() ? Activity.STATUS_OPEN : status);
        activity.setTime(time);
        activity.setRegistrationOpenDate(openDate);
        activity.setRegistrationDeadline(deadline);
        activity.setMaxParticipants(maxParticipants);
        activity.setCreateBy(adminUserId);

        activityDAO.create(activity, coverImageUrl);
        session.setAttribute(FLASH_SUCCESS, "Đã tạo hoạt động \"" + name + "\" thành công.");
    }

    private void handleUpdate(HttpServletRequest request, HttpSession session) throws SQLException {
        int activityId;
        try {
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            return;
        }

        String name = trimParam(request.getParameter("activityName"));
        String location = trimParam(request.getParameter("location"));
        String description = trimParam(request.getParameter("description"));
        String status = trimParam(request.getParameter("status"));
        String timeRaw = trimParam(request.getParameter("time"));
        String openDateRaw = trimParam(request.getParameter("registrationOpenDate"));
        String deadlineRaw = trimParam(request.getParameter("registrationDeadline"));
        String maxParticipantsRaw = trimParam(request.getParameter("maxParticipants"));
        String coverImageUrl = trimParam(request.getParameter("coverImageUrl"));

        if (name.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Tên hoạt động không được để trống.");
            return;
        }

        LocalDateTime time = parseDateTime(timeRaw);
        if (time == null) {
            session.setAttribute(FLASH_ERROR, "Thời gian tổ chức không hợp lệ.");
            return;
        }

        LocalDateTime openDate = parseDateTime(openDateRaw);
        LocalDateTime deadline = parseDateTime(deadlineRaw);
        if (openDate != null && deadline != null && deadline.isBefore(openDate)) {
            session.setAttribute(FLASH_ERROR, "Hạn chót đăng ký phải sau ngày mở đăng ký.");
            return;
        }

        Activity activity = new Activity();
        activity.setActivityId(activityId);
        activity.setActivityName(name);
        activity.setLocation(location.isEmpty() ? null : location);
        activity.setDescription(description.isEmpty() ? null : description);
        activity.setStatus(status.isEmpty() ? Activity.STATUS_OPEN : status);
        activity.setTime(time);
        activity.setRegistrationOpenDate(openDate);
        activity.setRegistrationDeadline(deadline);
        activity.setMaxParticipants(parsePositiveInt(maxParticipantsRaw));

        boolean updated = activityDAO.update(activity, coverImageUrl);
        if (updated) {
            session.setAttribute(FLASH_SUCCESS, "Đã cập nhật hoạt động #" + activityId + " thành công.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy hoạt động cần cập nhật.");
        }
    }

    private void handleChangeStatus(HttpServletRequest request, HttpSession session) throws SQLException {
        int activityId;
        try {
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            return;
        }

        String newStatus = trimParam(request.getParameter("newStatus"));
        if (newStatus.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Trạng thái không hợp lệ.");
            return;
        }

        if (activityDAO.updateStatus(activityId, newStatus)) {
            session.setAttribute(FLASH_SUCCESS, "Đã đổi trạng thái hoạt động #" + activityId + " sang " + newStatus + ".");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể đổi trạng thái hoạt động.");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int activityId;
        try {
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            return;
        }

        if (activityDAO.delete(activityId)) {
            session.setAttribute(FLASH_SUCCESS, "Đã xóa hoạt động #" + activityId + " thành công.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy hoạt động để xóa.");
        }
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
        if (registrationDAO.updateAttendance(registrationId, attended, adminUserId)) {
            session.setAttribute(FLASH_SUCCESS,
                    attended ? "Đã xác nhận điểm danh thành viên." : "Đã hủy điểm danh thành viên.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể cập nhật điểm danh.");
        }
        return activityId;
    }

    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static Integer parsePositiveInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? Integer.valueOf(val) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
