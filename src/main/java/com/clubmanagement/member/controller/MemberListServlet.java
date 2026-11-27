package com.clubmanagement.member.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.member.bean.Member;
import com.clubmanagement.member.dao.MemberDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/members")
public class MemberListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final MemberDAO memberDAO = new MemberDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String q = request.getParameter("q");
        String faculty = request.getParameter("faculty");
        q = (q != null) ? q.trim() : "";
        faculty = (faculty != null) ? faculty.trim() : "";

        try {
            List<Member> members = memberDAO.search(q, faculty, Member.STATUS_ACTIVE);
            List<String> faculties = memberDAO.findDistinctFaculties();

            request.setAttribute("members", members);
            request.setAttribute("faculties", faculties);
            request.setAttribute("q", q);
            request.setAttribute("selectedFaculty", faculty);
            request.setAttribute("activeNav", "members");

            request.getRequestDispatcher("/WEB-INF/views/member/members.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai danh sach thanh vien cong khai", e);
        }
    }
}
