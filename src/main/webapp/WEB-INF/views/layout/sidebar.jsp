<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="adm-sidebar">
  <div class="adm-group-lbl">Tổng quan</div>
  <a href="${pageContext.request.contextPath}/admin/dashboard"
     class="adm-item ${activeAdminMenu == 'dashboard' ? 'active' : ''}"
     style="text-decoration:none">
    <span class="ico"><i class="fa-solid fa-bars"></i></span> Bảng điều khiển
  </a>

  <div class="adm-group-lbl" style="margin-top:6px">Quản lý</div>
  <a href="${pageContext.request.contextPath}/admin/members"
     class="adm-item ${activeAdminMenu == 'members' ? 'active' : ''}"
     style="text-decoration:none">
    <span class="ico"><i class="fa-solid fa-user-group"></i></span> Tình nguyện viên
  </a>
  <a href="${pageContext.request.contextPath}/admin/applications"
     class="adm-item ${activeAdminMenu == 'applications' ? 'active' : ''}"
     style="text-decoration:none">
    <span class="ico"><i class="fa-solid fa-file-signature"></i></span> Hồ sơ ứng tuyển
  </a>
  <a href="${pageContext.request.contextPath}/admin/activities"
     class="adm-item ${activeAdminMenu == 'activities' ? 'active' : ''}"
     style="text-decoration:none">
    <span class="ico"><i class="fa-solid fa-heart"></i></span> Chiến dịch
  </a>
  <a href="${pageContext.request.contextPath}/admin/posts"
     class="adm-item ${activeAdminMenu == 'posts' ? 'active' : ''}"
     style="text-decoration:none">
    <span class="ico"><i class="fa-solid fa-newspaper"></i></span> Tin tức
  </a>

  <div class="adm-group-lbl" style="margin-top:6px">Tài khoản</div>
  <a href="${pageContext.request.contextPath}/profile"
     class="adm-item ${activeAdminMenu == 'profile' ? 'active' : ''}"
     style="text-decoration:none">
    <span class="ico"><i class="fa-solid fa-id-card"></i></span> Hồ sơ cá nhân
  </a>
</aside>
