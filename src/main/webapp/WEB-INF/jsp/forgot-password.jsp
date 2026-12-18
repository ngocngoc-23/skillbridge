<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Quên mật khẩu" scope="request"/>
<%@ include file="auth-head.jspf" %>
<style>
  .fp-card {
    max-width: 440px;
    margin: 56px auto;
    padding: 36px 32px;
    background: #ffffff;
    border: 1px solid #e5e7eb;
    border-radius: 16px;
    box-shadow: 0 12px 32px rgba(11, 37, 69, 0.08);
    font-family: 'Inter', 'Poppins', -apple-system, BlinkMacSystemFont, sans-serif;
    text-align: center;
  }
  .fp-logo {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 18px;
    text-decoration: none;
  }
  .fp-title {
    margin: 0 0 8px;
    font-family: 'Inter', 'Poppins', sans-serif;
    font-size: 24px;
    font-weight: 700;
    color: #0B2545;
    letter-spacing: -0.02em;
  }
  .fp-sub {
    margin: 0 auto 24px;
    max-width: 360px;
    font-size: 14px;
    line-height: 1.5;
    color: #4b5563;
  }
  .fp-form {
    text-align: left;
  }
  .fp-field {
    margin-bottom: 18px;
  }
  .fp-label {
    display: block;
    margin-bottom: 6px;
    font-size: 13px;
    font-weight: 600;
    color: #0B2545;
  }
  .fp-input-wrap {
    display: flex;
    align-items: center;
    gap: 10px;
    width: 100%;
    height: 46px;
    padding: 0 14px;
    box-sizing: border-box;
    background: #f8fafc;
    border: 1.5px solid #d1d5db;
    border-radius: 12px;
    transition: border-color 0.18s ease, box-shadow 0.18s ease, background-color 0.18s ease;
  }
  .fp-input-wrap:focus-within {
    background: #ffffff;
    border-color: #0B2545;
    box-shadow: 0 0 0 3px rgba(11, 37, 69, 0.1);
  }
  .fp-input-wrap .ic {
    width: 18px;
    height: 18px;
    flex-shrink: 0;
    color: #64748b;
  }
  .fp-input-wrap input {
    flex: 1;
    min-width: 0;
    height: 100%;
    border: none;
    outline: none;
    background: transparent;
    font-family: inherit;
    font-size: 14px;
    color: #0f172a;
  }
  .fp-input-wrap input:-webkit-autofill,
  .fp-input-wrap input:-webkit-autofill:hover,
  .fp-input-wrap input:-webkit-autofill:focus {
    -webkit-box-shadow: 0 0 0 1000px #f8fafc inset !important;
    -webkit-text-fill-color: #0f172a !important;
    font-weight: 500;
    caret-color: #0f172a;
    transition: background-color 5000s ease-in-out 0s;
  }
  .fp-btn {
    width: 100%;
    height: 46px;
    border: none;
    border-radius: 12px;
    background: #0B2545;
    color: #ffffff;
    font-family: inherit;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: background-color 0.18s ease, transform 0.12s ease;
  }
  .fp-btn:hover {
    background: #133b6d;
  }
  .fp-btn:active {
    transform: translateY(1px);
  }
  .fp-back {
    margin: 20px 0 0;
    font-size: 14px;
    text-align: center;
  }
  .fp-back a {
    color: #E86A24;
    font-weight: 600;
    text-decoration: none;
  }
  .fp-back a:hover {
    text-decoration: underline;
  }
</style>

<main class="fp-card">
  <a class="fp-logo" href="${ctx}/login" aria-label="SkillBridge">
    <svg viewBox="0 0 650 150" style="height: 44px; width: 190px; display: block;">
      <path d="M180 12 Q183 34 203 37 Q183 40 180 62 Q177 40 157 37 Q177 34 180 12 Z" fill="#E86A24"/>
      <path d="M22 115 C68 55, 148 42, 205 72 C152 54, 82 68, 42 115 Z" fill="#0B2545"/>
      <path d="M62 115 C100 68, 165 62, 222 86 C172 74, 118 82, 88 115 Z" fill="#1D70B8"/>
      <path d="M132 103 C165 86, 208 88, 240 105 C208 96, 172 96, 146 107 Z" fill="#2A85D0"/>
      <text x="255" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="bold" font-size="78" fill="#0B2545" letter-spacing="-1">Skill</text>
      <text x="415" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="normal" font-size="78" fill="#0B2545" letter-spacing="-1">Bridge</text>
    </svg>
  </a>

  <h1 class="fp-title">Quên mật khẩu?</h1>
  <p class="fp-sub">Nhập địa chỉ email đã đăng ký để nhận mã xác thực OTP đặt lại mật khẩu.</p>

  <c:if test="${not empty error}"><div class="alert err"><c:out value="${error}"/></div></c:if>
  <c:if test="${not empty info}"><div class="alert ok"><c:out value="${info}"/></div></c:if>

  <form class="fp-form" method="post" action="${ctx}/forgot-password" autocomplete="on">
    <input type="hidden" name="_csrf" value="${csrf}">

    <div class="fp-field">
      <label class="fp-label" for="fpEmail">Email đăng ký</label>
      <div class="fp-input-wrap">
        <svg class="ic"><use href="#i-mail"/></svg>
        <input id="fpEmail"
               type="email"
               name="email"
               value="<c:out value='${not empty email ? email : param.email}'/>"
               placeholder="name@gmail.com"
               autocomplete="email"
               required
               maxlength="150">
      </div>
    </div>

    <button class="fp-btn" type="submit">Gửi mã xác thực</button>
  </form>

  <p class="fp-back"><a href="${ctx}/login">Quay lại đăng nhập</a></p>
</main>
</body></html>
