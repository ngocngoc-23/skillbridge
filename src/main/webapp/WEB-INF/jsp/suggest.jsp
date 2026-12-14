<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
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

      <div class="suggest-avg-card" aria-label="Thống kê mức độ phù hợp trung bình">
        <div class="ring suggest-avg-ring" style="--p:${avgMatch}; --c:${avgMatch >= 70 ? '#059669' : (avgMatch >= 40 ? '#2563eb' : '#f97316')}">
          <span>
            <b>${avgMatch}%</b>
            <small>TRUNG BÌNH</small>
          </span>
        </div>
        <span class="suggest-avg-label">Mức độ phù hợp trung bình</span>
      </div>
    </section>

    <section class="panel">
      <form class="searchbar sb-search-bar suggest-sb" id="suggestSearchForm" method="get" action="${ctx}/suggest">
        <input type="hidden" name="sort" value="${sort}">
        <div class="field sb-combo" data-combo="q">
          <svg class="ic"><use href="#i-search"/></svg>
          <input
            type="text"
            name="q"
            class="sb-combo-input"
            value="<c:out value='${param.q}'/>"
            placeholder="Tìm vị trí"
            maxlength="100"
            autocomplete="off"
          >
          <span class="sb-combo-arrow" aria-hidden="true">
            <svg class="ic xs" viewBox="0 0 24 24"><polyline points="6 9 12 15 18 9"/></svg>
          </span>
          <div class="sb-combo-menu">
            <div class="sb-combo-opt" data-value="Toàn thời gian" data-label="Toàn thời gian">Toàn thời gian</div>
            <div class="sb-combo-opt" data-value="Thực tập" data-label="Thực tập">Thực tập</div>
            <div class="sb-combo-opt" data-value="Remote" data-label="Remote">Remote</div>
            <div class="sb-combo-opt" data-value="Hybrid" data-label="Hybrid">Hybrid</div>
            <div class="sb-combo-opt" data-value="Part-time" data-label="Part-time">Part-time</div>
          </div>
        </div>

        <div class="field sb-combo" data-combo="industry">
          <svg class="ic"><use href="#i-grid"/></svg>
          <input type="hidden" name="industry" value="<c:out value='${industry}'/>">
          <c:set var="industryLabel" value=""/>
          <c:forEach items="${industries}" var="indItem">
            <c:if test="${industry == indItem.key}"><c:set var="industryLabel" value="${indItem.value}"/></c:if>
          </c:forEach>
          <input type="text" class="sb-combo-input" value="<c:out value='${industryLabel}'/>" placeholder="Chọn ngành nghề" autocomplete="off">
          <span class="sb-combo-arrow" aria-hidden="true">
            <svg class="ic xs" viewBox="0 0 24 24"><polyline points="6 9 12 15 18 9"/></svg>
          </span>
          <div class="sb-combo-menu">
            <div class="sb-combo-opt ${empty industry ? 'active' : ''}" data-value="" data-label="Tất cả ngành nghề">Tất cả ngành nghề</div>
            <c:forEach items="${industries}" var="indItem">
              <div class="sb-combo-opt ${industry == indItem.key ? 'active' : ''}" data-value="<c:out value='${indItem.key}'/>" data-label="<c:out value='${indItem.value}'/>">
                <c:out value="${indItem.value}"/>
              </div>
            </c:forEach>
          </div>
        </div>

        <div class="field sb-combo" data-combo="location">
          <svg class="ic"><use href="#i-pin"/></svg>
          <input type="hidden" name="location" value="<c:out value='${param.location}'/>">
          <c:set var="locationLabel" value=""/>
          <c:forEach items="${locations}" var="loc">
            <c:if test="${param.location == loc.value}"><c:set var="locationLabel" value="${loc.value}"/></c:if>
          </c:forEach>
          <input type="text" class="sb-combo-input" value="<c:out value='${locationLabel}'/>" placeholder="Chọn địa điểm" autocomplete="off">
          <span class="sb-combo-arrow" aria-hidden="true">
            <svg class="ic xs" viewBox="0 0 24 24"><polyline points="6 9 12 15 18 9"/></svg>
          </span>
          <div class="sb-combo-menu">
            <div class="sb-combo-opt ${empty param.location ? 'active' : ''}" data-value="" data-label="Tất cả địa điểm">Tất cả địa điểm</div>
            <c:forEach items="${locations}" var="loc">
              <div class="sb-combo-opt ${param.location == loc.value ? 'active' : ''}" data-value="<c:out value='${loc.value}'/>" data-label="<c:out value='${loc.value}'/>">
                <c:out value="${loc.value}"/>
              </div>
            </c:forEach>
          </div>
        </div>

        <button type="submit" class="btn btn-orange">
          <svg class="ic sm"><use href="#i-search"/></svg> Tìm kiếm
        </button>
        <c:if test="${not empty param.q or not empty param.industry or not empty param.location}">
          <a href="${ctx}/suggest?industry=&amp;sort=${sort}" class="btn btn-ghost-b">Đặt lại</a>
        </c:if>
      </form>

      <c:if test="${not empty jobs}">
        <c:url var="toggleSortUrl" value="/suggest">
          <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}"/></c:if>
          <c:param name="industry" value="${not empty industry ? industry : ''}"/>
          <c:if test="${not empty param.location}"><c:param name="location" value="${param.location}"/></c:if>
          <c:param name="sort" value="${sort == 'asc' ? 'desc' : 'asc'}"/>
        </c:url>
        <div class="suggest-list-head">
          <span>
            Đề xuất <strong>${fn:length(jobs)}</strong> việc làm phù hợp
            <c:if test="${not empty industry and allPositiveCount > fn:length(jobs)}">
              · <a href="${ctx}/suggest?industry=&amp;sort=${sort}" class="link-sm">Xem tất cả ngành nghề (${allPositiveCount})</a>
            </c:if>
          </span>
          <a href="${toggleSortUrl}"
             id="suggestSortToggle"
             data-sort="${sort}"
             class="suggest-sort-toggle"
             title="${sort == 'asc' ? 'Đang sắp xếp từ thấp lên cao — bấm để đổi sang cao xuống thấp' : 'Đang sắp xếp từ cao xuống thấp — bấm để đổi sang thấp lên cao'}">
            <span>Sắp xếp theo % phù hợp</span>
            <span class="suggest-sort-arrow" aria-hidden="true">${sort == 'asc' ? '↑' : '↓'}</span>
          </a>
        </div>
      </c:if>

      <div class="list" id="suggestJobList">
        <c:forEach items="${jobs}" var="j">
          <%@ include file="job-row-suggest.jspf" %>
        </c:forEach>
        <c:if test="${empty jobs}">
          <div class="suggest-empty-box">
            <c:choose>
              <c:when test="${not hasSkills}">
                <p class="empty">Bạn chưa đánh giá kỹ năng nào. Hãy cập nhật kỹ năng để hệ thống tính % phù hợp và đề xuất việc làm.</p>
                <a href="${ctx}/profile?tab=skills" class="btn btn-orange sm">Cập nhật kỹ năng ngay</a>
              </c:when>
              <c:otherwise>
                <p class="empty">Chưa có việc làm phù hợp với điều kiện lọc hiện tại.</p>
                <c:if test="${not empty industry or not empty param.q or not empty param.location or not empty param.workType or not empty param.minScore}">
                  <a href="${ctx}/suggest?industry=" class="btn btn-outline sm">Xem tất cả việc làm phù hợp</a>
                </c:if>
              </c:otherwise>
            </c:choose>
          </div>
        </c:if>
      </div>
    </section>
  </div>
