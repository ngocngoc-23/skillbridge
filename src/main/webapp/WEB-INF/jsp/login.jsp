<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Đăng nhập" scope="request"/>
<%@ include file="auth-head.jspf" %>
<main class="login">
  <a class="a-logo" href="${ctx}/home" style="display: inline-flex; align-items: center; justify-content: center;">
  <svg viewBox="0 0 650 150" style="height: 54px; width: auto; max-width: 100%; display: block;">
    <path d="M180 12 Q183 34 203 37 Q183 40 180 62 Q177 40 157 37 Q177 34 180 12 Z" fill="#E86A24"/>
    <path d="M22 115 C68 55, 148 42, 205 72 C152 54, 82 68, 42 115 Z" fill="#0B2545"/>
    <path d="M62 115 C100 68, 165 62, 222 86 C172 74, 118 82, 88 115 Z" fill="#1D70B8"/>
    <path d="M132 103 C165 86, 208 88, 240 105 C208 96, 172 96, 146 107 Z" fill="#2A85D0"/>
    <text x="255" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="bold" font-size="78" fill="#0B2545" letter-spacing="-1">Skill</text>
    <text x="415" y="110" font-family="Arial, Helvetica, sans-serif" font-weight="normal" font-size="78" fill="#0B2545" letter-spacing="-1">Bridge</text>
  </svg>
</a>
  <h1 class="serif">Chào mừng bạn tham gia !</h1>
  <p class="sub">Đăng nhập để tiếp tục hành trình tìm việc</p>
  <c:if test="${not empty error}"><div class="alert err"><c:out value="${error}"/></div></c:if>
  <c:if test="${not empty info}"><div class="alert ok"><c:out value="${info}"/></div></c:if>
  <form method="post" action="${ctx}/login">
    <input type="hidden" name="_csrf" value="${csrf}">
    <label class="pill-in"><svg class="ic"><use href="#i-mail"/></svg><input type="email" name="email" value="<c:out value='${not empty email ? email : rememberEmail}'/>" placeholder="E-mail" required maxlength="150" autofocus></label>
    <label class="pill-in"><svg class="ic"><use href="#i-lock"/></svg><input id="pw" type="password" name="password" placeholder="Mật khẩu" required maxlength="72"><button type="button" class="eye" data-toggle-password="pw" aria-label="Hiện mật khẩu"><svg class="ic"><use href="#i-eye"/></svg></button></label>
    <div class="row-between"><label class="chk"><input type="checkbox" name="rememberMe" <c:if test="${not empty rememberEmail}">checked</c:if>> Ghi nhớ email</label><a href="${ctx}/forgot-password" class="muted">Quên mật khẩu?</a></div>
    <button class="btn btn-navy pill-btn" type="submit">Đăng nhập</button>
  </form>
  <p class="alt">Bạn chưa có tài khoản? <a href="${ctx}/register">Đăng ký ngay</a></p>
</main>
</body></html>
