<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${job.title}" scope="request"/>
<%@ include file="header.jspf" %>

<div class="wrap pad profile-layout">
  <%@ include file="sidebar.jspf" %>

  <div>
    <section class="panel head-card jd-top-card">
      <div class="tile lg jd-logo-box">${job.initials}</div>

      <div class="jd-top-main">
        <h1><c:out value="${job.title}"/></h1>

        <div class="jd-salary-line">
          <span class="jd-salary-val"><c:out value="${job.salaryText}"/></span>
          <span class="jd-co-inline"><span class="chip orange">Cty</span> <c:out value="${job.companyName}"/></span>
        </div>

        <div class="jd-meta-3col">
          <div class="jd-meta-item">
            <div class="jd-meta-ico">
              <svg class="ic sm"><use href="#i-pin"/></svg>
            </div>
            <div>
              <small>Địa điểm</small>
              <strong><c:out value="${job.locationName}"/></strong>
            </div>
          </div>

          <div class="jd-meta-item">
            <div class="jd-meta-ico">
              <svg class="ic sm"><use href="#i-star"/></svg>
            </div>
            <div>
              <small>Hình thức làm việc</small>
              <strong><c:out value="${job.workType}"/></strong>
            </div>
          </div>

          <div class="jd-meta-item">
            <div class="jd-meta-ico">
              <svg class="ic sm"><use href="#i-clock"/></svg>
            </div>
            <div>
              <small>Hạn ứng tuyển</small>
              <strong>Còn ${job.daysLeft} ngày</strong>
            </div>
          </div>
        </div>
      </div>

      <div class="jd-right-group">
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

        <div class="jd-right-actions">
          <button class="btn btn-orange lg-btn jd-apply-ready" type="button" id="btnApplyJob" title="Ứng tuyển thuộc UC06 – ngoài phạm vi module">Ứng tuyển ngay</button>
          <button class="btn btn-outline jd-save-btn ${isSaved ? 'saved' : ''}" type="button" id="btnSaveJob" aria-pressed="${isSaved ? 'true' : 'false'}" title="Lưu tin tuyển dụng">${isSaved ? '♥ Đã lưu tin' : '♡ Lưu tin'}</button>
        </div>
      </div>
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

<script>
  document.querySelectorAll('.sm-tabs a[href^="#"]').forEach(function (link) {
    link.addEventListener('click', function () {
      document.querySelectorAll('.sm-tabs a').forEach(function (a) {
        a.classList.remove('on');
      });
      this.classList.add('on');
    });
  });

  (function () {
    var btnSave = document.getElementById('btnSaveJob');
    if (btnSave) {
      btnSave.addEventListener('click', function () {
        var saved = btnSave.getAttribute('aria-pressed') === 'true';
        var nextState = !saved;
        btnSave.disabled = true;
        fetch('${ctx}/job', {
          method: 'POST',
          headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
          body: 'jobId=${job.id}&action=' + (nextState ? 'save' : 'unsave') + '&_csrf=' + encodeURIComponent('${csrf}')
        })
        .then(function (r) {
          if (!r.ok) throw new Error('HTTP ' + r.status);
          return r.json();
        })
        .then(function (data) {
          if (data && data.ok) {
            var isNowSaved = !!data.saved;
            btnSave.setAttribute('aria-pressed', String(isNowSaved));
            btnSave.classList.toggle('saved', isNowSaved);
            btnSave.textContent = isNowSaved ? '♥ Đã lưu tin' : '♡ Lưu tin';
          } else {
            alert('Không thể lưu tin: ' + (data && data.error ? data.error : 'Lỗi không xác định'));
          }
        })
        .catch(function (err) {
          alert('Lỗi kết nối khi lưu tin: ' + err.message);
        })
        .finally(function () {
          btnSave.disabled = false;
        });
      });
    }

    var btnApply = document.getElementById('btnApplyJob');
    if (btnApply) {
      btnApply.addEventListener('click', function () {
        alert('Tính năng ứng tuyển thuộc UC06 – ngoài phạm vi module hiện tại.');
      });
    }
  })();
</script>

<%@ include file="footer.jspf" %>