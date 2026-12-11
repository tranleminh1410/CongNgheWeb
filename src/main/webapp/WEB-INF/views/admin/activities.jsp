<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Quản lý chiến dịch – CTXH DUT</title>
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
          <h2><i class="fa-solid fa-heart"></i> Quản lý chiến dịch thiện nguyện</h2>
          <button type="button" class="btn-primary btn-sm" onclick="openCreateActivityModal()">
            <i class="fa-solid fa-plus"></i> Tạo chiến dịch mới
          </button>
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
        <form method="get" action="${pageContext.request.contextPath}/admin/activities" class="filter-bar" style="margin-bottom:18px">
          <input type="text"
                 name="q"
                 placeholder="Tìm theo tên chiến dịch, địa điểm..."
                 value="<c:out value='${q}' />"
                 style="flex:2">

          <select name="category" aria-label="Lọc theo danh mục">
            <option value="">Tất cả danh mục</option>
            <option value="Mùa hè xanh" ${selectedCategory == 'Mùa hè xanh' ? 'selected' : ''}>Mùa hè xanh</option>
            <option value="Hiến máu nhân đạo" ${selectedCategory == 'Hiến máu nhân đạo' ? 'selected' : ''}>Hiến máu nhân đạo</option>
            <option value="Tiếp sức mùa thi" ${selectedCategory == 'Tiếp sức mùa thi' ? 'selected' : ''}>Tiếp sức mùa thi</option>
            <option value="Tình nguyện cộng đồng" ${selectedCategory == 'Tình nguyện cộng đồng' ? 'selected' : ''}>Tình nguyện cộng đồng</option>
          </select>

          <select name="status" aria-label="Lọc theo trạng thái">
            <option value="">Tất cả trạng thái</option>
            <option value="Open" ${selectedStatus == 'Open' ? 'selected' : ''}>Đang mở (Open)</option>
            <option value="Closed" ${selectedStatus == 'Closed' ? 'selected' : ''}>Đã đóng (Closed)</option>
            <option value="Completed" ${selectedStatus == 'Completed' ? 'selected' : ''}>Đã hoàn thành (Completed)</option>
            <option value="Cancelled" ${selectedStatus == 'Cancelled' ? 'selected' : ''}>Đã hủy (Cancelled)</option>
          </select>

          <button type="submit" class="btn-primary btn-sm">
            <i class="fa-solid fa-magnifying-glass"></i> Lọc
          </button>
          <a href="${pageContext.request.contextPath}/admin/activities" class="btn-outline btn-sm" style="text-decoration:none">
            Đặt lại
          </a>
        </form>

        <!-- Bang danh sach hoat dong -->
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Tên chiến dịch</th>
                <th>Thời gian & Địa điểm</th>
                <th>Hạn đăng ký</th>
                <th>Số lượng ĐK</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty activities}">
                  <tr>
                    <td colspan="7" style="text-align:center;padding:36px;color:#64748b">
                      Chưa có chiến dịch nào phù hợp.
                    </td>
                  </tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="act" items="${activities}">
                    <tr>
                      <td>#<c:out value="${act.activityId}" /></td>
                      <td style="max-width:260px">
                        <div style="font-weight:700;color:#0f172a"><c:out value="${act.activityName}" /></div>
                        <div style="margin-top:4px;display:flex;gap:6px;align-items:center;flex-wrap:wrap">
                          <span class="status-pill" style="background:#eef4fb;color:#0f4c81;font-size:11px">
                            <c:out value="${act.category}" />
                          </span>
                          <c:if test="${not empty act.creatorName}">
                            <span style="font-size:11px;color:#64748b">
                              Tạo bởi: <c:out value="${act.creatorName}" />
                            </span>
                          </c:if>
                        </div>
                      </td>
                      <td>
                        <c:if test="${act.time != null}">
                          <div style="font-weight:600">
                            <fmt:formatNumber value="${act.time.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${act.time.monthValue}" minIntegerDigits="2" />/${act.time.year}
                            <fmt:formatNumber value="${act.time.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${act.time.minute}" minIntegerDigits="2" />
                          </div>
                        </c:if>
                        <div style="font-size:12px;color:#64748b">
                          <c:out value="${not empty act.location ? act.location : '—'}" />
                        </div>
                      </td>
                      <td style="white-space:nowrap;font-size:12px">
                        <c:choose>
                          <c:when test="${act.registrationDeadline != null}">
                            <fmt:formatNumber value="${act.registrationDeadline.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${act.registrationDeadline.monthValue}" minIntegerDigits="2" />/${act.registrationDeadline.year}
                            <fmt:formatNumber value="${act.registrationDeadline.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${act.registrationDeadline.minute}" minIntegerDigits="2" />
                          </c:when>
                          <c:otherwise>—</c:otherwise>
                        </c:choose>
                      </td>
                      <td style="white-space:nowrap">
                        <strong><c:out value="${act.registeredCount}" /></strong>
                        <c:if test="${act.maxParticipants != null}">
                          / <c:out value="${act.maxParticipants}" />
                        </c:if>
                      </td>
                      <td>
                        <c:choose>
                          <c:when test="${act.status == 'Open'}">
                            <span class="status-pill status-active">Đang mở</span>
                          </c:when>
                          <c:when test="${act.status == 'Completed'}">
                            <span class="status-pill status-pending">Hoàn thành</span>
                          </c:when>
                          <c:when test="${act.status == 'Closed'}">
                            <span class="status-pill status-inactive">Đã đóng</span>
                          </c:when>
                          <c:when test="${act.status == 'Cancelled'}">
                            <span class="status-pill status-inactive">Đã hủy</span>
                          </c:when>
                          <c:otherwise>
                            <span class="status-pill status-inactive"><c:out value="${act.status}" /></span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td style="white-space:nowrap">
                        <div style="display:flex;gap:6px;flex-wrap:wrap">
                          <a href="${pageContext.request.contextPath}/admin/activities?regActivityId=${act.activityId}"
                             class="btn-edit-sm" title="Danh sách đăng ký & Điểm danh">
                            <i class="fa-solid fa-clipboard-user"></i> ĐK (<c:out value="${act.registeredCount}" />)
                          </a>
                          <a href="${pageContext.request.contextPath}/admin/activities?editId=${act.activityId}"
                             class="btn-edit-sm">
                            <i class="fa-solid fa-pen"></i> Sửa
                          </a>
                          <form method="post"
                                action="${pageContext.request.contextPath}/admin/activities"
                                style="display:inline;margin:0"
                                data-confirm-title="Xóa hoạt động"
                                data-confirm-message="Xác nhận xóa hoạt động <c:out value='${act.activityName}' /> và toàn bộ lượt đăng ký liên quan?"
                                data-confirm-ok="Xóa hoạt động"
                                data-confirm-type="danger">
                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="activityId" value="${act.activityId}">
                            <button type="submit" class="btn-del-sm">
                              <i class="fa-solid fa-trash"></i> Xóa
                            </button>
                          </form>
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

  <!-- MODAL TAO HOAT DONG MOI -->
  <div class="modal-overlay" id="createActivityModal">
    <div class="modal" style="max-width:640px;max-height:90vh;overflow-y:auto">
      <div class="modal-header">
        <span style="font-size:17px;font-weight:800">
          <i class="fa-solid fa-calendar-plus" style="color:#e8213a"></i> Tạo hoạt động thiện nguyện mới
        </span>
        <button type="button" class="modal-close" onclick="closeCreateActivityModal()">✕</button>
      </div>
      <form method="post" action="${pageContext.request.contextPath}/admin/activities" enctype="multipart/form-data" onsubmit="return validateActivityForm(this)">
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
        <input type="hidden" name="action" value="create">

        <div class="m-grid-2">
          <div class="m-field">
            <label>Tên chiến dịch / hoạt động *</label>
            <input name="activityName" class="form-control" required maxlength="250" placeholder="Ví dụ: Chiến dịch Mùa Hè Xanh 2026">
          </div>
          <div class="m-field">
            <label>Danh mục chiến dịch</label>
            <select name="category" class="form-control">
              <option value="Tình nguyện cộng đồng">Tình nguyện cộng đồng</option>
              <option value="Mùa hè xanh">Mùa hè xanh</option>
              <option value="Hiến máu nhân đạo">Hiến máu nhân đạo</option>
              <option value="Tiếp sức mùa thi">Tiếp sức mùa thi</option>
            </select>
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Thời gian tổ chức *</label>
            <input name="time" type="datetime-local" class="form-control" required>
          </div>
          <div class="m-field">
            <label>Địa điểm</label>
            <input name="location" class="form-control" maxlength="200" placeholder="Địa điểm diễn ra...">
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Ngày mở đăng ký</label>
            <input name="registrationOpenDate" type="datetime-local" class="form-control">
          </div>
          <div class="m-field">
            <label>Hạn chót đăng ký</label>
            <input name="registrationDeadline" type="datetime-local" class="form-control">
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Số lượng tối đa (để trống = không giới hạn)</label>
            <input name="maxParticipants" type="number" min="1" class="form-control" placeholder="Ví dụ: 50">
          </div>
          <div class="m-field">
            <label>Trạng thái</label>
            <select name="status" class="form-control">
              <option value="Open">Đang mở đăng ký (Open)</option>
              <option value="Closed">Đã đóng đăng ký (Closed)</option>
              <option value="Completed">Đã hoàn thành (Completed)</option>
              <option value="Cancelled">Đã hủy (Cancelled)</option>
            </select>
          </div>
        </div>

        <div class="m-field">
          <label>Ảnh bìa hoạt động (tùy chọn, tối đa 5MB)</label>
          <input id="createActivityCoverInput"
                 name="coverImageFile"
                 type="file"
                 class="form-control"
                 accept="image/jpeg,image/png,image/webp,image/gif"
                 onchange="previewCoverImage(this, 'createActivityCoverPreviewWrap', 'createActivityCoverPreviewImg')">
          <div id="createActivityCoverPreviewWrap" style="display:none;margin-top:10px">
            <img id="createActivityCoverPreviewImg"
                 src=""
                 alt="Xem trước ảnh bìa"
                 style="width:100%;max-height:180px;object-fit:cover;border-radius:10px;border:1px solid #e2e8f0">
            <div style="margin-top:6px">
              <button type="button"
                      class="btn-outline btn-sm"
                      onclick="clearCoverPreview('createActivityCoverInput', 'createActivityCoverPreviewWrap', 'createActivityCoverPreviewImg')">
                <i class="fa-solid fa-xmark"></i> Bỏ chọn ảnh
              </button>
            </div>
          </div>
        </div>

        <div class="m-field">
          <label>Mô tả chi tiết</label>
          <textarea name="description" class="form-control" rows="4" maxlength="5000" placeholder="Nội dung chương trình, yêu cầu trang phục, nhiệm vụ..."></textarea>
        </div>

        <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px">
          <button type="button" class="btn-outline btn-sm" onclick="closeCreateActivityModal()">Hủy</button>
          <button type="submit" class="btn-primary btn-sm"><i class="fa-solid fa-check"></i> Tạo hoạt động</button>
        </div>
      </form>
    </div>
  </div>

  <!-- MODAL SUA HOAT DONG -->
  <c:if test="${not empty editActivity}">
    <div class="modal-overlay open" id="editActivityModal">
      <div class="modal" style="max-width:640px;max-height:90vh;overflow-y:auto">
        <div class="modal-header">
          <span style="font-size:17px;font-weight:800">
            <i class="fa-solid fa-pen-to-square" style="color:#0f4c81"></i> Sửa hoạt động #<c:out value="${editActivity.activityId}" />
          </span>
          <a href="${pageContext.request.contextPath}/admin/activities" class="modal-close" style="text-decoration:none">✕</a>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/admin/activities" enctype="multipart/form-data" onsubmit="return validateActivityForm(this)">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
          <input type="hidden" name="action" value="update">
          <input type="hidden" name="activityId" value="${editActivity.activityId}">

          <div class="m-grid-2">
            <div class="m-field">
              <label>Tên chiến dịch / hoạt động *</label>
              <input name="activityName" class="form-control" required maxlength="250" value="<c:out value='${editActivity.activityName}' />">
            </div>
            <div class="m-field">
              <label>Danh mục chiến dịch</label>
              <select name="category" class="form-control">
                <option value="Tình nguyện cộng đồng" ${editActivity.category == 'Tình nguyện cộng đồng' ? 'selected' : ''}>Tình nguyện cộng đồng</option>
                <option value="Mùa hè xanh" ${editActivity.category == 'Mùa hè xanh' ? 'selected' : ''}>Mùa hè xanh</option>
                <option value="Hiến máu nhân đạo" ${editActivity.category == 'Hiến máu nhân đạo' ? 'selected' : ''}>Hiến máu nhân đạo</option>
                <option value="Tiếp sức mùa thi" ${editActivity.category == 'Tiếp sức mùa thi' ? 'selected' : ''}>Tiếp sức mùa thi</option>
              </select>
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Thời gian tổ chức *</label>
              <input name="time" type="datetime-local" class="form-control" required value="${editActivity.timeForInput}">
            </div>
            <div class="m-field">
              <label>Địa điểm</label>
              <input name="location" class="form-control" maxlength="200" value="<c:out value='${editActivity.location}' />">
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Ngày mở đăng ký</label>
              <input name="registrationOpenDate" type="datetime-local" class="form-control" value="${editActivity.registrationOpenDateForInput}">
            </div>
            <div class="m-field">
              <label>Hạn chót đăng ký</label>
              <input name="registrationDeadline" type="datetime-local" class="form-control" value="${editActivity.registrationDeadlineForInput}">
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Số lượng tối đa</label>
              <input name="maxParticipants" type="number" min="1" class="form-control" value="${editActivity.maxParticipants}">
            </div>
            <div class="m-field">
              <label>Trạng thái</label>
              <select name="status" class="form-control">
                <option value="Open" ${editActivity.status == 'Open' ? 'selected' : ''}>Đang mở đăng ký (Open)</option>
                <option value="Closed" ${editActivity.status == 'Closed' ? 'selected' : ''}>Đã đóng đăng ký (Closed)</option>
                <option value="Completed" ${editActivity.status == 'Completed' ? 'selected' : ''}>Đã hoàn thành (Completed)</option>
                <option value="Cancelled" ${editActivity.status == 'Cancelled' ? 'selected' : ''}>Đã hủy (Cancelled)</option>
              </select>
            </div>
          </div>

          <div class="m-field">
            <label>Ảnh bìa hoạt động (chọn file mới để thay thế, tối đa 5MB)</label>
            <input id="editActivityCoverInput"
                   name="coverImageFile"
                   type="file"
                   class="form-control"
                   accept="image/jpeg,image/png,image/webp,image/gif"
                   onchange="previewCoverImage(this, 'editActivityCoverPreviewWrap', 'editActivityCoverPreviewImg', 'editActivityRemoveCover')">
            <div id="editActivityCoverPreviewWrap"
                 style="${not empty editActivity.coverImageUrl ? '' : 'display:none;'}margin-top:10px">
              <img id="editActivityCoverPreviewImg"
                   src="<c:out value='${editActivity.coverImageUrl}' />"
                   data-original-src="<c:out value='${editActivity.coverImageUrl}' />"
                   alt="Ảnh bìa hoạt động"
                   style="width:100%;max-height:180px;object-fit:cover;border-radius:10px;border:1px solid #e2e8f0">
              <div style="margin-top:8px;display:flex;align-items:center;justify-content:space-between;gap:10px;flex-wrap:wrap">
                <c:if test="${not empty editActivity.coverImageUrl}">
                  <label style="margin:0;display:inline-flex;align-items:center;gap:6px;font-weight:500;cursor:pointer">
                    <input id="editActivityRemoveCover" type="checkbox" name="removeCoverImage" value="1"> Xóa ảnh bìa hiện tại
                  </label>
                </c:if>
                <button type="button"
                        class="btn-outline btn-sm"
                        onclick="clearCoverPreview('editActivityCoverInput', 'editActivityCoverPreviewWrap', 'editActivityCoverPreviewImg')">
                  <i class="fa-solid fa-rotate-left"></i> Bỏ file mới chọn
                </button>
              </div>
            </div>
          </div>

          <div class="m-field">
            <label>Mô tả chi tiết</label>
            <textarea name="description" class="form-control" rows="4" maxlength="5000"><c:out value="${editActivity.description}" /></textarea>
          </div>

          <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px">
            <a href="${pageContext.request.contextPath}/admin/activities" class="btn-outline btn-sm" style="text-decoration:none">Hủy</a>
            <button type="submit" class="btn-primary btn-sm"><i class="fa-solid fa-check"></i> Lưu thay đổi</button>
          </div>
        </form>
      </div>
    </div>
  </c:if>

  <!-- MODAL DANH SACH DANG KY & DIEM DANH -->
  <c:if test="${not empty regActivity}">
    <div class="modal-overlay open" id="regActivityModal">
      <div class="modal" style="max-width:860px;max-height:90vh;overflow-y:auto">
        <div class="modal-header">
          <span style="font-size:17px;font-weight:800">
            <i class="fa-solid fa-clipboard-user" style="color:#0f4c81"></i>
            Danh sách đăng ký: <c:out value="${regActivity.activityName}" />
          </span>
          <a href="${pageContext.request.contextPath}/admin/activities" class="modal-close" style="text-decoration:none">✕</a>
        </div>

        <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;
                    margin:10px 0 14px;padding:12px 16px;
                    background:linear-gradient(135deg,#f0fdf4,#dcfce7);
                    border:1px solid #86efac;border-radius:12px">
          <div>
            <div style="font-size:13px;font-weight:700;color:#166534">
              <i class="fa-solid fa-chart-simple"></i> Thống kê điểm danh thực tế
            </div>
            <div style="font-size:13px;color:#15803d;margin-top:3px">
              <strong><c:out value="${activeRegCount}" /></strong> đã đăng ký &nbsp;·&nbsp;
              <strong><c:out value="${attendedCount}" /></strong> đã điểm danh &nbsp;·&nbsp;
              Tỷ lệ: <strong><c:out value="${attendanceRate}" />%</strong>
            </div>
          </div>

          <c:if test="${activeRegCount > 0}">
            <div style="display:flex;gap:8px;flex-wrap:wrap">
              <form method="post"
                    action="${pageContext.request.contextPath}/admin/activities"
                    style="display:inline;margin:0"
                    data-confirm-title="Điểm danh tất cả"
                    data-confirm-message="Xác nhận điểm danh có mặt cho toàn bộ <c:out value='${activeRegCount}' /> thành viên đã đăng ký?"
                    data-confirm-ok="Điểm danh tất cả"
                    data-confirm-type="success">
                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                <input type="hidden" name="action" value="attendAll">
                <input type="hidden" name="activityId" value="${regActivity.activityId}">
                <button type="submit" class="btn-approve">
                  <i class="fa-solid fa-check-double"></i> Điểm danh tất cả
                </button>
              </form>

              <form method="post"
                    action="${pageContext.request.contextPath}/admin/activities"
                    style="display:inline;margin:0"
                    data-confirm-title="Đặt lại điểm danh"
                    data-confirm-message="Đặt lại toàn bộ trạng thái điểm danh của hoạt động này về chưa điểm danh?"
                    data-confirm-ok="Đặt lại"
                    data-confirm-type="danger">
                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                <input type="hidden" name="action" value="resetAttendance">
                <input type="hidden" name="activityId" value="${regActivity.activityId}">
                <button type="submit" class="btn-del-sm">
                  <i class="fa-solid fa-rotate-left"></i> Đặt lại
                </button>
              </form>
            </div>
          </c:if>
        </div>

        <div class="table-wrap" style="margin-top:10px">
          <table>
            <thead>
              <tr>
                <th>MSSV</th>
                <th>Họ và tên</th>
                <th>Khoa / Lớp</th>
                <th>Liên hệ</th>
                <th>Trạng thái ĐK</th>
                <th>Điểm danh</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty registrations}">
                  <tr>
                    <td colspan="6" style="text-align:center;padding:28px;color:#64748b">
                      Chưa có thành viên nào đăng ký hoạt động này.
                    </td>
                  </tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="reg" items="${registrations}">
                    <tr>
                      <td><strong><c:out value="${not empty reg.studentCode ? reg.studentCode : '—'}" /></strong></td>
                      <td>
                        <div style="font-weight:700"><c:out value="${reg.fullName}" /></div>
                        <c:if test="${reg.registerDate != null}">
                          <div style="font-size:11px;color:#64748b">
                            ĐK:
                            <fmt:formatNumber value="${reg.registerDate.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${reg.registerDate.monthValue}" minIntegerDigits="2" />/${reg.registerDate.year}
                          </div>
                        </c:if>
                      </td>
                      <td>
                        <div><c:out value="${not empty reg.faculty ? reg.faculty : '—'}" /></div>
                        <c:if test="${not empty reg.className}">
                          <div style="font-size:12px;color:#64748b">Lớp: <c:out value="${reg.className}" /></div>
                        </c:if>
                      </td>
                      <td>
                        <div style="font-size:12px"><c:out value="${reg.contactEmail}" /></div>
                        <c:if test="${not empty reg.phone}">
                          <div style="font-size:12px;color:#64748b"><c:out value="${reg.phone}" /></div>
                        </c:if>
                      </td>
                      <td>
                        <c:choose>
                          <c:when test="${reg.status == 'Registered'}">
                            <span class="status-pill status-active">Đã đăng ký</span>
                          </c:when>
                          <c:when test="${reg.status == 'Cancelled'}">
                            <span class="status-pill status-inactive">Đã hủy</span>
                          </c:when>
                          <c:otherwise>
                            <span class="status-pill status-inactive"><c:out value="${reg.status}" /></span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td>
                        <c:if test="${reg.status == 'Registered'}">
                          <form method="post" action="${pageContext.request.contextPath}/admin/activities" style="display:inline;margin:0">
                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                            <input type="hidden" name="action" value="toggleAttendance">
                            <input type="hidden" name="registrationId" value="${reg.registrationId}">
                            <input type="hidden" name="activityId" value="${regActivity.activityId}">
                            <input type="hidden" name="attended" value="${reg.attended ? '0' : '1'}">
                            <c:choose>
                              <c:when test="${reg.attended}">
                                <button type="submit" class="btn-approve" title="Bấm để hủy điểm danh">
                                  <i class="fa-solid fa-check-double"></i> Có mặt
                                </button>
                                <c:if test="${reg.attendedAt != null}">
                                  <div style="font-size:11px;color:#15803d;margin-top:4px">
                                    <fmt:formatNumber value="${reg.attendedAt.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${reg.attendedAt.monthValue}" minIntegerDigits="2" />/${reg.attendedAt.year}
                                    <fmt:formatNumber value="${reg.attendedAt.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${reg.attendedAt.minute}" minIntegerDigits="2" />
                                  </div>
                                </c:if>
                              </c:when>
                              <c:otherwise>
                                <button type="submit" class="btn-edit-sm" title="Bấm để xác nhận có mặt">
                                  <i class="fa-regular fa-square"></i> Điểm danh
                                </button>
                              </c:otherwise>
                            </c:choose>
                          </form>
                        </c:if>
                      </td>
                    </tr>
                  </c:forEach>
                </c:otherwise>
              </c:choose>
            </tbody>
          </table>
        </div>

        <div style="display:flex;justify-content:flex-end;margin-top:16px">
          <a href="${pageContext.request.contextPath}/admin/activities" class="btn-outline btn-sm" style="text-decoration:none">Đóng</a>
        </div>
      </div>
    </div>
  </c:if>

  <script>
    function validateActivityForm(form) {
      var openInput = form.querySelector('input[name="registrationOpenDate"]');
      var deadlineInput = form.querySelector('input[name="registrationDeadline"]');
      var fileInput = form.querySelector('input[name="coverImageFile"]');
      if (deadlineInput) deadlineInput.setCustomValidity('');
      if (fileInput) fileInput.setCustomValidity('');

      if (openInput && deadlineInput && openInput.value && deadlineInput.value && deadlineInput.value < openInput.value) {
        deadlineInput.setCustomValidity('Hạn chót đăng ký phải sau ngày mở đăng ký.');
        deadlineInput.addEventListener('input', function () { this.setCustomValidity(''); }, { once: true });
        deadlineInput.reportValidity();
        return false;
      }
      if (fileInput && fileInput.files && fileInput.files[0] && fileInput.files[0].size > 5 * 1024 * 1024) {
        fileInput.setCustomValidity('Dung lượng ảnh không được vượt quá 5MB.');
        fileInput.addEventListener('change', function () { this.setCustomValidity(''); }, { once: true });
        fileInput.reportValidity();
        return false;
      }
      return true;
    }
    function openCreateActivityModal() {
      var el = document.getElementById('createActivityModal');
      if (el) el.classList.add('open');
    }
    function closeCreateActivityModal() {
      var el = document.getElementById('createActivityModal');
      if (el) el.classList.remove('open');
    }
    function previewCoverImage(input, wrapId, imgId, removeCbId) {
      var wrap = document.getElementById(wrapId);
      var img = document.getElementById(imgId);
      if (!wrap || !img) return;
      if (input.files && input.files[0]) {
        if (img.dataset.objectUrl) {
          URL.revokeObjectURL(img.dataset.objectUrl);
        }
        var url = URL.createObjectURL(input.files[0]);
        img.dataset.objectUrl = url;
        img.src = url;
        wrap.style.display = 'block';
        if (removeCbId) {
          var cb = document.getElementById(removeCbId);
          if (cb) cb.checked = false;
        }
      }
    }
    function clearCoverPreview(inputId, wrapId, imgId) {
      var input = document.getElementById(inputId);
      var wrap = document.getElementById(wrapId);
      var img = document.getElementById(imgId);
      if (input) input.value = '';
      if (img) {
        if (img.dataset.objectUrl) {
          URL.revokeObjectURL(img.dataset.objectUrl);
          delete img.dataset.objectUrl;
        }
        var orig = img.getAttribute('data-original-src') || '';
        img.src = orig;
        if (wrap) wrap.style.display = orig ? 'block' : 'none';
      } else if (wrap) {
        wrap.style.display = 'none';
      }
    }
  </script>
</body>
</html>
