package com.clubmanagement.activity.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.dao.ActivityDAO;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.activity.dao.RegistrationDAO.RegisterResult;
import com.clubmanagement.auth.bean.AccountStatus;
import com.clubmanagement.auth.dao.UserDAO;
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

    private final ActivityDAO activityDAO = new ActivityDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();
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
            List<Activity> activities = activityDAO.search(q, category, status);
            Set<Integer> registeredIds = (memberId != null)
                    ? registrationDAO.findActiveRegisteredActivityIdsByMember(memberId)
                    : Collections.emptySet();

            if (!idParam.isEmpty()) {
                try {
                    int detailId = Integer.parseInt(idParam);
                    Activity detailActivity = activityDAO.findById(detailId);
                    if (detailActivity != null) {
                        request.setAttribute("detailActivity", detailActivity);
                        if (memberId != null) {
                            Registration myReg = registrationDAO.findByMemberAndActivity(memberId, detailId);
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
            Activity activity = activityDAO.findById(activityId);
            if (activity == null) {
                session.setAttribute(FLASH_ERROR, "Hoạt động không tồn tại.");
                response.sendRedirect(request.getContextPath() + "/activities");
                return;
            }

            if ("register".equals(action)) {
                RegisterResult result = registrationDAO.registerWithValidation(memberId, activityId);
                switch (result) {
                    case SUCCESS -> session.setAttribute(FLASH_SUCCESS,
                            "Đăng ký tham gia hoạt động \"" + activity.getActivityName() + "\" thành công!");
                    case NOT_FOUND -> session.setAttribute(FLASH_ERROR, "Hoạt động không tồn tại.");
                    case NOT_OPEN -> session.setAttribute(FLASH_ERROR, "Hoạt động này hiện không mở đăng ký.");
                    case NOT_STARTED -> session.setAttribute(FLASH_ERROR, "Chưa đến thời gian mở đăng ký cho hoạt động này.");
                    case DEADLINE_PASSED -> session.setAttribute(FLASH_ERROR, "Đã quá hạn đăng ký tham gia hoạt động này.");
                    case ALREADY_REGISTERED -> session.setAttribute(FLASH_ERROR, "Bạn đã đăng ký hoạt động này rồi.");
                    case FULL -> session.setAttribute(FLASH_ERROR, "Hoạt động đã đủ số lượng thành viên tối đa.");
                }
            } else if ("cancel".equals(action)) {
                if (!Activity.STATUS_OPEN.equalsIgnoreCase(activity.getStatus())) {
                    session.setAttribute(FLASH_ERROR, "Hoạt động không còn mở nên không thể hủy đăng ký.");
                } else if (activity.isDeadlinePassed()) {
                    session.setAttribute(FLASH_ERROR, "Đã quá hạn đăng ký nên không thể hủy.");
                } else {
                    Registration reg = registrationDAO.findByMemberAndActivity(memberId, activityId);
                    if (reg == null || !Registration.STATUS_REGISTERED.equalsIgnoreCase(reg.getStatus())) {
                        session.setAttribute(FLASH_ERROR, "Bạn chưa đăng ký hoạt động này.");
                    } else if (reg.isAttended()) {
                        session.setAttribute(FLASH_ERROR,
                                "Bạn đã được điểm danh tham gia hoạt động này nên không thể hủy đăng ký.");
                    } else if (registrationDAO.cancelRegistration(memberId, activityId)) {
                        session.setAttribute(FLASH_SUCCESS,
                                "Đã hủy đăng ký hoạt động \"" + activity.getActivityName() + "\".");
                    } else {
                        session.setAttribute(FLASH_ERROR, "Không thể hủy đăng ký hoạt động này.");
                    }
                }
            } else {
                session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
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
