package com.clubmanagement.auth.bo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;

import com.clubmanagement.auth.bean.AccountStatus;
import com.clubmanagement.auth.bean.LoginCandidate;
import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.common.session.SessionUser;

public class AuthBO {

    private static final SecureRandom RANDOM = new SecureRandom();

    public static class ResetLookup {

        private final User user;
        private final String error;

        private ResetLookup(User user, String error) {
            this.user = user;
            this.error = error;
        }

        public static ResetLookup ok(User user) {
            return new ResetLookup(user, null);
        }

        public static ResetLookup error(String error) {
            return new ResetLookup(null, error);
        }

        public User getUser() {
            return user;
        }

        public String getError() {
            return error;
        }
    }

    private final UserDAO userDAO = new UserDAO();

    public SessionUser login(String identifier, String password) throws SQLException {
        if (identifier == null || identifier.isBlank()
                || password == null || password.isEmpty()) {
            return null;
        }

        LoginCandidate candidate = userDAO.findLoginCandidate(identifier.trim());
        if (candidate == null || candidate.getUser() == null) {
            return null;
        }

        User user = candidate.getUser();
        if (!user.isActive()) {
            return null;
        }

        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            return null;
        }

        String roleName = candidate.getRoleName();
        if (!"Admin".equals(roleName) && !"Member".equals(roleName)) {
            return null;
        }

        return new SessionUser(
                user.getUserId(),
                user.getEmail(),
                roleName,
                candidate.getMemberId(),
                candidate.getFullName(),
                candidate.getAvatarUrl());
    }

    public User findById(int userId) throws SQLException {
        return userDAO.findById(userId);
    }

    public boolean isAccountActive(int userId) throws SQLException {
        AccountStatus status = userDAO.findAccountStatusByUserId(userId);
        return status != null && status.isActive();
    }

    public ResetLookup findForPasswordReset(String email) throws SQLException {
        String value = (email != null) ? email.trim() : "";
        if (value.isEmpty()) {
            return ResetLookup.error("Vui lòng nhập email đã đăng ký.");
        }

        User user = userDAO.findByEmail(value);
        if (user == null) {
            return ResetLookup.error("Email không tồn tại trong hệ thống.");
        }
        if (!user.isActive()) {
            return ResetLookup.error("Tài khoản này đang bị vô hiệu hóa, không thể đặt lại mật khẩu.");
        }
        return ResetLookup.ok(user);
    }

    public String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    public boolean verifyOtp(String expectedOtp, String submittedOtp) {
        if (expectedOtp == null || submittedOtp == null) {
            return false;
        }
        String submitted = submittedOtp.trim();
        if (submitted.length() != 6) {
            return false;
        }
        return MessageDigest.isEqual(
                expectedOtp.getBytes(StandardCharsets.UTF_8),
                submitted.getBytes(StandardCharsets.UTF_8));
    }

    public BoResult resetPassword(int userId, String newPassword, String confirmPassword)
            throws SQLException {
        if (newPassword == null || newPassword.length() < 6) {
            return BoResult.error("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            return BoResult.error("Xác nhận mật khẩu mới không khớp.");
        }

        String hashed = PasswordUtil.hashPassword(newPassword);
        if (!userDAO.updatePasswordHash(userId, hashed)) {
            return BoResult.error("Không thể cập nhật mật khẩu. Vui lòng thử lại.");
        }
        return BoResult.ok("Đặt lại mật khẩu thành công.");
    }

    public BoResult changePassword(int userId, String oldPassword, String newPassword,
            String confirmPassword) throws SQLException {
        User user = userDAO.findById(userId);
        if (user == null) {
            return BoResult.error("Tài khoản không tồn tại.");
        }

        if (oldPassword == null || !PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            return BoResult.error("Mật khẩu cũ không chính xác.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            return BoResult.error("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            return BoResult.error("Xác nhận mật khẩu mới không khớp.");
        }

        String hashed = PasswordUtil.hashPassword(newPassword);
        if (!userDAO.updatePasswordHash(userId, hashed)) {
            return BoResult.error("Không thể đổi mật khẩu. Vui lòng thử lại.");
        }
        return BoResult.ok("Đổi mật khẩu thành công.");
    }
}
