<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Đặt lại mật khẩu" scope="request"/>
<%@ include file="auth-head.jspf" %>
<main class="login auth-extra">
  <a class="a-logo" href="${ctx}/login"><strong>SkillBridge</strong></a>
  <h1 class="serif">Đặt mật khẩu mới</h1>
  <p class="sub">Nhập mã OTP gửi đến <b><c:out value="${email}"/></b> và mật khẩu mới.</p>
  <c:if test="${not empty error}"><div class="alert err"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${ctx}/reset-password">
    <input type="hidden" name="_csrf" value="${csrf}">
    <input class="box-in otp" type="text" name="code" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" placeholder="Mã OTP 6 số" required>
    <div class="password-field"><input class="box-in" id="newPassword" type="password" name="password" placeholder="Mật khẩu mới" required minlength="8" maxlength="72"><button type="button" class="eye" data-toggle-password="newPassword" aria-label="Hiện mật khẩu"><svg class="ic"><use href="#i-eye"/></svg></button></div>
    <div class="password-field"><input class="box-in" id="confirmPassword" type="password" name="confirm" placeholder="Xác nhận mật khẩu mới" required minlength="8" maxlength="72"><button type="button" class="eye" data-toggle-password="confirmPassword" aria-label="Hiện mật khẩu"><svg class="ic"><use href="#i-eye"/></svg></button></div>
    <button class="btn btn-navy pill-btn" type="submit">Cập nhật mật khẩu</button>
  </form>
  <p class="alt"><a href="${ctx}/forgot-password">Gửi mã khác</a> · <a href="${ctx}/login">Đăng nhập</a></p>
</main>
</body></html>
