<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Xác thực tài khoản" scope="request"/>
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
    <h2 class="serif">Chỉ còn một bước<br>nữa thôi</h2>
  </div>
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
