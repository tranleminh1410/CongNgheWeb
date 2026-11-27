<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Quản lý thành viên – CTXH DUT</title>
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
          <h2><i class="fa-solid fa-user-group"></i> Quản lý thành viên</h2>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            <a href="${pageContext.request.contextPath}/admin/applications"
               class="btn-outline btn-sm"
               style="text-decoration:none;position:relative">
              <i class="fa-solid fa-file-signature"></i> Hồ sơ
              <c:if test="${pendingCount > 0}">
                <span style="position:absolute;top:-7px;right:-7px;min-width:18px;height:18px;padding:0 4px;border-radius:999px;background:#ef4444;color:#fff;font-size:11px;font-weight:800;line-height:18px;text-align:center">
                  <c:out value="${pendingCount}" />
                </span>
              </c:if>
            </a>
            <button type="button" class="btn-primary btn-sm" onclick="openCreateModal()">
              <i class="fa-solid fa-plus"></i> Thêm thành viên
            </button>
          </div>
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

        <!-- Thanh tim kiem & loc -->
        <form method="get" action="${pageContext.request.contextPath}/admin/members" class="filter-bar" style="margin-bottom:18px">
          <input type="text"
                 name="q"
                 placeholder="Tìm theo tên, MSSV, email..."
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

          <select name="status" aria-label="Lọc theo trạng thái">
            <option value="">Tất cả trạng thái</option>
            <option value="Active" ${selectedStatus == 'Active' ? 'selected' : ''}>Hoạt động</option>
            <option value="Inactive" ${selectedStatus == 'Inactive' ? 'selected' : ''}>Ngừng hoạt động</option>
          </select>

          <button type="submit" class="btn-primary btn-sm">
            <i class="fa-solid fa-magnifying-glass"></i> Lọc
          </button>
          <a href="${pageContext.request.contextPath}/admin/members" class="btn-outline btn-sm" style="text-decoration:none">
            Đặt lại
          </a>
        </form>

        <!-- Bang thanh vien -->
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Thành viên</th>
                <th>Lớp / Khoa</th>
                <th>Chức vụ / Ban</th>
                <th>Liên hệ</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty members}">
                  <tr>
                    <td colspan="7" style="text-align:center;padding:36px;color:#64748b">
                      Không tìm thấy thành viên nào phù hợp.
                    </td>
                  </tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="m" items="${members}">
                    <tr>
                      <td>#<c:out value="${m.memberId}" /></td>
                      <td>
                        <div style="font-weight:700;color:#0f172a"><c:out value="${m.fullName}" /></div>
                        <div style="font-size:12px;color:#64748b">
                          MSSV: <strong><c:out value="${not empty m.studentCode ? m.studentCode : '—'}" /></strong>
                        </div>
                      </td>
                      <td>
                        <div><c:out value="${not empty m.faculty ? m.faculty : '—'}" /></div>
                        <c:if test="${not empty m.className}">
                          <div style="font-size:12px;color:#64748b">Lớp: <c:out value="${m.className}" /></div>
                        </c:if>
                      </td>
                      <td>
                        <div style="font-weight:600"><c:out value="${not empty m.position ? m.position : 'Thành viên'}" /></div>
                        <c:if test="${not empty m.department}">
                          <div style="font-size:12px;color:#64748b"><c:out value="${m.department}" /></div>
                        </c:if>
                      </td>
                      <td>
                        <div style="font-size:13px"><c:out value="${m.email}" /></div>
                        <c:if test="${not empty m.phone}">
                          <div style="font-size:12px;color:#64748b"><c:out value="${m.phone}" /></div>
                        </c:if>
                      </td>
                      <td>
                        <c:choose>
                          <c:when test="${m.status == 'Active'}">
                            <span class="status-pill status-active">Hoạt động</span>
                          </c:when>
                          <c:otherwise>
                            <span class="status-pill status-inactive">Ngừng hoạt động</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td style="white-space:nowrap">
                        <div style="display:flex;gap:6px;flex-wrap:wrap">
                          <a href="${pageContext.request.contextPath}/admin/members?editId=${m.memberId}" class="btn-edit-sm">
                            <i class="fa-solid fa-pen"></i> Sửa
                          </a>

                          <c:if test="${m.status == 'Active'}">
                            <form method="post"
                                  action="${pageContext.request.contextPath}/admin/members"
                                  style="display:inline;margin:0"
                                  data-confirm-title="Vô hiệu hóa thành viên"
                                  data-confirm-message="Xác nhận vô hiệu hóa thành viên <c:out value='${m.fullName}' />? Tài khoản sẽ ngừng hoạt động (xóa mềm)."
                                  data-confirm-ok="Vô hiệu hóa"
                                  data-confirm-type="danger">
                              <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                              <input type="hidden" name="action" value="softDelete">
                              <input type="hidden" name="memberId" value="${m.memberId}">
                              <button type="submit" class="btn-del-sm">
                                <i class="fa-solid fa-user-slash"></i> Vô hiệu hóa
                              </button>
                            </form>
                          </c:if>
                        </div>
                      </td>
                    </tr>
                  </c:forEach>
                </c:otherwise>
              </c:choose>
            </tbody>
          </table>
        </div>
      </main>
    </div>
  </div>

  <!-- MODAL THEM THANH VIEN -->
  <div class="modal-overlay" id="createMemberModal">
    <div class="modal" style="max-width:600px">
      <div class="modal-header">
        <span style="font-size:17px;font-weight:800"><i class="fa-solid fa-user-plus" style="color:#e8213a"></i> Thêm thành viên mới</span>
        <button type="button" class="modal-close" onclick="closeCreateModal()">✕</button>
      </div>
      <form method="post" action="${pageContext.request.contextPath}/admin/members">
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
        <input type="hidden" name="action" value="create">

        <div class="m-grid-2">
          <div class="m-field">
            <label>Họ và tên *</label>
            <input name="fullName" class="form-control" required maxlength="100" placeholder="Nhập họ và tên">
          </div>
          <div class="m-field">
            <label>MSSV</label>
            <input name="studentCode" class="form-control" maxlength="30" placeholder="Ví dụ: 102240206">
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Email đăng nhập *</label>
            <input name="email" type="email" class="form-control" required maxlength="100" placeholder="email@gmail.com">
          </div>
          <div class="m-field">
            <label>Số điện thoại</label>
            <input name="phone" class="form-control" maxlength="15" placeholder="09xxxxxxxx">
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Ngày sinh</label>
            <input name="birthDate" type="date" class="form-control">
          </div>
          <div class="m-field">
            <label>Mật khẩu (để trống = ddMMyyyy)</label>
            <input name="password" type="password" class="form-control" minlength="6" placeholder="Ít nhất 6 ký tự">
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Lớp</label>
            <input name="className" class="form-control" maxlength="100" placeholder="Ví dụ: 22T_DT1">
          </div>
          <div class="m-field">
            <label>Khoa</label>
            <c:set var="selectedFacultyOption" value="" scope="request" />
            <select name="faculty" class="form-control">
              <jsp:include page="/WEB-INF/views/layout/faculty-options.jsp" />
            </select>
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Chức vụ</label>
            <input name="position" class="form-control" maxlength="100" value="Thành viên">
          </div>
          <div class="m-field">
            <label>Ban chuyên môn</label>
            <input name="department" class="form-control" maxlength="100" placeholder="Ban Truyền thông, Ban Phong trào...">
          </div>
        </div>

        <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px">
          <button type="button" class="btn-outline btn-sm" onclick="closeCreateModal()">Hủy</button>
          <button type="submit" class="btn-primary btn-sm"><i class="fa-solid fa-check"></i> Lưu thành viên</button>
        </div>
      </form>
    </div>
  </div>

  <!-- MODAL SUA THANH VIEN (tu dong mo khi co editMember) -->
  <c:if test="${not empty editMember}">
    <div class="modal-overlay open" id="editMemberModal">
      <div class="modal" style="max-width:600px">
        <div class="modal-header">
          <span style="font-size:17px;font-weight:800">
            <i class="fa-solid fa-user-pen" style="color:#0f4c81"></i> Sửa thành viên #<c:out value="${editMember.memberId}" />
          </span>
          <a href="${pageContext.request.contextPath}/admin/members" class="modal-close" style="text-decoration:none">✕</a>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/admin/members">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
          <input type="hidden" name="action" value="update">
          <input type="hidden" name="memberId" value="${editMember.memberId}">

          <div class="m-grid-2">
            <div class="m-field">
              <label>Họ và tên *</label>
              <input name="fullName" class="form-control" required maxlength="100" value="<c:out value='${editMember.fullName}' />">
            </div>
            <div class="m-field">
              <label>MSSV</label>
              <input name="studentCode" class="form-control" maxlength="30" value="<c:out value='${editMember.studentCode}' />">
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Email liên hệ</label>
              <input name="contactEmail" type="email" class="form-control" maxlength="200" value="<c:out value='${editMember.contactEmail}' />">
            </div>
            <div class="m-field">
              <label>Số điện thoại</label>
              <input name="phone" class="form-control" maxlength="15" value="<c:out value='${editMember.phone}' />">
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Lớp</label>
              <input name="className" class="form-control" maxlength="100" value="<c:out value='${editMember.className}' />">
            </div>
            <div class="m-field">
              <label>Ngày sinh</label>
              <input name="birthDate" type="date" class="form-control" value="<c:out value='${editMember.birthDate}' />">
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Khoa</label>
              <c:set var="selectedFacultyOption" value="${editMember.faculty}" scope="request" />
              <select name="faculty" class="form-control">
                <jsp:include page="/WEB-INF/views/layout/faculty-options.jsp" />
              </select>
            </div>
            <div class="m-field">
              <label>Trạng thái</label>
              <select name="status" class="form-control">
                <option value="Active" ${editMember.status == 'Active' ? 'selected' : ''}>Hoạt động (Active)</option>
                <option value="Inactive" ${editMember.status == 'Inactive' ? 'selected' : ''}>Ngừng hoạt động (Inactive)</option>
              </select>
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Chức vụ</label>
              <input name="position" class="form-control" maxlength="100" value="<c:out value='${editMember.position}' />">
            </div>
            <div class="m-field">
              <label>Ban chuyên môn</label>
              <input name="department" class="form-control" maxlength="100" value="<c:out value='${editMember.department}' />">
            </div>
          </div>

          <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px">
            <a href="${pageContext.request.contextPath}/admin/members" class="btn-outline btn-sm" style="text-decoration:none">Hủy</a>
            <button type="submit" class="btn-primary btn-sm"><i class="fa-solid fa-floppy-disk"></i> Lưu thay đổi</button>
          </div>
        </form>
      </div>
    </div>
  </c:if>

  <script>
    function openCreateModal() {
      document.getElementById('createMemberModal').classList.add('open');
    }
    function closeCreateModal() {
      document.getElementById('createMemberModal').classList.remove('open');
    }

    (function () {
      var createOverlay = document.getElementById('createMemberModal');
      if (createOverlay) {
        createOverlay.addEventListener('click', function (e) {
          if (e.target === createOverlay) {
            closeCreateModal();
          }
        });
      }

      var editOverlay = document.getElementById('editMemberModal');
      if (editOverlay) {
        editOverlay.addEventListener('click', function (e) {
          if (e.target === editOverlay) {
            window.location.href = '${pageContext.request.contextPath}/admin/members';
          }
        });
      }

      document.addEventListener('keydown', function (e) {
        if (e.key !== 'Escape') return;
        var confirmModal = document.getElementById('appConfirmModal');
        if (confirmModal && confirmModal.classList.contains('open')) return;
        if (createOverlay && createOverlay.classList.contains('open')) {
          closeCreateModal();
        } else if (editOverlay && editOverlay.classList.contains('open')) {
          window.location.href = '${pageContext.request.contextPath}/admin/members';
        }
      });
    })();
  </script>
</body>
</html>
