package com.clubmanagement.member.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.session.SessionUser;
import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.bo.MemberBO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/members")
public class AdminMemberServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String FLASH_SUCCESS = "memberFlashSuccess";
    private static final String FLASH_ERROR = "memberFlashError";

    private final MemberBO memberBO = new MemberBO();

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
            List<Member> members = memberBO.search(keyword, faculty, status);
            List<String> faculties = memberBO.findDistinctFaculties();
            int pendingCount = memberBO.countPendingApplications();

            if (!editIdParam.isEmpty()) {
                try {
                    int editId = Integer.parseInt(editIdParam);
                    Member editMember = memberBO.findById(editId);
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
            BoResult result;
            switch (action) {
                case "create" -> result = memberBO.create(buildForm(request));
                case "update" -> result = handleUpdate(request);
                case "softDelete" -> result = handleSoftDelete(request, session);
                default -> result = BoResult.error("Thao tác không hợp lệ.");
            }
            session.setAttribute(result.isSuccess() ? FLASH_SUCCESS : FLASH_ERROR, result.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat thanh vien", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/members");
    }

    private BoResult handleUpdate(HttpServletRequest request) throws SQLException {
        int memberId;
        try {
            memberId = Integer.parseInt(request.getParameter("memberId"));
        } catch (NumberFormatException e) {
            return BoResult.error("Mã thành viên không hợp lệ.");
        }

        MemberBO.Form form = buildForm(request);
        form.setMemberId(memberId);
        return memberBO.update(form);
    }

    private BoResult handleSoftDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int memberId;
        try {
            memberId = Integer.parseInt(request.getParameter("memberId"));
        } catch (NumberFormatException e) {
            return BoResult.error("Mã thành viên không hợp lệ.");
        }

        Integer currentUserId = (Integer) session.getAttribute(SessionUser.ATTR_USER_ID);
        return memberBO.softDelete(memberId, currentUserId != null ? currentUserId.intValue() : 0);
    }

    private MemberBO.Form buildForm(HttpServletRequest request) {
        MemberBO.Form form = new MemberBO.Form();
        form.setEmail(request.getParameter("email"));
        form.setStudentCode(request.getParameter("studentCode"));
        form.setFullName(request.getParameter("fullName"));
        form.setClassName(request.getParameter("className"));
        form.setFaculty(request.getParameter("faculty"));
        form.setPosition(request.getParameter("position"));
        form.setDepartment(request.getParameter("department"));
        form.setPhone(request.getParameter("phone"));
        form.setBirthDateRaw(request.getParameter("birthDate"));
        form.setPassword(request.getParameter("password"));
        form.setStatus(request.getParameter("status"));
        form.setContactEmail(request.getParameter("contactEmail"));
        return form;
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
