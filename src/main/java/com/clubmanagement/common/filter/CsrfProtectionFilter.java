package com.clubmanagement.common.filter;

import java.io.IOException;

import com.clubmanagement.common.security.CsrfTokenUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebFilter(urlPatterns = { "/admin/*", "/member/*", "/profile/*" })
public class CsrfProtectionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String method = req.getMethod();
        boolean stateChanging = "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);

        if (stateChanging) {
            String token = req.getParameter("csrfToken");
            boolean valid = CsrfTokenUtil.isValid(req.getSession(false), token);

            if (!valid) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
