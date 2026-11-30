<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Hồ sơ cá nhân – CTXH DUT</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/header.jsp" />

  <div class="page-body">
    <div class="page-hero">
      <div class="container">
        <div class="breadcrumb">
          <a href="${pageContext.request.contextPath}/">Trang chủ</a> › <span>Hồ sơ</span>
        </div>
        <h1>Hồ sơ <span>của tôi</span></h1>
        <p>Quản lý thông tin cá nhân và bảo mật tài khoản</p>
      </div>
    </div>

    <div class="section">
      <div class="container">
        <div class="profile-layout">

          <!-- Cot trai: Thong tin tom tat -->
          <div>
            <div class="profile-card" style="margin-bottom:16px">
              <div class="profile-cover"></div>
              <div class="profile-avatar-wrap">
                <div class="profile-avatar">
                  <span>
                    <c:out value="${fn:toUpperCase(fn:substring(sessionScope.fullName, 0, 1))}" />
                  </span>
                </div>
              </div>
              <div class="profile-info">
                <div class="profile-name"><c:out value="${sessionScope.fullName}" /></div>
                <div class="profile-sub">
                  <c:choose>
                    <c:when test="${not empty memberProfile.position}">
                      <c:out value="${memberProfile.position}" />
                    </c:when>
                    <c:otherwise>
                      <c:out value="${sessionScope.role}" /> CTXH DUT
                    </c:otherwise>
                  </c:choose>
                </div>
                <div style="margin-top:10px">
                  <c:choose>
                    <c:when test="${empty memberProfile or memberProfile.status == 'Active'}">
                      <span class="status-pill status-active">Đang hoạt động</span>
                    </c:when>
                    <c:otherwise>
                      <span class="status-pill status-inactive">Ngừng hoạt động</span>
                    </c:otherwise>
                  </c:choose>
                </div>

                <div class="info-list" style="margin-top:16px">
                  <c:if test="${not empty memberProfile.studentCode}">
                    <div class="info-row">
                      <span class="lbl"><i class="fa-solid fa-id-card"></i></span>
                      <span class="val"><c:out value="${memberProfile.studentCode}" /></span>
                    </div>
                  </c:if>
                  <div class="info-row">
                    <span class="lbl"><i class="fa-solid fa-envelope"></i></span>
                    <span class="val"><c:out value="${accountUser.email}" /></span>
                  </div>
                  <div class="info-row">
                    <span class="lbl"><i class="fa-solid fa-phone"></i></span>
                    <span class="val"><c:out value="${not empty accountUser.phone ? accountUser.phone : 'Chưa cập nhật'}" /></span>
                  </div>
                  <c:if test="${not empty memberProfile}">
                    <div class="info-row">
                      <span class="lbl"><i class="fa-solid fa-school"></i></span>
                      <span class="val"><c:out value="${not empty memberProfile.className ? memberProfile.className : '—'}" /></span>
                    </div>
                    <div class="info-row">
                      <span class="lbl"><i class="fa-solid fa-cake-candles"></i></span>
                      <span class="val">
                        <c:choose>
                          <c:when test="${memberProfile.birthDate != null}">
                            <fmt:formatNumber value="${memberProfile.birthDate.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${memberProfile.birthDate.monthValue}" minIntegerDigits="2" />/${memberProfile.birthDate.year}
                          </c:when>
                          <c:otherwise>—</c:otherwise>
                        </c:choose>
                      </span>
                    </div>
                    <div class="info-row">
                      <span class="lbl"><i class="fa-solid fa-building-columns"></i></span>
                      <span class="val"><c:out value="${not empty memberProfile.faculty ? memberProfile.faculty : '—'}" /></span>
                    </div>
                    <div class="info-row">
                      <span class="lbl"><i class="fa-solid fa-sitemap"></i></span>
                      <span class="val"><c:out value="${not empty memberProfile.department ? memberProfile.department : 'Chưa phân ban'}" /></span>
                    </div>
                  </c:if>
                </div>
              </div>
            </div>

            <div style="display:flex;flex-direction:column;gap:10px">
              <a href="${pageContext.request.contextPath}/profile?tab=edit" class="btn-outline" style="padding:10px;text-decoration:none;justify-content:center">
                <i class="fa-solid fa-pen-to-square"></i> Chỉnh sửa hồ sơ
              </a>
              <a href="${pageContext.request.contextPath}/profile?tab=password" class="btn-outline" style="padding:10px;text-decoration:none;justify-content:center">
                <i class="fa-solid fa-lock"></i> Đổi mật khẩu
              </a>
              <form method="post"
                    action="${pageContext.request.contextPath}/logout"
                    style="margin:0"
                    data-confirm-title="Đăng xuất tài khoản"
                    data-confirm-message="Bạn có chắc chắn muốn đăng xuất khỏi hệ thống CTXH DUT?"
                    data-confirm-ok="Đăng xuất"
                    data-confirm-type="logout">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <button type="submit" class="btn-danger" style="padding:10px;width:100%;font-size:14px;border-radius:8px;cursor:pointer">
                  <i class="fa-solid fa-right-from-bracket"></i> Đăng xuất
                </button>
              </form>
            </div>
          </div>

          <!-- Cot phai: 2 tab Chinh sua & Doi mat khau -->
          <div>
            <div class="profile-tab-bar">
              <a href="${pageContext.request.contextPath}/profile?tab=edit"
                 class="profile-tab-link ${activeTab == 'edit' ? 'active' : ''}">
                <i class="fa-solid fa-user-pen"></i> Chỉnh sửa hồ sơ
              </a>
              <a href="${pageContext.request.contextPath}/profile?tab=password"
                 class="profile-tab-link ${activeTab == 'password' ? 'active' : ''}">
                <i class="fa-solid fa-key"></i> Đổi mật khẩu
              </a>
            </div>

            <c:if test="${not empty success}">
              <div class="flash-box flash-success">
                <i class="fa-solid fa-circle-check"></i>
                <span><c:out value="${success}" /></span>
              </div>
            </c:if>

            <c:if test="${not empty error}">
              <div class="flash-box flash-error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <span><c:out value="${error}" /></span>
              </div>
            </c:if>

            <c:choose>
              <c:when test="${activeTab == 'password'}">
                <div class="profile-panel-card">
                  <h2 style="font-size:19px;font-weight:800;margin:0 0 6px;color:#0f172a">Đổi mật khẩu</h2>
                  <p style="font-size:13px;color:#64748b;margin:0 0 20px">
                    Nhập mật khẩu cũ để xác nhận trước khi đặt mật khẩu mới.
                  </p>

                  <form method="post" action="${pageContext.request.contextPath}/profile">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                    <input type="hidden" name="action" value="changePassword">

                    <div class="p-field">
                      <label for="oldPassword">Mật khẩu hiện tại *</label>
                      <input id="oldPassword" name="oldPassword" type="password" class="form-control" required placeholder="Nhập mật khẩu hiện tại">
                    </div>

                    <div class="p-field">
                      <label for="newPassword">Mật khẩu mới *</label>
                      <input id="newPassword" name="newPassword" type="password" class="form-control" required minlength="6"
                             placeholder="Ít nhất 6 ký tự" oninput="updateProfilePwdStrength(this.value)">
                      <div class="pwd-bars" id="profilePwdBars">
                        <div class="pwd-bar"></div>
                        <div class="pwd-bar"></div>
                        <div class="pwd-bar"></div>
                        <div class="pwd-bar"></div>
                      </div>
                    </div>

                    <div class="p-field">
                      <label for="confirmPassword">Xác nhận mật khẩu mới *</label>
                      <input id="confirmPassword" name="confirmPassword" type="password" class="form-control" required minlength="6"
                             placeholder="Nhập lại mật khẩu mới">
                    </div>

                    <button type="submit" class="btn-primary">
                      <i class="fa-solid fa-key"></i> Cập nhật mật khẩu
                    </button>
                  </form>
                </div>
              </c:when>

              <c:otherwise>
                <div class="profile-panel-card">
                  <h2 style="font-size:19px;font-weight:800;margin:0 0 6px;color:#0f172a">Cập nhật thông tin cá nhân</h2>
                  <p style="font-size:13px;color:#64748b;margin:0 0 20px">
                    Để bảo mật, vui lòng nhập mật khẩu hiện tại để xác nhận khi lưu thay đổi.
                  </p>

                  <form method="post" action="${pageContext.request.contextPath}/profile">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                    <input type="hidden" name="action" value="updateProfile">

                    <c:if test="${not empty memberProfile}">
                      <div class="p-grid-2">
                        <div class="p-field">
                          <label for="fullName">Họ và tên *</label>
                          <input id="fullName" name="fullName" class="form-control" required maxlength="100"
                                 value="<c:out value='${memberProfile.fullName}' />">
                        </div>
                        <div class="p-field">
                          <label>MSSV (không thể tự sửa)</label>
                          <input class="form-control" disabled value="<c:out value='${memberProfile.studentCode}' />" style="background:#f1f5f9">
                        </div>
                      </div>

                      <div class="p-grid-2">
                        <div class="p-field">
                          <label for="className">Lớp</label>
                          <input id="className" name="className" class="form-control" maxlength="100"
                                 value="<c:out value='${memberProfile.className}' />">
                        </div>
                        <div class="p-field">
                          <label for="birthDate">Ngày sinh</label>
                          <input id="birthDate" name="birthDate" type="date" class="form-control"
                                 value="<c:out value='${memberProfile.birthDate}' />">
                        </div>
                      </div>

                      <div class="p-grid-2">
                        <div class="p-field">
                          <label for="faculty">Khoa</label>
                          <c:set var="selectedFacultyOption" value="${memberProfile.faculty}" scope="request" />
                          <select id="faculty" name="faculty" class="form-control">
                            <jsp:include page="/WEB-INF/views/layout/faculty-options.jsp" />
                          </select>
                        </div>
                        <div class="p-field">
                          <label for="contactEmail">Email liên hệ</label>
                          <input id="contactEmail" name="contactEmail" type="email" class="form-control" maxlength="200"
                                 value="<c:out value='${memberProfile.contactEmail}' />">
                        </div>
                      </div>
                    </c:if>

                    <div class="p-grid-2">
                      <div class="p-field">
                        <label>Email đăng nhập</label>
                        <input class="form-control" disabled value="<c:out value='${accountUser.email}' />" style="background:#f1f5f9">
                      </div>
                      <div class="p-field">
                        <label for="phone">Số điện thoại</label>
                        <input id="phone" name="phone" class="form-control" maxlength="15"
                               value="<c:out value='${accountUser.phone}' />" placeholder="Nhập số điện thoại">
                      </div>
                    </div>

                    <div class="p-field" style="margin-top:8px;padding-top:14px;border-top:1px solid #f1f5f9">
                      <label for="currentPassword">Xác nhận mật khẩu hiện tại *</label>
                      <input id="currentPassword" name="currentPassword" type="password" class="form-control" required
                             placeholder="Nhập mật khẩu hiện tại để lưu thay đổi">
                    </div>

                    <button type="submit" class="btn-primary">
                      <i class="fa-solid fa-floppy-disk"></i> Lưu thay đổi
                    </button>
                  </form>
                </div>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
  </div>

  <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

  <script>
    function updateProfilePwdStrength(val) {
      var bars = document.querySelectorAll('#profilePwdBars .pwd-bar');
      var score = 0;
      if (val.length >= 6) score++;
      if (val.length >= 8) score++;
      if (/[A-Z]/.test(val) && /[0-9]/.test(val)) score++;
      if (/[^A-Za-z0-9]/.test(val)) score++;
      var colors = ['#e5e7eb', '#ef4444', '#f59e0b', '#3b82f6', '#16a34a'];
      bars.forEach(function (bar, i) {
        bar.style.background = i < score ? colors[score] : '#e5e7eb';
      });
    }
  </script>
</body>
</html>
