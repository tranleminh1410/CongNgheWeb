package com.clubmanagement.member.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.application.bo.ApplicationBO;
import com.clubmanagement.common.bo.ActionResult;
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
    private final ApplicationBO applicationBO = new ApplicationBO();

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
            int pendingCount = applicationBO.countPending();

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
            switch (action) {
                case "create" -> handleCreate(request, session);
                case "update" -> handleUpdate(request, session);
                case "softDelete" -> handleSoftDelete(request, session);
                default -> session.setAttribute(FLASH_ERROR, "Thao tác không hợp lệ.");
            }
        } catch (SQLException e) {
            throw new ServletException("Loi khi cap nhat thanh vien", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/members");
    }

    private void handleCreate(HttpServletRequest request, HttpSession session) throws SQLException {
        ActionResult result = memberBO.createMember(
                trimParam(request.getParameter("email")),
                trimParam(request.getParameter("studentCode")),
                trimParam(request.getParameter("fullName")),
                trimParam(request.getParameter("className")),
                trimParam(request.getParameter("faculty")),
                trimParam(request.getParameter("position")),
                trimParam(request.getParameter("department")),
                trimParam(request.getParameter("phone")),
                trimParam(request.getParameter("birthDate")),
                request.getParameter("password"));
        applyFlash(session, result);
    }

    private void handleUpdate(HttpServletRequest request, HttpSession session) throws SQLException {
        int memberId;
        try {
            memberId = Integer.parseInt(request.getParameter("memberId"));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã thành viên không hợp lệ.");
            return;
        }

        ActionResult result = memberBO.updateMemberByAdmin(
                memberId,
                trimParam(request.getParameter("studentCode")),
                trimParam(request.getParameter("fullName")),
                trimParam(request.getParameter("className")),
                trimParam(request.getParameter("faculty")),
                trimParam(request.getParameter("position")),
                trimParam(request.getParameter("department")),
                trimParam(request.getParameter("status")),
                trimParam(request.getParameter("contactEmail")),
                trimParam(request.getParameter("phone")),
                trimParam(request.getParameter("birthDate")));
        applyFlash(session, result);
    }

    private void handleSoftDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        int memberId;
        try {
            memberId = Integer.parseInt(request.getParameter("memberId"));
        } catch (NumberFormatException e) {
            session.setAttribute(FLASH_ERROR, "Mã thành viên không hợp lệ.");
            return;
        }

        Integer currentUserId = (Integer) session.getAttribute(SessionUser.ATTR_USER_ID);
        applyFlash(session, memberBO.softDeleteMember(memberId, currentUserId));
    }

    private static void applyFlash(HttpSession session, ActionResult result) {
        session.setAttribute(result.success() ? FLASH_SUCCESS : FLASH_ERROR, result.message());
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
