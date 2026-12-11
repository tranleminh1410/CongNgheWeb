package com.clubmanagement.auth.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.clubmanagement.auth.bo.AuthBO;
import com.clubmanagement.common.security.CsrfTokenUtil;
import com.clubmanagement.common.session.SessionUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AuthBO authBO = new AuthBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            Object current = session.getAttribute(SessionUser.SESSION_KEY);
            if (current instanceof SessionUser user) {
                String destination = user.isAdmin() ? "/admin/dashboard" : "/";
                response.sendRedirect(request.getContextPath() + destination);
                return;
            }
        }

        session = request.getSession(true);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));

        if ("1".equals(request.getParameter("logout"))) {
            request.setAttribute("success", "Bạn đã đăng xuất thành công.");
        } else if ("1".equals(request.getParameter("reset"))) {
            request.setAttribute("success", "Đặt lại mật khẩu thành công. Vui lòng đăng nhập lại.");
        } else if ("1".equals(request.getParameter("auth"))) {
            request.setAttribute("error", "Vui lòng đăng nhập để tiếp tục.");
        }

        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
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

        String identifier = request.getParameter("identifier");
        if (identifier == null || identifier.isBlank()) {
            identifier = request.getParameter("email");
        }
        String password = request.getParameter("password");

        try {
            SessionUser user = authBO.login(identifier, password);

            if (user == null) {
                request.setAttribute("identifier", identifier != null ? identifier.trim() : "");
                request.setAttribute("error",
                        "Email/MSSV hoặc mật khẩu không đúng, hoặc tài khoản đã bị vô hiệu hóa.");
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));
                request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                        .forward(request, response);
                return;
            }

            // Chong Session Fixation: huy session cu va tao session moi
            session.invalidate();

            HttpSession newSession = request.getSession(true);
            newSession.setMaxInactiveInterval(30 * 60);

            // Set du 5 attribute theo Hop dong Session cua nhom + loginUser + csrfToken
            user.bindToSession(newSession);
            CsrfTokenUtil.getOrCreateToken(newSession);

            String destination = user.isAdmin() ? "/admin/dashboard" : "/";
            response.sendRedirect(request.getContextPath() + destination);

        } catch (SQLException e) {
            throw new ServletException("Loi khi xac thuc tai khoan", e);
        }
    }
}
