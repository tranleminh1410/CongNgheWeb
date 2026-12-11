<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Quên mật khẩu - CTXH DUT</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app-extra.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/views/layout/header.jsp" />

  <main class="auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <img src="${pageContext.request.contextPath}/assets/img/dut-logo.png" alt="Logo DUT">
        <div class="auth-brand-text">CTXH<span>DUT</span></div>
      </div>

      <c:if test="${not empty error}">
        <div class="am-alert am-alert-error">
          <i class="fa-solid fa-circle-exclamation"></i>
          <span><c:out value="${error}" /></span>
        </div>
      </c:if>

      <c:if test="${not empty success}">
        <div class="am-alert am-alert-success">
          <i class="fa-solid fa-circle-check"></i>
          <span><c:out value="${success}" /></span>
        </div>
      </c:if>

      <!-- BUOC 1: NHAP EMAIL -->
      <c:if test="${step == 'email'}">
        <a href="${pageContext.request.contextPath}/login" class="am-back-link">
          <i class="fa-solid fa-arrow-left"></i> Quay lại đăng nhập
        </a>
        <h1 style="font-size:23px;font-weight:800;margin:0 0 8px;color:#111827">Quên mật khẩu?</h1>
        <p style="font-size:13px;color:#6b7280;margin:0 0 20px;line-height:1.6">
          Nhập email đã đăng ký. Chúng tôi sẽ gửi mã OTP 6 chữ số để đặt lại mật khẩu.
        </p>

        <form method="post" action="${pageContext.request.contextPath}/forgot-password">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
          <input type="hidden" name="action" value="sendOtp">

          <div class="am-group">
            <label class="am-label" for="email">Email đăng ký</label>
            <input id="email"
                   name="email"
                   class="am-input"
                   type="email"
                   required
                   maxlength="100"
                   placeholder="your@gmail.com"
                   value="<c:out value='${inputEmail}' />">
          </div>

          <button type="submit" class="am-btn-primary">
            <i class="fa-regular fa-envelope"></i> Gửi mã xác thực
          </button>
        </form>
      </c:if>

      <!-- BUOC 2: NHAP OTP 6 CHU SO -->
      <c:if test="${step == 'otp'}">
        <div style="text-align:center;margin-bottom:18px">
          <div style="width:56px;height:56px;border-radius:50%;background:#fef2f4;color:#e8213a;display:grid;place-items:center;font-size:24px;margin:0 auto 12px">
            <i class="fa-solid fa-envelope-open-text"></i>
          </div>
          <h1 style="font-size:21px;font-weight:800;margin:0 0 8px;color:#111827">Xác thực Email</h1>
          <p style="font-size:13px;color:#6b7280;margin:0;line-height:1.6">
            Mã <strong>6 chữ số</strong> đã được gửi đến<br>
            <strong style="color:#111827"><c:out value="${resetEmail}" /></strong>
          </p>
        </div>

        <form id="otpForm" method="post" action="${pageContext.request.contextPath}/forgot-password">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
          <input type="hidden" name="action" value="verifyOtp">
          <input type="hidden" id="otpHidden" name="otp" value="">

          <div class="otp-box" id="otpBoxes">
            <input class="otp-input" type="text" maxlength="1" inputmode="numeric" autocomplete="one-time-code">
            <input class="otp-input" type="text" maxlength="1" inputmode="numeric">
            <input class="otp-input" type="text" maxlength="1" inputmode="numeric">
            <input class="otp-input" type="text" maxlength="1" inputmode="numeric">
            <input class="otp-input" type="text" maxlength="1" inputmode="numeric">
            <input class="otp-input" type="text" maxlength="1" inputmode="numeric">
          </div>

          <div style="text-align:center;font-size:13px;color:#6b7280;margin-bottom:18px">
            Mã hết hạn sau <strong id="otpCountdown" style="color:#e8213a">--:--</strong>
          </div>

          <button type="submit" id="otpVerifyBtn" class="am-btn-primary" disabled>
            <i class="fa-solid fa-circle-check"></i> Xác thực OTP
          </button>
        </form>

        <div style="text-align:center;margin-top:14px;font-size:13px;color:#6b7280">
          Không nhận được mã?
          <form method="post" action="${pageContext.request.contextPath}/forgot-password" style="display:inline;margin:0">
            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
            <input type="hidden" name="action" value="resendOtp">
            <button type="submit" class="am-link-btn">Gửi lại mã</button>
          </form>
        </div>

        <div style="text-align:center;margin-top:10px">
          <a href="${pageContext.request.contextPath}/forgot-password?restart=1" style="font-size:12px;color:#9ca3af;text-decoration:none">
            ← Nhập email khác
          </a>
        </div>
      </c:if>

      <!-- BUOC 3: DAT LAI MAT KHAU MOI -->
      <c:if test="${step == 'reset'}">
        <h1 style="font-size:23px;font-weight:800;margin:0 0 6px;color:#111827">Đặt lại mật khẩu</h1>
        <p style="font-size:13px;color:#6b7280;margin:0 0 20px;line-height:1.5">
          Nhập mật khẩu mới cho tài khoản <strong style="color:#111827"><c:out value="${resetEmail}" /></strong>
        </p>

        <form method="post" action="${pageContext.request.contextPath}/forgot-password">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
          <input type="hidden" name="action" value="resetPassword">

          <div class="am-group">
            <label class="am-label" for="newPassword">Mật khẩu mới *</label>
            <div style="position:relative">
              <input id="newPassword"
                     name="newPassword"
                     class="am-input"
                     type="password"
                     required
                     minlength="6"
                     placeholder="Ít nhất 6 ký tự"
                     style="padding-right:44px"
                     oninput="updatePwdStrength(this.value)">
              <button type="button"
                      onclick="togglePwdField('newPassword', 'eyeNew')"
                      style="position:absolute;right:12px;top:50%;transform:translateY(-50%);background:none;border:none;cursor:pointer;color:#9ca3af;font-size:15px">
                <i id="eyeNew" class="fa-regular fa-eye"></i>
              </button>
            </div>
            <div class="pwd-bars" id="pwdBars">
              <div class="pwd-bar"></div>
              <div class="pwd-bar"></div>
              <div class="pwd-bar"></div>
              <div class="pwd-bar"></div>
            </div>
          </div>

          <div class="am-group">
            <label class="am-label" for="confirmPassword">Xác nhận mật khẩu mới *</label>
            <input id="confirmPassword"
                   name="confirmPassword"
                   class="am-input"
                   type="password"
                   required
                   minlength="6"
                   placeholder="Nhập lại mật khẩu mới">
          </div>

          <button type="submit" class="am-btn-primary">
            <i class="fa-solid fa-key"></i> Đặt lại mật khẩu
          </button>
        </form>
      </c:if>
    </div>
  </main>

  <script>
    (function () {
      var boxes = document.querySelectorAll('#otpBoxes .otp-input');
      var hidden = document.getElementById('otpHidden');
      var verifyBtn = document.getElementById('otpVerifyBtn');

      if (boxes.length === 6) {
        function syncOtp() {
          var code = '';
          boxes.forEach(function (box) {
            box.value = box.value.replace(/\D/g, '').slice(0, 1);
            box.classList.toggle('filled', box.value !== '');
            code += box.value;
          });
          hidden.value = code;
          verifyBtn.disabled = code.length !== 6;
        }

        boxes.forEach(function (box, idx) {
          box.addEventListener('input', function () {
            syncOtp();
            if (box.value && idx < boxes.length - 1) {
              boxes[idx + 1].focus();
            }
          });

          box.addEventListener('keydown', function (e) {
            if (e.key === 'Backspace' && !box.value && idx > 0) {
              boxes[idx - 1].focus();
            }
          });

          box.addEventListener('paste', function (e) {
            e.preventDefault();
            var pasted = (e.clipboardData || window.clipboardData).getData('text').replace(/\D/g, '').slice(0, 6);
            for (var i = 0; i < boxes.length; i++) {
              boxes[i].value = pasted[i] || '';
            }
            syncOtp();
            var focusIdx = Math.min(pasted.length, boxes.length - 1);
            boxes[focusIdx].focus();
          });
        });

        boxes[0].focus();
      }

      var countdownEl = document.getElementById('otpCountdown');
      if (countdownEl) {
        var secondsLeft = parseInt('<c:out value="${remainingSeconds}" default="0" />', 10) || 0;
        function renderTimer() {
          if (secondsLeft <= 0) {
            countdownEl.textContent = '00:00 (Hết hạn)';
            return;
          }
          var m = Math.floor(secondsLeft / 60);
          var s = secondsLeft % 60;
          countdownEl.textContent = String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');
          secondsLeft--;
          setTimeout(renderTimer, 1000);
        }
        renderTimer();
      }
    })();

    function togglePwdField(inputId, iconId) {
      var input = document.getElementById(inputId);
      var icon = document.getElementById(iconId);
      if (input.type === 'password') {
        input.type = 'text';
        icon.className = 'fa-regular fa-eye-slash';
      } else {
        input.type = 'password';
        icon.className = 'fa-regular fa-eye';
      }
    }

    function updatePwdStrength(val) {
      var bars = document.querySelectorAll('#pwdBars .pwd-bar');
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
