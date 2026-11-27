package com.clubmanagement.auth.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.clubmanagement.common.dao.DashboardDAO;
import com.clubmanagement.common.security.CsrfTokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = { "/admin/home", "/admin/dashboard" })
public class AdminHomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            request.setAttribute("totalMembers", Integer.valueOf(dashboardDAO.countTotalMembers()));
            request.setAttribute("activeMembers", Integer.valueOf(dashboardDAO.countActiveMembers()));
            request.setAttribute("pendingApplications", Integer.valueOf(dashboardDAO.countPendingApplications()));
            request.setAttribute("openActivities", Integer.valueOf(dashboardDAO.countOpenActivities()));
            request.setAttribute("totalPosts", Integer.valueOf(dashboardDAO.countTotalPosts()));
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai thong ke tong quan Dashboard", e);
        }

        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request.getSession()));
        request.setAttribute("activeAdminMenu", "dashboard");

        request.getRequestDispatcher("/WEB-INF/views/admin/home.jsp")
                .forward(request, response);
    }
}
