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

      <img
        src="${ctx}/assets/img/gemini-svg.svg"
        alt="Gợi ý việc làm phù hợp"
        class="suggest-hero-img"
      >
    </section>

    <section class="panel">
      <form class="searchbar sb-search-bar suggest-sb" method="get" action="${ctx}/suggest">
        <div class="field">
          <svg class="ic sm"><use href="#i-search"/></svg>
          <input
            type="text"
            name="q"
            value="<c:out value='${param.q}'/>"
            placeholder="Tìm vị trí, kỹ năng, doanh nghiệp..."
          >
        </div>

        <div class="field">
          <select name="industry" aria-label="Ngành nghề">
            <option value="">Tất cả ngành nghề</option>
            <c:forEach items="${industries}" var="indItem">
              <option value="${indItem.key}" ${industry == indItem.key ? 'selected' : ''}>
                <c:out value="${indItem.value}"/>
              </option>
            </c:forEach>
          </select>
        </div>

        <div class="field">
          <svg class="ic sm"><use href="#i-map-pin"/></svg>
          <select name="location" aria-label="Địa điểm">
            <option value="">Tất cả địa điểm</option>
            <c:forEach items="${locations}" var="loc">
              <option value="${loc.key}" ${param.location == loc.key ? 'selected' : ''}>
                <c:out value="${loc.value}"/>
              </option>
            </c:forEach>
          </select>
        </div>

        <div class="field">
          <select name="workType" aria-label="Hình thức làm việc">
            <option value="">Hình thức làm việc</option>
            <option value="INTERNSHIP" ${param.workType == 'INTERNSHIP' ? 'selected' : ''}>Thực tập</option>
            <option value="FULL_TIME" ${param.workType == 'FULL_TIME' ? 'selected' : ''}>Toàn thời gian</option>
            <option value="PART_TIME" ${param.workType == 'PART_TIME' ? 'selected' : ''}>Bán thời gian</option>
            <option value="REMOTE" ${param.workType == 'REMOTE' ? 'selected' : ''}>Làm việc từ xa</option>
          </select>
        </div>

        <div class="field">
          <select name="minScore" aria-label="Độ phù hợp tối thiểu">
            <option value="">Mọi mức phù hợp</option>
            <option value="50" ${param.minScore == '50' ? 'selected' : ''}>Từ 50% trở lên</option>
            <option value="70" ${param.minScore == '70' ? 'selected' : ''}>Từ 70% trở lên</option>
            <option value="85" ${param.minScore == '85' ? 'selected' : ''}>Từ 85% trở lên</option>
          </select>
        </div>

        <button type="submit" class="btn btn-orange">Tìm kiếm</button>
        <c:if test="${not empty param.q or not empty param.location or not empty param.workType or not empty param.minScore}">
          <a href="${ctx}/suggest?industry=${industry}" class="btn btn-ghost-b">Đặt lại</a>
        </c:if>
      </form>

      <div class="list">
        <c:forEach items="${jobs}" var="j">
          <%@ include file="job-row-suggest.jspf" %>
        </c:forEach>
        <c:if test="${empty jobs}">
          <p class="empty">Chưa có việc làm phù hợp với điều kiện lọc hiện tại.</p>
        </c:if>
      </div>
    </section>
  </div>
</div>

<%@ include file="footer.jspf" %>