<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${job.title}" scope="request"/>
<%@ include file="header.jspf" %>

<div class="wrap pad profile-layout">
  <%@ include file="sidebar.jspf" %>

  <div>
    <section class="panel head-card">
      <div class="tile lg">${job.initials}</div>
      <div class="hc-main">
        <h1><c:out value="${job.title}"/></h1>
        <div class="hc-co"><span class="chip orange">Cty</span> <c:out value="${job.companyName}"/></div>
        <div class="hc-meta">
          <svg class="ic xs ok"><use href="#i-dollar"/></svg> <c:out value="${job.salaryText}"/> • 10 ứng tuyển
          - <svg class="ic xs"><use href="#i-pin"/></svg> <c:out value="${job.locationName}"/> • Còn ${job.daysLeft} ngày
        </div>
      </div>
      <div class="match-box">
        <small>Mức độ phù hợp</small>
        <c:choose>
          <c:when test="${job.match.computed}">
            <b>${job.match.percent}%</b>
            <em>
              <c:choose>
                <c:when test="${job.match.percent>=80}">Đánh giá cao</c:when>
                <c:when test="${job.match.percent>=50}">Khá phù hợp</c:when>
                <c:otherwise>Cần cải thiện</c:otherwise>
              </c:choose>
            </em>
          </c:when>
          <c:otherwise>
            <b>--</b><em>Chưa tính được</em>
          </c:otherwise>
        </c:choose>
      </div>
      <button class="btn btn-orange lg-btn" type="button" disabled title="Ứng tuyển thuộc UC06 – ngoài phạm vi module">Ứng tuyển ngay</button>
    </section>

    <div class="tabs-pill sm-tabs">
      <a class="on" href="#mo-ta">Mô tả</a>
      <a href="#yeu-cau">Yêu cầu</a>
      <a href="#quyen-loi">Quyền lợi</a>
      <a href="#dia-diem">Địa điểm</a>
    </div>

    <div class="detail">
      <div>
        <section class="panel" id="mo-ta">
          <h3>Mô tả công việc</h3>
          <ul class="bul"><c:forEach items="${job.descriptionLines}" var="l"><li><c:out value="${l}"/></li></c:forEach></ul>
        </section>
        <section class="panel" id="yeu-cau">
          <h3>Yêu cầu ứng viên</h3>
          <ul class="bul"><c:forEach items="${job.requirementLines}" var="l"><li><c:out value="${l}"/></li></c:forEach></ul>
        </section>
        <section class="panel" id="quyen-loi">
          <h3>Quyền lợi</h3>
          <ul class="bul"><c:forEach items="${job.benefitLines}" var="l"><li><c:out value="${l}"/></li></c:forEach></ul>
        </section>
        <section class="panel" id="dia-diem">
          <h3>Địa điểm làm việc</h3>
          <p><c:out value="${job.workAddress}"/> · <c:out value="${job.workType}"/></p>
        </section>
      </div>

      <aside>
        <section class="panel">
          <h3>Mức độ phù hợp</h3>
          <c:choose>
            <c:when test="${job.match.computed}">
              <div class="mini-match">
                <div class="ring sm" style="--p:${job.match.percent}"><span><b>${job.match.percent}%</b></span></div>
                <p>Hồ sơ của bạn khớp với <b>${job.match.percent}%</b> yêu cầu tuyển dụng của vị trí này.</p>
              </div>
            </c:when>
            <c:otherwise>
              <p class="notice"><c:out value="${job.match.message}"/></p>
            </c:otherwise>
          </c:choose>
        </section>

        <c:if test="${job.match.computed}">
          <section class="panel">
            <h3>Kỹ năng phù hợp</h3>
            <c:forEach items="${job.match.details}" var="d" varStatus="st">
              <div class="skill-row">
                <span>
                  <i class="sdot d${st.index % 3}"></i><c:out value="${d.skillName}"/>
                  <small class="lv">yêu cầu ${d.requiredLevel}/5 · trọng số ${d.weight}%<c:if test="${d.candidateLevel!=null}"> · bạn ${d.candidateLevel}/5</c:if></small>
                </span>
                <c:choose>
                  <c:when test="${d.status=='DONE'}"><b class="st ok">Khớp</b></c:when>
                  <c:when test="${d.status=='NOT_DONE'}"><b class="st warn">Chưa đạt</b></c:when>
                  <c:otherwise><b class="st na">Chưa có dữ liệu</b></c:otherwise>
                </c:choose>
              </div>
            </c:forEach>
            <a class="link-sm" href="${ctx}/profile?tab=skills">Cập nhật kỹ năng của bạn →</a>
          </section>
        </c:if>
      </aside>
    </div>
  </div>
</div>

<%@ include file="footer.jspf" %>