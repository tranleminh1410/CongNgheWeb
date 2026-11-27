<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header>
  <div class="nav-container">
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="logo">
      <img src="${pageContext.request.contextPath}/assets/img/dut-logo.png" alt="Logo DUT" class="logo-mark">
      <span>CTXH<span class="logo-dut">DUT</span></span>
      <span style="font-size:12px;font-weight:500;color:#475569;margin-left:4px">Admin</span>
    </a>

    <nav class="nav-link">
      <a href="${pageContext.request.contextPath}/">← Trang chủ</a>
    </nav>

    <div class="nav-right">
      <a href="${pageContext.request.contextPath}/profile" class="signup" style="text-decoration:none;display:inline-flex;align-items:center;gap:6px">
        <i class="fa-solid fa-user-shield"></i>
        <span><c:out value="${sessionScope.fullName}" /></span>
      </a>
      <form method="post"
            action="${pageContext.request.contextPath}/logout"
            style="display:inline;margin:0"
            data-confirm-title="Đăng xuất tài khoản"
            data-confirm-message="Bạn có chắc chắn muốn đăng xuất khỏi trang Quản trị CTXH DUT?"
            data-confirm-ok="Đăng xuất"
            data-confirm-type="logout">
        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
        <button type="submit" class="login">
          <i class="fa-solid fa-right-from-bracket"></i> Đăng xuất
        </button>
      </form>
    </div>
  </div>
</header>
<script src="${pageContext.request.contextPath}/assets/js/app-confirm.js" defer></script>
