
package com.clubmanagement.auth.bean;

public final class AccountStatus {

    private final int userId;
    private final boolean active;
    private final String roleName;

    public AccountStatus(
            int userId,
            boolean active,
            String roleName) {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "UserID khong hop le");
        }

        if (roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException(
                    "RoleName khong duoc de trong");
        }

        this.userId = userId;
        this.active = active;
        this.roleName = roleName;
    }

    public int getUserId() {
        return userId;
    }

    public boolean isActive() {
        return active;
    }

    public String getRoleName() {
        return roleName;
    }
}
