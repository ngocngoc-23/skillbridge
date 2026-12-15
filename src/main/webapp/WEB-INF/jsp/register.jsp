<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Đăng ký" scope="request"/>
<%@ include file="auth-head.jspf" %>
<div class="split">
  <div class="split-l">
  <a class="a-logo" href="${ctx}/home" style="display: inline-flex; align-items: center; justify-content: center;">
  <svg viewBox="0 0 650 150" style="height: 54px; width: 234px; max-width: 100%; display: block;">
    <path d="M180 12 Q183 34 203 37 Q183 40 180 62 Q177 40 157 37 Q177 34 180 12 Z" fill="#E86A24"/>
    <path d="M22 115 C68 55, 148 42, 205 72 C152 54, 82 68, 42 115 Z" fill="#0B2545"/>
    <path d="M62 115 C100 68, 165 62, 222 86 C172 74, 118 82, 88 115 Z" fill="#1D70B8"/>
    <path d="M132 103 C165 86, 208 88, 240 105 C208 96, 172 96, 146 107 Z" fill="#2A85D0"/>
    <text x="255" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="bold" font-size="78" fill="#0B2545" letter-spacing="-1">Skill</text>
    <text x="415" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="normal" font-size="78" fill="#0B2545" letter-spacing="-1">Bridge</text>
  </svg>
</a>
  <h2 class="serif">Chạm một lần,<br>mở ngàn cơ hội</h2></div>
  <div class="split-r"><div class="card-r">
    <h1 class="serif">Tạo tài khoản</h1><p class="sub">Tham gia ngay</p>
    <c:if test="${not empty error}"><div class="alert err"><c:out value="${error}"/></div></c:if>
    <form method="post" action="${ctx}/register">
      <input type="hidden" name="_csrf" value="${csrf}">
      <input class="box-in" type="text" name="fullName" value="<c:out value='${fullName}'/>" placeholder="Họ và tên" required maxlength="100">
      <input class="box-in" type="email" name="email" value="<c:out value='${email}'/>" placeholder="E-mail" required maxlength="150">
      <div class="password-field"><input class="box-in" id="registerPw" type="password" name="password" placeholder="Mật khẩu" required minlength="8" maxlength="72"><button type="button" class="eye" data-toggle-password="registerPw" aria-label="Hiện mật khẩu"><svg class="ic"><use href="#i-eye"/></svg></button></div>
      <div class="password-field"><input class="box-in" id="registerConfirm" type="password" name="confirm" placeholder="Xác nhận mật khẩu" required maxlength="72"><button type="button" class="eye" data-toggle-password="registerConfirm" aria-label="Hiện mật khẩu"><svg class="ic"><use href="#i-eye"/></svg></button></div>
      <label class="chk small"><input type="checkbox" name="terms" required> Tôi đồng ý với Điều khoản dịch vụ và Chính sách bảo mật của SkillBridge</label>
      <button class="btn btn-navy pill-btn" type="submit">Đăng ký</button>
    </form>
    <p class="alt">Bạn đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a></p>
  </div></div>
</div>
</body></html>
