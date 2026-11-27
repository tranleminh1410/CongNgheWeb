<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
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
              <i class="fa-solid fa-heart-circle-plus"></i> Tham gia ngay
            </a>
          </c:when>
          <c:otherwise>
            <a href="${pageContext.request.contextPath}/profile" class="btn-primary" style="text-decoration:none;padding:13px 26px;font-size:15px;font-weight:700;box-shadow:0 4px 20px rgba(232,33,58,0.4)">
              <i class="fa-solid fa-id-card"></i> Hồ sơ của tôi
            </a>
          </c:otherwise>
        </c:choose>
        <a href="${pageContext.request.contextPath}/activities" class="btn-outline" style="text-decoration:none;padding:13px 26px;font-size:15px;font-weight:600;border-color:rgba(255,255,255,0.4);color:#ffffff;backdrop-filter:blur(8px);background:rgba(255,255,255,0.08)">
          <i class="fa-solid fa-calendar-days"></i> Xem hoạt động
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

  <!-- CTA -->
  <div class="section">
    <div class="container">
      <div class="cta-section">
        <h2>Sẵn sàng gia nhập CLB?</h2>
        <p>Hãy cùng chúng tôi tạo nên những điều ý nghĩa. Đăng ký ngay hôm nay để tham gia cộng đồng hơn 200 thành viên tích cực.</p>
        <div class="cta-buttons">
          <a href="${pageContext.request.contextPath}/apply" class="btn-primary" style="text-decoration:none">
            <i class="fa-solid fa-heart-circle-plus"></i> Đăng ký thành viên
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
