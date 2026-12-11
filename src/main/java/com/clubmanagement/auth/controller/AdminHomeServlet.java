package com.clubmanagement.auth.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.clubmanagement.common.bo.DashboardBO;
import com.clubmanagement.common.bo.DashboardBO.Summary;
import com.clubmanagement.common.security.CsrfTokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = { "/admin/home", "/admin/dashboard" })
public class AdminHomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardBO dashboardBO = new DashboardBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            Summary summary = dashboardBO.getSummary();
            request.setAttribute("totalMembers", Integer.valueOf(summary.getTotalMembers()));
            request.setAttribute("activeMembers", Integer.valueOf(summary.getActiveMembers()));
            request.setAttribute("pendingApplications", Integer.valueOf(summary.getPendingApplications()));
            request.setAttribute("openActivities", Integer.valueOf(summary.getOpenActivities()));
            request.setAttribute("totalPosts", Integer.valueOf(summary.getTotalPosts()));
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai thong ke tong quan Dashboard", e);
        }

        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request.getSession()));
        request.setAttribute("activeAdminMenu", "dashboard");

        request.getRequestDispatcher("/WEB-INF/views/admin/home.jsp")
                .forward(request, response);
    }
}
