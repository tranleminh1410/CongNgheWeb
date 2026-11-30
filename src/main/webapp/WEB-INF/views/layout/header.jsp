<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header>
  <div class="nav-container">
    <a href="${pageContext.request.contextPath}/" class="logo">
      <img src="${pageContext.request.contextPath}/assets/img/dut-logo.png" alt="Logo DUT" class="logo-mark">
      <span>CTXH<span class="logo-dut">DUT</span></span>
    </a>

    <nav class="nav-link">
      <a href="${pageContext.request.contextPath}/" class="${activeNav == 'home' ? 'active' : ''}">Trang chủ</a>
      <a href="${pageContext.request.contextPath}/activities" class="${activeNav == 'activities' ? 'active' : ''}">Chiến dịch</a>
      <a href="${pageContext.request.contextPath}/posts" class="${activeNav == 'posts' ? 'active' : ''}">Tin Tức</a>
      <a href="${pageContext.request.contextPath}/members" class="${activeNav == 'members' ? 'active' : ''}">Tình nguyện viên</a>
    </nav>

    <div class="nav-right">
      <c:choose>
        <c:when test="${not empty sessionScope.userId}">
          <a href="${pageContext.request.contextPath}/profile" class="signup" style="text-decoration:none;display:inline-flex;align-items:center;gap:6px">
            <i class="fa-solid fa-user"></i>
            <span><c:out value="${sessionScope.fullName}" /></span>
          </a>
          <c:if test="${sessionScope.role == 'Admin'}">
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="login" style="text-decoration:none;display:inline-flex;align-items:center;gap:6px">
              <i class="fa-solid fa-shield-halved"></i> Quản trị
            </a>
          </c:if>
          <form method="post"
                action="${pageContext.request.contextPath}/logout"
                style="display:inline;margin:0"
                data-confirm-title="Đăng xuất tài khoản"
                data-confirm-message="Bạn có chắc chắn muốn đăng xuất khỏi hệ thống CTXH DUT?"
                data-confirm-ok="Đăng xuất"
                data-confirm-type="logout">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
            <button type="submit" class="signup" title="Đăng xuất">
              <i class="fa-solid fa-right-from-bracket"></i>
            </button>
          </form>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/login" class="login" style="text-decoration:none">Đăng Nhập</a>
          <a href="${pageContext.request.contextPath}/apply" class="signup" style="text-decoration:none">Đăng ký TNV</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</header>
<script src="${pageContext.request.contextPath}/assets/js/app-confirm.js" defer></script>
