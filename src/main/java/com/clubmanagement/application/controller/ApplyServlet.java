package com.clubmanagement.application.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.bo.ApplicationBO;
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

        ApplicationBO.Form form = new ApplicationBO.Form();
        form.setStudentCode(trimParam(request.getParameter("studentCode")));
        form.setFullName(trimParam(request.getParameter("fullName")));
        form.setClassName(trimParam(request.getParameter("className")));
        form.setFaculty(trimParam(request.getParameter("faculty")));
        form.setBirthDateRaw(trimParam(request.getParameter("birthDate")));
        form.setContactEmail(trimParam(request.getParameter("contactEmail")));
        form.setPhone(trimParam(request.getParameter("phone")));
        form.setNote(trimParam(request.getParameter("note")));

        request.setAttribute("studentCode", form.getStudentCode());
        request.setAttribute("fullName", form.getFullName());
        request.setAttribute("className", form.getClassName());
        request.setAttribute("faculty", form.getFaculty());
        request.setAttribute("birthDate", form.getBirthDateRaw());
        request.setAttribute("contactEmail", form.getContactEmail());
        request.setAttribute("phone", form.getPhone());
        request.setAttribute("note", form.getNote());
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));

        try {
            ApplicationBO.SubmitResult result = applicationBO.submit(form);
            if (!result.isSuccess()) {
                request.setAttribute("error", result.getError());
                request.getRequestDispatcher("/WEB-INF/views/application/apply.jsp")
                        .forward(request, response);
                return;
            }

            session.setAttribute(FLASH_SUBMITTED_APP, result.getApplication());
            response.sendRedirect(request.getContextPath() + "/apply?submitted=1");

        } catch (SQLException e) {
            throw new ServletException("Loi khi luu ho so dang ky thanh vien", e);
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
