package com.clubmanagement.member.bo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

import com.clubmanagement.auth.bean.Role;
import com.clubmanagement.auth.bean.User;
import com.clubmanagement.auth.dao.UserDAO;
import com.clubmanagement.common.bo.ActionResult;
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.dao.MemberDAO;

public class MemberBO {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final DateTimeFormatter DEFAULT_PWD_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyyy");

    private final MemberDAO memberDAO = new MemberDAO();
    private final UserDAO userDAO = new UserDAO();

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

    public User findUserById(int userId) throws SQLException {
        return userDAO.findById(userId);
    }

    public ActionResult createMember(
            String email,
            String studentCode,
            String fullName,
            String className,
            String faculty,
            String position,
            String department,
            String phone,
            String birthDateRaw,
            String password) throws SQLException {

        if (email == null || email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            return ActionResult.fail("Email đăng nhập không hợp lệ.");
        }
        if (fullName == null || fullName.isEmpty()) {
            return ActionResult.fail("Họ và tên không được để trống.");
        }

        LocalDate birthDate = null;
        if (birthDateRaw != null && !birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                return ActionResult.fail("Ngày sinh không đúng định dạng.");
            }
        }

        String rawPassword;
        if (password != null && !password.isBlank()) {
            if (password.length() < 6) {
                return ActionResult.fail("Mật khẩu phải có ít nhất 6 ký tự.");
            }
            rawPassword = password;
        } else if (birthDate != null) {
            rawPassword = birthDate.format(DEFAULT_PWD_FORMATTER);
        } else {
            return ActionResult.fail("Vui lòng nhập mật khẩu hoặc ngày sinh (để tạo mật khẩu mặc định ddMMyyyy).");
        }

        User newUser = new User();
        newUser.setRoleId(Role.MEMBER_ROLE_ID);
        newUser.setEmail(email);
        newUser.setPasswordHash(PasswordUtil.hashPassword(rawPassword));
        newUser.setPhone((phone == null || phone.isEmpty()) ? null : phone);
        newUser.setActive(true);

        Member newMember = new Member();
        newMember.setStudentCode((studentCode == null || studentCode.isEmpty()) ? null : studentCode);
        newMember.setFullName(fullName);
        newMember.setClassName(className);
        newMember.setFaculty(faculty);
        newMember.setPosition((position == null || position.isEmpty()) ? "Thành viên" : position);
        newMember.setDepartment(department);
        newMember.setStatus(Member.STATUS_ACTIVE);
        newMember.setBirthDate(birthDate);
        newMember.setContactEmail(email);

        try {
            memberDAO.createMemberWithUser(newUser, newMember);
        } catch (IllegalStateException e) {
            return ActionResult.fail(e.getMessage());
        }
        return ActionResult.ok("Đã thêm thành viên " + fullName + " thành công (Email: " + email + ").");
    }

    public ActionResult updateMemberByAdmin(
            int memberId,
            String studentCode,
            String fullName,
            String className,
            String faculty,
            String position,
            String department,
            String status,
            String contactEmail,
            String phone,
            String birthDateRaw) throws SQLException {

        Member existing = memberDAO.findById(memberId);
        if (existing == null) {
            return ActionResult.fail("Không tìm thấy thành viên #" + memberId + ".");
        }
        if (fullName == null || fullName.isEmpty()) {
            return ActionResult.fail("Họ và tên không được để trống.");
        }
        if (studentCode != null && !studentCode.isEmpty()
                && memberDAO.existsByStudentCodeExcludingMember(studentCode, memberId)) {
            return ActionResult.fail("MSSV " + studentCode + " đã thuộc về thành viên khác.");
        }

        LocalDate birthDate = null;
        if (birthDateRaw != null && !birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                return ActionResult.fail("Ngày sinh không đúng định dạng.");
            }
        }

        existing.setStudentCode((studentCode == null || studentCode.isEmpty()) ? null : studentCode);
        existing.setFullName(fullName);
        existing.setClassName(className);
        existing.setFaculty(faculty);
        existing.setPosition(position);
        existing.setDepartment(department);
        existing.setStatus((status == null || status.isEmpty()) ? Member.STATUS_ACTIVE : status);
        existing.setBirthDate(birthDate);
        existing.setContactEmail((contactEmail == null || contactEmail.isEmpty()) ? existing.getEmail() : contactEmail);

        if (memberDAO.updateByAdmin(existing, phone)) {
            return ActionResult.ok("Đã cập nhật thông tin thành viên " + fullName + ".");
        }
        return ActionResult.fail("Không thể cập nhật thông tin thành viên.");
    }

    public ActionResult softDeleteMember(int memberId, Integer currentUserId) throws SQLException {
        Member target = memberDAO.findById(memberId);
        if (target == null) {
            return ActionResult.fail("Không tìm thấy thành viên #" + memberId + ".");
        }
        if (currentUserId != null && currentUserId.intValue() == target.getUserId()) {
            return ActionResult.fail("Bạn không thể tự vô hiệu hóa tài khoản đang đăng nhập.");
        }
        if (memberDAO.softDelete(memberId)) {
            return ActionResult.ok(
                    "Đã vô hiệu hóa thành viên #" + memberId + " (Status = Inactive, tài khoản ngừng hoạt động).");
        }
        return ActionResult.fail("Không thể vô hiệu hóa thành viên #" + memberId + ".");
    }

    public ActionResult updateOwnProfile(
            User user,
            String currentPassword,
            String phone,
            String fullName,
            String className,
            String faculty,
            String contactEmail,
            String birthDateRaw) throws SQLException {

        if (currentPassword == null || !PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            return ActionResult.fail("Mật khẩu hiện tại không chính xác. Không thể lưu thay đổi.");
        }
        if (phone != null && phone.length() > 15) {
            return ActionResult.fail("Số điện thoại tối đa 15 ký tự.");
        }

        Member existingMember = memberDAO.findByUserId(user.getUserId());
        if (existingMember == null) {
            userDAO.updatePhone(user.getUserId(), (phone == null || phone.isEmpty()) ? null : phone);
            return ActionResult.ok("Đã cập nhật số điện thoại tài khoản thành công.");
        }

        if (fullName == null || fullName.isEmpty() || fullName.length() > 100) {
            return ActionResult.fail("Họ và tên không được để trống (tối đa 100 ký tự).");
        }

        LocalDate birthDate = null;
        if (birthDateRaw != null && !birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                return ActionResult.fail("Ngày sinh không đúng định dạng.");
            }
        }

        boolean updated = memberDAO.updateProfile(
                user.getUserId(),
                fullName,
                className,
                faculty,
                birthDate,
                (contactEmail == null || contactEmail.isEmpty()) ? user.getEmail() : contactEmail,
                phone);

        return updated
                ? ActionResult.ok("Đã cập nhật hồ sơ cá nhân thành công.")
                : ActionResult.fail("Không thể cập nhật hồ sơ cá nhân.");
    }

    public ActionResult changeOwnPassword(
            User user,
            String oldPassword,
            String newPassword,
            String confirmPassword) throws SQLException {

        if (oldPassword == null || !PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            return ActionResult.fail("Mật khẩu cũ không chính xác.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            return ActionResult.fail("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            return ActionResult.fail("Xác nhận mật khẩu mới không khớp.");
        }

        String hashed = PasswordUtil.hashPassword(newPassword);
        return userDAO.updatePasswordHash(user.getUserId(), hashed)
                ? ActionResult.ok("Đổi mật khẩu thành công.")
                : ActionResult.fail("Không thể đổi mật khẩu. Vui lòng thử lại.");
    }
}
