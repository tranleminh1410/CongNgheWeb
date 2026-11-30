(function () {
  'use strict';

  if (window.__appConfirmInitialized) {
    return;
  }
  window.__appConfirmInitialized = true;

  function ensureModal() {
    var overlay = document.getElementById('appConfirmModal');
    if (overlay) {
      return overlay;
    }

    overlay = document.createElement('div');
    overlay.id = 'appConfirmModal';
    overlay.className = 'app-confirm-overlay';
    overlay.innerHTML =
      '<div class="app-confirm-box" role="dialog" aria-modal="true">' +
        '<button type="button" class="app-confirm-close" aria-label="Đóng">' +
          '<i class="fa-solid fa-xmark"></i>' +
        '</button>' +
        '<div class="app-confirm-icon"><i class="fa-solid fa-circle-question"></i></div>' +
        '<div class="app-confirm-content">' +
          '<h3></h3>' +
          '<p></p>' +
        '</div>' +
        '<div class="app-confirm-actions">' +
          '<button type="button" class="app-confirm-btn cancel">Hủy</button>' +
          '<button type="button" class="app-confirm-btn ok">Xác nhận</button>' +
        '</div>' +
      '</div>';

    document.body.appendChild(overlay);
    return overlay;
  }

  function showConfirm(options) {
    return new Promise(function (resolve) {
      var overlay = ensureModal();
      var iconWrap = overlay.querySelector('.app-confirm-icon');
      var iconEl = iconWrap.querySelector('i');
      var titleEl = overlay.querySelector('.app-confirm-content h3');
      var messageEl = overlay.querySelector('.app-confirm-content p');
      var cancelBtn = overlay.querySelector('.app-confirm-btn.cancel');
      var okBtn = overlay.querySelector('.app-confirm-btn.ok');
      var closeBtn = overlay.querySelector('.app-confirm-close');

      var type = options.type || 'danger';
      titleEl.textContent = options.title || 'Xác nhận thao tác';
      messageEl.textContent = options.message || 'Bạn có chắc muốn tiếp tục?';
      cancelBtn.textContent = options.cancelText || 'Hủy';
      okBtn.textContent = options.okText || 'Xác nhận';

      // Reset inline style
      iconWrap.style.background = '';
      iconWrap.style.color = '';
      okBtn.style.background = '';
      okBtn.style.borderColor = '';
      okBtn.style.boxShadow = '';

      if (type === 'success') {
        iconWrap.className = 'app-confirm-icon';
        iconWrap.style.background = '#dcfce7';
        iconWrap.style.color = '#16a34a';
        iconEl.className = 'fa-solid fa-circle-check';
        okBtn.style.background = '#16a34a';
        okBtn.style.borderColor = '#16a34a';
        okBtn.style.boxShadow = '0 10px 24px rgba(22, 163, 74, 0.25)';
      } else if (type === 'logout') {
        iconWrap.className = 'app-confirm-icon danger';
        iconEl.className = 'fa-solid fa-right-from-bracket';
      } else {
        iconWrap.className = 'app-confirm-icon danger';
        iconEl.className = 'fa-solid fa-triangle-exclamation';
      }

      function cleanup(result) {
        overlay.classList.remove('open');
        closeBtn.onclick = null;
        cancelBtn.onclick = null;
        okBtn.onclick = null;
        overlay.onclick = null;
        document.removeEventListener('keydown', onKeyDown);
        resolve(result);
      }

      function onKeyDown(e) {
        if (e.key === 'Escape') {
          cleanup(false);
        }
      }

      closeBtn.onclick = function () { cleanup(false); };
      cancelBtn.onclick = function () { cleanup(false); };
      okBtn.onclick = function () { cleanup(true); };
      overlay.onclick = function (e) {
        if (e.target === overlay) {
          cleanup(false);
        }
      };
      document.addEventListener('keydown', onKeyDown);

      requestAnimationFrame(function () {
        overlay.classList.add('open');
        okBtn.focus();
      });
    });
  }

  document.addEventListener('submit', function (e) {
    var form = e.target;
    if (!form || !form.dataset || !form.dataset.confirmMessage) {
      return;
    }
    if (form.dataset.confirmed === 'true') {
      return;
    }

    e.preventDefault();
    showConfirm({
      title: form.dataset.confirmTitle || 'Xác nhận thao tác',
      message: form.dataset.confirmMessage,
      okText: form.dataset.confirmOk || 'Xác nhận',
      cancelText: form.dataset.confirmCancel || 'Hủy',
      type: form.dataset.confirmType || 'danger'
    }).then(function (confirmed) {
      if (confirmed) {
        form.dataset.confirmed = 'true';
        form.submit();
      }
    });
  });

  function closeModalOverlay(overlay) {
    if (!overlay) return;
    var closeLink = overlay.querySelector('a.modal-close[href]');
    if (closeLink) {
      window.location.href = closeLink.getAttribute('href');
    } else {
      overlay.classList.remove('open');
    }
  }

  document.addEventListener('click', function (e) {
    var target = e.target;
    if (target && target.classList && target.classList.contains('modal-overlay') && target.classList.contains('open')) {
      closeModalOverlay(target);
    }
  });

  document.addEventListener('keydown', function (e) {
    if (e.key !== 'Escape') return;
    var confirmOverlay = document.getElementById('appConfirmModal');
    if (confirmOverlay && confirmOverlay.classList.contains('open')) return;
    var openOverlay = document.querySelector('.modal-overlay.open');
    if (openOverlay) {
      closeModalOverlay(openOverlay);
    }
  });

  window.showAppConfirm = showConfirm;
})();
