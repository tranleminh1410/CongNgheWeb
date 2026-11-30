package com.clubmanagement.member.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.dao.MemberDAO;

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

    private final UserDAO userDAO = new UserDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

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
            User user = userDAO.findById(userId);
            Member member = memberDAO.findByUserId(userId);
            if ("history".equals(activeTab) && member == null) {
                activeTab = "edit";
            }

            List<Registration> volunteerHistory = Collections.emptyList();
            long attendedCount = 0;
            long activeRegisteredCount = 0;
            if (member != null) {
                volunteerHistory = registrationDAO.findByMemberId(member.getMemberId());
                attendedCount = volunteerHistory.stream().filter(Registration::isAttended).count();
                activeRegisteredCount = volunteerHistory.stream()
                        .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus()))
                        .count();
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
            User user = userDAO.findById(userId);
            if (user == null) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            if ("updateProfile".equals(action)) {
                redirectTab = "edit";
                handleUpdateProfile(request, session, user);
            } else if ("changePassword".equals(action)) {
                redirectTab = "password";
                handleChangePassword(request, session, user);
            } else {
                session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat ho so ca nhan", e);
        }

        response.sendRedirect(request.getContextPath() + "/profile?tab=" + redirectTab);
    }

    private void handleUpdateProfile(HttpServletRequest request, HttpSession session, User user)
            throws SQLException {

        String currentPassword = request.getParameter("currentPassword");
        if (currentPassword == null || !PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            session.setAttribute(FLASH_ERROR, "Mật khẩu hiện tại không chính xác. Không thể lưu thay đổi.");
            return;
        }

        String phone = trimParam(request.getParameter("phone"));
        if (phone.length() > 15) {
            session.setAttribute(FLASH_ERROR, "Số điện thoại tối đa 15 ký tự.");
            return;
        }

        Member existingMember = memberDAO.findByUserId(user.getUserId());
        if (existingMember == null) {
            // Tai khoan Admin chua co dong trong bang members -> chi cap nhat so dien thoai
            userDAO.updatePhone(user.getUserId(), phone.isEmpty() ? null : phone);
            session.setAttribute(FLASH_SUCCESS, "Đã cập nhật số điện thoại tài khoản thành công.");
            return;
        }

        String fullName = trimParam(request.getParameter("fullName"));
        String className = trimParam(request.getParameter("className"));
        String faculty = trimParam(request.getParameter("faculty"));
        String contactEmail = trimParam(request.getParameter("contactEmail"));
        String birthDateRaw = trimParam(request.getParameter("birthDate"));

        if (fullName.isEmpty() || fullName.length() > 100) {
            session.setAttribute(FLASH_ERROR, "Họ và tên không được để trống (tối đa 100 ký tự).");
            return;
        }

        LocalDate birthDate = null;
        if (!birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                session.setAttribute(FLASH_ERROR, "Ngày sinh không đúng định dạng.");
                return;
            }
        }

        boolean updated = memberDAO.updateProfile(
                user.getUserId(),
                fullName,
                className,
                faculty,
                birthDate,
                contactEmail.isEmpty() ? user.getEmail() : contactEmail,
                phone);

        if (updated) {
            String role = (String) session.getAttribute(SessionUser.ATTR_ROLE);
            Integer memberId = (Integer) session.getAttribute(SessionUser.ATTR_MEMBER_ID);
            String avatarUrl = (String) session.getAttribute(SessionUser.ATTR_AVATAR_URL);
            SessionUser refreshed = new SessionUser(
                    user.getUserId(),
                    user.getEmail(),
                    role,
                    memberId,
                    fullName,
                    avatarUrl);
            refreshed.bindToSession(session);

            session.setAttribute(FLASH_SUCCESS, "Đã cập nhật hồ sơ cá nhân thành công.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể cập nhật hồ sơ cá nhân.");
        }
    }

    private void handleChangePassword(HttpServletRequest request, HttpSession session, User user)
            throws SQLException {

        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (oldPassword == null || !PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            session.setAttribute(FLASH_ERROR, "Mật khẩu cũ không chính xác.");
            return;
        }

        if (newPassword == null || newPassword.length() < 6) {
            session.setAttribute(FLASH_ERROR, "Mật khẩu mới phải có ít nhất 6 ký tự.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            session.setAttribute(FLASH_ERROR, "Xác nhận mật khẩu mới không khớp.");
            return;
        }

        String hashed = PasswordUtil.hashPassword(newPassword);
        boolean updated = userDAO.updatePasswordHash(user.getUserId(), hashed);
        if (updated) {
            session.setAttribute(FLASH_SUCCESS, "Đổi mật khẩu thành công.");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể đổi mật khẩu. Vui lòng thử lại.");
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
