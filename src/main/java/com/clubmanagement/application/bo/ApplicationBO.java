package com.clubmanagement.application.bo;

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
import com.clubmanagement.common.db.TransactionTemplate;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.dao.MemberDAO;

public class ApplicationBO {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final DateTimeFormatter DEFAULT_PWD_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyyy");

    public static class Form {

        private String studentCode;
        private String fullName;
        private String className;
        private String faculty;
        private String birthDateRaw;
        private String contactEmail;
        private String phone;
        private String note;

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

        public String getBirthDateRaw() {
            return birthDateRaw;
        }

        public void setBirthDateRaw(String birthDateRaw) {
            this.birthDateRaw = birthDateRaw;
        }

        public String getContactEmail() {
            return contactEmail;
        }

        public void setContactEmail(String contactEmail) {
            this.contactEmail = contactEmail;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }

    public static class SubmitResult {

        private final boolean success;
        private final String error;
        private final MemberApplication application;

        private SubmitResult(boolean success, String error, MemberApplication application) {
            this.success = success;
            this.error = error;
            this.application = application;
        }

        public static SubmitResult ok(MemberApplication application) {
            return new SubmitResult(true, null, application);
        }

        public static SubmitResult error(String error) {
            return new SubmitResult(false, error, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getError() {
            return error;
        }

        public MemberApplication getApplication() {
            return application;
        }
    }

    private final MemberApplicationDAO applicationDAO = new MemberApplicationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    public SubmitResult submit(Form form) throws SQLException {
        String studentCode = trim(form.getStudentCode());
        String fullName = trim(form.getFullName());
        String className = trim(form.getClassName());
        String faculty = trim(form.getFaculty());
        String birthDateRaw = trim(form.getBirthDateRaw());
        String contactEmail = trim(form.getContactEmail());
        String phone = trim(form.getPhone());
        String note = trim(form.getNote());

        String validationError = validateInput(studentCode, fullName, faculty, birthDateRaw, contactEmail, phone);
        if (validationError != null) {
            return SubmitResult.error(validationError);
        }

        if (userDAO.existsByEmail(contactEmail)) {
            return SubmitResult.error("Email này đã được đăng ký tài khoản trong hệ thống.");
        }

        if (memberDAO.existsByStudentCode(studentCode)) {
            return SubmitResult.error("MSSV này đã là thành viên trong hệ thống.");
        }

        if (applicationDAO.existsPendingByStudentCodeOrEmail(studentCode, contactEmail)) {
            return SubmitResult.error(
                    "MSSV hoặc Email này đã có một hồ sơ đang chờ duyệt. Vui lòng đợi Ban Chủ Nhiệm xét duyệt.");
        }

        MemberApplication app = new MemberApplication();
        app.setStudentCode(studentCode);
        app.setFullName(fullName);
        app.setClassName(className);
        app.setFaculty(faculty);
        app.setBirthDate(LocalDate.parse(birthDateRaw));
        app.setContactEmail(contactEmail);
        app.setPhone(phone);
        app.setNote(note);

        applicationDAO.insert(app);

        return SubmitResult.ok(app);
    }

    public List<MemberApplication> findByStatus(String status) throws SQLException {
        return applicationDAO.findByStatus(status);
    }

    public int countPending() throws SQLException {
        return applicationDAO.countByStatus(MemberApplication.STATUS_PENDING);
    }

    public BoResult approve(int applicationId, int reviewerUserId, String reviewNote) throws SQLException {
        MemberApplication app = applicationDAO.findById(applicationId);
        if (app == null) {
            return BoResult.error("Không tìm thấy hồ sơ #" + applicationId + ".");
        }
        if (app.getBirthDate() == null) {
            return BoResult.error("Hồ sơ thiếu ngày sinh nên không thể tạo mật khẩu mặc định.");
        }

        String defaultPassword = app.getBirthDate().format(DEFAULT_PWD_FORMATTER);
        String hashedPassword = PasswordUtil.hashPassword(defaultPassword);

        try {
            TransactionTemplate.execute(conn -> {
                MemberApplication locked = applicationDAO.findByIdForUpdate(conn, applicationId);
                if (locked == null) {
                    throw new IllegalStateException("Ho so khong ton tai");
                }
                if (!MemberApplication.STATUS_PENDING.equals(locked.getStatus())) {
                    throw new IllegalStateException("Ho so khong con o trang thai cho duyet");
                }
                if (userDAO.existsByEmail(conn, locked.getContactEmail())) {
                    throw new IllegalStateException("Email cua ho so da ton tai tai khoan");
                }
                if (memberDAO.existsByStudentCode(conn, locked.getStudentCode())) {
                    throw new IllegalStateException("MSSV cua ho so da ton tai thanh vien");
                }

                User newUser = new User();
                newUser.setRoleId(Role.MEMBER_ROLE_ID);
                newUser.setEmail(locked.getContactEmail().trim());
                newUser.setPasswordHash(hashedPassword);
                newUser.setPhone(trimToNull(locked.getPhone()));
                newUser.setActive(true);
                int newUserId = userDAO.insert(conn, newUser);

                Member newMember = new Member();
                newMember.setUserId(newUserId);
                newMember.setStudentCode(locked.getStudentCode().trim());
                newMember.setFullName(locked.getFullName().trim());
                newMember.setClassName(trimToNull(locked.getClassName()));
                newMember.setFaculty(trimToNull(locked.getFaculty()));
                newMember.setPosition("Thành viên");
                newMember.setStatus(Member.STATUS_ACTIVE);
                newMember.setBirthDate(locked.getBirthDate());
                newMember.setContactEmail(locked.getContactEmail().trim());
                memberDAO.insert(conn, newMember);

                if (!applicationDAO.approve(conn, applicationId, reviewerUserId, reviewNote)) {
                    throw new IllegalStateException("Khong the cap nhat trang thai ho so");
                }
                return Boolean.TRUE;
            });
        } catch (IllegalStateException e) {
            return BoResult.error("Không thể duyệt hồ sơ: " + e.getMessage());
        }

        return BoResult.ok("Đã duyệt hồ sơ của " + app.getFullName() + " (" + app.getStudentCode()
                + "). Tài khoản Member đã được tạo với mật khẩu mặc định là ngày sinh ("
                + defaultPassword + ").");
    }

    public BoResult reject(int applicationId, int reviewerUserId, String reviewNote) throws SQLException {
        if (applicationDAO.reject(applicationId, reviewerUserId, reviewNote)) {
            return BoResult.ok("Đã từ chối hồ sơ #" + applicationId + ".");
        }
        return BoResult.error("Không thể từ chối hồ sơ #" + applicationId
                + " (có thể hồ sơ đã được xử lý trước đó).");
    }

    private String validateInput(
            String studentCode,
            String fullName,
            String faculty,
            String birthDateRaw,
            String contactEmail,
            String phone) {

        if (studentCode.isEmpty() || studentCode.length() > 30) {
            return "Vui lòng nhập MSSV hợp lệ (tối đa 30 ký tự).";
        }
        if (fullName.isEmpty() || fullName.length() > 100) {
            return "Vui lòng nhập họ và tên (tối đa 100 ký tự).";
        }
        if (faculty.isEmpty() || faculty.length() > 100) {
            return "Vui lòng chọn Khoa.";
        }
        if (birthDateRaw.isEmpty()) {
            return "Vui lòng chọn ngày sinh.";
        }
        try {
            LocalDate dob = LocalDate.parse(birthDateRaw);
            if (!dob.isBefore(LocalDate.now())) {
                return "Ngày sinh phải nhỏ hơn ngày hiện tại.";
            }
        } catch (DateTimeParseException e) {
            return "Ngày sinh không đúng định dạng.";
        }
        if (contactEmail.isEmpty() || contactEmail.length() > 200
                || !EMAIL_PATTERN.matcher(contactEmail).matches()) {
            return "Vui lòng nhập địa chỉ Email liên hệ hợp lệ.";
        }
        if (!phone.isEmpty() && phone.length() > 15) {
            return "Số điện thoại tối đa 15 ký tự.";
        }
        return null;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