</div>

<script>
(function () {
  var form = document.getElementById('suggestSearchForm');
  if (!form) return;

  function normalizeVi(str) {
    return String(str || '')
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .replace(/đ/g, 'd')
      .trim();
  }

  var comboApis = [];

  form.querySelectorAll('.sb-combo').forEach(function (combo) {
    var comboType = combo.dataset.combo;
    var isFreeText = comboType === 'q';
    var hiddenInput = isFreeText ? null : combo.querySelector('input[type="hidden"]');
    var textInput = combo.querySelector('.sb-combo-input');
    var menu = combo.querySelector('.sb-combo-menu');
    var opts = menu ? Array.from(menu.querySelectorAll('.sb-combo-opt')) : [];
    var justFocusedByClick = false;

    function selectOption(opt) {
      if (!opt) return;
      var val = opt.dataset.value || '';
      var lbl = opt.dataset.label || '';
      if (hiddenInput) hiddenInput.value = val;
      textInput.value = val === '' && !isFreeText ? '' : lbl;
      opts.forEach(function (o) { o.classList.remove('active'); });
      if (val !== '') opt.classList.add('active');
      combo.classList.remove('open');
    }

    function resolveTypedValue() {
      if (isFreeText || !hiddenInput) return;
      if (hiddenInput.value) return;

      var raw = textInput.value.trim();
      if (!raw) return;

      var normRaw = normalizeVi(raw);
      var matchedOpt = opts.find(function (o) {
        var val = o.dataset.value || '';
        var lbl = normalizeVi(o.dataset.label || o.textContent);
        return val !== '' && (lbl === normRaw || lbl.startsWith(normRaw));
      });

      if (matchedOpt) {
        selectOption(matchedOpt);
      } else {
        textInput.value = '';
        hiddenInput.value = '';
      }
    }

    function filterOptions(showAllOptions) {
      var rawKw = showAllOptions ? '' : textInput.value.trim();
      var normKw = normalizeVi(rawKw);
      var visibleCount = 0;

      opts.forEach(function (o) { o.classList.remove('active'); });

      opts.forEach(function (opt) {
        var val = opt.dataset.value || '';
        var normTxt = normalizeVi(opt.dataset.label || opt.textContent);
        var match = false;

        if (normKw === '') {
          match = true;
          if (hiddenInput && hiddenInput.value && val === hiddenInput.value) {
            opt.classList.add('active');
          }
        } else if (isFreeText) {
          match = normTxt.startsWith(normKw);
          if (match) opt.classList.add('active');
        } else {
          match = (val !== '') && normTxt.startsWith(normKw);
        }

        opt.style.display = match ? '' : 'none';
        if (match) visibleCount++;
      });

      return visibleCount;
    }

    function openMenu(showAllOptions) {
      form.querySelectorAll('.sb-combo.open').forEach(function (other) {
        if (other !== combo) other.classList.remove('open');
      });
      var count = filterOptions(!!showAllOptions);
      if (count > 0 || !isFreeText) {
        combo.classList.add('open');
      } else {
        combo.classList.remove('open');
      }
    }

    textInput.addEventListener('mousedown', function () {
      justFocusedByClick = true;
    });

    textInput.addEventListener('focus', function () {
      openMenu(true);
      if (textInput.value.trim() !== '') {
        setTimeout(function () {
          if (document.activeElement === textInput) textInput.select();
        }, 0);
      }
    });

    textInput.addEventListener('click', function () {
      if (justFocusedByClick) {
        justFocusedByClick = false;
        return;
      }
      openMenu(true);
    });

    textInput.addEventListener('input', function () {
      if (hiddenInput) hiddenInput.value = '';
      openMenu(false);
    });

    textInput.addEventListener('keydown', function (e) {
      if (
        !e.ctrlKey && !e.metaKey && !e.altKey &&
        e.key.length === 1 &&
        hiddenInput && hiddenInput.value &&
        textInput.selectionStart === 0 &&
        textInput.selectionEnd === textInput.value.length
      ) {
        hiddenInput.value = '';
      }

      if (e.key !== 'Enter') return;

      if (!isFreeText) {
        var firstVisible = opts.find(function (o) {
          return o.style.display !== 'none' && (o.dataset.value || '') !== '';
        });
        if (firstVisible && textInput.value.trim() !== '') {
          e.preventDefault();
          selectOption(firstVisible);
        }
      }
    });

    opts.forEach(function (opt) {
      opt.addEventListener('mousedown', function (e) {
        e.preventDefault();
        selectOption(opt);
      });
    });

    textInput.addEventListener('blur', function () {
      setTimeout(function () {
        if (!combo.contains(document.activeElement)) {
          combo.classList.remove('open');
          resolveTypedValue();
        }
      }, 120);
    });

    comboApis.push({ resolveTypedValue: resolveTypedValue });
  });

  form.addEventListener('submit', function () {
    comboApis.forEach(function (api) { api.resolveTypedValue(); });
  });

  document.addEventListener('click', function (e) {
    if (!e.target.closest('.sb-combo')) {
      form.querySelectorAll('.sb-combo.open').forEach(function (combo) {
        combo.classList.remove('open');
      });
    }
  });

  var sortBtn = document.getElementById('suggestSortToggle');
  var jobList = document.getElementById('suggestJobList');
  var sortHidden = form.querySelector('input[name="sort"]');
  if (sortBtn && jobList) {
    sortBtn.addEventListener('click', function (e) {
      e.preventDefault();
      var currentSort = sortBtn.getAttribute('data-sort') === 'asc' ? 'asc' : 'desc';
      var nextSort = currentSort === 'asc' ? 'desc' : 'asc';

      var cards = Array.from(jobList.querySelectorAll('.suggest-job-card'));
      cards.sort(function (a, b) {
        var aTxt = (a.querySelector('.suggest-match-badge strong') || {}).textContent || '0';
        var bTxt = (b.querySelector('.suggest-match-badge strong') || {}).textContent || '0';
        var aPct = parseInt(aTxt.replace(/[^0-9-]/g, ''), 10) || 0;
        var bPct = parseInt(bTxt.replace(/[^0-9-]/g, ''), 10) || 0;
        return nextSort === 'asc' ? (aPct - bPct) : (bPct - aPct);
      });
      cards.forEach(function (card) {
        jobList.appendChild(card);
      });

      sortBtn.setAttribute('data-sort', nextSort);
      var arrowEl = sortBtn.querySelector('.suggest-sort-arrow');
      if (arrowEl) arrowEl.textContent = nextSort === 'asc' ? '↑' : '↓';
      sortBtn.title = nextSort === 'asc'
        ? 'Đang sắp xếp từ thấp lên cao — bấm để đổi sang cao xuống thấp'
        : 'Đang sắp xếp từ cao xuống thấp — bấm để đổi sang thấp lên cao';
      if (sortHidden) sortHidden.value = nextSort;
    });
  }
})();
</script>

<%@ include file="footer.jspf" %>