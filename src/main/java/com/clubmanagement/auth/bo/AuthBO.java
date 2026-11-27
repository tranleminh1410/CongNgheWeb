package com.clubmanagement.auth.bo;

import java.sql.SQLException;

import com.clubmanagement.auth.bean.LoginCandidate;
import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.common.session.SessionUser;

public class AuthBO {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Dang nhap bang Email hoac MSSV (StudentCode) va mat khau BCrypt.
     */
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
}
