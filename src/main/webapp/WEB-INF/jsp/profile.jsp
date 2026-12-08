<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Hồ sơ" scope="request"/>
<%@ include file="header.jspf" %>
<div class="wrap pad profile-layout">
  <aside class="side">
    <a href="${ctx}/home"><svg class="ic"><use href="#i-home"/></svg>Dashboard</a>
    <a class="on" href="${ctx}/profile"><svg class="ic"><use href="#i-user"/></svg>Hồ sơ của tôi</a>
    <a href="${ctx}/suggest"><svg class="ic"><use href="#i-brief"/></svg>Cơ hội việc làm</a>
    <a href="#"><svg class="ic"><use href="#i-file"/></svg>Ứng tuyển</a>
    <a href="#"><svg class="ic"><use href="#i-grid"/></svg>Hồ sơ nghề nghiệp</a>
    <a href="#"><svg class="ic"><use href="#i-bell"/></svg>Thông báo</a>
    <a href="#"><svg class="ic"><use href="#i-sliders"/></svg>Cài đặt</a>
  </aside>
  <div>
    <section class="panel prof-head">
      <div class="prof-top"><span class="avatar xl"><c:out value="${fn:substring(candidate.fullName,0,1)}"/></span>
        <div><h1><c:out value="${candidate.fullName}"/></h1><span class="muted">Ứng viên</span></div>
        <div class="prof-actions"><button class="btn btn-blue" type="button" disabled>Cập nhật CV</button><button class="btn btn-ghost-b" type="button" disabled>Chia sẻ</button></div></div>
      <div class="stats"><div><b>08+</b><span>Đơn ứng tuyển</span></div><div><b>01+</b><span>Đã phỏng vấn</span></div><div><b>23</b><span>Đánh giá</span></div><div><b>23</b><span>Chứng chỉ</span></div></div>
    </section>
    <div class="tabs-line">
      <a class="${tab=='basic'?'on':''}" href="${ctx}/profile">Thông tin cơ bản</a>
      <a class="dis" href="#">Kinh nghiệm</a>
      <a class="${tab=='skills'?'on':''}" href="${ctx}/profile?tab=skills">Kỹ năng</a>
      <a class="dis" href="#">Dự án</a>
    </div>
    <c:if test="${not empty info}"><div class="alert ok"><c:out value="${info}"/></div></c:if>
    <c:choose>
    <c:when test="${tab=='skills'}">
      <form class="panel" method="post" action="${ctx}/profile?tab=skills">
        <input type="hidden" name="_csrf" value="${csrf}">
        <div class="sec-head"><h3>Kỹ năng của bạn</h3></div>
        <p class="muted">Chọn mức thành thạo từ 0 đến 5. Để trống nghĩa là <b>chưa khai báo</b> (khác với mức 0). Kỹ năng này được dùng để tính độ phù hợp với từng tin tuyển dụng.</p>
        <div class="skill-grid">
        <c:forEach items="${skillList}" var="s"><label class="skill-edit"><span><c:out value="${s.name}"/></span>
          <select name="level_${s.id}"><option value="">Chưa khai báo</option>
            <c:forEach begin="0" end="5" var="i"><option value="${i}" ${s.level!=null && s.level==i?'selected':''}>Mức ${i}</option></c:forEach></select></label></c:forEach>
        </div>
        <button class="btn btn-orange" type="submit">Lưu kỹ năng</button>
      </form>
    </c:when>
    <c:otherwise>
      <section class="panel"><div class="sec-head"><h3>Thông tin cá nhân</h3></div>
        <dl class="kv"><dt>Họ và tên</dt><dd><c:out value="${candidate.fullName}"/></dd>
        <dt>Email</dt><dd><c:out value="${candidate.email}"/></dd>
        <dt>Ngành học</dt><dd><c:out value="${empty candidate.major ? 'Chưa cập nhật' : candidate.major}"/></dd>
        <dt>Số điện thoại</dt><dd><c:out value="${empty candidate.phone ? 'Chưa cập nhật' : candidate.phone}"/></dd></dl></section>
      <section class="panel"><div class="sec-head"><h3>Danh sách thực tập/việc làm</h3><a href="${ctx}/suggest">Xem tất cả <svg class="ic xs"><use href="#i-arrow"/></svg></a></div>
        <div class="tabs-line sub"><a class="on" href="#">Đang tuyển</a><a class="dis" href="#">Đã hết hạn</a></div>
        <div class="list"><c:forEach items="${openJobs}" var="j">
          <div class="row-job soft"><span class="tile soft sm">${j.initials}</span>
            <div class="rj-main"><a class="rj-title" href="${ctx}/job?id=${j.id}"><c:out value="${j.title}"/></a>
              <div class="rj-sub"><span><svg class="ic xs orange"><use href="#i-pin"/></svg><c:out value="${j.locationName}"/> - <c:out value="${j.workType}"/></span></div></div>
            <span class="pill ${j.daysLeft<=3?'red':(j.daysLeft<=7?'amber':'green')}">Còn ${j.daysLeft} ngày</span>
            <a class="btn btn-outline sm" href="${ctx}/job?id=${j.id}">Xem chi tiết <svg class="ic xs"><use href="#i-arrow"/></svg></a></div>
        </c:forEach></div></section>
    </c:otherwise></c:choose>
  </div>
</div>
<%@ include file="footer.jspf" %>
