<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="activeNav" value="home" scope="request" />
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>CTXH DUT - Kết nối Cộng đồng</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/header.jsp" />

  <!-- HERO -->
  <section class="hero">
    <div class="hero-bg">
      <img src="${pageContext.request.contextPath}/assets/images/backgrounds/hero_photo.jpg" alt="CTXH DUT" class="hero-bg-img">
      <div class="hero-bg-overlay"></div>
      <div class="hero-bg-sharpen"></div>
    </div>

    <div class="hero-content">
      <h1>
        Kết nối Cộng đồng,<br>
        <span style="color:#e8213a">Lan tỏa Yêu thương</span>
      </h1>
      <p class="hero-desc">
        Hội Công tác Xã hội DUT – nơi các bạn sinh viên cùng nhau tạo ra
        những giá trị tích cực thông qua các hoạt động thiện nguyện đầy ý nghĩa.
      </p>
      <div class="hero-buttons">
        <c:choose>
          <c:when test="${empty sessionScope.userId}">
            <a href="${pageContext.request.contextPath}/apply" class="btn-primary" style="text-decoration:none;padding:13px 26px;font-size:15px;font-weight:700;box-shadow:0 4px 20px rgba(232,33,58,0.4)">
              <i class="fa-solid fa-heart-circle-plus"></i> Đăng ký Tình nguyện viên
            </a>
          </c:when>
          <c:otherwise>
            <a href="${pageContext.request.contextPath}/profile" class="btn-primary" style="text-decoration:none;padding:13px 26px;font-size:15px;font-weight:700;box-shadow:0 4px 20px rgba(232,33,58,0.4)">
              <i class="fa-solid fa-id-card"></i> Hồ sơ của tôi
            </a>
          </c:otherwise>
        </c:choose>
        <a href="${pageContext.request.contextPath}/activities" class="btn-outline" style="text-decoration:none;padding:13px 26px;font-size:15px;font-weight:600;border-color:rgba(255,255,255,0.4);color:#ffffff;backdrop-filter:blur(8px);background:rgba(255,255,255,0.08)">
          <i class="fa-solid fa-calendar-days"></i> Chiến dịch thiện nguyện
        </a>
      </div>
    </div>
  </section>

  <!-- Features -->
  <div class="features">
    <div class="container">
      <div class="features-grid">
        <div class="feat-card">
          <div class="ico"><i class="fa-solid fa-heart" style="color:#e8213a"></i></div>
          <h4>Thiện nguyện</h4>
          <p>Hỗ trợ các hoàn cảnh khó khăn, trao học bổng và quà tặng ý nghĩa</p>
        </div>
        <div class="feat-card">
          <div class="ico"><i class="fa-solid fa-graduation-cap" style="color:#128deb"></i></div>
          <h4>Giảng dạy</h4>
          <p>Dạy học miễn phí, hướng nghiệp cho học sinh vùng xa</p>
        </div>
        <div class="feat-card">
          <div class="ico"><i class="fa-solid fa-seedling" style="color:#08e9a6"></i></div>
          <h4>Môi trường</h4>
          <p>Dọn vệ sinh, trồng cây xanh, bảo vệ môi trường Đà Nẵng</p>
        </div>
        <div class="feat-card">
          <div class="ico"><i class="fa-solid fa-hand-holding-heart" style="color:#ff0404"></i></div>
          <h4>Kết nối</h4>
          <p>Gắn kết sinh viên, xây dựng cộng đồng DUT vững mạnh</p>
        </div>
      </div>
    </div>
  </div>

  <!-- Giới thiệu CLB -->
  <div class="section about-section">
    <div class="container">
      <div class="about-wrap">
        <div class="about-images visible">
          <div class="about-circle about-circle-1">
            <img src="${pageContext.request.contextPath}/assets/images/backgrounds/gioithieu2.JPG" alt="Hoạt động CLB">
          </div>
          <div class="about-circle about-circle-2">
            <img src="${pageContext.request.contextPath}/assets/images/backgrounds/gioithieu1.jpg" alt="Thành viên CLB">
          </div>
        </div>
        <div class="about-content">
          <div class="section-label"><i class="fa-solid fa-heart" style="color:#ff2d55"></i> Giới thiệu</div>
          <div class="about-title">Hội Công Tác Xã Hội <span>DUT</span></div>
          <p class="about-desc"><strong>Hội Công tác Xã hội DUT</strong> được thành lập với mục tiêu tạo ra một sân chơi lành mạnh, ý nghĩa cho sinh viên Đại học Bách Khoa Đà Nẵng.</p>
          <p class="about-desc">Với phương châm <em>"Cho đi là còn mãi"</em>, Hội là nơi các bạn sinh viên cùng nhau lan tỏa yêu thương qua các hoạt động thiện nguyện, giảng dạy và bảo vệ môi trường.</p>
          <div class="about-slogan"><i class="fa-solid fa-quote-left" style="color:#ff2d55;font-size:14px"></i>&nbsp;Slogan: <strong>CTXH DUT – Kết nối trái tim, lan tỏa yêu thương</strong></div>
          <div class="about-stats">
            <div class="about-stat"><div class="about-stat-num">200+</div><div class="about-stat-lbl">Thành viên</div></div>
            <div class="about-stat"><div class="about-stat-num">50+</div><div class="about-stat-lbl">Hoạt động</div></div>
            <div class="about-stat"><div class="about-stat-num" id="clubAge">16+</div><div class="about-stat-lbl">Năm thành lập</div></div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- Chiến dịch thiện nguyện nổi bật -->
  <c:if test="${not empty featuredActivities}">
    <div class="section" style="padding-top:20px">
      <div class="container">
        <div style="display:flex;justify-content:space-between;align-items:flex-end;gap:12px;flex-wrap:wrap;margin-bottom:24px">
          <div>
            <div class="section-label"><i class="fa-solid fa-fire" style="color:#e8213a"></i> Đang mở đăng ký</div>
            <h2 style="font-size:26px;font-weight:800;color:#0f172a;margin:4px 0 0">Chiến dịch thiện nguyện nổi bật</h2>
          </div>
          <a href="${pageContext.request.contextPath}/activities" class="btn-outline btn-sm" style="text-decoration:none">
            Xem tất cả chiến dịch <i class="fa-solid fa-arrow-right"></i>
          </a>
        </div>

        <div class="grid grid-3" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(310px,1fr));gap:22px">
          <c:forEach var="act" items="${featuredActivities}">
            <div style="background:#ffffff;border:1px solid #e2e8f0;border-radius:16px;overflow:hidden;display:flex;flex-direction:column;box-shadow:0 4px 16px rgba(15,76,129,0.06)">
              <div style="height:170px;position:relative;background:linear-gradient(135deg,#0f4c81,#e8213a);overflow:hidden">
                <c:choose>
                  <c:when test="${not empty act.coverImageUrl}">
                    <img src="<c:out value='${act.coverImageUrl}' />"
                         alt="<c:out value='${act.activityName}' />"
                         style="width:100%;height:100%;object-fit:cover">
                  </c:when>
                  <c:otherwise>
                    <div style="width:100%;height:100%;display:grid;place-items:center;color:rgba(255,255,255,0.85);font-size:38px">
                      <i class="fa-solid fa-hand-holding-heart"></i>
                    </div>
                  </c:otherwise>
                </c:choose>
                <div style="position:absolute;top:12px;left:12px;display:flex;gap:6px;flex-wrap:wrap">
                  <span class="status-pill" style="background:#ffffff;color:#0f4c81">
                    <c:out value="${act.category}" />
                  </span>
                  <span class="status-pill status-active">Đang mở</span>
                </div>
              </div>

              <div style="padding:18px;flex:1;display:flex;flex-direction:column">
                <h3 style="font-size:16px;font-weight:800;color:#0f172a;margin:0 0 10px;line-height:1.4">
                  <a href="${pageContext.request.contextPath}/activities?id=${act.activityId}" style="color:inherit;text-decoration:none">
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
                    </c:if>
                  </div>
                  <c:if test="${act.maxParticipants != null}">
                    <div style="height:6px;background:#e2e8f0;border-radius:999px;overflow:hidden">
                      <div style="height:100%;width:${act.fillPercent}%;background:${act.full ? '#e8213a' : '#0f4c81'};border-radius:999px"></div>
                    </div>
                  </c:if>
                </div>

                <div style="margin-top:auto;padding-top:12px;border-top:1px solid #f1f5f9;display:flex;justify-content:space-between;align-items:center">
                  <a href="${pageContext.request.contextPath}/activities?id=${act.activityId}" class="btn-primary btn-sm" style="text-decoration:none">
                    <i class="fa-solid fa-circle-info"></i> Chi tiết &amp; Đăng ký
                  </a>
                </div>
              </div>
            </div>
          </c:forEach>
        </div>
      </div>
    </div>
  </c:if>

  <!-- CTA -->
  <div class="section">
    <div class="container">
      <div class="cta-section">
        <h2>Sẵn sàng chung tay vì cộng đồng?</h2>
        <p>Hãy cùng chúng tôi tạo nên những điều ý nghĩa. Đăng ký làm Tình nguyện viên ngay hôm nay để tham gia các chiến dịch thiện nguyện.</p>
        <div class="cta-buttons">
          <a href="${pageContext.request.contextPath}/apply" class="btn-primary" style="text-decoration:none">
            <i class="fa-solid fa-heart-circle-plus"></i> Đăng ký Tình nguyện viên
          </a>
          <a href="${pageContext.request.contextPath}/activities" class="btn-outline" style="text-decoration:none">
            Khám phá hoạt động
          </a>
        </div>
      </div>
    </div>
  </div>

  <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

  <script>
    (function () {
      var clubAge = document.getElementById('clubAge');
      if (clubAge) {
        clubAge.textContent = (new Date().getFullYear() - 2010) + '+';
      }
    })();
  </script>
</body>
</html>
