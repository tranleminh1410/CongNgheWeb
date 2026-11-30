package com.clubmanagement.post.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clubmanagement.post.bean.Post;
import com.clubmanagement.post.dao.PostDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/posts")
public class PostListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PostDAO postDAO = new PostDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String q = trimParam(request.getParameter("q"));
        String category = trimParam(request.getParameter("category"));
        String idParam = trimParam(request.getParameter("id"));

        try {
            if (!idParam.isEmpty()) {
                try {
                    int postId = Integer.parseInt(idParam);
                    Post detailPost = postDAO.findById(postId);
                    if (detailPost != null && Post.STATUS_PUBLISHED.equalsIgnoreCase(detailPost.getStatus())) {
                        postDAO.incrementViewCount(postId);
                        detailPost.setViewCount(detailPost.getViewCount() + 1);
                        request.setAttribute("detailPost", detailPost);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            List<Post> posts = postDAO.search(q, category, Post.STATUS_PUBLISHED);
            List<String> categories = postDAO.findDistinctCategories(true);

            request.setAttribute("posts", posts);
            request.setAttribute("categories", categories);
            request.setAttribute("q", q);
            request.setAttribute("selectedCategory", category);
            request.setAttribute("activeNav", "posts");

            request.getRequestDispatcher("/WEB-INF/views/post/posts.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Loi khi tai danh sach tin tuc", e);
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
