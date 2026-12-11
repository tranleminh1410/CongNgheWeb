<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Tình nguyện viên – CTXH DUT</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/members.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/header.jsp" />

  <div class="page-body">
    <div class="page-hero">
      <div class="container">
        <div class="breadcrumb">
          <a href="${pageContext.request.contextPath}/">Trang chủ</a> › <span>Tình nguyện viên</span>
        </div>
        <h1>Tình nguyện viên <span>CTXH DUT</span></h1>
        <p>Đội ngũ tình nguyện viên nhiệt huyết của Đội Công tác Xã hội Đại học Bách Khoa Đà Nẵng</p>
      </div>
    </div>

    <div class="section">
      <div class="container">
        <form method="get" action="${pageContext.request.contextPath}/members" class="filter-bar" style="margin-bottom:28px">
          <input type="text"
                 name="q"
                 placeholder="Tìm theo họ tên, MSSV..."
                 value="<c:out value='${q}' />"
                 style="flex:2">

          <select name="faculty" aria-label="Lọc theo khoa">
            <option value="">Tất cả khoa</option>
            <c:forEach var="fac" items="${faculties}">
              <option value="<c:out value='${fac}' />" ${selectedFaculty == fac ? 'selected' : ''}>
                <c:out value="${fac}" />
              </option>
            </c:forEach>
          </select>

          <button type="submit" class="btn-primary btn-sm">
            <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
          </button>
          <a href="${pageContext.request.contextPath}/members" class="btn-outline btn-sm" style="text-decoration:none">
            Đặt lại
          </a>
        </form>

        <c:choose>
          <c:when test="${empty members}">
            <div style="text-align:center;padding:60px 20px;background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;color:#64748b">
              <i class="fa-solid fa-users-slash" style="font-size:32px;color:#cbd5e1;margin-bottom:12px;display:block"></i>
              <p style="font-size:15px;margin-bottom:16px">Chưa có tình nguyện viên nào phù hợp với bộ lọc hiện tại.</p>
              <a href="${pageContext.request.contextPath}/apply" class="btn-primary btn-sm" style="text-decoration:none">
                <i class="fa-solid fa-heart-circle-plus"></i> Đăng ký Tình nguyện viên
              </a>
            </div>
          </c:when>
          <c:otherwise>
            <div class="grid grid-4">
              <c:forEach var="m" items="${members}">
                <div style="background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;padding:24px 20px;text-align:center;box-shadow:0 4px 16px rgba(15,76,129,0.06)">
                  <div style="width:68px;height:68px;border-radius:50%;margin:0 auto 14px;background:linear-gradient(135deg,#e8213a,#c01830);color:#ffffff;font-size:24px;font-weight:800;display:grid;place-items:center">
                    <c:out value="${fn:toUpperCase(fn:substring(m.fullName, 0, 1))}" />
                  </div>
                  <div style="font-size:16px;font-weight:800;color:#0f172a;margin-bottom:4px">
                    <c:out value="${m.fullName}" />
                  </div>
                  <div style="font-size:13px;font-weight:700;color:#e8213a;margin-bottom:8px">
                    <c:out value="${not empty m.position ? m.position : 'Thành viên'}" />
                  </div>
                  <c:if test="${not empty m.department}">
                    <div style="display:inline-block;padding:3px 10px;border-radius:999px;background:#eef4fb;color:#0f4c81;font-size:12px;font-weight:600;margin-bottom:10px">
                      <c:out value="${m.department}" />
                    </div>
                  </c:if>
                  <div style="font-size:12px;color:#64748b;line-height:1.6">
                    <c:if test="${not empty m.faculty}">
                      <div><i class="fa-solid fa-building-columns" style="width:14px"></i> <c:out value="${m.faculty}" /></div>
                    </c:if>
                    <c:if test="${not empty m.className}">
                      <div><i class="fa-solid fa-school" style="width:14px"></i> Lớp <c:out value="${m.className}" /></div>
                    </c:if>
                  </div>
                </div>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>

  <jsp:include page="/WEB-INF/views/layout/footer.jsp" />
</body>
</html>
