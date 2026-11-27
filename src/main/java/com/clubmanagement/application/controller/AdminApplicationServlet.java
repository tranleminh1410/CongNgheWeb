package com.clubmanagement.application.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.dao.MemberApplicationDAO;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.common.session.SessionUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/applications")
public class AdminApplicationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DEFAULT_PWD_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyyy");
    private static final String FLASH_SUCCESS = "appFlashSuccess";
    private static final String FLASH_ERROR = "appFlashError";

    private final MemberApplicationDAO applicationDAO = new MemberApplicationDAO();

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

        String status = request.getParameter("status");
        if (status == null || status.isBlank()) {
            status = MemberApplication.STATUS_PENDING;
        }

        try {
            List<MemberApplication> applications = applicationDAO.findByStatus(status);
            int pendingCount = applicationDAO.countByStatus(MemberApplication.STATUS_PENDING);

            request.setAttribute("applications", applications);
            request.setAttribute("currentStatus", status);
            request.setAttribute("pendingCount", Integer.valueOf(pendingCount));
            request.setAttribute("activeAdminMenu", "applications");

            request.getRequestDispatcher("/WEB-INF/views/admin/applications.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Loi khi tai danh sach ho so ung tuyen", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Integer adminUserId = (session != null)
                ? (Integer) session.getAttribute(SessionUser.ATTR_USER_ID)
                : null;

        if (adminUserId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String currentStatus = request.getParameter("currentStatus");
        if (currentStatus == null || currentStatus.isBlank()) {
            currentStatus = MemberApplication.STATUS_PENDING;
        }

        int applicationId;
        try {
            applicationId = Integer.parseInt(request.getParameter("applicationId"));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hồ sơ không hợp lệ.");
            redirectBack(request, response, currentStatus);
            return;
        }

        String reviewNote = request.getParameter("reviewNote");

        try {
            if ("approve".equals(action)) {
                MemberApplication app = applicationDAO.findById(applicationId);
                if (app == null) {
                    session.setAttribute(FLASH_ERROR, "Không tìm thấy hồ sơ #" + applicationId + ".");
                } else if (app.getBirthDate() == null) {
                    session.setAttribute(FLASH_ERROR, "Hồ sơ thiếu ngày sinh nên không thể tạo mật khẩu mặc định.");
                } else {
                    String defaultPassword = app.getBirthDate().format(DEFAULT_PWD_FORMATTER);
                    String hashedPassword = PasswordUtil.hashPassword(defaultPassword);

                    applicationDAO.approveInTransaction(
                            applicationId,
                            adminUserId,
                            reviewNote,
                            hashedPassword);

                    session.setAttribute(FLASH_SUCCESS,
                            "Đã duyệt hồ sơ của " + app.getFullName() + " (" + app.getStudentCode()
                                    + "). Tài khoản Member đã được tạo với mật khẩu mặc định là ngày sinh ("
                                    + defaultPassword + ").");
                }
            } else if ("reject".equals(action)) {
                boolean rejected = applicationDAO.reject(applicationId, adminUserId, reviewNote);
                if (rejected) {
                    session.setAttribute(FLASH_SUCCESS, "Đã từ chối hồ sơ #" + applicationId + ".");
                } else {
                    session.setAttribute(FLASH_ERROR,
                            "Không thể từ chối hồ sơ #" + applicationId + " (có thể hồ sơ đã được xử lý trước đó).");
                }
            } else {
                session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
        } catch (IllegalStateException e) {
            session.setAttribute(FLASH_ERROR, "Không thể duyệt hồ sơ: " + e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Loi khi xu ly duyet/tu choi ho so", e);
        }

        redirectBack(request, response, currentStatus);
    }

    private void redirectBack(HttpServletRequest request, HttpServletResponse response, String status)
            throws IOException {
        String encoded = URLEncoder.encode(status, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/admin/applications?status=" + encoded);
    }
}
