<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Kết quả tìm kiếm" scope="request"/>
<%@ include file="header.jspf" %>
<div class="wrap pad">
  <%@ include file="search-form.jspf" %>
  <div class="sec-head"><h2>Kết quả tìm kiếm <small>(${fn:length(jobs)} tin)</small><c:if test="${not empty skill}"> – kỹ năng: <c:out value="${skill}"/></c:if></h2></div>
  <div class="list"><c:forEach items="${jobs}" var="j"><%@ include file="job-row.jspf" %></c:forEach>
  <c:if test="${empty jobs}"><p class="empty">Không tìm thấy tin phù hợp. Hãy thử bỏ bớt bộ lọc.</p></c:if></div>
</div>
<%@ include file="footer.jspf" %>
