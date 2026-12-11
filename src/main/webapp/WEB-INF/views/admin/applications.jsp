<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Duyệt hồ sơ ứng tuyển – CTXH DUT</title>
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
          <div>
            <h2>
              <i class="fa-solid fa-file-signature"></i> Hồ sơ ứng tuyển tình nguyện viên
              <c:if test="${pendingCount > 0}">
                <span style="display:inline-block;margin-left:8px;padding:2px 9px;border-radius:999px;background:#e8213a;color:#fff;font-size:12px;vertical-align:middle">
                  <c:out value="${pendingCount}" /> chờ duyệt
                </span>
              </c:if>
            </h2>
            <p style="font-size:13px;color:#64748b;margin-top:6px">
              Duyệt hồ sơ sẽ tự động tạo tài khoản <strong>Member</strong> (đăng nhập bằng Email hoặc MSSV) với mật khẩu mặc định là ngày sinh dạng <code>ddMMyyyy</code>.
            </p>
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

        <div class="filter-tabs">
          <a href="${pageContext.request.contextPath}/admin/applications?status=Pending"
             class="filter-tab ${currentStatus == 'Pending' ? 'active' : ''}">
            Chờ duyệt
          </a>
          <a href="${pageContext.request.contextPath}/admin/applications?status=Approved"
             class="filter-tab ${currentStatus == 'Approved' ? 'active' : ''}">
            Đã duyệt
          </a>
          <a href="${pageContext.request.contextPath}/admin/applications?status=Rejected"
             class="filter-tab ${currentStatus == 'Rejected' ? 'active' : ''}">
            Từ chối
          </a>
          <a href="${pageContext.request.contextPath}/admin/applications?status=All"
             class="filter-tab ${currentStatus == 'All' ? 'active' : ''}">
            Tất cả
          </a>
        </div>

        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>MSSV</th>
                <th>Ứng viên</th>
                <th>Khoa / Lớp</th>
                <th>Ngày sinh</th>
                <th>Liên hệ</th>
                <th>Ghi chú</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty applications}">
                  <tr>
                    <td colspan="9" style="text-align:center;padding:36px;color:#64748b">
                      <i class="fa-regular fa-folder-open" style="font-size:24px;margin-bottom:8px;display:block"></i>
                      Không có hồ sơ nào trong mục này.
                    </td>
                  </tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="app" items="${applications}">
                    <tr>
                      <td>#<c:out value="${app.memberApplicationId}" /></td>
                      <td><strong><c:out value="${app.studentCode}" /></strong></td>
                      <td>
                        <div style="font-weight:700;color:#0f172a"><c:out value="${app.fullName}" /></div>
                        <c:if test="${app.submittedAt != null}">
                          <div style="font-size:11px;color:#64748b;margin-top:2px">
                            Nộp:
                            <fmt:formatNumber value="${app.submittedAt.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${app.submittedAt.monthValue}" minIntegerDigits="2" />/${app.submittedAt.year}
                            <fmt:formatNumber value="${app.submittedAt.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${app.submittedAt.minute}" minIntegerDigits="2" />
                          </div>
                        </c:if>
                      </td>
                      <td>
                        <div><c:out value="${app.faculty}" /></div>
                        <c:if test="${not empty app.className}">
                          <div style="font-size:12px;color:#64748b">Lớp: <c:out value="${app.className}" /></div>
                        </c:if>
                      </td>
                      <td style="white-space:nowrap">
                        <c:if test="${app.birthDate != null}">
                          <fmt:formatNumber value="${app.birthDate.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${app.birthDate.monthValue}" minIntegerDigits="2" />/${app.birthDate.year}
                        </c:if>
                      </td>
                      <td>
                        <div style="font-size:13px"><c:out value="${app.contactEmail}" /></div>
                        <c:if test="${not empty app.phone}">
                          <div style="font-size:12px;color:#64748b"><c:out value="${app.phone}" /></div>
                        </c:if>
                      </td>
                      <td style="max-width:200px;font-size:12px;color:#475569">
                        <c:out value="${not empty app.note ? app.note : '—'}" />
                      </td>
                      <td>
                        <c:choose>
                          <c:when test="${app.status == 'Pending'}">
                            <span class="status-pill status-pending">Chờ duyệt</span>
                          </c:when>
                          <c:when test="${app.status == 'Approved'}">
                            <span class="status-pill status-approved">Đã duyệt</span>
                          </c:when>
                          <c:otherwise>
                            <span class="status-pill status-rejected">Từ chối</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td style="white-space:nowrap">
                        <c:choose>
                          <c:when test="${app.status == 'Pending'}">
                            <div style="display:flex;gap:6px;flex-wrap:wrap">
                              <form method="post"
                                    action="${pageContext.request.contextPath}/admin/applications"
                                    style="display:inline;margin:0"
                                    data-confirm-title="Duyệt hồ sơ ứng tuyển"
                                    data-confirm-message="Xác nhận duyệt hồ sơ của <c:out value='${app.fullName}' /> (<c:out value='${app.studentCode}' />) và tự động tạo tài khoản thành viên?"
                                    data-confirm-ok="Duyệt hồ sơ"
                                    data-confirm-type="success">
                                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                                <input type="hidden" name="action" value="approve">
                                <input type="hidden" name="applicationId" value="${app.memberApplicationId}">
                                <input type="hidden" name="currentStatus" value="<c:out value='${currentStatus}' />">
                                <button type="submit" class="btn-approve">
                                  <i class="fa-solid fa-check"></i> Duyệt
                                </button>
                              </form>

                              <form method="post"
                                    action="${pageContext.request.contextPath}/admin/applications"
                                    style="display:inline;margin:0"
                                    data-confirm-title="Từ chối hồ sơ ứng tuyển"
                                    data-confirm-message="Xác nhận từ chối hồ sơ của <c:out value='${app.fullName}' /> (<c:out value='${app.studentCode}' />)?"
                                    data-confirm-ok="Từ chối"
                                    data-confirm-type="danger">
                                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                                <input type="hidden" name="action" value="reject">
                                <input type="hidden" name="applicationId" value="${app.memberApplicationId}">
                                <input type="hidden" name="currentStatus" value="<c:out value='${currentStatus}' />">
                                <button type="submit" class="btn-reject">
                                  <i class="fa-solid fa-xmark"></i> Từ chối
                                </button>
                              </form>
                            </div>
                          </c:when>
                          <c:otherwise>
                            <div style="font-size:12px;color:#64748b">
                              <c:if test="${not empty app.reviewerEmail}">
                                Bởi: <c:out value="${app.reviewerEmail}" />
                              </c:if>
                              <c:if test="${empty app.reviewerEmail}">—</c:if>
                            </div>
                          </c:otherwise>
                        </c:choose>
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
</body>
</html>
