<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Đặt lại mật khẩu" scope="request"/>
<%@ include file="auth-head.jspf" %>
<style>
  .reset-card {
    max-width: 440px;
    margin: 48px auto;
    padding: 36px 32px;
    background: #ffffff;
    border: 1px solid #e5e7eb;
    border-radius: 16px;
    box-shadow: 0 12px 32px rgba(11, 37, 69, 0.08);
    font-family: 'Inter', 'Poppins', -apple-system, BlinkMacSystemFont, sans-serif;
    text-align: center;
  }
  .reset-logo {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 18px;
    text-decoration: none;
  }
  .reset-title {
    margin: 0 0 8px;
    font-family: 'Inter', 'Poppins', sans-serif;
    font-size: 24px;
    font-weight: 700;
    color: #0B2545;
    letter-spacing: -0.02em;
  }
  .reset-sub {
    margin: 0 auto 24px;
    max-width: 360px;
    font-size: 14px;
    line-height: 1.5;
    color: #4b5563;
  }
  .reset-sub b {
    color: #0B2545;
    font-weight: 600;
  }
  .reset-form {
    text-align: left;
  }
  .reset-field {
    margin-bottom: 16px;
  }
  .reset-label {
    display: block;
    margin-bottom: 6px;
    font-size: 13px;
    font-weight: 600;
    color: #0B2545;
  }
  .reset-input {
    width: 100%;
    height: 44px;
    padding: 10px 14px;
    box-sizing: border-box;
    font-family: inherit;
    font-size: 14px;
    color: #111827;
    background: #ffffff;
    border: 1.5px solid #d1d5db;
    border-radius: 10px;
    transition: border-color 0.18s ease, box-shadow 0.18s ease;
  }
  .reset-input:focus {
    outline: none;
    border-color: #0B2545;
    box-shadow: 0 0 0 3px rgba(11, 37, 69, 0.1);
  }
  .reset-input.otp-input {
    text-align: center;
    font-size: 16px;
    font-weight: 600;
    letter-spacing: 0.28em;
  }
  .reset-input.otp-input::placeholder {
    letter-spacing: normal;
    font-weight: 400;
    font-size: 14px;
  }
  .reset-card .password-field {
    position: relative;
    width: 100%;
  }
  .reset-card .password-field .reset-input {
    padding-right: 44px;
  }
  .reset-card .password-field .eye {
    position: absolute;
    right: 10px;
    top: 50%;
    transform: translateY(-50%);
    background: transparent;
    border: none;
    padding: 4px;
    cursor: pointer;
    color: #6b7280;
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }
  .reset-btn {
    width: 100%;
    height: 46px;
    margin-top: 6px;
    border: none;
    border-radius: 10px;
    background: #0B2545;
    color: #ffffff;
    font-family: inherit;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: background-color 0.18s ease, transform 0.12s ease;
  }
  .reset-btn:hover {
    background: #133b6d;
  }
  .reset-btn:active {
    transform: translateY(1px);
  }
  .reset-links {
    margin: 20px 0 0;
    font-size: 14px;
    color: #6b7280;
    text-align: center;
  }
  .reset-links a {
    color: #E86A24;
    font-weight: 600;
    text-decoration: none;
    margin: 0 6px;
  }
  .reset-links a:hover {
    text-decoration: underline;
  }
</style>

<main class="reset-card">
  <a class="reset-logo" href="${ctx}/login" aria-label="SkillBridge">
    <svg viewBox="0 0 650 150" style="height: 44px; width: 190px; display: block;">
      <path d="M180 12 Q183 34 203 37 Q183 40 180 62 Q177 40 157 37 Q177 34 180 12 Z" fill="#E86A24"/>
      <path d="M22 115 C68 55, 148 42, 205 72 C152 54, 82 68, 42 115 Z" fill="#0B2545"/>
      <path d="M62 115 C100 68, 165 62, 222 86 C172 74, 118 82, 88 115 Z" fill="#1D70B8"/>
      <path d="M132 103 C165 86, 208 88, 240 105 C208 96, 172 96, 146 107 Z" fill="#2A85D0"/>
      <text x="255" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="bold" font-size="78" fill="#0B2545" letter-spacing="-1">Skill</text>
      <text x="415" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="normal" font-size="78" fill="#0B2545" letter-spacing="-1">Bridge</text>
    </svg>
  </a>

  <h1 class="reset-title">Đặt mật khẩu mới</h1>
  <p class="reset-sub">Nhập mã OTP gửi đến <b><c:out value="${email}"/></b> và mật khẩu mới.</p>

  <c:if test="${not empty error}"><div class="alert err"><c:out value="${error}"/></div></c:if>

  <form class="reset-form" id="resetPasswordForm" method="post" action="${ctx}/reset-password" autocomplete="off">
    <input type="hidden" name="_csrf" value="${csrf}">

    <div class="reset-field">
      <label class="reset-label" for="otpCode">Mã OTP (6 chữ số)</label>
      <input class="reset-input otp-input"
             id="otpCode"
             type="text"
             name="code"
             inputmode="numeric"
             pattern="[0-9]{6}"
             maxlength="6"
             placeholder="Nhập 6 số OTP"
             autocomplete="one-time-code"
             readonly
             required>
    </div>

    <div class="reset-field">
      <label class="reset-label" for="newPassword">Mật khẩu mới</label>
      <div class="password-field">
        <input class="reset-input"
               id="newPassword"
               type="password"
               name="password"
               placeholder="Nhập mật khẩu mới"
               autocomplete="new-password"
               readonly
               required
               minlength="8"
               maxlength="72">
        <button type="button" class="eye" data-toggle-password="newPassword" aria-label="Hiện mật khẩu">
          <svg class="ic"><use href="#i-eye"/></svg>
        </button>
      </div>
    </div>

    <div class="reset-field">
      <label class="reset-label" for="confirmPassword">Xác nhận mật khẩu</label>
      <div class="password-field">
        <input class="reset-input"
               id="confirmPassword"
               type="password"
               name="confirm"
               placeholder="Xác nhận mật khẩu"
               autocomplete="new-password"
               readonly
               required
               minlength="8"
               maxlength="72">
        <button type="button" class="eye" data-toggle-password="confirmPassword" aria-label="Hiện mật khẩu">
          <svg class="ic"><use href="#i-eye"/></svg>
        </button>
      </div>
    </div>

    <button class="reset-btn" type="submit">Cập nhật mật khẩu</button>
  </form>

  <p class="reset-links">
    <a href="${ctx}/forgot-password">Gửi mã khác</a> · <a href="${ctx}/login">Đăng nhập</a>
  </p>
</main>

<script>
  (function () {
    var ids = ['otpCode', 'newPassword', 'confirmPassword'];
    function clearFields() {
      ids.forEach(function (id) {
        var el = document.getElementById(id);
        if (el) el.value = '';
      });
    }
    ids.forEach(function (id) {
      var el = document.getElementById(id);
      if (!el) return;
      var unlock = function () { el.removeAttribute('readonly'); };
      el.addEventListener('focus', unlock, { once: true });
      el.addEventListener('pointerdown', unlock, { once: true });
    });
    document.addEventListener('DOMContentLoaded', function () {
      clearFields();
      setTimeout(clearFields, 60);
    });
    window.addEventListener('pageshow', clearFields);
  })();
</script>
</body></html>
