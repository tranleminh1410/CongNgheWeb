package com.clubmanagement.auth.bean;

import java.io.Serializable;

public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int ADMIN_ROLE_ID = 1;
    public static final int MEMBER_ROLE_ID = 2;
    public static final String ADMIN_ROLE_NAME = "Admin";
    public static final String MEMBER_ROLE_NAME = "Member";

    private int roleId;
    private String roleName;
    private String description;

    public Role() {
    }

    public Role(int roleId, String roleName, String description) {
        this.roleId = roleId;
        this.roleName = roleName;
        this.description = description;
    }

    public int getRoleId() {
        return roleId;
    }

    public void setRoleId(int roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
