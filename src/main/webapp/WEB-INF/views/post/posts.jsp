<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Tin tức – CTXH DUT</title>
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
          <a href="${pageContext.request.contextPath}/">Trang chủ</a> › <span>Tin tức</span>
        </div>
        <h1>Bản tin <span>CTXH DUT</span></h1>
        <p>Cập nhật tin tức, câu chuyện thiện nguyện và thông báo mới nhất từ Đội Công tác Xã hội DUT</p>
      </div>
    </div>

    <div class="section">
      <div class="container">
        <!-- Thanh tim kiem & loc -->
        <form method="get" action="${pageContext.request.contextPath}/posts" class="filter-bar" style="margin-bottom:28px">
          <input type="text"
                 name="q"
                 placeholder="Tìm theo tiêu đề, tóm tắt, thẻ tag..."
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

          <button type="submit" class="btn-primary btn-sm">
            <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
          </button>
          <a href="${pageContext.request.contextPath}/posts" class="btn-outline btn-sm" style="text-decoration:none">
            Đặt lại
          </a>
        </form>

        <c:choose>
          <c:when test="${empty posts}">
            <div style="text-align:center;padding:60px 20px;background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;color:#64748b">
              <i class="fa-regular fa-newspaper" style="font-size:36px;color:#cbd5e1;margin-bottom:12px;display:block"></i>
              <p style="font-size:15px">Chưa có bài viết nào phù hợp với bộ lọc hiện tại.</p>
            </div>
          </c:when>
          <c:otherwise>
            <div class="grid grid-3" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(320px,1fr));gap:22px">
              <c:forEach var="p" items="${posts}">
                <article style="background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;overflow:hidden;display:flex;flex-direction:column;box-shadow:0 4px 16px rgba(15,76,129,0.06)">
                  <!-- Anh bia -->
                  <div style="height:190px;position:relative;background:linear-gradient(135deg,#0f4c81,#1e293b);overflow:hidden">
                    <c:choose>
                      <c:when test="${not empty p.coverImageUrl}">
                        <img src="<c:out value='${p.coverImageUrl}' />"
                             alt="<c:out value='${p.title}' />"
                             style="width:100%;height:100%;object-fit:cover">
                      </c:when>
                      <c:otherwise>
                        <div style="width:100%;height:100%;display:grid;place-items:center;color:rgba(255,255,255,0.8);font-size:40px">
                          <i class="fa-regular fa-newspaper"></i>
                        </div>
                      </c:otherwise>
                    </c:choose>

                    <div style="position:absolute;top:12px;left:12px;display:flex;gap:6px">
                      <span class="status-pill" style="background:#ffffff;color:#0f4c81">
                        <c:out value="${p.category}" />
                      </span>
                      <c:if test="${p.pinned}">
                        <span class="status-pill" style="background:#e8213a;color:#ffffff">
                          <i class="fa-solid fa-thumbtack"></i> Ghim
                        </span>
                      </c:if>
                    </div>
                  </div>

                  <!-- Noi dung -->
                  <div style="padding:20px;flex:1;display:flex;flex-direction:column">
                    <div style="font-size:12px;color:#64748b;display:flex;gap:12px;margin-bottom:8px">
                      <c:if test="${p.createdDate != null}">
                        <span>
                          <i class="fa-regular fa-calendar"></i>
                          <fmt:formatNumber value="${p.createdDate.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${p.createdDate.monthValue}" minIntegerDigits="2" />/${p.createdDate.year}
                        </span>
                      </c:if>
                      <span><i class="fa-regular fa-eye"></i> <c:out value="${p.viewCount}" /> lượt xem</span>
                      <span><i class="fa-regular fa-clock"></i> <c:out value="${p.readTime}" /> phút đọc</span>
                    </div>

                    <h3 style="font-size:17px;font-weight:800;color:#0f172a;margin-bottom:10px;line-height:1.4">
                      <a href="${pageContext.request.contextPath}/posts?id=${p.postId}"
                         style="color:inherit;text-decoration:none">
                        <c:out value="${p.title}" />
                      </a>
                    </h3>

                    <p style="font-size:13px;color:#475569;line-height:1.6;margin-bottom:16px">
                      <c:choose>
                        <c:when test="${not empty p.summary}">
                          <c:out value="${p.summary}" />
                        </c:when>
                        <c:otherwise>
                          Bấm để đọc toàn bộ nội dung bài viết...
                        </c:otherwise>
                      </c:choose>
                    </p>

                    <div style="margin-top:auto;padding-top:12px;border-top:1px solid #f1f5f9;display:flex;justify-content:space-between;align-items:center">
                      <span style="font-size:12px;color:#64748b">
                        <i class="fa-regular fa-user"></i>
                        <c:out value="${not empty p.authorName ? p.authorName : 'Ban Truyền thông'}" />
                      </span>
                      <a href="${pageContext.request.contextPath}/posts?id=${p.postId}"
                         class="btn-outline btn-sm" style="text-decoration:none">
                        Đọc bài <i class="fa-solid fa-arrow-right"></i>
                      </a>
                    </div>
                  </div>
                </article>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>

  <!-- MODAL DOC CHI TIET BAI VIET -->
  <c:if test="${not empty detailPost}">
    <div class="modal-overlay open" id="detailPostModal">
      <div class="modal" style="max-width:740px;max-height:90vh;overflow-y:auto">
        <div class="modal-header">
          <div>
            <span class="status-pill" style="background:#eef4fb;color:#0f4c81;margin-bottom:6px">
              <c:out value="${detailPost.category}" />
            </span>
            <h3 style="font-size:20px;font-weight:800;color:#0f172a;margin:4px 0 0">
              <c:out value="${detailPost.title}" />
            </h3>
          </div>
          <a href="${pageContext.request.contextPath}/posts" class="modal-close" style="text-decoration:none">✕</a>
        </div>

        <div style="font-size:12px;color:#64748b;display:flex;gap:16px;margin-bottom:16px;padding-bottom:12px;border-bottom:1px solid #e2e8f0">
          <span>
            <i class="fa-regular fa-user"></i>
            <c:out value="${not empty detailPost.authorName ? detailPost.authorName : 'Ban Truyền thông'}" />
          </span>
          <c:if test="${detailPost.createdDate != null}">
            <span>
              <i class="fa-regular fa-calendar"></i>
              <fmt:formatNumber value="${detailPost.createdDate.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${detailPost.createdDate.monthValue}" minIntegerDigits="2" />/${detailPost.createdDate.year}
            </span>
          </c:if>
          <span><i class="fa-regular fa-eye"></i> <c:out value="${detailPost.viewCount}" /> lượt xem</span>
          <span><i class="fa-regular fa-clock"></i> <c:out value="${detailPost.readTime}" /> phút đọc</span>
        </div>

        <c:if test="${not empty detailPost.coverImageUrl}">
          <div style="max-height:300px;border-radius:12px;overflow:hidden;margin-bottom:18px">
            <img src="<c:out value='${detailPost.coverImageUrl}' />"
                 alt="<c:out value='${detailPost.title}' />"
                 style="width:100%;height:100%;object-fit:cover">
          </div>
        </c:if>

        <c:if test="${not empty detailPost.summary}">
          <div style="font-size:14px;font-weight:600;color:#1e293b;background:#f8fafc;border-left:4px solid #e8213a;padding:12px 16px;border-radius:8px;margin-bottom:16px">
            <c:out value="${detailPost.summary}" />
          </div>
        </c:if>

        <div style="font-size:15px;color:#1e293b;line-height:1.8;white-space:pre-line;margin-bottom:20px">
          <c:out value="${detailPost.content}" />
        </div>

        <c:if test="${not empty detailPost.tags}">
          <div style="font-size:12px;color:#64748b;margin-bottom:16px">
            <i class="fa-solid fa-tags" style="color:#e8213a"></i> Tags: <strong><c:out value="${detailPost.tags}" /></strong>
          </div>
        </c:if>

        <div style="display:flex;justify-content:flex-end;border-top:1px solid #e2e8f0;padding-top:14px">
          <a href="${pageContext.request.contextPath}/posts" class="btn-outline btn-sm" style="text-decoration:none">
            Đóng bài viết
          </a>
        </div>
      </div>
    </div>
  </c:if>

  <jsp:include page="/WEB-INF/views/layout/footer.jsp" />
</body>
</html>
