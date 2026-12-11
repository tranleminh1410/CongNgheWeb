package com.clubmanagement.application.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.bo.ApplicationBO;
import com.clubmanagement.common.bo.ActionResult;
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

    private static final String FLASH_SUCCESS = "appFlashSuccess";
    private static final String FLASH_ERROR = "appFlashError";

    private final ApplicationBO applicationBO = new ApplicationBO();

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
            List<MemberApplication> applications = applicationBO.findByStatus(status);
            int pendingCount = applicationBO.countPending();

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
            ActionResult result;
            if ("approve".equals(action)) {
                result = applicationBO.approve(applicationId, adminUserId, reviewNote);
            } else if ("reject".equals(action)) {
                result = applicationBO.reject(applicationId, adminUserId, reviewNote);
            } else {
                result = ActionResult.fail("Thao tác không hợp lệ.");
            }
            session.setAttribute(result.success() ? FLASH_SUCCESS : FLASH_ERROR, result.message());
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
