<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Đăng nhập - CTXH DUT</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/header.jsp" />

  <main class="auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <img src="${pageContext.request.contextPath}/assets/img/dut-logo.png" alt="Logo DUT">
        <div class="auth-brand-text">CTXH<span>DUT</span></div>
      </div>

      <h1 style="font-size:24px;font-weight:800;margin:0 0 6px;color:#111827">Đăng nhập</h1>
      <p style="color:#6b7280;font-size:13px;margin:0 0 22px">Chào mừng trở lại hệ thống Đội Công tác Xã hội DUT!</p>

      <c:if test="${not empty error}">
        <div class="am-alert am-alert-error">
          <i class="fa-solid fa-circle-exclamation"></i>
          <span><c:out value="${error}" /></span>
        </div>
      </c:if>

      <c:if test="${not empty success}">
        <div class="am-alert am-alert-success">
          <i class="fa-solid fa-circle-check"></i>
          <span><c:out value="${success}" /></span>
        </div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">

        <div class="am-group">
          <label class="am-label" for="identifier">MSSV hoặc Email</label>
          <input id="identifier"
                 name="identifier"
                 class="am-input"
                 type="text"
                 required
                 maxlength="100"
                 autocomplete="username"
                 placeholder="Nhập MSSV hoặc email..."
                 value="<c:out value='${identifier}' />">
        </div>

        <div class="am-group">
          <label class="am-label" for="password">Mật khẩu</label>
          <div style="position:relative">
            <input id="password"
                   name="password"
                   class="am-input"
                   type="password"
                   required
                   autocomplete="current-password"
                   placeholder="••••••••"
                   style="padding-right:44px">
            <button type="button"
                    onclick="toggleLoginPwd()"
                    aria-label="Hiện hoặc ẩn mật khẩu"
                    style="position:absolute;right:12px;top:50%;transform:translateY(-50%);background:none;border:none;cursor:pointer;color:#9ca3af;font-size:15px">
              <i id="pwdEyeIcon" class="fa-regular fa-eye"></i>
            </button>
          </div>
        </div>

        <div class="am-actions">
          <a href="${pageContext.request.contextPath}/forgot-password" class="am-link">
            Quên mật khẩu?
          </a>
        </div>

        <button type="submit" class="am-btn-primary">
          Đăng nhập →
        </button>
      </form>

      <div class="am-switch">
        Chưa là tình nguyện viên?
        <a href="${pageContext.request.contextPath}/apply" class="am-link">Đăng ký Tình nguyện viên</a>
      </div>
    </div>
  </main>

  <script>
    function toggleLoginPwd() {
      var input = document.getElementById('password');
      var icon = document.getElementById('pwdEyeIcon');
      if (input.type === 'password') {
        input.type = 'text';
        icon.className = 'fa-regular fa-eye-slash';
      } else {
        input.type = 'password';
        icon.className = 'fa-regular fa-eye';
      }
    }
  </script>
</body>
</html>
