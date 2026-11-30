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
                      ${sessionScope.role == 'Admin' ? 'Quản trị viên CTXH DUT' : 'Thành viên CTXH DUT'}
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
              <c:if test="${not empty memberProfile}">
                <a href="${pageContext.request.contextPath}/profile?tab=history"
                   class="profile-tab-link ${activeTab == 'history' ? 'active' : ''}">
                  <i class="fa-solid fa-clock-rotate-left"></i> Lịch sử tình nguyện
                </a>
              </c:if>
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
              <c:when test="${activeTab == 'history' and not empty memberProfile}">
                <div class="profile-panel-card">
                  <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:18px">
                    <div>
                      <h2 style="font-size:19px;font-weight:800;margin:0 0 4px;color:#0f172a">Hồ sơ đóng góp &amp; Lịch sử tình nguyện</h2>
                      <p style="font-size:13px;color:#64748b;margin:0">
                        Theo dõi các chiến dịch thiện nguyện bạn đã đăng ký và được xác nhận tham gia.
                      </p>
                    </div>
                    <div style="display:flex;gap:8px;flex-wrap:wrap">
                      <span class="status-pill" style="background:#eef4fb;color:#0f4c81">
                        Đã đăng ký: <c:out value="${activeRegisteredCount}" />
                      </span>
                      <span class="status-pill status-active">
                        Đã tham gia: <c:out value="${attendedCount}" />
                      </span>
                    </div>
                  </div>

                  <c:choose>
                    <c:when test="${empty volunteerHistory}">
                      <div style="text-align:center;padding:36px 20px;color:#64748b;border:1px dashed #cbd5e1;border-radius:12px">
                        <i class="fa-regular fa-calendar-check" style="font-size:30px;color:#cbd5e1;margin-bottom:10px;display:block"></i>
                        <p style="font-size:14px;margin:0 0 14px">Bạn chưa đăng ký tham gia chiến dịch thiện nguyện nào.</p>
                        <a href="${pageContext.request.contextPath}/activities" class="btn-primary btn-sm" style="text-decoration:none">
                          <i class="fa-solid fa-heart"></i> Khám phá hoạt động
                        </a>
                      </div>
                    </c:when>
                    <c:otherwise>
                      <div class="table-wrap">
                        <table>
                          <thead>
                            <tr>
                              <th>Chiến dịch / Hoạt động</th>
                              <th>Thời gian</th>
                              <th>Địa điểm</th>
                              <th>Trạng thái ĐK</th>
                              <th>Điểm danh</th>
                            </tr>
                          </thead>
                          <tbody>
                            <c:forEach var="reg" items="${volunteerHistory}">
                              <tr>
                                <td style="font-weight:700">
                                  <a href="${pageContext.request.contextPath}/activities?id=${reg.activityId}"
                                     style="color:#0f172a;text-decoration:none">
                                    <c:out value="${reg.activityName}" />
                                  </a>
                                </td>
                                <td style="white-space:nowrap;font-size:13px">
                                  <c:if test="${reg.activityTime != null}">
                                    <fmt:formatNumber value="${reg.activityTime.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${reg.activityTime.monthValue}" minIntegerDigits="2" />/${reg.activityTime.year}
                                    <fmt:formatNumber value="${reg.activityTime.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${reg.activityTime.minute}" minIntegerDigits="2" />
                                  </c:if>
                                </td>
                                <td style="font-size:13px;color:#475569">
                                  <c:out value="${not empty reg.activityLocation ? reg.activityLocation : '—'}" />
                                </td>
                                <td>
                                  <c:choose>
                                    <c:when test="${reg.status == 'Registered'}">
                                      <span class="status-pill status-active">Đã đăng ký</span>
                                    </c:when>
                                    <c:otherwise>
                                      <span class="status-pill status-inactive">Đã hủy</span>
                                    </c:otherwise>
                                  </c:choose>
                                </td>
                                <td>
                                  <c:choose>
                                    <c:when test="${reg.attended}">
                                      <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap">
                                        <span class="status-pill status-active">
                                          <i class="fa-solid fa-check-double"></i> Đã tham gia
                                        </span>
                                        <button type="button"
                                                class="btn-edit-sm"
                                                data-activity-name="<c:out value='${reg.activityName}' />"
                                                data-activity-time="<c:if test='${reg.activityTime != null}'><fmt:formatNumber value='${reg.activityTime.dayOfMonth}' minIntegerDigits='2' />/<fmt:formatNumber value='${reg.activityTime.monthValue}' minIntegerDigits='2' />/${reg.activityTime.year} <fmt:formatNumber value='${reg.activityTime.hour}' minIntegerDigits='2' />:<fmt:formatNumber value='${reg.activityTime.minute}' minIntegerDigits='2' /></c:if>"
                                                data-activity-location="<c:out value='${not empty reg.activityLocation ? reg.activityLocation : "Đà Nẵng"}' />"
                                                data-attended-at="<c:if test='${reg.attendedAt != null}'><fmt:formatNumber value='${reg.attendedAt.dayOfMonth}' minIntegerDigits='2' />/<fmt:formatNumber value='${reg.attendedAt.monthValue}' minIntegerDigits='2' />/${reg.attendedAt.year} <fmt:formatNumber value='${reg.attendedAt.hour}' minIntegerDigits='2' />:<fmt:formatNumber value='${reg.attendedAt.minute}' minIntegerDigits='2' /></c:if>"
                                                onclick="openCertificateModal(this)">
                                          <i class="fa-solid fa-award"></i> Chứng nhận
                                        </button>
                                      </div>
                                    </c:when>
                                    <c:when test="${reg.status == 'Registered'}">
                                      <span class="status-pill status-pending">Chưa điểm danh</span>
                                    </c:when>
                                    <c:otherwise>—</c:otherwise>
                                  </c:choose>
                                </td>
                              </tr>
                            </c:forEach>
                          </tbody>
                        </table>
                      </div>
                    </c:otherwise>
                  </c:choose>
                </div>
              </c:when>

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

  <!-- MODAL GIAY CHUNG NHAN THAM GIA HOAT DONG THIEN NGUYEN -->
  <c:if test="${not empty memberProfile}">
    <div class="modal-overlay" id="certificateModal">
      <div class="modal cert-modal-box" style="max-width:760px;max-height:92vh;overflow-y:auto">
        <div class="modal-header cert-no-print">
          <span style="font-size:17px;font-weight:800;color:#0f172a">
            <i class="fa-solid fa-award" style="color:#e8213a"></i> Giấy chứng nhận tham gia
          </span>
          <button type="button" class="modal-close" onclick="closeCertificateModal()">✕</button>
        </div>

        <div class="cert-sheet">
          <div class="cert-border">
            <div class="cert-header-org">
              <div class="cert-motto">
                <div style="font-weight:800">TRƯỜNG ĐẠI HỌC BÁCH KHOA – ĐẠI HỌC ĐÀ NẴNG</div>
                <div>ĐỘI CÔNG TÁC XÃ HỘI DUT</div>
              </div>
              <div class="cert-motto">
                <div style="font-weight:800">CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</div>
                <div>Độc lập - Tự do - Hạnh phúc</div>
              </div>
            </div>

            <div class="cert-title">GIẤY CHỨNG NHẬN</div>
            <div class="cert-subtitle">CHỨNG NHẬN THAM GIA HOẠT ĐỘNG THIỆN NGUYỆN</div>

            <div class="cert-body">
              <p class="cert-intro">Ban Chủ nhiệm Đội Công tác Xã hội DUT trân trọng chứng nhận tình nguyện viên:</p>
              <div class="cert-name"><c:out value="${memberProfile.fullName}" /></div>
              <div class="cert-volunteer-meta">
                MSSV: <strong><c:out value="${not empty memberProfile.studentCode ? memberProfile.studentCode : '—'}" /></strong>
                &nbsp;·&nbsp;
                Khoa: <strong><c:out value="${not empty memberProfile.faculty ? memberProfile.faculty : 'ĐH Bách Khoa Đà Nẵng'}" /></strong>
              </div>

              <p class="cert-intro" style="margin-top:16px">Đã tích cực tham gia và hoàn thành chiến dịch thiện nguyện:</p>
              <div class="cert-activity-name" id="certActivityName">—</div>

              <div class="cert-meta-grid">
                <div>
                  <span>Thời gian tổ chức:</span>
                  <strong id="certActivityTime">—</strong>
                </div>
                <div>
                  <span>Địa điểm:</span>
                  <strong id="certActivityLocation">—</strong>
                </div>
              </div>
            </div>

            <div class="cert-footer">
              <div class="cert-stamp">
                <div style="font-size:12px;color:#64748b">Xác nhận điểm danh lúc</div>
                <strong id="certAttendedAt" style="font-size:13px;color:#0f4c81">—</strong>
              </div>
              <div class="cert-sign">
                <div style="font-size:12px;color:#64748b;font-style:italic">Đà Nẵng, năm 2026</div>
                <div style="font-weight:800;color:#0f172a;margin-top:4px">TM. BAN CHỦ NHIỆM ĐỘI CTXH DUT</div>
                <div class="cert-sign-badge">
                  <i class="fa-solid fa-certificate"></i> ĐÃ XÁC NHẬN THAM GIA
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="cert-actions cert-no-print">
          <button type="button" class="btn-outline btn-sm" onclick="closeCertificateModal()">Đóng</button>
          <button type="button" class="btn-primary btn-sm" onclick="window.print()">
            <i class="fa-solid fa-print"></i> In / Lưu PDF
          </button>
        </div>
      </div>
    </div>
  </c:if>

  <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

  <script>
    function openCertificateModal(btn) {
      var modal = document.getElementById('certificateModal');
      if (!modal || !btn) return;
      document.getElementById('certActivityName').textContent = btn.dataset.activityName || '—';
      document.getElementById('certActivityTime').textContent = btn.dataset.activityTime || 'Đang cập nhật';
      document.getElementById('certActivityLocation').textContent = btn.dataset.activityLocation || 'Đà Nẵng';
      document.getElementById('certAttendedAt').textContent = btn.dataset.attendedAt || 'Đã xác nhận';
      modal.classList.add('open');
    }
    function closeCertificateModal() {
      var modal = document.getElementById('certificateModal');
      if (modal) modal.classList.remove('open');
    }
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
