package com.clubmanagement.activity.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.bo.ActivityBO;
import com.clubmanagement.activity.bo.RegistrationBO;
import com.clubmanagement.auth.bean.AccountStatus;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.bo.ActionResult;
import com.clubmanagement.common.security.CsrfTokenUtil;
import com.clubmanagement.common.session.SessionUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/activities")
public class ActivityListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String FLASH_SUCCESS = "activityFlashSuccess";
    private static final String FLASH_ERROR = "activityFlashError";

    private final ActivityBO activityBO = new ActivityBO();
    private final RegistrationBO registrationBO = new RegistrationBO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer memberId = null;

        if (session != null) {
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

            if (session.getAttribute(SessionUser.ATTR_USER_ID) != null) {
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));
            }
            Object memberIdObj = session.getAttribute(SessionUser.ATTR_MEMBER_ID);
            if (memberIdObj instanceof Integer mId) {
                memberId = mId;
            }
        }

        String q = trimParam(request.getParameter("q"));
        String category = trimParam(request.getParameter("category"));
        String status = trimParam(request.getParameter("status"));
        String idParam = trimParam(request.getParameter("id"));

        try {
            List<Activity> activities = activityBO.search(q, category, status);
            Set<Integer> registeredIds = (memberId != null)
                    ? registrationBO.findActiveRegisteredActivityIdsByMember(memberId)
                    : Collections.emptySet();

            if (!idParam.isEmpty()) {
                try {
                    int detailId = Integer.parseInt(idParam);
                    Activity detailActivity = activityBO.findById(detailId);
                    if (detailActivity != null) {
                        request.setAttribute("detailActivity", detailActivity);
                        if (memberId != null) {
                            Registration myReg = registrationBO.findByMemberAndActivity(memberId, detailId);
                            request.setAttribute("detailRegistration", myReg);
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            request.setAttribute("activities", activities);
            request.setAttribute("registeredIds", registeredIds);
            request.setAttribute("q", q);
            request.setAttribute("selectedCategory", category);
            request.setAttribute("selectedStatus", status);
            request.setAttribute("activeNav", "activities");

            request.getRequestDispatcher("/WEB-INF/views/activity/activities.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai danh sach hoat dong", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Object userIdObj = (session != null) ? session.getAttribute(SessionUser.ATTR_USER_ID) : null;
        if (!(userIdObj instanceof Integer userId)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String csrfToken = request.getParameter("csrfToken");
        if (!CsrfTokenUtil.isValid(session, csrfToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ");
            return;
        }

        try {
            AccountStatus accountStatus = userDAO.findAccountStatusByUserId(userId);
            if (accountStatus == null || !accountStatus.isActive()) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
        } catch (SQLException e) {
            throw new ServletException("Loi khi kiem tra trang thai tai khoan", e);
        }

        Integer memberId = (Integer) session.getAttribute(SessionUser.ATTR_MEMBER_ID);
        if (memberId == null) {
            session.setAttribute(FLASH_ERROR,
                    "Tài khoản Quản trị viên chưa gắn với hồ sơ Thành viên nên không thể đăng ký tham gia hoạt động.");
            response.sendRedirect(request.getContextPath() + "/activities");
            return;
        }

        String action = trimParam(request.getParameter("action"));
        String activityIdRaw = trimParam(request.getParameter("activityId"));
        String returnDetail = trimParam(request.getParameter("returnDetail"));

        int activityId;
        try {
            activityId = Integer.parseInt(activityIdRaw);
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã hoạt động không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/activities");
            return;
        }

        try {
            ActionResult result;
            if ("register".equals(action)) {
                result = registrationBO.register(memberId, activityId);
            } else if ("cancel".equals(action)) {
                result = registrationBO.cancel(memberId, activityId);
            } else {
                result = ActionResult.fail("Thao tác không hợp lệ.");
            }
            session.setAttribute(result.success() ? FLASH_SUCCESS : FLASH_ERROR, result.message());
        } catch (SQLException e) {
            throw new ServletException("Loi khi xu ly dang ky hoat dong", e);
        }

        if ("1".equals(returnDetail)) {
            response.sendRedirect(request.getContextPath() + "/activities?id=" + activityId);
        } else {
            response.sendRedirect(request.getContextPath() + "/activities");
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
