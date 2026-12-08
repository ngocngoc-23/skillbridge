<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Xác thực tài khoản" scope="request"/>
<%@ include file="auth-head.jspf" %>
<div class="split">
  <div class="split-l"><img class="a-logo" src="${ctx}/assets/img/logo.svg" alt="SkillBridge"><h2 class="serif">Chỉ còn một bước<br>nữa thôi</h2></div>
  <div class="split-r"><div class="card-r">
    <h1 class="serif">Xác thực email</h1><p class="sub">Mã 6 số đã gửi đến <b><c:out value="${email}"/></b></p>
    <c:if test="${not empty error}"><div class="alert err"><c:out value="${error}"/></div></c:if>
    <c:if test="${not empty info}"><div class="alert ok"><c:out value="${info}"/></div></c:if>
    <form method="post" action="${ctx}/verify">
      <input type="hidden" name="_csrf" value="${csrf}">
      <input class="box-in otp" type="text" name="code" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" placeholder="••••••" required autofocus>
      <button class="btn btn-navy pill-btn" type="submit">Xác nhận</button>
    </form>
    <form method="post" action="${ctx}/verify"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="resend">
      <button class="linkbtn" type="submit">Gửi lại mã</button></form>
  </div></div>
</div>
</body></html>
