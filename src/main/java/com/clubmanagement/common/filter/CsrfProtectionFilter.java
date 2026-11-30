package com.clubmanagement.common.filter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.clubmanagement.common.security.CsrfTokenUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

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
            String token = extractCsrfToken(req);
            boolean valid = CsrfTokenUtil.isValid(req.getSession(false), token);

            if (!valid) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private static String extractCsrfToken(HttpServletRequest req) throws IOException, ServletException {
        String token = req.getParameter("csrfToken");
        if (token != null) {
            return token;
        }
        String contentType = req.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("multipart/form-data")) {
            try {
                Part part = req.getPart("csrfToken");
                if (part != null) {
                    try (InputStream is = part.getInputStream()) {
                        return new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                }
            } catch (IllegalStateException ignored) {
                return null;
            }
        }
        return req.getHeader("X-CSRF-Token");
    }
}
