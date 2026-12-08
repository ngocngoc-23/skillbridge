<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Trang chủ" scope="request"/>
<%@ include file="header.jspf" %>
<section class="hero">
  <img class="hero-img" src="${ctx}/assets/img/hero.svg" alt="">
  <div class="hero-txt">
    <span class="badge-top">🔥 Kết nối tài năng · Kiến tạo tương lai</span>
    <h1>SkillBridge<br>Kết nối thực tập sinh<br>với doanh nghiệp<br><em>theo năng lực thực tế</em></h1>
    <p>Khám phá cơ hội thực tập, việc làm phù hợp với kỹ năng của bạn, đồng thời giúp doanh nghiệp tìm kiếm ứng viên chất lượng.</p>
  </div>
</section>
<div class="wrap">
  <%@ include file="search-form.jspf" %>
  <div class="two-col">
    <section>
      <div class="sec-head"><h2>Việc làm nổi bật</h2><a href="${ctx}/suggest">Xem tất cả <svg class="ic xs"><use href="#i-arrow"/></svg></a></div>
      <div class="list"><c:forEach items="${jobs}" var="j"><%@ include file="job-row.jspf" %></c:forEach>
      <c:if test="${empty jobs}"><p class="empty">Hiện chưa có tin tuyển dụng.</p></c:if></div>
    </section>
    <aside class="join"><h3>Tham gia cộng đồng</h3><p>Kết nối với hàng ngàn ứng viên và doanh nghiệp trên SkillBridge</p>
      <div class="avs"><b>A</b><b>M</b><b>K</b><b>H</b><i>+10k</i></div>
      <a class="btn btn-navy" href="${ctx}/profile?tab=skills">Cập nhật kỹ năng <svg class="ic sm"><use href="#i-arrow"/></svg></a></aside>
  </div>
</div>
<%@ include file="footer.jspf" %>
