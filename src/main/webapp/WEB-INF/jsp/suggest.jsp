<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Gợi ý việc làm" scope="request"/>
<%@ include file="header.jspf" %>

<div class="wrap pad profile-layout">
  <%@ include file="sidebar.jspf" %>

  <div>
    <section class="suggest-hero">
      <div>
        <h1>Việc làm phù hợp với bạn</h1>
        <p>Dựa trên kỹ năng và kinh nghiệm của bạn</p>
      </div>
      <div class="ring lg" style="--p:${top}">
        <span><b>${top}%</b><small>ĐỘ PHÙ HỢP</small></span>
      </div>
    </section>

    <section class="panel">
      <div class="tabs-pill">
        <a class="${empty industry?'on':''}" href="${ctx}/suggest">Tất cả</a>
        <c:forEach items="${industries}" var="e">
          <a class="${industry==e.key?'on':''}" href="${ctx}/suggest?industry=${e.key}"><c:out value="${e.value}"/></a>
        </c:forEach>
        <span class="sort"><svg class="ic xs"><use href="#i-sliders"/></svg> Tự động sắp xếp</span>
      </div>

      <div class="list">
        <c:forEach items="${jobs}" var="j">
          <%@ include file="job-row-suggest.jspf" %>
        </c:forEach>
        <c:if test="${empty jobs}">
          <p class="empty">Chưa có tin trong ngành này.</p>
        </c:if>
      </div>
    </section>
  </div>
</div>

<%@ include file="footer.jspf" %>