package com.clubmanagement.member.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.bo.RegistrationBO;
import com.clubmanagement.activity.bo.RegistrationBO.VolunteerHistorySummary;
import com.clubmanagement.auth.bean.User;
import com.clubmanagement.common.bo.ActionResult;
import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.bo.MemberBO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String FLASH_SUCCESS = "profileFlashSuccess";
    private static final String FLASH_ERROR = "profileFlashError";

    private final MemberBO memberBO = new MemberBO();
    private final RegistrationBO registrationBO = new RegistrationBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute(SessionUser.ATTR_USER_ID) : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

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

        String activeTab = request.getParameter("tab");
        if (!"password".equals(activeTab) && !"history".equals(activeTab)) {
            activeTab = "edit";
        }

        try {
            User user = memberBO.findUserById(userId);
            Member member = memberBO.findByUserId(userId);
            if ("history".equals(activeTab) && member == null) {
                activeTab = "edit";
            }

            List<Registration> volunteerHistory = Collections.emptyList();
            long attendedCount = 0;
            long activeRegisteredCount = 0;
            if (member != null) {
                VolunteerHistorySummary summary = registrationBO.getVolunteerHistorySummary(member.getMemberId());
                volunteerHistory = summary.history();
                attendedCount = summary.attendedCount();
                activeRegisteredCount = summary.activeRegisteredCount();
            }

            request.setAttribute("accountUser", user);
            request.setAttribute("memberProfile", member);
            request.setAttribute("volunteerHistory", volunteerHistory);
            request.setAttribute("attendedCount", Long.valueOf(attendedCount));
            request.setAttribute("activeRegisteredCount", Long.valueOf(activeRegisteredCount));
            request.setAttribute("activeTab", activeTab);

            request.getRequestDispatcher("/WEB-INF/views/profile/profile.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai ho so ca nhan", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute(SessionUser.ATTR_USER_ID) : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = trimParam(request.getParameter("action"));
        String redirectTab = "edit";

        try {
            User user = memberBO.findUserById(userId);
            if (user == null) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            if ("updateProfile".equals(action)) {
                redirectTab = "edit";
                String fullName = trimParam(request.getParameter("fullName"));
                ActionResult result = memberBO.updateOwnProfile(
                        user,
                        request.getParameter("currentPassword"),
                        trimParam(request.getParameter("phone")),
                        fullName,
                        trimParam(request.getParameter("className")),
                        trimParam(request.getParameter("faculty")),
                        trimParam(request.getParameter("contactEmail")),
                        trimParam(request.getParameter("birthDate")));

                if (result.success() && !fullName.isEmpty()
                        && session.getAttribute(SessionUser.ATTR_MEMBER_ID) != null) {
                    String role = (String) session.getAttribute(SessionUser.ATTR_ROLE);
                    Integer memberId = (Integer) session.getAttribute(SessionUser.ATTR_MEMBER_ID);
                    String avatarUrl = (String) session.getAttribute(SessionUser.ATTR_AVATAR_URL);
                    SessionUser refreshed = new SessionUser(
                            user.getUserId(), user.getEmail(), role, memberId, fullName, avatarUrl);
                    refreshed.bindToSession(session);
                }
                session.setAttribute(result.success() ? FLASH_SUCCESS : FLASH_ERROR, result.message());
            } else if ("changePassword".equals(action)) {
                redirectTab = "password";
                ActionResult result = memberBO.changeOwnPassword(
                        user,
                        request.getParameter("oldPassword"),
                        request.getParameter("newPassword"),
                        request.getParameter("confirmPassword"));
                session.setAttribute(result.success() ? FLASH_SUCCESS : FLASH_ERROR, result.message());
            } else {
                session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat ho so ca nhan", e);
        }

        response.sendRedirect(request.getContextPath() + "/profile?tab=" + redirectTab);
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
