package com.clubmanagement.member.bo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.dao.MemberApplicationDAO;
import com.clubmanagement.auth.bean.Role;
import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.dao.MemberDAO;

public class MemberBO {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final DateTimeFormatter DEFAULT_PWD_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyyy");

    public static class Form {

        private int memberId;
        private String email;
        private String studentCode;
        private String fullName;
        private String className;
        private String faculty;
        private String position;
        private String department;
        private String phone;
        private String birthDateRaw;
        private String password;
        private String status;
        private String contactEmail;
        private String currentPassword;

        public int getMemberId() {
            return memberId;
        }

        public void setMemberId(int memberId) {
            this.memberId = memberId;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getStudentCode() {
            return studentCode;
        }

        public void setStudentCode(String studentCode) {
            this.studentCode = studentCode;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getClassName() {
            return className;
        }

        public void setClassName(String className) {
            this.className = className;
        }

        public String getFaculty() {
            return faculty;
        }

        public void setFaculty(String faculty) {
            this.faculty = faculty;
        }

        public String getPosition() {
            return position;
        }

        public void setPosition(String position) {
            this.position = position;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getBirthDateRaw() {
            return birthDateRaw;
        }

        public void setBirthDateRaw(String birthDateRaw) {
            this.birthDateRaw = birthDateRaw;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getContactEmail() {
            return contactEmail;
        }

        public void setContactEmail(String contactEmail) {
            this.contactEmail = contactEmail;
        }

        public String getCurrentPassword() {
            return currentPassword;
        }

        public void setCurrentPassword(String currentPassword) {
            this.currentPassword = currentPassword;
        }
    }

    private final MemberDAO memberDAO = new MemberDAO();
    private final UserDAO userDAO = new UserDAO();
    private final MemberApplicationDAO applicationDAO = new MemberApplicationDAO();

    public List<Member> search(String keyword, String faculty, String status) throws SQLException {
        return memberDAO.search(keyword, faculty, status);
    }

    public List<String> findDistinctFaculties() throws SQLException {
        return memberDAO.findDistinctFaculties();
    }

    public Member findById(int memberId) throws SQLException {
        return memberDAO.findById(memberId);
    }

    public Member findByUserId(int userId) throws SQLException {
        return memberDAO.findByUserId(userId);
    }

    public int countPendingApplications() throws SQLException {
        return applicationDAO.countByStatus(MemberApplication.STATUS_PENDING);
    }

    public BoResult create(Form form) throws SQLException {
        String email = trim(form.getEmail());
        String studentCode = trim(form.getStudentCode());
        String fullName = trim(form.getFullName());
        String className = trim(form.getClassName());
        String faculty = trim(form.getFaculty());
        String position = trim(form.getPosition());
        String department = trim(form.getDepartment());
        String phone = trim(form.getPhone());
        String birthDateRaw = trim(form.getBirthDateRaw());

        if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            return BoResult.error("Email đăng nhập không hợp lệ.");
        }
        if (fullName.isEmpty()) {
            return BoResult.error("Họ và tên không được để trống.");
        }

        LocalDate birthDate = null;
        if (!birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                return BoResult.error("Ngày sinh không đúng định dạng.");
            }
        }

        String rawPassword;
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            if (form.getPassword().length() < 6) {
                return BoResult.error("Mật khẩu phải có ít nhất 6 ký tự.");
            }
            rawPassword = form.getPassword();
        } else if (birthDate != null) {
            rawPassword = birthDate.format(DEFAULT_PWD_FORMATTER);
        } else {
            return BoResult.error(
                    "Vui lòng nhập mật khẩu hoặc ngày sinh (để tạo mật khẩu mặc định ddMMyyyy).");
        }

        if (userDAO.existsByEmail(email)) {
            return BoResult.error("Email đã tồn tại trong hệ thống.");
        }
        if (!studentCode.isEmpty() && memberDAO.existsByStudentCode(studentCode)) {
            return BoResult.error("MSSV đã tồn tại trong hệ thống.");
        }

        User newUser = new User();
        newUser.setRoleId(Role.MEMBER_ROLE_ID);
        newUser.setEmail(email);
        newUser.setPasswordHash(PasswordUtil.hashPassword(rawPassword));
        newUser.setPhone(phone.isEmpty() ? null : phone);
        newUser.setActive(true);

        Member newMember = new Member();
        newMember.setStudentCode(studentCode.isEmpty() ? null : studentCode);
        newMember.setFullName(fullName);
        newMember.setClassName(className);
        newMember.setFaculty(faculty);
        newMember.setPosition(position.isEmpty() ? "Thành viên" : position);
        newMember.setDepartment(department);
        newMember.setStatus(Member.STATUS_ACTIVE);
        newMember.setBirthDate(birthDate);
        newMember.setContactEmail(email);

        memberDAO.createMemberWithUser(newUser, newMember);
        return BoResult.ok("Đã thêm thành viên " + fullName + " thành công (Email: " + email + ").");
    }

