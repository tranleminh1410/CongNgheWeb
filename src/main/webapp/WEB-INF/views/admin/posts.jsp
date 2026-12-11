<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Quản lý tin tức – CTXH DUT</title>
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
          <h2><i class="fa-solid fa-newspaper"></i> Quản lý tin tức & bài viết</h2>
          <button type="button" class="btn-primary btn-sm" onclick="openCreatePostModal()">
            <i class="fa-solid fa-plus"></i> Viết bài mới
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
        <form method="get" action="${pageContext.request.contextPath}/admin/posts" class="filter-bar" style="margin-bottom:18px">
          <input type="text"
                 name="q"
                 placeholder="Tìm theo tiêu đề, tóm tắt, nội dung..."
                 value="<c:out value='${q}' />"
                 style="flex:2">

          <select name="category" aria-label="Lọc theo danh mục">
            <option value="">Tất cả danh mục</option>
            <c:forEach var="cat" items="${categories}">
              <option value="<c:out value='${cat}' />" ${selectedCategory == cat ? 'selected' : ''}>
                <c:out value="${cat}" />
              </option>
            </c:forEach>
          </select>

          <select name="status" aria-label="Lọc theo trạng thái">
            <option value="">Tất cả trạng thái</option>
            <option value="Published" ${selectedStatus == 'Published' ? 'selected' : ''}>Đã xuất bản (Published)</option>
            <option value="Draft" ${selectedStatus == 'Draft' ? 'selected' : ''}>Bản nháp (Draft)</option>
          </select>

          <button type="submit" class="btn-primary btn-sm">
            <i class="fa-solid fa-magnifying-glass"></i> Lọc
          </button>
          <a href="${pageContext.request.contextPath}/admin/posts" class="btn-outline btn-sm" style="text-decoration:none">
            Đặt lại
          </a>
        </form>

        <!-- Bang bai viet -->
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Tiêu đề bài viết</th>
                <th>Danh mục</th>
                <th>Tác giả / Ngày tạo</th>
                <th>Lượt xem</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty posts}">
                  <tr>
                    <td colspan="7" style="text-align:center;padding:36px;color:#64748b">
                      Chưa có bài viết nào phù hợp.
                    </td>
                  </tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="p" items="${posts}">
                    <tr>
                      <td>#<c:out value="${p.postId}" /></td>
                      <td style="max-width:300px">
                        <div style="font-weight:700;color:#0f172a">
                          <c:if test="${p.pinned}">
                            <span style="color:#e8213a;margin-right:4px" title="Đang ghim"><i class="fa-solid fa-thumbtack"></i></span>
                          </c:if>
                          <c:out value="${p.title}" />
                        </div>
                        <c:if test="${not empty p.tags}">
                          <div style="font-size:11px;color:#64748b;margin-top:2px">
                            Tags: <c:out value="${p.tags}" />
                          </div>
                        </c:if>
                      </td>
                      <td>
                        <span class="status-pill" style="background:#eef4fb;color:#0f4c81">
                          <c:out value="${p.category}" />
                        </span>
                      </td>
                      <td>
                        <div style="font-size:13px"><c:out value="${not empty p.authorName ? p.authorName : 'Admin'}" /></div>
                        <c:if test="${p.createdDate != null}">
                          <div style="font-size:11px;color:#64748b">
                            <fmt:formatNumber value="${p.createdDate.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${p.createdDate.monthValue}" minIntegerDigits="2" />/${p.createdDate.year}
                            <fmt:formatNumber value="${p.createdDate.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${p.createdDate.minute}" minIntegerDigits="2" />
                          </div>
                        </c:if>
                      </td>
                      <td><c:out value="${p.viewCount}" /></td>
                      <td>
                        <c:choose>
                          <c:when test="${p.status == 'Published'}">
                            <span class="status-pill status-active">Đã xuất bản</span>
                          </c:when>
                          <c:otherwise>
                            <span class="status-pill status-pending">Bản nháp</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td style="white-space:nowrap">
                        <div style="display:flex;gap:6px;flex-wrap:wrap">
                          <form method="post" action="${pageContext.request.contextPath}/admin/posts" style="display:inline;margin:0">
                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                            <input type="hidden" name="action" value="togglePin">
                            <input type="hidden" name="postId" value="${p.postId}">
                            <input type="hidden" name="pinned" value="${p.pinned ? '0' : '1'}">
                            <button type="submit" class="btn-edit-sm" title="${p.pinned ? 'Bỏ ghim' : 'Ghim lên đầu'}">
                              <i class="fa-solid fa-thumbtack"></i> ${p.pinned ? 'Bỏ ghim' : 'Ghim'}
                            </button>
                          </form>

                          <a href="${pageContext.request.contextPath}/admin/posts?editId=${p.postId}" class="btn-edit-sm">
                            <i class="fa-solid fa-pen"></i> Sửa
                          </a>

                          <form method="post"
                                action="${pageContext.request.contextPath}/admin/posts"
                                style="display:inline;margin:0"
                                data-confirm-title="Xóa bài viết"
                                data-confirm-message="Xác nhận xóa bài viết <c:out value='${p.title}' />?"
                                data-confirm-ok="Xóa bài viết"
                                data-confirm-type="danger">
                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="postId" value="${p.postId}">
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

  <!-- MODAL VIET BAI MOI -->
  <div class="modal-overlay" id="createPostModal">
    <div class="modal" style="max-width:660px;max-height:90vh;overflow-y:auto">
      <div class="modal-header">
        <span style="font-size:17px;font-weight:800">
          <i class="fa-solid fa-pen-nib" style="color:#e8213a"></i> Viết bài tin tức mới
        </span>
        <button type="button" class="modal-close" onclick="closeCreatePostModal()">✕</button>
      </div>
      <form method="post" action="${pageContext.request.contextPath}/admin/posts" enctype="multipart/form-data" onsubmit="return validatePostForm(this)">
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
        <input type="hidden" name="action" value="create">

        <div class="m-field">
          <label>Tiêu đề bài viết *</label>
          <input name="title" class="form-control" required maxlength="300" placeholder="Nhập tiêu đề bài viết...">
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Danh mục *</label>
            <input name="category" class="form-control" required maxlength="100" value="Tin hoạt động" placeholder="Tin hoạt động, Thông báo, Gương sáng...">
          </div>
          <div class="m-field">
            <label>Trạng thái</label>
            <select name="status" class="form-control">
              <option value="Published">Xuất bản ngay (Published)</option>
              <option value="Draft">Lưu bản nháp (Draft)</option>
            </select>
          </div>
        </div>

        <div class="m-grid-2">
          <div class="m-field">
            <label>Ảnh bìa (tùy chọn, tối đa 5MB)</label>
            <input id="createPostCoverInput"
                   name="coverImageFile"
                   type="file"
                   class="form-control"
                   accept="image/jpeg,image/png,image/webp,image/gif"
                   onchange="previewCoverImage(this, 'createPostCoverPreviewWrap', 'createPostCoverPreviewImg')">
            <div id="createPostCoverPreviewWrap" style="display:none;margin-top:10px">
              <img id="createPostCoverPreviewImg"
                   src=""
                   alt="Xem trước ảnh bìa"
                   style="width:100%;max-height:180px;object-fit:cover;border-radius:10px;border:1px solid #e2e8f0">
              <div style="margin-top:6px">
                <button type="button"
                        class="btn-outline btn-sm"
                        onclick="clearCoverPreview('createPostCoverInput', 'createPostCoverPreviewWrap', 'createPostCoverPreviewImg')">
                  <i class="fa-solid fa-xmark"></i> Bỏ chọn ảnh
                </button>
              </div>
            </div>
          </div>
          <div class="m-field">
            <label>Tags (cách nhau bởi dấu phẩy)</label>
            <input name="tags" class="form-control" maxlength="500" placeholder="thien-nguyen, dut, mua-he-xanh">
          </div>
        </div>

        <div class="m-field">
          <label>Tóm tắt ngắn</label>
          <input name="summary" class="form-control" maxlength="500" placeholder="Mô tả tóm tắt 1-2 câu hiển thị ngoài thẻ tin...">
        </div>

        <div class="m-field">
          <label>Nội dung bài viết *</label>
          <textarea name="content" class="form-control" rows="6" required placeholder="Nhập nội dung chi tiết bài viết..."></textarea>
        </div>

        <div class="m-field" style="display:flex;align-items:center;gap:8px">
          <input type="checkbox" id="createPinned" name="pinned" value="1" style="width:16px;height:16px">
          <label for="createPinned" style="margin:0;cursor:pointer">Ghim bài viết này lên đầu trang Tin tức</label>
        </div>

        <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px">
          <button type="button" class="btn-outline btn-sm" onclick="closeCreatePostModal()">Hủy</button>
          <button type="submit" class="btn-primary btn-sm"><i class="fa-solid fa-check"></i> Lưu bài viết</button>
        </div>
      </form>
    </div>
  </div>

  <!-- MODAL SUA BAI VIET -->
  <c:if test="${not empty editPost}">
    <div class="modal-overlay open" id="editPostModal">
      <div class="modal" style="max-width:660px;max-height:90vh;overflow-y:auto">
        <div class="modal-header">
          <span style="font-size:17px;font-weight:800">
            <i class="fa-solid fa-pen-to-square" style="color:#0f4c81"></i> Sửa bài viết #<c:out value="${editPost.postId}" />
          </span>
          <a href="${pageContext.request.contextPath}/admin/posts" class="modal-close" style="text-decoration:none">✕</a>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/admin/posts" enctype="multipart/form-data" onsubmit="return validatePostForm(this)">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
          <input type="hidden" name="action" value="update">
          <input type="hidden" name="postId" value="${editPost.postId}">

          <div class="m-field">
            <label>Tiêu đề bài viết *</label>
            <input name="title" class="form-control" required maxlength="300" value="<c:out value='${editPost.title}' />">
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Danh mục *</label>
              <input name="category" class="form-control" required maxlength="100" value="<c:out value='${editPost.category}' />">
            </div>
            <div class="m-field">
              <label>Trạng thái</label>
              <select name="status" class="form-control">
                <option value="Published" ${editPost.status == 'Published' ? 'selected' : ''}>Đã xuất bản (Published)</option>
                <option value="Draft" ${editPost.status == 'Draft' ? 'selected' : ''}>Bản nháp (Draft)</option>
              </select>
            </div>
          </div>

          <div class="m-grid-2">
            <div class="m-field">
              <label>Ảnh bìa (chọn file mới để thay thế, tối đa 5MB)</label>
              <input id="editPostCoverInput"
                     name="coverImageFile"
                     type="file"
                     class="form-control"
                     accept="image/jpeg,image/png,image/webp,image/gif"
                     onchange="previewCoverImage(this, 'editPostCoverPreviewWrap', 'editPostCoverPreviewImg', 'editPostRemoveCover')">
              <div id="editPostCoverPreviewWrap"
                   style="${not empty editPost.coverImageUrl ? '' : 'display:none;'}margin-top:10px">
                <img id="editPostCoverPreviewImg"
                     src="<c:out value='${editPost.coverImageUrl}' />"
                     data-original-src="<c:out value='${editPost.coverImageUrl}' />"
                     alt="Ảnh bìa bài viết"
                     style="width:100%;max-height:180px;object-fit:cover;border-radius:10px;border:1px solid #e2e8f0">
                <div style="margin-top:8px;display:flex;align-items:center;justify-content:space-between;gap:10px;flex-wrap:wrap">
                  <c:if test="${not empty editPost.coverImageUrl}">
                    <label style="margin:0;display:inline-flex;align-items:center;gap:6px;font-weight:500;cursor:pointer">
                      <input id="editPostRemoveCover" type="checkbox" name="removeCoverImage" value="1"> Xóa ảnh bìa hiện tại
                    </label>
                  </c:if>
                  <button type="button"
                          class="btn-outline btn-sm"
                          onclick="clearCoverPreview('editPostCoverInput', 'editPostCoverPreviewWrap', 'editPostCoverPreviewImg')">
                    <i class="fa-solid fa-rotate-left"></i> Bỏ file mới chọn
                  </button>
                </div>
              </div>
            </div>
            <div class="m-field">
              <label>Tags</label>
              <input name="tags" class="form-control" maxlength="500" value="<c:out value='${editPost.tags}' />">
            </div>
          </div>

          <div class="m-field">
            <label>Tóm tắt ngắn</label>
            <input name="summary" class="form-control" maxlength="500" value="<c:out value='${editPost.summary}' />">
          </div>

          <div class="m-field">
            <label>Nội dung bài viết *</label>
            <textarea name="content" class="form-control" rows="6" required><c:out value="${editPost.content}" /></textarea>
          </div>

          <div class="m-field" style="display:flex;align-items:center;gap:8px">
            <input type="checkbox" id="editPinned" name="pinned" value="1" ${editPost.pinned ? 'checked' : ''} style="width:16px;height:16px">
            <label for="editPinned" style="margin:0;cursor:pointer">Ghim bài viết này lên đầu trang Tin tức</label>
          </div>

          <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px">
            <a href="${pageContext.request.contextPath}/admin/posts" class="btn-outline btn-sm" style="text-decoration:none">Hủy</a>
            <button type="submit" class="btn-primary btn-sm"><i class="fa-solid fa-check"></i> Lưu thay đổi</button>
          </div>
        </form>
      </div>
    </div>
  </c:if>

  <script>
    function validatePostForm(form) {
      var fileInput = form.querySelector('input[name="coverImageFile"]');
      if (fileInput) {
        fileInput.setCustomValidity('');
        if (fileInput.files && fileInput.files[0] && fileInput.files[0].size > 5 * 1024 * 1024) {
          fileInput.setCustomValidity('Dung lượng ảnh không được vượt quá 5MB.');
          fileInput.addEventListener('change', function () { this.setCustomValidity(''); }, { once: true });
          fileInput.reportValidity();
          return false;
        }
      }
      return true;
    }
    function openCreatePostModal() {
      var el = document.getElementById('createPostModal');
      if (el) el.classList.add('open');
    }
    function closeCreatePostModal() {
      var el = document.getElementById('createPostModal');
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
