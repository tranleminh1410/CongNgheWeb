package com.clubmanagement.auth.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;

import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.mail.MailUtil;
import com.clubmanagement.common.security.CsrfTokenUtil;
import com.clubmanagement.common.security.PasswordUtil;

import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final long OTP_TTL_MILLIS = 5 * 60 * 1000L; // 5 phut
    private static final int MAX_OTP_ATTEMPTS = 5;

    private static final String KEY_USER_ID = "fp_userId";
    private static final String KEY_EMAIL = "fp_email";
    private static final String KEY_OTP_CODE = "fp_otpCode";
    private static final String KEY_OTP_EXPIRES_AT = "fp_otpExpiresAt";
    private static final String KEY_OTP_ATTEMPTS = "fp_otpAttempts";
    private static final String KEY_OTP_VERIFIED = "fp_otpVerified";

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(true);

        if ("1".equals(request.getParameter("restart"))) {
            clearResetSession(session);
        }

        String step = resolveCurrentStep(session);
        prepareViewAttributes(request, session, step);

        request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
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

        String action = request.getParameter("action");
        if (action == null) {
            action = "sendOtp";
        }

        switch (action) {
            case "sendOtp" -> handleSendOtp(request, response, session);
            case "resendOtp" -> handleResendOtp(request, response, session);
            case "verifyOtp" -> handleVerifyOtp(request, response, session);
            case "resetPassword" -> handleResetPassword(request, response, session);
            default -> {
                prepareViewAttributes(request, session, "email");
                request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                        .forward(request, response);
            }
        }
    }

    private void handleSendOtp(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        email = (email != null) ? email.trim() : "";

        if (email.isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập email đã đăng ký.");
            prepareViewAttributes(request, session, "email");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        try {
            User user = userDAO.findByEmail(email);
            if (user == null) {
                request.setAttribute("inputEmail", email);
                request.setAttribute("error", "Email không tồn tại trong hệ thống.");
                prepareViewAttributes(request, session, "email");
                request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                        .forward(request, response);
                return;
            }

            if (!user.isActive()) {
                request.setAttribute("inputEmail", email);
                request.setAttribute("error", "Tài khoản này đang bị vô hiệu hóa, không thể đặt lại mật khẩu.");
                prepareViewAttributes(request, session, "email");
                request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                        .forward(request, response);
                return;
            }

            String otp = generateOtp();
            MailUtil.sendPasswordResetOtp(user.getEmail(), otp);

            session.setAttribute(KEY_USER_ID, Integer.valueOf(user.getUserId()));
            session.setAttribute(KEY_EMAIL, user.getEmail());
            session.setAttribute(KEY_OTP_CODE, otp);
            session.setAttribute(KEY_OTP_EXPIRES_AT, Long.valueOf(System.currentTimeMillis() + OTP_TTL_MILLIS));
            session.setAttribute(KEY_OTP_ATTEMPTS, Integer.valueOf(0));
            session.setAttribute(KEY_OTP_VERIFIED, Boolean.FALSE);

            request.setAttribute("success", "Mã OTP 6 chữ số đã được gửi đến email của bạn.");
            prepareViewAttributes(request, session, "otp");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Loi truy van tai khoan khi quen mat khau", e);
        } catch (MessagingException | IllegalStateException e) {
            request.setAttribute("inputEmail", email);
            request.setAttribute("error", "Không thể gửi email OTP: " + e.getMessage());
            prepareViewAttributes(request, session, "email");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
        }
    }

    private void handleResendOtp(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {

        String email = (String) session.getAttribute(KEY_EMAIL);
        Integer userId = (Integer) session.getAttribute(KEY_USER_ID);

        if (email == null || userId == null) {
            clearResetSession(session);
            request.setAttribute("error", "Phiên xác thực đã hết hạn. Vui lòng nhập lại email.");
            prepareViewAttributes(request, session, "email");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        try {
            String otp = generateOtp();
            MailUtil.sendPasswordResetOtp(email, otp);

            session.setAttribute(KEY_OTP_CODE, otp);
            session.setAttribute(KEY_OTP_EXPIRES_AT, Long.valueOf(System.currentTimeMillis() + OTP_TTL_MILLIS));
            session.setAttribute(KEY_OTP_ATTEMPTS, Integer.valueOf(0));
            session.setAttribute(KEY_OTP_VERIFIED, Boolean.FALSE);

            request.setAttribute("success", "Đã gửi lại mã OTP mới đến email " + email + ".");
            prepareViewAttributes(request, session, "otp");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);

        } catch (MessagingException | IllegalStateException e) {
            request.setAttribute("error", "Không thể gửi lại email OTP: " + e.getMessage());
            prepareViewAttributes(request, session, "otp");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
        }
    }

    private void handleVerifyOtp(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {

        String expectedOtp = (String) session.getAttribute(KEY_OTP_CODE);
        Long expiresAt = (Long) session.getAttribute(KEY_OTP_EXPIRES_AT);
        Integer attempts = (Integer) session.getAttribute(KEY_OTP_ATTEMPTS);

        if (expectedOtp == null || expiresAt == null) {
            clearResetSession(session);
            request.setAttribute("error", "Chưa có mã OTP hợp lệ. Vui lòng yêu cầu gửi mã mới.");
            prepareViewAttributes(request, session, "email");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        if (System.currentTimeMillis() > expiresAt) {
            session.removeAttribute(KEY_OTP_CODE);
            session.removeAttribute(KEY_OTP_EXPIRES_AT);
            request.setAttribute("error", "Mã OTP đã hết hạn (quá 5 phút). Vui lòng bấm Gửi lại mã.");
            prepareViewAttributes(request, session, "otp");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        int currentAttempts = (attempts != null) ? attempts : 0;
        if (currentAttempts >= MAX_OTP_ATTEMPTS) {
            session.removeAttribute(KEY_OTP_CODE);
            session.removeAttribute(KEY_OTP_EXPIRES_AT);
            request.setAttribute("error", "Bạn đã nhập sai quá 5 lần. Vui lòng bấm Gửi lại mã OTP mới.");
            prepareViewAttributes(request, session, "otp");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        String submittedOtp = request.getParameter("otp");
        submittedOtp = (submittedOtp != null) ? submittedOtp.trim() : "";

        boolean matched = submittedOtp.length() == 6 && MessageDigest.isEqual(
                expectedOtp.getBytes(StandardCharsets.UTF_8),
                submittedOtp.getBytes(StandardCharsets.UTF_8));

        if (!matched) {
            int nextAttempts = currentAttempts + 1;
            session.setAttribute(KEY_OTP_ATTEMPTS, Integer.valueOf(nextAttempts));
            int remaining = MAX_OTP_ATTEMPTS - nextAttempts;
            request.setAttribute("error",
                    remaining > 0
                            ? "Mã OTP không chính xác. Bạn còn " + remaining + " lần thử."
                            : "Bạn đã nhập sai quá 5 lần. Vui lòng bấm Gửi lại mã OTP mới.");
            if (remaining <= 0) {
                session.removeAttribute(KEY_OTP_CODE);
                session.removeAttribute(KEY_OTP_EXPIRES_AT);
            }
            prepareViewAttributes(request, session, "otp");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        // Xac thuc thanh cong -> xoa OTP dung 1 lan, cho phep sang buoc dat lai mat khau
        session.removeAttribute(KEY_OTP_CODE);
        session.removeAttribute(KEY_OTP_EXPIRES_AT);
        session.setAttribute(KEY_OTP_VERIFIED, Boolean.TRUE);

        prepareViewAttributes(request, session, "reset");
        request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                .forward(request, response);
    }

    private void handleResetPassword(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {

        Boolean verified = (Boolean) session.getAttribute(KEY_OTP_VERIFIED);
        Integer userId = (Integer) session.getAttribute(KEY_USER_ID);

        if (!Boolean.TRUE.equals(verified) || userId == null) {
            clearResetSession(session);
            request.setAttribute("error", "Phiên đặt lại mật khẩu không hợp lệ. Vui lòng thực hiện lại.");
            prepareViewAttributes(request, session, "email");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (newPassword == null || newPassword.length() < 6) {
            request.setAttribute("error", "Mật khẩu mới phải có ít nhất 6 ký tự.");
            prepareViewAttributes(request, session, "reset");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Xác nhận mật khẩu mới không khớp.");
            prepareViewAttributes(request, session, "reset");
            request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                    .forward(request, response);
            return;
        }

        try {
            String hashed = PasswordUtil.hashPassword(newPassword);
            boolean updated = userDAO.updatePasswordHash(userId, hashed);

            clearResetSession(session);

            if (!updated) {
                request.setAttribute("error", "Không thể cập nhật mật khẩu. Vui lòng thử lại.");
                prepareViewAttributes(request, session, "email");
                request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                        .forward(request, response);
                return;
            }

            response.sendRedirect(request.getContextPath() + "/login?reset=1");

        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat mat khau moi", e);
        }
    }

    private String resolveCurrentStep(HttpSession session) {
        if (Boolean.TRUE.equals(session.getAttribute(KEY_OTP_VERIFIED))
                && session.getAttribute(KEY_USER_ID) != null) {
            return "reset";
        }
        if (session.getAttribute(KEY_EMAIL) != null && session.getAttribute(KEY_USER_ID) != null) {
            return "otp";
        }
        return "email";
    }

    private void prepareViewAttributes(HttpServletRequest request, HttpSession session, String step) {
        request.setAttribute("step", step);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(session));
        request.setAttribute("resetEmail", session.getAttribute(KEY_EMAIL));

        Long expiresAt = (Long) session.getAttribute(KEY_OTP_EXPIRES_AT);
        long remainingSeconds = 0;
        if (expiresAt != null) {
            remainingSeconds = Math.max(0L, (expiresAt - System.currentTimeMillis()) / 1000L);
        }
        request.setAttribute("remainingSeconds", Long.valueOf(remainingSeconds));
    }

    private void clearResetSession(HttpSession session) {
        session.removeAttribute(KEY_USER_ID);
        session.removeAttribute(KEY_EMAIL);
        session.removeAttribute(KEY_OTP_CODE);
        session.removeAttribute(KEY_OTP_EXPIRES_AT);
        session.removeAttribute(KEY_OTP_ATTEMPTS);
        session.removeAttribute(KEY_OTP_VERIFIED);
    }

    private static String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }
}
