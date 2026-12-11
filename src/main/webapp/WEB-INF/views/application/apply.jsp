<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Đăng ký Tình nguyện viên - CTXH DUT</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/header.jsp" />

  <main class="apply-page">
    <div class="apply-card">
      <div class="auth-brand">
        <img src="${pageContext.request.contextPath}/assets/img/dut-logo.png" alt="Logo DUT">
        <div class="auth-brand-text">CTXH<span>DUT</span></div>
      </div>

      <c:choose>
        <c:when test="${submittedSuccess}">
          <div style="text-align:center;padding:12px 0">
            <div style="width:68px;height:68px;border-radius:50%;background:#f0fdf4;color:#16a34a;display:grid;place-items:center;font-size:30px;margin:0 auto 16px">
              <i class="fa-solid fa-circle-check"></i>
            </div>
            <h1 style="font-size:23px;font-weight:800;color:#111827;margin:0 0 10px">
              Nộp hồ sơ thành công!
            </h1>
            <p style="font-size:14px;color:#475569;line-height:1.65;margin:0 0 20px">
              Cảm ơn <strong><c:out value="${submittedApp.fullName}" /></strong>
              (MSSV: <strong><c:out value="${submittedApp.studentCode}" /></strong>) đã đăng ký gia nhập
              <strong>Đội Công tác Xã hội DUT</strong>.<br>
              Hồ sơ của bạn đang ở trạng thái <strong>Chờ duyệt</strong>. Khi được Ban Chủ Nhiệm duyệt,
              bạn có thể đăng nhập bằng Email hoặc MSSV với mật khẩu mặc định là ngày sinh (<code>ddMMyyyy</code>).
            </p>
            <div style="display:flex;gap:12px;justify-content:center;flex-wrap:wrap">
              <a href="${pageContext.request.contextPath}/" class="login" style="text-decoration:none;padding:11px 22px">
                <i class="fa-solid fa-house"></i> Về trang chủ
              </a>
              <a href="${pageContext.request.contextPath}/login" class="signup" style="text-decoration:none;padding:11px 22px">
                <i class="fa-solid fa-right-to-bracket"></i> Đến trang đăng nhập
              </a>
            </div>
          </div>
        </c:when>

        <c:otherwise>
          <h1 style="font-size:23px;font-weight:800;margin:0 0 6px;color:#111827">Đăng ký Tình nguyện viên</h1>
          <p style="color:#6b7280;font-size:13px;margin:0 0 22px;line-height:1.55">
            Hồ sơ sẽ được gửi đến Ban Quản Lý. Khi được duyệt, tài khoản sẽ được cấp để đăng nhập bằng Email hoặc MSSV và đăng ký tham gia các chiến dịch thiện nguyện.
          </p>

          <c:if test="${not empty error}">
            <div class="am-alert-error">
              <i class="fa-solid fa-circle-exclamation"></i>
              <span><c:out value="${error}" /></span>
            </div>
          </c:if>

          <form method="post" action="${pageContext.request.contextPath}/apply">
            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">

            <div class="am-grid-2">
              <div class="am-group">
                <label class="am-label" for="studentCode">MSSV *</label>
                <input id="studentCode" name="studentCode" class="am-input" type="text" required maxlength="30"
                       placeholder="Nhập mã số sinh viên" value="<c:out value='${studentCode}' />">
              </div>
              <div class="am-group">
                <label class="am-label" for="fullName">Họ và tên *</label>
                <input id="fullName" name="fullName" class="am-input" type="text" required maxlength="100"
                       placeholder="Nhập họ và tên" value="<c:out value='${fullName}' />">
              </div>
            </div>

            <div class="am-grid-2">
              <div class="am-group">
                <label class="am-label" for="className">Lớp</label>
                <input id="className" name="className" class="am-input" type="text" maxlength="100"
                       placeholder="Ví dụ: 22T_DT1" value="<c:out value='${className}' />">
              </div>
              <div class="am-group">
                <label class="am-label" for="birthDate">Ngày sinh *</label>
                <input id="birthDate" name="birthDate" class="am-input" type="date" required
                       value="<c:out value='${birthDate}' />">
              </div>
            </div>

            <div class="am-group">
              <label class="am-label" for="faculty">Khoa *</label>
              <c:set var="selectedFacultyOption" value="${faculty}" scope="request" />
              <select id="faculty" name="faculty" class="am-input" required>
                <jsp:include page="/WEB-INF/views/layout/faculty-options.jsp" />
              </select>
            </div>

            <div class="am-grid-2">
              <div class="am-group">
                <label class="am-label" for="contactEmail">Email liên hệ *</label>
                <input id="contactEmail" name="contactEmail" class="am-input" type="email" required maxlength="200"
                       placeholder="Nhập email" value="<c:out value='${contactEmail}' />">
              </div>
              <div class="am-group">
                <label class="am-label" for="phone">Số điện thoại</label>
                <input id="phone" name="phone" class="am-input" type="text" maxlength="15"
                       placeholder="Nhập số điện thoại" value="<c:out value='${phone}' />">
              </div>
            </div>

            <div class="am-group">
              <label class="am-label" for="note">Ghi chú</label>
              <textarea id="note" name="note" class="am-input" rows="3" maxlength="1000"
                        placeholder="Giới thiệu ngắn về bản thân hoặc lý do muốn tham gia CLB..."
                        style="resize:vertical;min-height:78px"><c:out value="${note}" /></textarea>
            </div>

            <button type="submit" class="am-btn-primary" style="margin-top:4px">
              <i class="fa-solid fa-paper-plane"></i> Gửi hồ sơ chờ duyệt
            </button>
          </form>

          <div class="am-switch">
            Đã có tài khoản?
            <a href="${pageContext.request.contextPath}/login" class="am-link">Đăng nhập</a>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </main>
</body>
</html>
