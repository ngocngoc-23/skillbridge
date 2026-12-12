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
      <div class="sec-head" id="job-list-head">
        <h2>Việc làm nổi bật</h2>
      </div>
      <div class="list">
        <c:forEach items="${jobs}" var="j"><%@ include file="job-row.jspf" %></c:forEach>
        <c:if test="${empty jobs}"><p class="empty">Hiện chưa có tin tuyển dụng.</p></c:if>
      </div>

      <div class="sb-pagination" id="jobPagination" aria-label="Phân trang việc làm">
        <button type="button" class="sb-page-btn" id="btnPrevPage" aria-label="Trang trước" title="Trang trước">
          <span>‹</span>
        </button>
        <div class="sb-page-status">
          <strong id="currentPageNum"><c:out value="${not empty currentPage ? currentPage : 1}"/></strong>
          <span class="sb-page-sep">/</span>
          <span id="totalPageNum"><c:out value="${not empty totalPages ? totalPages : 1}"/></span>
        </div>
        <button type="button" class="sb-page-btn" id="btnNextPage" aria-label="Trang sau" title="Trang sau">
          <span>›</span>
        </button>
      </div>
    </section>
    <aside class="join">
      <h3>Tham gia cộng đồng</h3>
      <p>Kết nối với hàng ngàn ứng viên và doanh nghiệp trên SkillBridge</p>
      <div class="avs"><b>A</b><b>M</b><b>K</b><b>H</b><i>+10k</i></div>
      <a class="btn btn-navy" href="${ctx}/profile?tab=skills">Cập nhật kỹ năng <svg class="ic sm"><use href="#i-arrow"/></svg></a>
    </aside>
  </div>
</div>

<script>
(function () {
  var SCROLL_PAGE_KEY = 'skillbridge_scroll_on_page_change';
  var prevBtn = document.getElementById('btnPrevPage');
  var nextBtn = document.getElementById('btnNextPage');
  var curEl = document.getElementById('currentPageNum');
  var totEl = document.getElementById('totalPageNum');
  var listEl = document.querySelector('.two-col .list');
  var headEl = document.getElementById('job-list-head') || document.querySelector('.two-col .sec-head') || listEl;
  if (!prevBtn || !nextBtn || !curEl || !totEl) return;

  function scrollToSection() {
    if (!headEl) return;
    headEl.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  try {
    if (sessionStorage.getItem(SCROLL_PAGE_KEY) === '1' || window.location.hash === '#job-list-head') {
      sessionStorage.removeItem(SCROLL_PAGE_KEY);
      setTimeout(scrollToSection, 30);
    }
  } catch (e) {}

  var params = new URLSearchParams(window.location.search);
  var urlPage = parseInt(params.get('page') || '1', 10);
  if (isNaN(urlPage) || urlPage < 1) urlPage = 1;

  var serverTotal = parseInt(totEl.textContent.trim() || '1', 10);
  if (isNaN(serverTotal) || serverTotal < 1) serverTotal = 1;

  // Chế độ 1: Backend đã truyền totalPages > 1 hoặc URL đang có tham số ?page=
  if (serverTotal > 1 || params.has('page')) {
    var current = Math.min(urlPage, serverTotal);
    curEl.textContent = current;
    totEl.textContent = serverTotal;
    prevBtn.disabled = current <= 1;
    nextBtn.disabled = current >= serverTotal;

    function goToPage(targetPage) {
      if (targetPage < 1 || targetPage > serverTotal) return;
      try {
        sessionStorage.setItem(SCROLL_PAGE_KEY, '1');
      } catch (e) {}
      params.set('page', String(targetPage));
      window.location.search = params.toString();
    }

    prevBtn.addEventListener('click', function () { goToPage(current - 1); });
    nextBtn.addEventListener('click', function () { goToPage(current + 1); });
    return;
  }

  // Chế độ 2: Phân trang trực tiếp trên danh sách đang render nếu server chưa chia trang
  if (!listEl) return;
  var items = Array.from(listEl.children).filter(function (el) {
    return !el.classList.contains('empty');
  });
  var perPage = 5;
  var totalPages = Math.max(1, Math.ceil(items.length / perPage));
  var page = 1;

  function renderClientPage() {
    var start = (page - 1) * perPage;
    var end = start + perPage;
    items.forEach(function (item, idx) {
      item.style.display = (idx >= start && idx < end) ? '' : 'none';
    });
    curEl.textContent = page;
    totEl.textContent = totalPages;
    prevBtn.disabled = page <= 1;
    nextBtn.disabled = page >= totalPages;
  }

  prevBtn.addEventListener('click', function () {
    if (page > 1) {
      page--;
      renderClientPage();
      scrollToSection();
    }
  });

  nextBtn.addEventListener('click', function () {
    if (page < totalPages) {
      page++;
      renderClientPage();
      scrollToSection();
    }
  });

  renderClientPage();
})();
</script>

<%@ include file="footer.jspf" %>