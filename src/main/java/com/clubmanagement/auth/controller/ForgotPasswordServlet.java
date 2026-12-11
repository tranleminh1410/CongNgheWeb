package com.clubmanagement.auth.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.bo.AuthBO;
import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.mail.MailUtil;
import com.clubmanagement.common.security.CsrfTokenUtil;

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

    private static final long OTP_TTL_MILLIS = 5 * 60 * 1000L;
    private static final int MAX_OTP_ATTEMPTS = 5;

    private static final String KEY_USER_ID = "fp_userId";
    private static final String KEY_EMAIL = "fp_email";
    private static final String KEY_OTP_CODE = "fp_otpCode";
    private static final String KEY_OTP_EXPIRES_AT = "fp_otpExpiresAt";
    private static final String KEY_OTP_ATTEMPTS = "fp_otpAttempts";
    private static final String KEY_OTP_VERIFIED = "fp_otpVerified";

    private final AuthBO authBO = new AuthBO();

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

        try {
            AuthBO.ResetLookup lookup = authBO.findForPasswordReset(email);
            if (lookup.getUser() == null) {
                request.setAttribute("inputEmail", email != null ? email.trim() : "");
                request.setAttribute("error", lookup.getError());
                prepareViewAttributes(request, session, "email");
                request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                        .forward(request, response);
                return;
            }

            User user = lookup.getUser();
            String otp = authBO.generateOtp();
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
            request.setAttribute("inputEmail", email != null ? email.trim() : "");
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
            String otp = authBO.generateOtp();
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

        boolean matched = authBO.verifyOtp(expectedOtp, request.getParameter("otp"));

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

        try {
            BoResult result = authBO.resetPassword(
                    userId.intValue(),
                    request.getParameter("newPassword"),
                    request.getParameter("confirmPassword"));

            if (!result.isSuccess()) {
                request.setAttribute("error", result.getMessage());
                prepareViewAttributes(request, session, "reset");
                request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                        .forward(request, response);
                return;
            }

            clearResetSession(session);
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
}
