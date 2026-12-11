package com.clubmanagement.auth.bean;

/**
 * Thong tin tai khoan ket hop voi ho so thanh vien (neu co) phuc vu dang nhap
 * bang Email hoac MSSV va thiet lap du Session theo hop dong nhom.
 */
public class LoginCandidate {

    private User user;
    private String roleName;
    private Integer memberId;
    private String fullName;
    private String studentCode;
    private String avatarUrl;

    public LoginCandidate() {
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Integer getMemberId() {
        return memberId;
    }

    public void setMemberId(Integer memberId) {
        this.memberId = memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}
