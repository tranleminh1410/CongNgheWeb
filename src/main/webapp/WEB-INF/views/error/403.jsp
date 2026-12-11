<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>403 - Không có quyền truy cập | CTXH DUT</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/header.jsp" />

  <main style="min-height:calc(100vh - 220px);display:flex;align-items:center;justify-content:center;padding:110px 20px 60px">
    <div style="max-width:520px;width:100%;background:#ffffff;border:1px solid #e2e8f0;border-radius:20px;padding:40px 36px;text-align:center;box-shadow:0 12px 40px rgba(15,76,129,0.10)">
      <div style="width:68px;height:68px;border-radius:50%;background:#fef2f4;color:#e8213a;display:grid;place-items:center;font-size:28px;margin:0 auto 18px">
        <i class="fa-solid fa-ban"></i>
      </div>
      <div style="font-size:13px;font-weight:700;color:#e8213a;letter-spacing:0.08em;text-transform:uppercase;margin-bottom:6px">
        Lỗi 403 - Forbidden
      </div>
      <h1 style="font-size:24px;font-weight:800;color:#0f172a;margin-bottom:10px">
        Bạn không có quyền truy cập
      </h1>
      <p style="font-size:14px;color:#475569;line-height:1.6;margin-bottom:24px">
        <c:choose>
          <c:when test="${not empty errorMessage}">
            <c:out value="${errorMessage}" />
          </c:when>
          <c:otherwise>
            Tài khoản hiện tại không đủ quyền để xem trang này. Vui lòng quay về trang chủ hoặc liên hệ Ban Chủ Nhiệm.
          </c:otherwise>
        </c:choose>
      </p>
      <div style="display:flex;gap:12px;justify-content:center;flex-wrap:wrap">
        <a href="${pageContext.request.contextPath}/" class="login" style="text-decoration:none;padding:11px 22px">
          <i class="fa-solid fa-house"></i> Về trang chủ
        </a>
        <a href="${pageContext.request.contextPath}/profile" class="signup" style="text-decoration:none;padding:11px 22px">
          <i class="fa-solid fa-user"></i> Hồ sơ cá nhân
        </a>
      </div>
    </div>
  </main>

  <jsp:include page="/WEB-INF/views/layout/footer.jsp" />
</body>
</html>
