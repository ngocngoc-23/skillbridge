<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Quên mật khẩu" scope="request"/>
<%@ include file="auth-head.jspf" %>
<main class="login auth-extra">
  <a class="a-logo" href="${ctx}/login"><strong>SkillBridge</strong></a>
  <h1 class="serif">Quên mật khẩu?</h1>
  <p class="sub">Nhập email đã đăng ký để nhận mã xác thực đặt lại mật khẩu.</p>
  <c:if test="${not empty error}"><div class="alert err"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${ctx}/forgot-password">
    <input type="hidden" name="_csrf" value="${csrf}">
    <label class="pill-in"><svg class="ic"><use href="#i-mail"/></svg><input type="email" name="email" value="<c:out value='${email}'/>" placeholder="E-mail" required maxlength="150"></label>
    <button class="btn btn-navy pill-btn" type="submit">Gửi mã xác thực</button>
  </form>
  <p class="alt"><a href="${ctx}/login">Quay lại đăng nhập</a></p>
</main>
</body></html>
