package com.clubmanagement.application.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.dao.MemberApplicationDAO;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.security.CsrfTokenUtil;
import com.clubmanagement.member.dao.MemberDAO;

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

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final MemberApplicationDAO applicationDAO = new MemberApplicationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final MemberDAO memberDAO = new MemberDAO();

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

        String validationError = validateInput(studentCode, fullName, faculty, birthDateRaw, contactEmail, phone);
        if (validationError != null) {
            request.setAttribute("error", validationError);
            request.getRequestDispatcher("/WEB-INF/views/application/apply.jsp")
                    .forward(request, response);
            return;
        }

        LocalDate birthDate = LocalDate.parse(birthDateRaw);

        try {
            if (userDAO.existsByEmail(contactEmail)) {
                request.setAttribute("error", "Email này đã được đăng ký tài khoản trong hệ thống.");
                request.getRequestDispatcher("/WEB-INF/views/application/apply.jsp")
                        .forward(request, response);
                return;
            }

            if (memberDAO.existsByStudentCode(studentCode)) {
                request.setAttribute("error", "MSSV này đã là thành viên trong hệ thống.");
                request.getRequestDispatcher("/WEB-INF/views/application/apply.jsp")
                        .forward(request, response);
                return;
            }

            if (applicationDAO.existsPendingByStudentCodeOrEmail(studentCode, contactEmail)) {
                request.setAttribute("error",
                        "MSSV hoặc Email này đã có một hồ sơ đang chờ duyệt. Vui lòng đợi Ban Chủ Nhiệm xét duyệt.");
                request.getRequestDispatcher("/WEB-INF/views/application/apply.jsp")
                        .forward(request, response);
                return;
            }

            MemberApplication app = new MemberApplication();
            app.setStudentCode(studentCode);
            app.setFullName(fullName);
            app.setClassName(className);
            app.setFaculty(faculty);
            app.setBirthDate(birthDate);
            app.setContactEmail(contactEmail);
            app.setPhone(phone);
            app.setNote(note);

            applicationDAO.insert(app);

            session.setAttribute(FLASH_SUBMITTED_APP, app);
            response.sendRedirect(request.getContextPath() + "/apply?submitted=1");

        } catch (SQLException e) {
            throw new ServletException("Loi khi luu ho so dang ky thanh vien", e);
        }
    }

    private String validateInput(
            String studentCode,
            String fullName,
            String faculty,
            String birthDateRaw,
            String contactEmail,
            String phone) {

        if (studentCode.isEmpty() || studentCode.length() > 30) {
            return "Vui lòng nhập MSSV hợp lệ (tối đa 30 ký tự).";
        }
        if (fullName.isEmpty() || fullName.length() > 100) {
            return "Vui lòng nhập họ và tên (tối đa 100 ký tự).";
        }
        if (faculty.isEmpty() || faculty.length() > 100) {
            return "Vui lòng chọn Khoa.";
        }
        if (birthDateRaw.isEmpty()) {
            return "Vui lòng chọn ngày sinh.";
        }
        try {
            LocalDate dob = LocalDate.parse(birthDateRaw);
            if (!dob.isBefore(LocalDate.now())) {
                return "Ngày sinh phải nhỏ hơn ngày hiện tại.";
            }
        } catch (DateTimeParseException e) {
            return "Ngày sinh không đúng định dạng.";
        }
        if (contactEmail.isEmpty() || contactEmail.length() > 200 || !EMAIL_PATTERN.matcher(contactEmail).matches()) {
            return "Vui lòng nhập địa chỉ Email liên hệ hợp lệ.";
        }
        if (!phone.isEmpty() && phone.length() > 15) {
            return "Số điện thoại tối đa 15 ký tự.";
        }
        return null;
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
