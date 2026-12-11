package com.clubmanagement.common.filter;

import java.io.IOException;
import java.sql.SQLException;

import com.clubmanagement.auth.bean.AccountStatus;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.security.CsrfTokenUtil;
import com.clubmanagement.common.session.SessionUser;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = { "/admin/*", "/member/*", "/profile/*" })
public class AuthorizationFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        SessionUser loginUser = null;

        if (session != null) {
            Object sessionData = session.getAttribute(SessionUser.SESSION_KEY);
            if (sessionData instanceof SessionUser user) {
                loginUser = user;
            }
        }

        if (loginUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?auth=1");
            return;
        }

        AccountStatus accountStatus;
        try {
            accountStatus = userDAO.findAccountStatusByUserId(loginUser.getUserId());
        } catch (SQLException e) {
            throw new ServletException("Khong the kiem tra trang thai tai khoan", e);
        }

        if (accountStatus == null
                || !accountStatus.isActive()
                || !accountStatus.getRoleName().equals(loginUser.getRoleName())) {
            session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String path = req.getServletPath();

        if ((path.equals("/admin") || path.startsWith("/admin/"))
                && !"Admin".equals(accountStatus.getRoleName())) {
            forwardForbidden(req, resp, "Bạn không có quyền truy cập khu vực Quản trị (yêu cầu quyền Admin).");
            return;
        }

        if ((path.equals("/member") || path.startsWith("/member/"))
                && !"Member".equals(accountStatus.getRoleName())) {
            forwardForbidden(req, resp, "Bạn không có quyền truy cập trang này.");
            return;
        }

        req.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));

        chain.doFilter(request, response);
    }

    private void forwardForbidden(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("errorMessage", message);
        req.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(req, resp);
    }
}
