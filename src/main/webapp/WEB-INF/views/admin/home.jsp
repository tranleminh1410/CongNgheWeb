<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Bảng điều khiển – CTXH DUT</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/admin-header.jsp" />

  <div class="page-body">
    <div class="admin-wrap">
      <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

      <main class="adm-main">
        <div class="adm-header">
          <h2><i class="fa-solid fa-bars"></i> Bảng điều khiển</h2>
          <span style="font-size:13px;color:#475569">
            Xin chào, <strong><c:out value="${sessionScope.fullName}" /></strong>
          </span>
        </div>

        <!-- 4 the thong ke tong quan COUNT(*) -->
        <div class="stat-row">
          <div class="stat-box">
            <div class="stat-ico r"><i class="fa-solid fa-user-group"></i></div>
            <div>
              <div class="stat-num"><c:out value="${totalMembers}" /></div>
              <div class="stat-lbl">Tổng thành viên (<c:out value="${activeMembers}" /> hoạt động)</div>
            </div>
          </div>

          <div class="stat-box">
            <div class="stat-ico y"><i class="fa-solid fa-file-signature"></i></div>
            <div>
              <div class="stat-num"><c:out value="${pendingApplications}" /></div>
              <div class="stat-lbl">Hồ sơ chờ duyệt</div>
            </div>
          </div>

          <div class="stat-box">
            <div class="stat-ico b"><i class="fa-solid fa-heart"></i></div>
            <div>
              <div class="stat-num"><c:out value="${openActivities}" /></div>
              <div class="stat-lbl">Hoạt động đang mở</div>
            </div>
          </div>

          <div class="stat-box">
            <div class="stat-ico g"><i class="fa-solid fa-newspaper"></i></div>
            <div>
              <div class="stat-num"><c:out value="${totalPosts}" /></div>
              <div class="stat-lbl">Bài viết</div>
            </div>
          </div>
        </div>

        <!-- Truy cap nhanh -->
        <div style="background:#ffffff;border:1px solid #e2e8f0;border-radius:12px;padding:22px">
          <div style="font-size:15px;font-weight:700;margin-bottom:14px">Truy cập nhanh</div>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <a href="${pageContext.request.contextPath}/admin/members" class="btn-primary btn-sm" style="text-decoration:none">
              <i class="fa-solid fa-user-group"></i> Quản lý thành viên
            </a>
            <a href="${pageContext.request.contextPath}/admin/applications" class="btn-outline btn-sm" style="text-decoration:none">
              <i class="fa-solid fa-file-signature"></i> Duyệt hồ sơ ứng tuyển
              <c:if test="${pendingApplications > 0}">
                (<c:out value="${pendingApplications}" />)
              </c:if>
            </a>
            <a href="${pageContext.request.contextPath}/admin/activities" class="btn-outline btn-sm" style="text-decoration:none">
              <i class="fa-solid fa-heart"></i> Quản lý hoạt động
            </a>
            <a href="${pageContext.request.contextPath}/admin/posts" class="btn-outline btn-sm" style="text-decoration:none">
              <i class="fa-solid fa-newspaper"></i> Quản lý tin tức
            </a>
            <a href="${pageContext.request.contextPath}/profile" class="btn-outline btn-sm" style="text-decoration:none">
              <i class="fa-solid fa-id-card"></i> Hồ sơ cá nhân
            </a>
          </div>
        </div>
      </main>
    </div>
  </div>
</body>
</html>
