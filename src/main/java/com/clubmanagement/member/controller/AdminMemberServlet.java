package com.clubmanagement.member.controller;

import java.io.IOException;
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
import com.clubmanagement.common.security.PasswordUtil;
import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.dao.MemberDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/members")
public class AdminMemberServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final DateTimeFormatter DEFAULT_PWD_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyyy");

    private static final String FLASH_SUCCESS = "memberFlashSuccess";
    private static final String FLASH_ERROR = "memberFlashError";

    private final MemberDAO memberDAO = new MemberDAO();
    private final MemberApplicationDAO applicationDAO = new MemberApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object success = session.getAttribute(FLASH_SUCCESS);
            if (success != null) {
                request.setAttribute("success", success);
                session.removeAttribute(FLASH_SUCCESS);
            }
            Object error = session.getAttribute(FLASH_ERROR);
            if (error != null) {
                request.setAttribute("error", error);
                session.removeAttribute(FLASH_ERROR);
            }
        }

        String keyword = trimParam(request.getParameter("q"));
        String faculty = trimParam(request.getParameter("faculty"));
        String status = trimParam(request.getParameter("status"));
        String editIdParam = trimParam(request.getParameter("editId"));

        try {
            List<Member> members = memberDAO.search(keyword, faculty, status);
            List<String> faculties = memberDAO.findDistinctFaculties();
            int pendingCount = applicationDAO.countByStatus(MemberApplication.STATUS_PENDING);

            if (!editIdParam.isEmpty()) {
                try {
                    int editId = Integer.parseInt(editIdParam);
                    Member editMember = memberDAO.findById(editId);
                    if (editMember != null) {
                        request.setAttribute("editMember", editMember);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            request.setAttribute("members", members);
            request.setAttribute("faculties", faculties);
            request.setAttribute("pendingCount", Integer.valueOf(pendingCount));
            request.setAttribute("q", keyword);
            request.setAttribute("selectedFaculty", faculty);
            request.setAttribute("selectedStatus", status);
            request.setAttribute("activeAdminMenu", "members");

            request.getRequestDispatcher("/WEB-INF/views/admin/members.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Loi khi tai danh sach thanh vien", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        String action = trimParam(request.getParameter("action"));

        try {
            switch (action) {
                case "create" -> handleCreate(request, session);
                case "update" -> handleUpdate(request, session);
                case "softDelete" -> handleSoftDelete(request, session);
                default -> session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
        } catch (IllegalStateException e) {
            session.setAttribute(FLASH_ERROR, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat thanh vien", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/members");
    }

    private void handleCreate(HttpServletRequest request, HttpSession session) throws SQLException {
        String email = trimParam(request.getParameter("email"));
        String studentCode = trimParam(request.getParameter("studentCode"));
        String fullName = trimParam(request.getParameter("fullName"));
        String className = trimParam(request.getParameter("className"));
        String faculty = trimParam(request.getParameter("faculty"));
        String position = trimParam(request.getParameter("position"));
        String department = trimParam(request.getParameter("department"));
        String phone = trimParam(request.getParameter("phone"));
        String birthDateRaw = trimParam(request.getParameter("birthDate"));
        String password = request.getParameter("password");

        if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            session.setAttribute(FLASH_ERROR, "Email đăng nhập không hợp lệ.");
            return;
        }
        if (fullName.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Họ và tên không được để trống.");
            return;
        }

        LocalDate birthDate = null;
        if (!birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                session.setAttribute(FLASH_ERROR, "Ngày sinh không đúng định dạng.");
                return;
            }
        }

        String rawPassword;
        if (password != null && !password.isBlank()) {
            if (password.length() < 6) {
                session.setAttribute(FLASH_ERROR, "Mật khẩu phải có ít nhất 6 ký tự.");
                return;
            }
            rawPassword = password;
        } else if (birthDate != null) {
            rawPassword = birthDate.format(DEFAULT_PWD_FORMATTER);
        } else {
            session.setAttribute(FLASH_ERROR,
                    "Vui lòng nhập mật khẩu hoặc ngày sinh (để tạo mật khẩu mặc định ddMMyyyy).");
            return;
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
        session.setAttribute(FLASH_SUCCESS,
                "Đã thêm thành viên " + fullName + " thành công (Email: " + email + ").");
    }

    private void handleUpdate(HttpServletRequest request, HttpSession session) throws SQLException {
        int memberId;
        try {
            memberId = Integer.parseInt(request.getParameter("memberId"));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã thành viên không hợp lệ.");
            return;
        }

        Member existing = memberDAO.findById(memberId);
        if (existing == null) {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy thành viên #" + memberId + ".");
            return;
        }

        String studentCode = trimParam(request.getParameter("studentCode"));
        String fullName = trimParam(request.getParameter("fullName"));
        String className = trimParam(request.getParameter("className"));
        String faculty = trimParam(request.getParameter("faculty"));
        String position = trimParam(request.getParameter("position"));
        String department = trimParam(request.getParameter("department"));
        String status = trimParam(request.getParameter("status"));
        String contactEmail = trimParam(request.getParameter("contactEmail"));
        String phone = trimParam(request.getParameter("phone"));
        String birthDateRaw = trimParam(request.getParameter("birthDate"));

        if (fullName.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Họ và tên không được để trống.");
            return;
        }

        if (!studentCode.isEmpty()
                && memberDAO.existsByStudentCodeExcludingMember(studentCode, memberId)) {
            session.setAttribute(FLASH_ERROR, "MSSV " + studentCode + " đã thuộc về thành viên khác.");
            return;
        }

        LocalDate birthDate = null;
        if (!birthDateRaw.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthDateRaw);
            } catch (DateTimeParseException e) {
                session.setAttribute(FLASH_ERROR, "Ngày sinh không đúng định dạng.");
                return;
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

        boolean updated = memberDAO.updateByAdmin(existing, phone);
        if (updated) {
            session.setAttribute(FLASH_SUCCESS, "Đã cập nhật thông tin thành viên " + fullName + ".");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể cập nhật thông tin thành viên.");
        }
    }

    private void handleSoftDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int memberId;
        try {
            memberId = Integer.parseInt(request.getParameter("memberId"));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã thành viên không hợp lệ.");
            return;
        }

        Member target = memberDAO.findById(memberId);
        if (target == null) {
            session.setAttribute(FLASH_ERROR, "Không tìm thấy thành viên #" + memberId + ".");
            return;
        }

        Integer currentUserId = (Integer) session.getAttribute(SessionUser.ATTR_USER_ID);
        if (currentUserId != null && currentUserId.intValue() == target.getUserId()) {
            session.setAttribute(FLASH_ERROR, "Bạn không thể tự vô hiệu hóa tài khoản đang đăng nhập.");
            return;
        }

        boolean ok = memberDAO.softDelete(memberId);
        if (ok) {
            session.setAttribute(FLASH_SUCCESS,
                    "Đã vô hiệu hóa thành viên #" + memberId + " (Status = Inactive, tài khoản ngừng hoạt động).");
        } else {
            session.setAttribute(FLASH_ERROR, "Không thể vô hiệu hóa thành viên #" + memberId + ".");
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
