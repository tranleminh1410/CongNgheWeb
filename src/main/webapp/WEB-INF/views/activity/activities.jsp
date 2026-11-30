<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Chiến dịch thiện nguyện – CTXH DUT</title>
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
          <a href="${pageContext.request.contextPath}/">Trang chủ</a> › <span>Chiến dịch thiện nguyện</span>
        </div>
        <h1>Chiến dịch <span>Thiện nguyện</span></h1>
        <p>Khám phá và đăng ký tham gia các chiến dịch thiện nguyện cộng đồng của Đội CTXH DUT</p>
      </div>
    </div>

    <div class="section">
      <div class="container">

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
        <form method="get" action="${pageContext.request.contextPath}/activities" class="filter-bar" style="margin-bottom:28px">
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
            <option value="Open" ${selectedStatus == 'Open' ? 'selected' : ''}>Đang mở đăng ký</option>
            <option value="Closed" ${selectedStatus == 'Closed' ? 'selected' : ''}>Đã đóng đăng ký</option>
            <option value="Completed" ${selectedStatus == 'Completed' ? 'selected' : ''}>Đã hoàn thành</option>
          </select>

          <button type="submit" class="btn-primary btn-sm">
            <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
          </button>
          <a href="${pageContext.request.contextPath}/activities" class="btn-outline btn-sm" style="text-decoration:none">
            Đặt lại
          </a>
        </form>

        <c:choose>
          <c:when test="${empty activities}">
            <div style="text-align:center;padding:60px 20px;background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;color:#64748b">
              <i class="fa-regular fa-calendar-xmark" style="font-size:36px;color:#cbd5e1;margin-bottom:12px;display:block"></i>
              <p style="font-size:15px;margin-bottom:8px">Chưa có chiến dịch nào phù hợp với bộ lọc hiện tại.</p>
            </div>
          </c:when>
          <c:otherwise>
            <div class="grid grid-3" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(320px,1fr));gap:22px">
              <c:forEach var="act" items="${activities}">
                <c:set var="isRegistered" value="${not empty registeredIds and registeredIds.contains(act.activityId)}" />
                <div style="background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;overflow:hidden;display:flex;flex-direction:column;box-shadow:0 4px 16px rgba(15,76,129,0.06)">
                  <!-- Anh bia -->
                  <div style="height:185px;position:relative;background:linear-gradient(135deg,#0f4c81,#e8213a);overflow:hidden">
                    <c:choose>
                      <c:when test="${not empty act.coverImageUrl}">
                        <img src="<c:out value='${act.coverImageUrl}' />"
                             alt="<c:out value='${act.activityName}' />"
                             style="width:100%;height:100%;object-fit:cover">
                      </c:when>
                      <c:otherwise>
                        <div style="width:100%;height:100%;display:grid;place-items:center;color:rgba(255,255,255,0.85);font-size:42px">
                          <i class="fa-solid fa-hand-holding-heart"></i>
                        </div>
                      </c:otherwise>
                    </c:choose>

                    <div style="position:absolute;top:12px;left:12px;display:flex;gap:6px;flex-wrap:wrap">
                      <span class="status-pill" style="background:#ffffff;color:#0f4c81">
                        <c:out value="${act.category}" />
                      </span>
                      <c:choose>
                        <c:when test="${act.status == 'Open'}">
                          <span class="status-pill status-active">Đang mở</span>
                        </c:when>
                        <c:when test="${act.status == 'Completed'}">
                          <span class="status-pill status-pending">Đã hoàn thành</span>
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
                      <c:if test="${isRegistered}">
                        <span class="status-pill" style="background:#0f4c81;color:#fff">
                          <i class="fa-solid fa-check"></i> Đã đăng ký
                        </span>
                      </c:if>
                    </div>
                  </div>

                  <!-- Noi dung the -->
                  <div style="padding:20px;flex:1;display:flex;flex-direction:column">
                    <h3 style="font-size:17px;font-weight:800;color:#0f172a;margin-bottom:10px;line-height:1.4">
                      <a href="${pageContext.request.contextPath}/activities?id=${act.activityId}"
                         style="color:inherit;text-decoration:none">
                        <c:out value="${act.activityName}" />
                      </a>
                    </h3>

                    <div style="font-size:13px;color:#475569;display:flex;flex-direction:column;gap:6px;margin-bottom:14px">
                      <c:if test="${act.time != null}">
                        <div>
                          <i class="fa-regular fa-clock" style="width:18px;color:#e8213a"></i>
                          <fmt:formatNumber value="${act.time.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${act.time.monthValue}" minIntegerDigits="2" />/${act.time.year}
                          <fmt:formatNumber value="${act.time.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${act.time.minute}" minIntegerDigits="2" />
                        </div>
                      </c:if>
                      <div>
                        <i class="fa-solid fa-location-dot" style="width:18px;color:#e8213a"></i>
                        <c:out value="${not empty act.location ? act.location : 'Đang cập nhật địa điểm'}" />
                      </div>
                      <div>
                        <i class="fa-solid fa-users" style="width:18px;color:#0f4c81"></i>
                        Đã đăng ký: <strong><c:out value="${act.registeredCount}" /></strong>
                        <c:if test="${act.maxParticipants != null}">
                          / <c:out value="${act.maxParticipants}" /> tình nguyện viên
                          <span style="font-size:12px;color:${act.full ? '#dc2626' : '#16a34a'};font-weight:600">
                            <c:choose>
                              <c:when test="${act.full}">(Hết chỗ)</c:when>
                              <c:otherwise>(Còn <c:out value="${act.remainingSlots}" /> chỗ)</c:otherwise>
                            </c:choose>
                          </span>
                        </c:if>
                      </div>
                      <c:if test="${act.maxParticipants != null}">
                        <div style="height:6px;background:#e2e8f0;border-radius:999px;overflow:hidden;margin:2px 0">
                          <div style="height:100%;width:${act.fillPercent}%;background:${act.full ? '#e8213a' : '#0f4c81'};border-radius:999px"></div>
                        </div>
                      </c:if>
                      <c:if test="${act.registrationDeadline != null}">
                        <div style="font-size:12px;color:#64748b">
                          <i class="fa-solid fa-hourglass-half" style="width:18px;color:#f59e0b"></i>
                          Hạn ĐK:
                          <fmt:formatNumber value="${act.registrationDeadline.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${act.registrationDeadline.monthValue}" minIntegerDigits="2" />/${act.registrationDeadline.year}
                          <fmt:formatNumber value="${act.registrationDeadline.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${act.registrationDeadline.minute}" minIntegerDigits="2" />
                        </div>
                      </c:if>
                    </div>

                    <div style="margin-top:auto;padding-top:14px;border-top:1px solid #f1f5f9;display:flex;gap:8px;align-items:center;justify-content:space-between">
                      <a href="${pageContext.request.contextPath}/activities?id=${act.activityId}"
                         class="btn-outline btn-sm" style="text-decoration:none">
                        <i class="fa-solid fa-circle-info"></i> Chi tiết
                      </a>

                      <c:choose>
                        <c:when test="${not empty sessionScope.memberId}">
                          <c:choose>
                            <c:when test="${isRegistered and act.status == 'Open' and not act.deadlinePassed}">
                              <form method="post"
                                    action="${pageContext.request.contextPath}/activities"
                                    style="display:inline;margin:0"
                                    data-confirm-title="Hủy đăng ký hoạt động"
                                    data-confirm-message="Bạn có chắc chắn muốn hủy đăng ký tham gia hoạt động <c:out value='${act.activityName}' />?"
                                    data-confirm-ok="Hủy đăng ký"
                                    data-confirm-type="danger">
                                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                                <input type="hidden" name="action" value="cancel">
                                <input type="hidden" name="activityId" value="${act.activityId}">
                                <button type="submit" class="btn-del-sm">
                                  <i class="fa-solid fa-xmark"></i> Hủy đăng ký
                                </button>
                              </form>
                            </c:when>
                            <c:when test="${isRegistered}">
                              <span style="font-size:12px;color:#0f4c81;font-weight:700">
                                <i class="fa-solid fa-check"></i> Đã đăng ký
                              </span>
                            </c:when>
                            <c:when test="${act.openForRegistration}">
                              <form method="post"
                                    action="${pageContext.request.contextPath}/activities"
                                    style="display:inline;margin:0"
                                    data-confirm-title="Đăng ký tham gia hoạt động"
                                    data-confirm-message="Xác nhận đăng ký tham gia hoạt động <c:out value='${act.activityName}' />?"
                                    data-confirm-ok="Đăng ký ngay"
                                    data-confirm-type="success">
                                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                                <input type="hidden" name="action" value="register">
                                <input type="hidden" name="activityId" value="${act.activityId}">
                                <button type="submit" class="btn-primary btn-sm">
                                  <i class="fa-solid fa-paper-plane"></i> Đăng ký
                                </button>
                              </form>
                            </c:when>
                            <c:otherwise>
                              <span style="font-size:12px;color:#94a3b8;font-weight:600">
                                <c:choose>
                                  <c:when test="${act.notStarted}">Chưa mở ĐK</c:when>
                                  <c:when test="${act.full}">Đã đủ số lượng</c:when>
                                  <c:when test="${act.deadlinePassed}">Hết hạn ĐK</c:when>
                                  <c:otherwise>Ngừng nhận ĐK</c:otherwise>
                                </c:choose>
                              </span>
                            </c:otherwise>
                          </c:choose>
                        </c:when>
                        <c:when test="${empty sessionScope.userId and act.openForRegistration}">
                          <a href="${pageContext.request.contextPath}/login" class="btn-primary btn-sm" style="text-decoration:none">
                            Đăng nhập để ĐK
                          </a>
                        </c:when>
                        <c:when test="${sessionScope.role == 'Admin' and empty sessionScope.memberId}">
                          <span style="font-size:12px;color:#64748b;font-weight:600">
                            <i class="fa-solid fa-user-shield"></i> Tài khoản Quản trị
                          </span>
                        </c:when>
                      </c:choose>
                    </div>
                  </div>
                </div>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>

  <!-- MODAL XEM CHI TIET HOAT DONG -->
  <c:if test="${not empty detailActivity}">
    <c:set var="isDetailRegistered" value="${not empty detailRegistration and detailRegistration.status == 'Registered'}" />
    <div class="modal-overlay open" id="detailActivityModal">
      <div class="modal" style="max-width:680px;max-height:90vh;overflow-y:auto">
        <div class="modal-header">
          <span style="font-size:18px;font-weight:800;color:#0f172a">
            <i class="fa-solid fa-heart" style="color:#e8213a"></i>
            <c:out value="${detailActivity.activityName}" />
            <span class="status-pill" style="background:#eef4fb;color:#0f4c81;margin-left:6px;font-size:11px">
              <c:out value="${detailActivity.category}" />
            </span>
          </span>
          <a href="${pageContext.request.contextPath}/activities" class="modal-close" style="text-decoration:none">✕</a>
        </div>

        <c:if test="${not empty detailActivity.coverImageUrl}">
          <div style="height:240px;border-radius:12px;overflow:hidden;margin-bottom:16px">
            <img src="<c:out value='${detailActivity.coverImageUrl}' />"
                 alt="<c:out value='${detailActivity.activityName}' />"
                 style="width:100%;height:100%;object-fit:cover">
          </div>
        </c:if>

        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:12px;padding:16px;margin-bottom:16px;font-size:13px;display:grid;grid-template-columns:1fr 1fr;gap:10px">
          <div>
            <strong><i class="fa-regular fa-clock" style="color:#e8213a"></i> Thời gian:</strong>
            <c:if test="${detailActivity.time != null}">
              <fmt:formatNumber value="${detailActivity.time.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${detailActivity.time.monthValue}" minIntegerDigits="2" />/${detailActivity.time.year}
              <fmt:formatNumber value="${detailActivity.time.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${detailActivity.time.minute}" minIntegerDigits="2" />
            </c:if>
          </div>
          <div>
            <strong><i class="fa-solid fa-location-dot" style="color:#e8213a"></i> Địa điểm:</strong>
            <c:out value="${not empty detailActivity.location ? detailActivity.location : 'Đang cập nhật'}" />
          </div>
          <div>
            <strong><i class="fa-solid fa-users" style="color:#0f4c81"></i> Số lượng:</strong>
            <c:out value="${detailActivity.registeredCount}" />
            <c:if test="${detailActivity.maxParticipants != null}">
              / <c:out value="${detailActivity.maxParticipants}" /> tình nguyện viên
              <span style="font-size:12px;color:${detailActivity.full ? '#dc2626' : '#16a34a'};font-weight:600">
                <c:choose>
                  <c:when test="${detailActivity.full}">(Hết chỗ)</c:when>
                  <c:otherwise>(Còn <c:out value="${detailActivity.remainingSlots}" /> chỗ)</c:otherwise>
                </c:choose>
              </span>
              <div style="height:6px;background:#e2e8f0;border-radius:999px;overflow:hidden;margin-top:6px">
                <div style="height:100%;width:${detailActivity.fillPercent}%;background:${detailActivity.full ? '#e8213a' : '#0f4c81'};border-radius:999px"></div>
              </div>
            </c:if>
          </div>
          <div>
            <strong><i class="fa-solid fa-hourglass-end" style="color:#f59e0b"></i> Hạn đăng ký:</strong>
            <c:choose>
              <c:when test="${detailActivity.registrationDeadline != null}">
                <fmt:formatNumber value="${detailActivity.registrationDeadline.dayOfMonth}" minIntegerDigits="2" />/<fmt:formatNumber value="${detailActivity.registrationDeadline.monthValue}" minIntegerDigits="2" />/${detailActivity.registrationDeadline.year}
                <fmt:formatNumber value="${detailActivity.registrationDeadline.hour}" minIntegerDigits="2" />:<fmt:formatNumber value="${detailActivity.registrationDeadline.minute}" minIntegerDigits="2" />
              </c:when>
              <c:otherwise>Không giới hạn</c:otherwise>
            </c:choose>
          </div>
        </div>

        <div style="font-size:14px;color:#334155;line-height:1.7;white-space:pre-line;margin-bottom:20px">
          <c:out value="${not empty detailActivity.description ? detailActivity.description : 'Chưa có mô tả chi tiết cho hoạt động này.'}" />
        </div>

        <div style="display:flex;justify-content:flex-end;gap:10px;border-top:1px solid #e2e8f0;padding-top:16px">
          <a href="${pageContext.request.contextPath}/activities" class="btn-outline btn-sm" style="text-decoration:none">
            Đóng
          </a>

          <c:if test="${not empty sessionScope.memberId}">
            <c:choose>
              <c:when test="${isDetailRegistered and detailRegistration.attended}">
                <span class="status-pill status-active">
                  <i class="fa-solid fa-check-double"></i> Đã điểm danh tham gia
                </span>
              </c:when>
              <c:when test="${isDetailRegistered and detailActivity.status == 'Open' and not detailActivity.deadlinePassed}">
                <form method="post"
                      action="${pageContext.request.contextPath}/activities"
                      style="display:inline;margin:0"
                      data-confirm-title="Hủy đăng ký hoạt động"
                      data-confirm-message="Bạn có chắc chắn muốn hủy đăng ký tham gia hoạt động <c:out value='${detailActivity.activityName}' />?"
                      data-confirm-ok="Hủy đăng ký"
                      data-confirm-type="danger">
                  <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                  <input type="hidden" name="action" value="cancel">
                  <input type="hidden" name="activityId" value="${detailActivity.activityId}">
                  <input type="hidden" name="returnDetail" value="1">
                  <button type="submit" class="btn-del-sm">
                    <i class="fa-solid fa-xmark"></i> Hủy đăng ký
                  </button>
                </form>
              </c:when>
              <c:when test="${isDetailRegistered}">
                <span class="status-pill" style="background:#eef4fb;color:#0f4c81">
                  <i class="fa-solid fa-check"></i> Đã đăng ký
                </span>
              </c:when>
              <c:when test="${detailActivity.openForRegistration}">
                <form method="post"
                      action="${pageContext.request.contextPath}/activities"
                      style="display:inline;margin:0"
                      data-confirm-title="Đăng ký tham gia hoạt động"
                      data-confirm-message="Xác nhận đăng ký tham gia hoạt động <c:out value='${detailActivity.activityName}' />?"
                      data-confirm-ok="Đăng ký ngay"
                      data-confirm-type="success">
                  <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                  <input type="hidden" name="action" value="register">
                  <input type="hidden" name="activityId" value="${detailActivity.activityId}">
                  <input type="hidden" name="returnDetail" value="1">
                  <button type="submit" class="btn-primary btn-sm">
                    <i class="fa-solid fa-paper-plane"></i> Đăng ký tham gia
                  </button>
                </form>
              </c:when>
              <c:otherwise>
                <span class="status-pill status-inactive">
                  <c:choose>
                    <c:when test="${detailActivity.notStarted}">Chưa mở ĐK</c:when>
                    <c:when test="${detailActivity.full}">Đã đủ số lượng</c:when>
                    <c:when test="${detailActivity.deadlinePassed}">Hết hạn ĐK</c:when>
                    <c:otherwise>Ngừng nhận ĐK</c:otherwise>
                  </c:choose>
                </span>
              </c:otherwise>
            </c:choose>
          </c:if>
        </div>
      </div>
    </div>
  </c:if>

  <jsp:include page="/WEB-INF/views/layout/footer.jsp" />
</body>
</html>
