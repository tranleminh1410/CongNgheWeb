package com.clubmanagement.application.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.bo.ApplicationBO;
import com.clubmanagement.application.bo.ApplicationBO.SubmitOutcome;
import com.clubmanagement.common.security.CsrfTokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/apply")
public class ApplyServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String FLASH_SUBMITTED_APP = "applySubmittedApp";

    private final ApplicationBO applicationBO = new ApplicationBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(true);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));

        if ("1".equals(request.getParameter("submitted"))) {
            Object submitted = session.getAttribute(FLASH_SUBMITTED_APP);
            if (submitted instanceof MemberApplication app) {
                request.setAttribute("submittedSuccess", Boolean.TRUE);
                request.setAttribute("submittedApp", app);
                session.removeAttribute(FLASH_SUBMITTED_APP);
            }
        }

        request.getRequestDispatcher("/WEB-INF/views/application/apply.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (!CsrfTokenUtil.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Yêu cầu không hợp lệ (CSRF)");
            return;
        }

        String studentCode = trimParam(request.getParameter("studentCode"));
        String fullName = trimParam(request.getParameter("fullName"));
        String className = trimParam(request.getParameter("className"));
        String faculty = trimParam(request.getParameter("faculty"));
        String birthDateRaw = trimParam(request.getParameter("birthDate"));
        String contactEmail = trimParam(request.getParameter("contactEmail"));
        String phone = trimParam(request.getParameter("phone"));
        String note = trimParam(request.getParameter("note"));

        request.setAttribute("studentCode", studentCode);
        request.setAttribute("fullName", fullName);
        request.setAttribute("className", className);
        request.setAttribute("faculty", faculty);
        request.setAttribute("birthDate", birthDateRaw);
        request.setAttribute("contactEmail", contactEmail);
        request.setAttribute("phone", phone);
        request.setAttribute("note", note);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));

        try {
            SubmitOutcome outcome = applicationBO.submitApplication(
                    studentCode, fullName, className, faculty,
                    birthDateRaw, contactEmail, phone, note);

            if (!outcome.success()) {
                request.setAttribute("error", outcome.errorMessage());
                request.getRequestDispatcher("/WEB-INF/views/application/apply.jsp")
                        .forward(request, response);
                return;
            }

            session.setAttribute(FLASH_SUBMITTED_APP, outcome.application());
            response.sendRedirect(request.getContextPath() + "/apply?submitted=1");

        } catch (SQLException e) {
            throw new ServletException("Loi khi luu ho so dang ky thanh vien", e);
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
