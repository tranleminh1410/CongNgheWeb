package com.clubmanagement.application.bo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

import com.clubmanagement.application.bean.MemberApplication;
import com.clubmanagement.application.dao.MemberApplicationDAO;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.bo.ActionResult;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.member.dao.MemberDAO;

public class ApplicationBO {

    public record SubmitOutcome(boolean success, String errorMessage, MemberApplication application) {
    }

    private static final DateTimeFormatter DEFAULT_PWD_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyyy");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final MemberApplicationDAO applicationDAO = new MemberApplicationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    public List<MemberApplication> findByStatus(String status) throws SQLException {
        return applicationDAO.findByStatus(status);
    }

    public int countPending() throws SQLException {
        return applicationDAO.countByStatus(MemberApplication.STATUS_PENDING);
    }

    public SubmitOutcome submitApplication(
            String studentCode,
            String fullName,
            String className,
            String faculty,
            String birthDateRaw,
            String contactEmail,
            String phone,
            String note) throws SQLException {

        String validationError = validateInput(studentCode, fullName, faculty, birthDateRaw, contactEmail, phone);
        if (validationError != null) {
            return new SubmitOutcome(false, validationError, null);
        }

        if (userDAO.existsByEmail(contactEmail)) {
            return new SubmitOutcome(false, "Email này đã được đăng ký tài khoản trong hệ thống.", null);
        }
        if (memberDAO.existsByStudentCode(studentCode)) {
            return new SubmitOutcome(false, "MSSV này đã là thành viên trong hệ thống.", null);
        }
        if (applicationDAO.existsPendingByStudentCodeOrEmail(studentCode, contactEmail)) {
            return new SubmitOutcome(false,
                    "MSSV hoặc Email này đã có một hồ sơ đang chờ duyệt. Vui lòng đợi Ban Chủ Nhiệm xét duyệt.",
                    null);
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
        return new SubmitOutcome(true, null, app);
    }

    public ActionResult approve(int applicationId, int adminUserId, String reviewNote) throws SQLException {
        MemberApplication app = applicationDAO.findById(applicationId);
        if (app == null) {
            return ActionResult.fail("Không tìm thấy hồ sơ #" + applicationId + ".");
        }
        if (app.getBirthDate() == null) {
            return ActionResult.fail("Hồ sơ thiếu ngày sinh nên không thể tạo mật khẩu mặc định.");
        }

        String defaultPassword = app.getBirthDate().format(DEFAULT_PWD_FORMATTER);
        String hashedPassword = PasswordUtil.hashPassword(defaultPassword);

        try {
            applicationDAO.approveInTransaction(applicationId, adminUserId, reviewNote, hashedPassword);
        } catch (IllegalStateException e) {
            return ActionResult.fail("Không thể duyệt hồ sơ: " + e.getMessage());
        }

        return ActionResult.ok(
                "Đã duyệt hồ sơ của " + app.getFullName() + " (" + app.getStudentCode()
                        + "). Tài khoản Member đã được tạo với mật khẩu mặc định là ngày sinh ("
                        + defaultPassword + ").");
    }

    public ActionResult reject(int applicationId, int adminUserId, String reviewNote) throws SQLException {
        boolean rejected = applicationDAO.reject(applicationId, adminUserId, reviewNote);
        if (rejected) {
            return ActionResult.ok("Đã từ chối hồ sơ #" + applicationId + ".");
        }
        return ActionResult.fail(
                "Không thể từ chối hồ sơ #" + applicationId + " (có thể hồ sơ đã được xử lý trước đó).");
    }

    private String validateInput(
            String studentCode,
            String fullName,
            String faculty,
            String birthDateRaw,
            String contactEmail,
            String phone) {

        if (studentCode == null || studentCode.isEmpty() || studentCode.length() > 30) {
            return "Vui lòng nhập MSSV hợp lệ (tối đa 30 ký tự).";
        }
        if (fullName == null || fullName.isEmpty() || fullName.length() > 100) {
            return "Vui lòng nhập họ và tên (tối đa 100 ký tự).";
        }
        if (faculty == null || faculty.isEmpty() || faculty.length() > 100) {
            return "Vui lòng chọn Khoa.";
        }
        if (birthDateRaw == null || birthDateRaw.isEmpty()) {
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
        if (contactEmail == null || contactEmail.isEmpty() || contactEmail.length() > 200
                || !EMAIL_PATTERN.matcher(contactEmail).matches()) {
            return "Vui lòng nhập địa chỉ Email liên hệ hợp lệ.";
        }
        if (phone != null && !phone.isEmpty() && phone.length() > 15) {
            return "Số điện thoại tối đa 15 ký tự.";
        }
        return null;
    }
}
