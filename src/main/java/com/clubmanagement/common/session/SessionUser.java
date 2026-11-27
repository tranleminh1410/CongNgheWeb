package com.clubmanagement.common.session;

import java.io.Serializable;

import jakarta.servlet.http.HttpSession;

public final class SessionUser implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String SESSION_KEY = "loginUser";

    // Hop dong Session dung chung trong nhom (Le Minh & Duc Man)
    public static final String ATTR_USER_ID = "userId";
    public static final String ATTR_MEMBER_ID = "memberId";
    public static final String ATTR_ROLE = "role";
    public static final String ATTR_FULL_NAME = "fullName";
    public static final String ATTR_AVATAR_URL = "avatarUrl";

    private final int userId;
    private final String email;
    private final String roleName;
    private final Integer memberId;
    private final String fullName;
    private final String avatarUrl;

    public SessionUser(int userId, String email, String roleName) {
        this(userId, email, roleName, null, email, null);
    }

    public SessionUser(
            int userId,
            String email,
            String roleName,
            Integer memberId,
            String fullName,
            String avatarUrl) {

        if (userId <= 0) {
            throw new IllegalArgumentException("UserID khong hop le");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email khong duoc de trong");
        }

        if (!"Admin".equals(roleName) && !"Member".equals(roleName)) {
            throw new IllegalArgumentException("Role khong hop le");
        }

        this.userId = userId;
        this.email = email.trim();
        this.roleName = roleName;
        this.memberId = memberId;
        this.fullName = (fullName != null && !fullName.isBlank()) ? fullName.trim() : this.email;
        this.avatarUrl = avatarUrl;
    }

    /**
     * Luu dong bo ca SessionUser va 5 attribute theo Hop dong Session cua nhom.
     */
    public void bindToSession(HttpSession session) {
        session.setAttribute(SESSION_KEY, this);
        session.setAttribute(ATTR_USER_ID, Integer.valueOf(this.userId));
        session.setAttribute(ATTR_MEMBER_ID, this.memberId);
        session.setAttribute(ATTR_ROLE, this.roleName);
        session.setAttribute(ATTR_FULL_NAME, this.fullName);
        session.setAttribute(ATTR_AVATAR_URL, this.avatarUrl);
    }

    public int getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getRoleName() {
        return roleName;
    }

    public Integer getMemberId() {
        return memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public boolean isAdmin() {
        return "Admin".equals(roleName);
    }

    public boolean isMember() {
        return "Member".equals(roleName);
    }
}