    public BoResult update(Form form) throws SQLException {
        Member existing = memberDAO.findById(form.getMemberId());
        if (existing == null) {
            return BoResult.error("Không tìm thấy thành viên #" + form.getMemberId() + ".");
        }

        String studentCode = trim(form.getStudentCode());
        String fullName = trim(form.getFullName());
        String className = trim(form.getClassName());
        String faculty = trim(form.getFaculty());
        String position = trim(form.getPosition());
        String department = trim(form.getDepartment());
        String status = trim(form.getStatus());
        String contactEmail = trim(form.getContactEmail());
        String phone = trim(form.getPhone());
        String birthDateRaw = trim(form.getBirthDateRaw());

        if (fullName.isEmpty()) {
            return BoResult.error("Họ và tên không được để trống.");
        }

        if (!studentCode.isEmpty()
                && memberDAO.existsByStudentCodeExcludingMember(studentCode, form.getMemberId())) {
            return BoResult.error("MSSV " + studentCode + " đã thuộc về thành viên khác.");
        }

        LocalDate birthDate = null;
        if (!birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                return BoResult.error("Ngày sinh không đúng định dạng.");
            }
        }

        existing.setStudentCode(studentCode.isEmpty() ? null : studentCode);
        existing.setFullName(fullName);
        existing.setClassName(className);
        existing.setFaculty(faculty);
        existing.setPosition(position);
        existing.setDepartment(department);
        existing.setStatus(status.isEmpty() ? Member.STATUS_ACTIVE : status);
        existing.setBirthDate(birthDate);
        existing.setContactEmail(contactEmail.isEmpty() ? existing.getEmail() : contactEmail);

        if (!memberDAO.updateByAdmin(existing, phone)) {
            return BoResult.error("Không thể cập nhật thông tin thành viên.");
        }
        return BoResult.ok("Đã cập nhật thông tin thành viên " + fullName + ".");
    }

    public BoResult softDelete(int memberId, int currentUserId) throws SQLException {
        Member target = memberDAO.findById(memberId);
        if (target == null) {
            return BoResult.error("Không tìm thấy thành viên #" + memberId + ".");
        }

        if (currentUserId > 0 && currentUserId == target.getUserId()) {
            return BoResult.error("Bạn không thể tự vô hiệu hóa tài khoản đang đăng nhập.");
        }

        if (!memberDAO.softDelete(memberId)) {
            return BoResult.error("Không thể vô hiệu hóa thành viên #" + memberId + ".");
        }
        return BoResult.ok("Đã vô hiệu hóa thành viên #" + memberId
                + " (Status = Inactive, tài khoản ngừng hoạt động).");
    }

    public BoResult updateProfile(int userId, Form form) throws SQLException {
        User user = userDAO.findById(userId);
        if (user == null) {
            return BoResult.error("Tài khoản không tồn tại.");
        }

        if (form.getCurrentPassword() == null
                || !PasswordUtil.verifyPassword(form.getCurrentPassword(), user.getPasswordHash())) {
            return BoResult.error("Mật khẩu hiện tại không chính xác. Không thể lưu thay đổi.");
        }

        String phone = trim(form.getPhone());
        if (phone.length() > 15) {
            return BoResult.error("Số điện thoại tối đa 15 ký tự.");
        }

        Member existingMember = memberDAO.findByUserId(userId);
        if (existingMember == null) {
            userDAO.updatePhone(userId, phone.isEmpty() ? null : phone);
            return BoResult.ok("Đã cập nhật số điện thoại tài khoản thành công.");
        }

        String fullName = trim(form.getFullName());
        String className = trim(form.getClassName());
        String faculty = trim(form.getFaculty());
        String contactEmail = trim(form.getContactEmail());
        String birthDateRaw = trim(form.getBirthDateRaw());

        if (fullName.isEmpty() || fullName.length() > 100) {
            return BoResult.error("Họ và tên không được để trống (tối đa 100 ký tự).");
        }

        LocalDate birthDate = null;
        if (!birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                return BoResult.error("Ngày sinh không đúng định dạng.");
            }
        }

        boolean updated = memberDAO.updateProfile(
                userId,
                fullName,
                className,
                faculty,
                birthDate,
                contactEmail.isEmpty() ? user.getEmail() : contactEmail,
                phone);

        if (!updated) {
            return BoResult.error("Không thể cập nhật hồ sơ cá nhân.");
        }
        return BoResult.ok("Đã cập nhật hồ sơ cá nhân thành công.");
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
