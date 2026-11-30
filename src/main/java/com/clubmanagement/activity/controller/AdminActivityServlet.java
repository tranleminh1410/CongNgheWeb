package com.clubmanagement.activity.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.dao.ActivityDAO;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.common.upload.ImageUploadUtil;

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
    private static final Set<String> VALID_STATUSES = Set.of(
            Activity.STATUS_OPEN,
            Activity.STATUS_CLOSED,
            Activity.STATUS_COMPLETED,
            Activity.STATUS_CANCELLED);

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
        String category = trimParam(request.getParameter("category"));
        String status = trimParam(request.getParameter("status"));
        String editIdParam = trimParam(request.getParameter("editId"));
        String regActivityIdParam = trimParam(request.getParameter("regActivityId"));

        try {
            List<Activity> activities = activityDAO.search(q, category, status);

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
                        long activeRegCount = registrations.stream()
                                .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus()))
                                .count();
                        long attendedCount = registrations.stream()
                                .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus())
                                        && r.isAttended())
                                .count();
                        long attendanceRate = (activeRegCount > 0)
                                ? Math.round((attendedCount * 100.0) / activeRegCount)
                                : 0;

                        request.setAttribute("regActivity", regActivity);
                        request.setAttribute("registrations", registrations);
                        request.setAttribute("activeRegCount", Long.valueOf(activeRegCount));
                        request.setAttribute("attendedCount", Long.valueOf(attendedCount));
                        request.setAttribute("attendanceRate", Long.valueOf(attendanceRate));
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
        Activity activity = parseAndValidateActivity(request, session, null);
        if (activity == null) {
            return;
        }
        activity.setCreateBy(adminUserId);
        activityDAO.create(activity, activity.getCoverImageUrl());
        session.setAttribute(FLASH_SUCCESS, "Đã tạo hoạt động \"" + activity.getActivityName() + "\" thành công.");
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

        Activity existing = activityDAO.findById(activityId);
        if (existing == null) {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy hoạt động cần cập nhật.");
            return;
        }

        String fallbackCover = "1".equals(request.getParameter("removeCoverImage"))
                ? null
                : existing.getCoverImageUrl();

        Activity activity = parseAndValidateActivity(request, session, fallbackCover);
        if (activity == null) {
            return;
        }
        activity.setActivityId(activityId);

        if (activityDAO.update(activity, activity.getCoverImageUrl())) {
            session.setAttribute(FLASH_SUCCESS, "Đã cập nhật hoạt động #" + activityId + " thành công.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy hoạt động cần cập nhật.");
        }
    }

    private Activity parseAndValidateActivity(
            HttpServletRequest request,
            HttpSession session,
            String existingCoverUrl) throws IOException, ServletException {
        String name = trimParam(request.getParameter("activityName"));
        String category = trimParam(request.getParameter("category"));
        String location = trimParam(request.getParameter("location"));
        String description = trimParam(request.getParameter("description"));
        String status = trimParam(request.getParameter("status"));
        String timeRaw = trimParam(request.getParameter("time"));
        String openDateRaw = trimParam(request.getParameter("registrationOpenDate"));
        String deadlineRaw = trimParam(request.getParameter("registrationDeadline"));
        String maxParticipantsRaw = trimParam(request.getParameter("maxParticipants"));

        if (name.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Tên hoạt động không được để trống.");
            return null;
        }
        if (name.length() > 250) {
            session.setAttribute(FLASH_ERROR, "Tên hoạt động không được vượt quá 250 ký tự.");
            return null;
        }
        if (category.length() > 100) {
            session.setAttribute(FLASH_ERROR, "Danh mục chiến dịch không được vượt quá 100 ký tự.");
            return null;
        }
        if (location.length() > 200) {
            session.setAttribute(FLASH_ERROR, "Địa điểm không được vượt quá 200 ký tự.");
            return null;
        }
        if (description.length() > 5000) {
            session.setAttribute(FLASH_ERROR, "Mô tả hoạt động không được vượt quá 5000 ký tự.");
            return null;
        }

        String normalizedStatus = status.isEmpty() ? Activity.STATUS_OPEN : status;
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            session.setAttribute(FLASH_ERROR, "Trạng thái hoạt động không hợp lệ.");
            return null;
        }

        LocalDateTime time = parseDateTime(timeRaw);
        if (time == null) {
            session.setAttribute(FLASH_ERROR, "Thời gian tổ chức không hợp lệ.");
            return null;
        }

        LocalDateTime openDate = parseDateTime(openDateRaw);
        LocalDateTime deadline = parseDateTime(deadlineRaw);
        if (openDate != null && deadline != null && deadline.isBefore(openDate)) {
            session.setAttribute(FLASH_ERROR, "Hạn chót đăng ký phải sau ngày mở đăng ký.");
            return null;
        }

        Integer maxParticipants = null;
        if (!maxParticipantsRaw.isEmpty()) {
            try {
                int parsedMax = Integer.parseInt(maxParticipantsRaw);
                if (parsedMax <= 0) {
                    session.setAttribute(FLASH_ERROR, "Số lượng tối đa phải là số nguyên dương lớn hơn 0.");
                    return null;
                }
                maxParticipants = Integer.valueOf(parsedMax);
            } catch (NumberFormatException e) {
                session.setAttribute(FLASH_ERROR, "Số lượng tối đa không hợp lệ.");
                return null;
            }
        }

        String coverImageUrl = existingCoverUrl;
        Part coverPart = request.getPart("coverImageFile");
        if (coverPart != null && coverPart.getSize() > 0) {
            try {
                coverImageUrl = ImageUploadUtil.saveImage(coverPart, "activities", request.getContextPath());
            } catch (IllegalArgumentException e) {
                session.setAttribute(FLASH_ERROR, e.getMessage());
                return null;
            }
        }

        Activity activity = new Activity();
        activity.setActivityName(name);
        activity.setCategory(category.isEmpty() ? Activity.DEFAULT_CATEGORY : category);
        activity.setLocation(location.isEmpty() ? null : location);
        activity.setDescription(description.isEmpty() ? null : description);
        activity.setStatus(normalizedStatus);
        activity.setTime(time);
        activity.setRegistrationOpenDate(openDate);
        activity.setRegistrationDeadline(deadline);
        activity.setMaxParticipants(maxParticipants);
        activity.setCoverImageUrl(coverImageUrl);
        return activity;
    }

    private void handleDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int activityId;
        try {
            activityId = Integer.parseInt(trimParam(request.getParameter("activityId")));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            return;
        }

        if (registrationDAO.countAllByActivityId(activityId) > 0) {
            session.setAttribute(FLASH_ERROR,
                    "Hoạt động #" + activityId
                            + " đã có thành viên đăng ký nên không thể xóa. Vui lòng chuyển trạng thái sang Đã hủy (Cancelled).");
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
        if (registrationDAO.updateAttendance(registrationId, activityId, attended, adminUserId)) {
            session.setAttribute(FLASH_SUCCESS,
                    attended ? "Đã xác nhận điểm danh thành viên." : "Đã hủy điểm danh thành viên.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể cập nhật điểm danh.");
        }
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

        int updated = registrationDAO.updateAllAttendance(activityId, attended, adminUserId);
        if (updated > 0) {
            session.setAttribute(FLASH_SUCCESS,
                    attended
                            ? "Đã điểm danh tất cả (" + updated + " thành viên)."
                            : "Đã đặt lại điểm danh (" + updated + " thành viên).");
        } else {
            session.setAttribute(FLASH_ERROR, "Không có lượt đăng ký hợp lệ nào để cập nhật.");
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

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
