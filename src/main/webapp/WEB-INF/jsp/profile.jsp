<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Hồ sơ" scope="request"/>
<%@ include file="header.jspf" %>
<div class="wrap pad profile-layout">
  <%@ include file="sidebar.jspf" %>
  <div>
    <section class="panel prof-head">
      <div class="prof-top">
        <div class="avatar-col">
          <div class="avatar-wrap" title="Đổi ảnh đại diện">
            <label class="avatar-picker" for="profileAvatarFile">
              <img id="profileAvatarImg" src="" alt="Ảnh đại diện" class="avatar-photo" style="display:none;">
              <span id="profileAvatarLetter" class="avatar xl"><c:out value="${fn:substring(candidate.fullName,0,1)}"/></span>
            </label>
            <label for="profileAvatarFile" class="avatar-cam-btn" aria-label="Đổi ảnh đại diện">
              <svg class="ic xs" viewBox="0 0 24 24">
                <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"></path>
                <circle cx="12" cy="13" r="4"></circle>
              </svg>
            </label>
            <input type="file" id="profileAvatarFile" accept="image/*" style="display:none;">
          </div>
          <button type="button" id="btnRemoveAvatar" class="avatar-remove-btn" style="display:none;">Xóa ảnh</button>
        </div>

        <div style="flex:1;min-width:220px;">
          <h1><c:out value="${candidate.fullName}"/></h1>
          <span class="muted">Ứng viên</span>

          <div class="personal-links-box">
            <div id="personalLinksList" class="personal-links-list"></div>
            <div class="personal-links-actions">
              <span id="personalLinkEmpty" class="muted" style="font-size:13.5px;">Chưa có link trang cá nhân / LinkedIn</span>
              <button type="button" id="btnAddPersonalLink" class="btn btn-ghost-b" style="padding:4px 10px;font-size:12px;">+ Dán link cá nhân / LinkedIn</button>
            </div>
            <div id="personalLinkEditor" class="personal-link-editor" style="display:none;">
              <input type="url" id="personalLinkInput" placeholder="https://www.linkedin.com/in/... hoặc GitHub, Portfolio..." style="flex:1;min-width:220px;height:36px;padding:0 12px;border:1px solid #cbd5e1;border-radius:8px;font:inherit;font-size:13.5px;">
              <button type="button" id="btnSavePersonalLink" class="btn btn-blue" style="padding:7px 14px;font-size:13px;">Lưu link</button>
              <button type="button" id="btnCancelPersonalLink" class="btn btn-ghost-b" style="padding:7px 12px;font-size:13px;">Hủy</button>
            </div>
          </div>
        </div>

        <div class="prof-actions">
          <button class="btn btn-blue" type="button" disabled>Cập nhật CV</button>
        </div>
      </div>

      <div class="stats">
        <div><b>1</b><span>Đơn ứng tuyển</span></div>
        <div><b>2</b><span>Đã phỏng vấn</span></div>
        <div><b>3</b><span>Đánh giá</span></div>
        <div><b>23</b><span>Chứng chỉ</span></div>
      </div>
    </section>

    <div class="tabs-line" id="profileMainTabs">
      <a class="${tab!='skills' && param.tab!='experience' ? 'on' : ''}" data-profile-tab="basic" href="${ctx}/profile?tab=basic">Thông tin cơ bản</a>
      <a class="${param.tab=='experience' ? 'on' : ''}" data-profile-tab="experience" href="${ctx}/profile?tab=experience">Kinh nghiệm</a>
      <a class="${tab=='skills' || param.tab=='skills' ? 'on' : ''}" data-profile-tab="skills" href="${ctx}/profile?tab=skills">Kỹ năng</a>
    </div>

    <c:if test="${not empty info}"><div class="alert ok"><c:out value="${info}"/></div></c:if>

    <!-- TAB 1: THÔNG TIN CƠ BẢN -->
    <div id="tabPaneBasic" class="${tab=='skills' || param.tab=='skills' || param.tab=='experience' ? 'is-hidden' : ''}">
      <section class="panel" id="personalInfoPanel">
        <div class="sec-head">
          <h3>Thông tin cá nhân</h3>
          <button type="button" id="btnTogglePersonalInfoEdit" class="btn-edit-info-link">Chỉnh sửa thông tin</button>
        </div>

        <div id="personalInfoNotice" class="info-saved-banner" style="display:none;" role="status" aria-live="polite">
          <span class="info-saved-icon">✓</span>
          <span id="personalInfoNoticeText">Đã lưu thông tin cá nhân!</span>
          <button type="button" id="btnClosePersonalInfoNotice" class="info-saved-close" aria-label="Đóng thông báo">×</button>
        </div>

        <div id="personalInfoView">
          <dl class="kv">
            <dt>Họ và tên</dt>
            <dd id="viewFullName"><c:out value="${candidate.fullName}"/></dd>
            <dt>Email</dt>
            <dd id="viewEmail"><c:out value="${candidate.email}"/></dd>
            <dt>Ngành học</dt>
            <dd id="viewMajor"><c:out value="${empty candidate.major ? 'Chưa cập nhật' : candidate.major}"/></dd>
            <dt>Số điện thoại</dt>
            <dd id="viewPhone"><c:out value="${empty candidate.phone ? 'Chưa cập nhật' : candidate.phone}"/></dd>
          </dl>
        </div>

        <form id="personalInfoForm" method="post" action="${ctx}/profile" style="display:none;">
          <input type="hidden" name="_csrf" value="${csrf}">
          <input type="hidden" name="action" value="updateBasicInfo">
          <dl class="kv edit-kv">
            <dt><label for="inputFullName">Họ và tên</label></dt>
            <dd>
              <input type="text" id="inputFullName" name="fullName" class="info-input"
                     value="<c:out value='${candidate.fullName}'/>" required>
            </dd>

            <dt><label for="inputEmail">Email</label></dt>
            <dd>
              <input type="email" id="inputEmail" name="email" class="info-input info-input-locked"
                     value="<c:out value='${candidate.email}'/>" readonly tabindex="-1"
                     title="Email tài khoản không thể chỉnh sửa">
              <small class="muted" style="display:block;margin-top:4px;font-size:12px;">Email tài khoản cố định, không thể chỉnh sửa.</small>
            </dd>

            <dt><label for="inputMajor">Ngành học</label></dt>
            <dd>
              <input type="text" id="inputMajor" name="major" class="info-input"
                     placeholder="Ví dụ: Công nghệ thông tin"
                     value="<c:out value='${candidate.major}'/>">
            </dd>

            <dt><label for="inputPhone">Số điện thoại</label></dt>
            <dd>
              <input type="tel" id="inputPhone" name="phone" class="info-input"
                     placeholder="Ví dụ: 0901234567"
                     value="<c:out value='${candidate.phone}'/>">
            </dd>
          </dl>

          <div style="display:flex;gap:10px;margin-top:16px;">
            <button type="submit" class="btn btn-orange" style="padding:8px 18px;font-size:13.5px;">Lưu thông tin</button>
            <button type="button" id="btnCancelPersonalInfoEdit" class="btn btn-ghost-b" style="padding:8px 16px;font-size:13.5px;">Hủy</button>
          </div>
        </form>
      </section>

      <section class="panel" id="savedJobsPanel">
        <div class="sec-head">
          <h3>Danh sách việc làm</h3>
        </div>
        <div class="job-sub-tabs" id="savedJobTabs">
          <button type="button" class="job-sub-tab on" data-tab="saved">Đã lưu</button>
          <button type="button" class="job-sub-tab" data-tab="expired">Đã hết hạn</button>
        </div>
        <div class="job-scroll-box" id="jobScrollBox">
          <div class="list" id="savedJobList">
            <c:forEach items="${openJobs}" var="j">
              <div class="row-job soft" data-job-id="${j.id}" data-expired="${j.daysLeft <= 0 ? 'true' : 'false'}">
                <span class="tile soft sm">${j.initials}</span>
                <div class="rj-main">
                  <a class="rj-title" href="${ctx}/job?id=${j.id}"><c:out value="${j.title}"/></a>
                  <div class="rj-sub">
                    <span><svg class="ic xs orange"><use href="#i-pin"/></svg><c:out value="${j.locationName}"/> - <c:out value="${j.workType}"/></span>
                  </div>
                </div>
                <c:choose>
                  <c:when test="${j.daysLeft <= 0}">
                    <span class="pill red">Đã hết hạn</span>
                  </c:when>
                  <c:otherwise>
                    <span class="pill ${j.daysLeft<=3?'red':(j.daysLeft<=7?'amber':'green')}">Còn ${j.daysLeft} ngày</span>
                  </c:otherwise>
                </c:choose>
                <a class="btn btn-outline sm" href="${ctx}/job?id=${j.id}">Xem chi tiết <svg class="ic xs"><use href="#i-arrow"/></svg></a>
              </div>
            </c:forEach>
          </div>
          <p class="empty" id="emptyJobTabMsg" style="display:none;">Không có công việc nào trong mục này.</p>
        </div>
      </section>
    </div>

    <!-- TAB 2: KINH NGHIỆM & FILE DỰ ÁN -->
    <div id="tabPaneExperience" class="${param.tab=='experience' ? '' : 'is-hidden'}">
      <section class="panel" id="experiencePanel">
        <div class="sec-head">
          <h3>Kinh nghiệm &amp; Dự án đã làm</h3>
        </div>

        <div id="expNotice" class="info-saved-banner" style="display:none;" role="status" aria-live="polite">
          <span class="info-saved-icon">✓</span>
          <span id="expNoticeText">Đã cập nhật kinh nghiệm!</span>
          <button type="button" id="btnCloseExpNotice" class="info-saved-close" aria-label="Đóng thông báo">×</button>
        </div>

        <form id="experienceForm" class="exp-form-box">
          <h4 class="exp-sub-title">Thêm cột mốc kinh nghiệm theo thời gian</h4>
          <div class="exp-grid-2">
            <div class="exp-field">
              <label for="expMilestoneDate">Ngày / Tháng / Năm cột mốc</label>
              <input type="date" id="expMilestoneDate" class="info-input" required>
            </div>
            <div class="exp-field">
              <label for="expDuration">Thời gian làm việc / Giai đoạn</label>
              <input type="text" id="expDuration" class="info-input" placeholder="Ví dụ: 06/2025 - 12/2025 (6 tháng) hoặc Năm 2025" required>
            </div>
          </div>

          <div class="exp-field">
            <label for="expRoleTitle">Vị trí / Tên cột mốc</label>
            <input type="text" id="expRoleTitle" class="info-input exp-input-full" placeholder="Ví dụ: Thực tập sinh UI/UX - Công ty ABC">
          </div>

          <div class="exp-field">
            <label for="expDescription">Mô tả kinh nghiệm và kết quả đạt được</label>
            <textarea id="expDescription" class="exp-textarea" rows="4" placeholder="Mô tả chi tiết công việc đã thực hiện, công cụ sử dụng, đóng góp chính..." required></textarea>
          </div>

          <div class="exp-field">
            <label for="expProjectFiles">Tải lên file dự án đã làm (PDF, ZIP, hình ảnh, tài liệu...)</label>
            <input type="file" id="expProjectFiles" class="exp-file-input" multiple accept=".pdf,.doc,.docx,.ppt,.pptx,.zip,.rar,.png,.jpg,.jpeg,.webp">
            <small class="muted exp-hint">Có thể chọn nhiều file đính kèm cho cột mốc này.</small>
          </div>

          <div class="exp-form-actions">
            <button type="submit" class="btn btn-orange">Lưu cột mốc kinh nghiệm</button>
            <button type="reset" id="btnResetExpForm" class="btn btn-ghost-b">Xóa ô nhập</button>
          </div>
        </form>

        <div class="exp-timeline-wrap">
          <h4 class="exp-sub-title">Các cột mốc kinh nghiệm đã ghi</h4>
          <div id="expTimelineList" class="exp-timeline-list"></div>
          <p id="expEmptyMsg" class="empty">Chưa có cột mốc kinh nghiệm nào. Hãy nhập ngày tháng năm, thời gian làm việc và mô tả ở phía trên.</p>
        </div>
      </section>
    </div>

    <!-- TAB 3: KỸ NĂNG -->
    <div id="tabPaneSkills" class="${tab=='skills' || param.tab=='skills' ? '' : 'is-hidden'}">
      <form class="panel" id="skillsForm" method="post" action="${ctx}/profile?tab=skills">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="major" id="selectedMajorHidden" value="">
        <input type="hidden" name="customSkillsJson" id="customSkillsJson" value="[]">

        <div class="sec-head">
          <h3>Kỹ năng của bạn</h3>
        </div>
        <p class="muted">
          Chọn mức thành thạo từ 0 đến 5. Để trống nghĩa là <b>chưa khai báo</b> (khác với mức 0). Kỹ năng này được dùng để tính độ phù hợp với từng tin tuyển dụng.
        </p>

        <div class="skill-major-box">
          <label for="majorComboboxInput" class="skill-major-label">Ngành học của bạn</label>
          <div class="major-combo" id="majorCombobox">
            <div class="major-combo-input-wrap">
              <input type="text"
                     id="majorComboboxInput"
                     class="info-input major-combo-input"
                     placeholder="Nhập hoặc bấm chọn ngành học (vd: Quản trị kinh doanh, CNTT, UI/UX...)"
                     autocomplete="off">
              <button type="button" id="btnClearMajor" class="major-clear-btn" title="Xóa ngành học" aria-label="Xóa ngành học" style="display:none;">×</button>
            </div>
            <div id="majorComboboxMenu" class="major-combo-menu" role="listbox" aria-label="Gợi ý ngành học"></div>
          </div>
        </div>

        <div class="add-custom-skill-box">
          <label for="newCustomSkillName" class="skill-major-label">Tự thêm kỹ năng để đánh giá</label>
          <div class="add-custom-skill-row">
            <input type="text"
                   id="newCustomSkillName"
                   class="info-input add-skill-name-input"
                   placeholder="Nhập tên kỹ năng (vd: Excel nâng cao, Tiếng Anh giao tiếp...)">
            <select id="newCustomSkillLevel" class="add-skill-level-select" aria-label="Mức thành thạo kỹ năng mới">
              <option value="">Chưa khai báo</option>
              <option value="0">Mức 0</option>
              <option value="1">Mức 1</option>
              <option value="2">Mức 2</option>
              <option value="3">Mức 3</option>
              <option value="4">Mức 4</option>
              <option value="5">Mức 5</option>
            </select>
            <button type="button" id="btnAddCustomSkill" class="btn btn-blue add-skill-btn">+ Thêm kỹ năng</button>
          </div>
        </div>

        <div id="recommendedSkillsSection" style="display:none;">
          <div class="skill-group-head">
            <h4>Kỹ năng tối thiểu: <span id="activeMajorHeading"></span></h4>
          </div>
          <div class="skill-grid" id="recommendedSkillGrid"></div>
        </div>

        <div id="customSkillsSection" style="display:none;">
          <div class="skill-group-head">
            <h4>Kỹ năng tự thêm</h4>
          </div>
          <div class="skill-grid" id="customSkillGrid"></div>
        </div>

        <p id="noMajorPrompt" class="empty">
          Hãy nhập hoặc chọn một ngành học ở ô phía trên để hiển thị các kỹ năng tối thiểu cần có.
        </p>

        <div id="skillsWarningNotice" class="alert err" style="display:none;" role="alert">
          Bạn chưa nhập hoặc chọn mức thành thạo kỹ năng nào. Vui lòng đánh giá ít nhất một kỹ năng (từ mức 0 đến mức 5) trước khi lưu.
        </div>

        <div id="skillsSavedNotice" class="info-saved-banner" style="display:none;" role="status" aria-live="polite">
          <span class="info-saved-icon">✓</span>
          <span id="skillsSavedNoticeText">Đã lưu kỹ năng và ngành học!</span>
        </div>

        <div class="skills-submit-action-bar">
          <button class="btn btn-orange" type="submit">Lưu kỹ năng</button>
          <a id="suitableJobsLink"
             class="btn-edit-info-link suitable-jobs-link"
             href="${ctx}/suggest"
             style="display:none;">Việc làm phù hợp →</a>
        </div>
      </form>
    </div>
  </div>
</div>

<script>
(function () {
  var ctxPath = '${ctx}';
  var userKey = '<c:out value="${not empty candidate.email ? candidate.email : candidate.fullName}"/>' || 'default';
  var avatarStorageKey = 'skillbridge_avatar_' + userKey;
  var linksStorageKey = 'skillbridge_profile_links_' + userKey;
  var legacyLinkStorageKey = 'skillbridge_profile_link_' + userKey;
  var infoStorageKey = 'skillbridge_basic_info_' + userKey;
  var expStorageKey = 'skillbridge_experiences_' + userKey;
  var majorStorageKey = 'skillbridge_selected_major_' + userKey;
  var customSkillsStorageKey = 'skillbridge_custom_skills_' + userKey;
  var skillLevelsStorageKey = 'skillbridge_skill_levels_' + userKey;

  /* 0. Chuyển đổi tab Thông tin cơ bản / Kinh nghiệm / Kỹ năng mượt mà */
  var mainTabLinks = document.querySelectorAll('#profileMainTabs a[data-profile-tab]');
  var paneBasic = document.getElementById('tabPaneBasic');
  var paneExp = document.getElementById('tabPaneExperience');
  var paneSkills = document.getElementById('tabPaneSkills');

  function activateProfileTab(tabName, updateUrl) {
    var targetTab = (tabName === 'experience' || tabName === 'skills') ? tabName : 'basic';
    mainTabLinks.forEach(function (a) {
      a.classList.toggle('on', a.getAttribute('data-profile-tab') === targetTab);
    });
    if (paneBasic) {
      paneBasic.classList.toggle('is-hidden', targetTab !== 'basic');
      paneBasic.style.display = targetTab === 'basic' ? 'block' : 'none';
    }
    if (paneExp) {
      paneExp.classList.toggle('is-hidden', targetTab !== 'experience');
      paneExp.style.display = targetTab === 'experience' ? 'block' : 'none';
    }
    if (paneSkills) {
      paneSkills.classList.toggle('is-hidden', targetTab !== 'skills');
      paneSkills.style.display = targetTab === 'skills' ? 'block' : 'none';
    }

    if (updateUrl && window.history && window.history.replaceState) {
      var nextUrl = ctxPath + '/profile?tab=' + targetTab;
      window.history.replaceState({ tab: targetTab }, '', nextUrl);
    }
  }

  mainTabLinks.forEach(function (link) {
    link.addEventListener('click', function (ev) {
      var targetTab = link.getAttribute('data-profile-tab');
      ev.preventDefault();
      activateProfileTab(targetTab, true);
    });
  });

  try {
    var urlParams = new URLSearchParams(window.location.search);
    var queryTab = urlParams.get('tab');
    if (queryTab === 'experience' || queryTab === 'skills' || queryTab === 'basic') {
      activateProfileTab(queryTab, false);
    }
  } catch (e) {}

  /* 1. Ảnh đại diện & Xóa ảnh */
  var avatarFile = document.getElementById('profileAvatarFile');
  var avatarImg = document.getElementById('profileAvatarImg');
  var avatarLetter = document.getElementById('profileAvatarLetter');
  var btnRemoveAvatar = document.getElementById('btnRemoveAvatar');

  function applyAvatar(dataUrl) {
    if (!avatarImg || !avatarLetter) return;
    if (dataUrl) {
      avatarImg.src = dataUrl;
      avatarImg.style.display = 'block';
      avatarLetter.style.display = 'none';
      if (btnRemoveAvatar) btnRemoveAvatar.style.display = 'inline-block';
    } else {
      avatarImg.removeAttribute('src');
      avatarImg.style.display = 'none';
      avatarLetter.style.display = '';
      if (btnRemoveAvatar) btnRemoveAvatar.style.display = 'none';
    }
  }

  try {
    var savedAvatar = localStorage.getItem(avatarStorageKey);
    if (savedAvatar) applyAvatar(savedAvatar);
  } catch (e) {}

  if (avatarFile) {
    avatarFile.addEventListener('change', function () {
      var file = avatarFile.files && avatarFile.files[0];
      if (!file) return;
      if (!file.type || !file.type.startsWith('image/')) {
        alert('Vui lòng chọn tệp hình ảnh hợp lệ.');
        avatarFile.value = '';
        return;
      }
      var reader = new FileReader();
      reader.onload = function (ev) {
        var result = ev.target && ev.target.result;
        if (!result) return;
        applyAvatar(result);
        try {
          localStorage.setItem(avatarStorageKey, result);
        } catch (e) {}
      };
      reader.readAsDataURL(file);
    });
  }

  if (btnRemoveAvatar) {
    btnRemoveAvatar.addEventListener('click', function () {
      applyAvatar('');
      if (avatarFile) avatarFile.value = '';
      try {
        localStorage.removeItem(avatarStorageKey);
      } catch (e) {}
    });
  }

  /* 2. Quản lý nhiều link cá nhân / LinkedIn */
  var linksListEl = document.getElementById('personalLinksList');
  var linkEmptyEl = document.getElementById('personalLinkEmpty');
  var btnAddLink = document.getElementById('btnAddPersonalLink');
  var linkEditor = document.getElementById('personalLinkEditor');
  var linkInput = document.getElementById('personalLinkInput');
  var btnSaveLink = document.getElementById('btnSavePersonalLink');
  var btnCancelLink = document.getElementById('btnCancelPersonalLink');
  var personalLinks = [];

  function normalizeUrl(raw) {
    var val = String(raw || '').trim();
    if (!val) return '';
    if (!/^https?:\/\//i.test(val)) {
      val = 'https://' + val;
    }
    return val;
  }

  function isValidHttpUrl(url) {
    try {
      var parsed = new URL(url);
      return (parsed.protocol === 'http:' || parsed.protocol === 'https:') && parsed.hostname.indexOf('.') !== -1;
    } catch (e) {
      return false;
    }
  }

  function formatLinkLabel(url) {
    try {
      var parsed = new URL(url);
      var host = parsed.hostname.replace(/^www\./i, '');
      var path = parsed.pathname.replace(/\/+$/, '');
      if (host === 'linkedin.com') return 'LinkedIn' + (path ? ' (' + path + ')' : '');
      if (host === 'github.com') return 'GitHub' + (path ? ' (' + path + ')' : '');
      if (host === 'behance.net') return 'Behance' + (path ? ' (' + path + ')' : '');
      if (host === 'dribbble.com') return 'Dribbble' + (path ? ' (' + path + ')' : '');
      if (host === 'facebook.com') return 'Facebook' + (path ? ' (' + path + ')' : '');
      return host + path;
    } catch (e) {
      return url;
    }
  }

  function loadPersonalLinks() {
    try {
      var raw = localStorage.getItem(linksStorageKey);
      if (raw) {
        var arr = JSON.parse(raw);
        if (Array.isArray(arr)) {
          return arr.map(normalizeUrl).filter(isValidHttpUrl);
        }
      }
      var oldSingle = normalizeUrl(localStorage.getItem(legacyLinkStorageKey) || '');
      if (isValidHttpUrl(oldSingle)) {
        localStorage.setItem(linksStorageKey, JSON.stringify([oldSingle]));
        localStorage.removeItem(legacyLinkStorageKey);
        return [oldSingle];
      }
    } catch (e) {}
    return [];
  }

  function savePersonalLinks() {
    try {
      if (personalLinks.length > 0) {
        localStorage.setItem(linksStorageKey, JSON.stringify(personalLinks));
      } else {
        localStorage.removeItem(linksStorageKey);
      }
    } catch (e) {}
  }

  function renderPersonalLinks() {
    if (!linksListEl) return;
    linksListEl.innerHTML = '';

    personalLinks.forEach(function (url, idx) {
      var chip = document.createElement('span');
      chip.className = 'personal-link-chip';

      var anchor = document.createElement('a');
      anchor.href = url;
      anchor.target = '_blank';
      anchor.rel = 'noopener noreferrer';
      anchor.title = url;
      anchor.textContent = formatLinkLabel(url);

      var delBtn = document.createElement('button');
      delBtn.type = 'button';
      delBtn.className = 'personal-link-del';
      delBtn.title = 'Xóa link này';
      delBtn.setAttribute('aria-label', 'Xóa link');
      delBtn.textContent = '×';
      delBtn.addEventListener('click', function () {
        personalLinks.splice(idx, 1);
        savePersonalLinks();
        renderPersonalLinks();
      });

      chip.appendChild(anchor);
      chip.appendChild(delBtn);
      linksListEl.appendChild(chip);
    });

    if (linkEmptyEl) {
      linkEmptyEl.style.display = personalLinks.length === 0 ? 'inline' : 'none';
    }
    if (btnAddLink) {
      btnAddLink.textContent = personalLinks.length === 0 ? '+ Dán link cá nhân / LinkedIn' : '+ Thêm link';
    }
  }

  personalLinks = loadPersonalLinks();
  renderPersonalLinks();

  if (btnAddLink && linkEditor) {
    btnAddLink.addEventListener('click', function () {
      linkEditor.style.display = 'flex';
      if (linkInput) {
        linkInput.value = '';
        linkInput.focus();
      }
    });
  }

  if (btnCancelLink && linkEditor) {
    btnCancelLink.addEventListener('click', function () {
      linkEditor.style.display = 'none';
      if (linkInput) linkInput.value = '';
    });
  }

  function handleSaveNewLink() {
    if (!linkInput || !linkEditor) return;
    var normalized = normalizeUrl(linkInput.value);
    if (!normalized) {
      linkEditor.style.display = 'none';
      return;
    }
    if (!isValidHttpUrl(normalized)) {
      alert('Liên kết không hợp lệ. Vui lòng nhập đúng đường dẫn (ví dụ: https://www.linkedin.com/in/...).');
      linkInput.focus();
      return;
    }
    var exists = personalLinks.some(function (item) {
      return item.toLowerCase() === normalized.toLowerCase();
    });
    if (exists) {
      alert('Liên kết này đã có trong danh sách của bạn.');
      linkInput.focus();
      return;
    }
    personalLinks.push(normalized);
    savePersonalLinks();
    renderPersonalLinks();
    linkInput.value = '';
    linkEditor.style.display = 'none';
  }

  if (btnSaveLink) {
    btnSaveLink.addEventListener('click', handleSaveNewLink);
  }
  if (linkInput) {
    linkInput.addEventListener('keydown', function (ev) {
      if (ev.key === 'Enter') {
        ev.preventDefault();
        handleSaveNewLink();
      }
    });
  }

  /* 3. Chỉnh sửa thông tin cá nhân & thông báo đã lưu */
  var btnEditInfo = document.getElementById('btnTogglePersonalInfoEdit');
  var btnCancelInfo = document.getElementById('btnCancelPersonalInfoEdit');
  var infoView = document.getElementById('personalInfoView');
  var infoForm = document.getElementById('personalInfoForm');
  var inputFullName = document.getElementById('inputFullName');
  var inputEmail = document.getElementById('inputEmail');
  var inputMajor = document.getElementById('inputMajor');
  var inputPhone = document.getElementById('inputPhone');
  var viewFullName = document.getElementById('viewFullName');
  var viewEmail = document.getElementById('viewEmail');
  var viewMajor = document.getElementById('viewMajor');
  var viewPhone = document.getElementById('viewPhone');
  var infoNotice = document.getElementById('personalInfoNotice');
  var infoNoticeText = document.getElementById('personalInfoNoticeText');
  var btnCloseInfoNotice = document.getElementById('btnClosePersonalInfoNotice');
  var infoNoticeTimer = null;
  var lockedEmail = viewEmail ? viewEmail.textContent.trim() : (inputEmail ? inputEmail.value : '');

  function showInfoAlert(message) {
    if (!infoNotice) return;
    if (infoNoticeText) infoNoticeText.textContent = message || 'Đã lưu thông tin cá nhân!';
    infoNotice.style.display = 'flex';
    infoNotice.classList.remove('hide');

    if (infoNoticeTimer) clearTimeout(infoNoticeTimer);
    infoNoticeTimer = setTimeout(function () {
      infoNotice.classList.add('hide');
      setTimeout(function () {
        infoNotice.style.display = 'none';
      }, 250);
    }, 3500);
  }

  if (btnCloseInfoNotice && infoNotice) {
    btnCloseInfoNotice.addEventListener('click', function () {
      if (infoNoticeTimer) clearTimeout(infoNoticeTimer);
      infoNotice.style.display = 'none';
    });
  }

  function applyBasicInfo(data) {
    if (!data) return;
    if (typeof data.fullName === 'string' && data.fullName.trim()) {
      if (viewFullName) viewFullName.textContent = data.fullName.trim();
      if (inputFullName) inputFullName.value = data.fullName.trim();
    }
    if (typeof data.major === 'string') {
      if (viewMajor) viewMajor.textContent = data.major.trim() ? data.major.trim() : 'Chưa cập nhật';
      if (inputMajor) inputMajor.value = data.major.trim();
    }
    if (typeof data.phone === 'string') {
      if (viewPhone) viewPhone.textContent = data.phone.trim() ? data.phone.trim() : 'Chưa cập nhật';
      if (inputPhone) inputPhone.value = data.phone.trim();
    }
  }

  try {
    var savedInfoRaw = localStorage.getItem(infoStorageKey);
    if (savedInfoRaw) {
      var savedInfo = JSON.parse(savedInfoRaw);
      if (savedInfo) {
        var serverMajor = '<c:out value="${fn:escapeXml(candidate.major)}"/>';
        var serverPhone = '<c:out value="${fn:escapeXml(candidate.phone)}"/>';
        var serverName = '<c:out value="${fn:escapeXml(candidate.fullName)}"/>';
        applyBasicInfo({
          fullName: serverName || savedInfo.fullName || '',
          major: serverMajor || savedInfo.major || '',
          phone: serverPhone || savedInfo.phone || ''
        });
      }
    }
  } catch (e) {}

  function enforceEmailLock() {
    if (inputEmail) {
      inputEmail.readOnly = true;
      inputEmail.value = lockedEmail;
    }
  }

  if (btnEditInfo && infoView && infoForm) {
    btnEditInfo.addEventListener('click', function () {
      enforceEmailLock();
      infoView.style.display = 'none';
      infoForm.style.display = 'block';
      btnEditInfo.style.display = 'none';
      if (inputFullName) inputFullName.focus();
    });
  }

  if (btnCancelInfo && infoView && infoForm && btnEditInfo) {
    btnCancelInfo.addEventListener('click', function () {
      infoForm.reset();
      enforceEmailLock();
      infoForm.style.display = 'none';
      infoView.style.display = 'block';
      btnEditInfo.style.display = 'inline-flex';
    });
  }

  if (infoForm) {
    infoForm.addEventListener('submit', function (ev) {
      ev.preventDefault();
      enforceEmailLock();

      var nextData = {
        fullName: inputFullName ? inputFullName.value.trim() : '',
        major: inputMajor ? inputMajor.value.trim() : '',
        phone: inputPhone ? inputPhone.value.trim() : ''
      };

      if (!nextData.fullName) {
        alert('Vui lòng nhập họ và tên.');
        if (inputFullName) inputFullName.focus();
        return;
      }

      applyBasicInfo(nextData);
      try {
        localStorage.setItem(infoStorageKey, JSON.stringify(nextData));
      } catch (e) {}

      infoForm.style.display = 'none';
      infoView.style.display = 'block';
      if (btnEditInfo) btnEditInfo.style.display = 'inline-flex';
      showInfoAlert('Đã lưu thông tin cá nhân!');
    });
  }

  /* 4. Tab Kinh nghiệm: cột mốc ngày/tháng/năm, thời gian làm việc, mô tả & file dự án */
  var expForm = document.getElementById('experienceForm');
  var expDateInput = document.getElementById('expMilestoneDate');
  var expDurationInput = document.getElementById('expDuration');
  var expTitleInput = document.getElementById('expRoleTitle');
  var expDescInput = document.getElementById('expDescription');
  var expFilesInput = document.getElementById('expProjectFiles');
  var expTimelineList = document.getElementById('expTimelineList');
  var expEmptyMsg = document.getElementById('expEmptyMsg');
  var expNotice = document.getElementById('expNotice');
  var expNoticeText = document.getElementById('expNoticeText');
  var btnCloseExpNotice = document.getElementById('btnCloseExpNotice');
  var expNoticeTimer = null;
  var expItems = [];

  function showExpNotice(msg) {
    if (!expNotice) return;
    if (expNoticeText) expNoticeText.textContent = msg || 'Đã lưu cột mốc kinh nghiệm!';
    expNotice.style.display = 'flex';
    expNotice.classList.remove('hide');
    if (expNoticeTimer) clearTimeout(expNoticeTimer);
    expNoticeTimer = setTimeout(function () {
      expNotice.classList.add('hide');
      setTimeout(function () {
        expNotice.style.display = 'none';
      }, 250);
    }, 3500);
  }

  if (btnCloseExpNotice && expNotice) {
    btnCloseExpNotice.addEventListener('click', function () {
      if (expNoticeTimer) clearTimeout(expNoticeTimer);
      expNotice.style.display = 'none';
    });
  }

  function formatDateVi(isoDate) {
    if (!isoDate) return '';
    var parts = String(isoDate).split('-');
    if (parts.length === 3) {
      return parts[2] + '/' + parts[1] + '/' + parts[0];
    }
    return isoDate;
  }

  function formatFileSize(bytes) {
    var num = Number(bytes || 0);
    if (!num) return '0 KB';
    if (num < 1024 * 1024) return (num / 1024).toFixed(1) + ' KB';
    return (num / (1024 * 1024)).toFixed(2) + ' MB';
  }

  function loadExperiences() {
    try {
      var raw = localStorage.getItem(expStorageKey);
      if (raw) {
        var parsed = JSON.parse(raw);
        if (Array.isArray(parsed)) return parsed;
      }
    } catch (e) {}
    return [];
  }

  function saveExperiences() {
    try {
      localStorage.setItem(expStorageKey, JSON.stringify(expItems));
    } catch (e) {}
  }

  function renderExperiences() {
    if (!expTimelineList) return;
    expTimelineList.innerHTML = '';

    var sorted = expItems.slice().sort(function (a, b) {
      return String(b.date || '').localeCompare(String(a.date || ''));
    });

    sorted.forEach(function (item) {
      var card = document.createElement('div');
      card.className = 'exp-milestone-card';

      var topRow = document.createElement('div');
      topRow.className = 'exp-milestone-top';

      var dateBadge = document.createElement('span');
      dateBadge.className = 'exp-date-badge';
      dateBadge.textContent = formatDateVi(item.date);

      var durationSpan = document.createElement('span');
      durationSpan.className = 'exp-duration-tag';
      durationSpan.textContent = 'Thời gian: ' + item.duration;

      var delBtn = document.createElement('button');
      delBtn.type = 'button';
      delBtn.className = 'exp-del-btn';
      delBtn.textContent = 'Xóa';
      delBtn.addEventListener('click', function () {
        expItems = expItems.filter(function (x) { return x.id !== item.id; });
        saveExperiences();
        renderExperiences();
        showExpNotice('Đã xóa cột mốc kinh nghiệm.');
      });

      topRow.appendChild(dateBadge);
      topRow.appendChild(durationSpan);
      topRow.appendChild(delBtn);

      if (item.title) {
        var titleEl = document.createElement('h5');
        titleEl.className = 'exp-milestone-title';
        titleEl.textContent = item.title;
        card.appendChild(topRow);
        card.appendChild(titleEl);
      } else {
        card.appendChild(topRow);
      }

      var descEl = document.createElement('p');
      descEl.className = 'exp-milestone-desc';
      descEl.textContent = item.description;
      card.appendChild(descEl);

      if (Array.isArray(item.files) && item.files.length > 0) {
        var filesBox = document.createElement('div');
        filesBox.className = 'exp-files-list';

        item.files.forEach(function (f) {
          var chip = document.createElement('span');
          chip.className = 'exp-file-chip';
          chip.textContent = f.name + ' (' + formatFileSize(f.size) + ')';
          filesBox.appendChild(chip);
        });

        card.appendChild(filesBox);
      }

      expTimelineList.appendChild(card);
    });

    if (expEmptyMsg) {
      expEmptyMsg.style.display = sorted.length === 0 ? 'block' : 'none';
    }
  }

  if (expTimelineList) {
    expItems = loadExperiences();
    renderExperiences();
  }

  if (expForm) {
    expForm.addEventListener('submit', function (ev) {
      ev.preventDefault();
      var dateVal = expDateInput ? expDateInput.value : '';
      var durationVal = expDurationInput ? expDurationInput.value.trim() : '';
      var titleVal = expTitleInput ? expTitleInput.value.trim() : '';
      var descVal = expDescInput ? expDescInput.value.trim() : '';

      if (!dateVal || !durationVal || !descVal) {
        alert('Vui lòng nhập ngày tháng năm, thời gian làm việc và mô tả kinh nghiệm.');
        return;
      }

      var fileMetaList = [];
      if (expFilesInput && expFilesInput.files && expFilesInput.files.length > 0) {
        for (var i = 0; i < expFilesInput.files.length; i++) {
          var fl = expFilesInput.files[i];
          fileMetaList.push({
            name: fl.name,
            size: fl.size,
            type: fl.type || ''
          });
        }
      }

      expItems.push({
        id: String(Date.now()) + '_' + Math.random().toString(36).slice(2, 7),
        date: dateVal,
        duration: durationVal,
        title: titleVal,
        description: descVal,
        files: fileMetaList
      });

      saveExperiences();
      renderExperiences();
      expForm.reset();
      showExpNotice('Đã lưu cột mốc kinh nghiệm và file dự án!');
    });
  }

  /* 5. Danh sách việc làm: căn trái tab, đồng bộ tin đã lưu từ localStorage & thanh cuộn */
  var jobTabs = document.querySelectorAll('#savedJobTabs .job-sub-tab');
  var savedJobList = document.getElementById('savedJobList');
  var emptyJobMsg = document.getElementById('emptyJobTabMsg');
  var currentJobTab = 'saved';

  function getSavedJobIdsFromStorage() {
    var keysToCheck = [
      'skillbridge_saved_jobs_' + userKey,
      'skillbridge_saved_jobs',
      'savedJobs',
      'savedJobIds'
    ];
    var ids = [];
    for (var k = 0; k < keysToCheck.length; k++) {
      try {
        var raw = localStorage.getItem(keysToCheck[k]);
        if (!raw) continue;
        var parsed = JSON.parse(raw);
        if (Array.isArray(parsed)) {
          parsed.forEach(function (entry) {
            if (entry && typeof entry === 'object' && entry.id !== undefined) {
              ids.push(String(entry.id));
            } else if (entry !== null && entry !== undefined) {
              ids.push(String(entry));
            }
          });
        }
      } catch (e) {}
    }
    return ids;
  }

  function mergeStoredSavedJobsIntoDom() {
    if (!savedJobList) return;
    var extraKeys = [
      'skillbridge_saved_job_details_' + userKey,
      'skillbridge_saved_job_details'
    ];
    extraKeys.forEach(function (storageKey) {
      try {
        var raw = localStorage.getItem(storageKey);
        if (!raw) return;
        var list = JSON.parse(raw);
        if (!Array.isArray(list)) return;
        list.forEach(function (job) {
          if (!job || !job.id) return;
          var existing = savedJobList.querySelector('[data-job-id="' + String(job.id) + '"]');
          if (existing) return;

          var isExpired = Boolean(job.expired) || (Number(job.daysLeft) <= 0);
          var row = document.createElement('div');
          row.className = 'row-job soft';
          row.setAttribute('data-job-id', String(job.id));
          row.setAttribute('data-expired', isExpired ? 'true' : 'false');

          var initials = String(job.initials || job.title || 'JB').trim().slice(0, 2).toUpperCase();
          var detailHref = job.url || (ctxPath + '/job?id=' + encodeURIComponent(job.id));
          var pillHtml = isExpired
            ? '<span class="pill red">Đã hết hạn</span>'
            : '<span class="pill green">Còn ' + (Number(job.daysLeft) > 0 ? Number(job.daysLeft) : 15) + ' ngày</span>';

          row.innerHTML =
            '<span class="tile soft sm">' + initials + '</span>' +
            '<div class="rj-main">' +
              '<a class="rj-title" href="' + detailHref + '"></a>' +
              '<div class="rj-sub"><span></span></div>' +
            '</div>' +
            pillHtml +
            '<a class="btn btn-outline sm" href="' + detailHref + '">Xem chi tiết</a>';

          row.querySelector('.rj-title').textContent = job.title || 'Tin tuyển dụng';
          row.querySelector('.rj-sub span').textContent =
            (job.locationName || 'TP. Hồ Chí Minh') + ' - ' + (job.workType || 'Toàn thời gian');
          savedJobList.insertBefore(row, savedJobList.firstChild);
        });
      } catch (e) {}
    });
  }

  function applySavedFilterFromStorage() {
    if (!savedJobList) return;
    var storedIds = getSavedJobIdsFromStorage();
    var rows = savedJobList.querySelectorAll('.row-job');
    if (storedIds.length === 0) return;

    var matchedAny = false;
    rows.forEach(function (row) {
      var jid = String(row.getAttribute('data-job-id') || '');
      var isSavedByStorage = storedIds.indexOf(jid) !== -1;
      row.setAttribute('data-saved-item', isSavedByStorage ? 'true' : 'false');
      if (isSavedByStorage) matchedAny = true;
    });

    if (matchedAny) {
      rows.forEach(function (row) {
        if (row.getAttribute('data-saved-item') !== 'true') {
          row.setAttribute('data-hidden-unsaved', 'true');
        } else {
          row.removeAttribute('data-hidden-unsaved');
        }
      });
    }
  }

  function switchJobTab(tabName) {
    currentJobTab = tabName || 'saved';
    if (!savedJobList) return;
    var visibleCount = 0;
    var rows = savedJobList.querySelectorAll('.row-job');

    jobTabs.forEach(function (btn) {
      btn.classList.toggle('on', btn.getAttribute('data-tab') === currentJobTab);
    });

    rows.forEach(function (row) {
      var isExpired = row.getAttribute('data-expired') === 'true';
      var isHiddenUnsaved = row.getAttribute('data-hidden-unsaved') === 'true';
      var show = false;
      if (currentJobTab === 'expired') {
        show = isExpired;
      } else {
        show = !isExpired && !isHiddenUnsaved;
      }
      row.style.display = show ? '' : 'none';
      if (show) visibleCount += 1;
    });

    if (emptyJobMsg) {
      emptyJobMsg.style.display = visibleCount === 0 ? 'block' : 'none';
    }
  }

  mergeStoredSavedJobsIntoDom();
  applySavedFilterFromStorage();

  jobTabs.forEach(function (btn) {
    btn.addEventListener('click', function () {
      switchJobTab(btn.getAttribute('data-tab'));
    });
  });
  switchJobTab('saved');

  /* 6. Ngành học combobox gợi ý + Kỹ năng tối thiểu + Tự thêm kỹ năng + Kiểm tra khi lưu */
  var MAJOR_CATALOG = [
    {
      name: 'Quản trị kinh doanh',
      minSkills: ['Lập kế hoạch kinh doanh', 'Phân tích thị trường', 'Đàm phán & Giao tiếp', 'Quản lý vận hành', 'Tài chính cơ bản']
    },
    {
      name: 'Công nghệ thông tin',
      minSkills: ['Git / GitHub', 'SQL / Cơ sở dữ liệu', 'Lập trình hướng đối tượng (OOP)', 'Cấu trúc dữ liệu & Giải thuật', 'REST API / Web cơ bản']
    },
    {
      name: 'Kỹ thuật phần mềm',
      minSkills: ['Git / GitHub', 'Kiểm thử phần mềm (Testing)', 'Thiết kế hệ thống / UML', 'SQL / Cơ sở dữ liệu', 'Quản lý dự án Agile / Scrum']
    },
    {
      name: 'Thiết kế UI / UX',
      minSkills: ['Figma', 'Design System', 'Wireframe & Prototype', 'Nghiên cứu người dùng (UX Research)', 'Tư duy bố cục & Typography']
    },
    {
      name: 'Khoa học dữ liệu & Phân tích dữ liệu',
      minSkills: ['SQL', 'Excel / Google Sheets nâng cao', 'Python / R cơ bản', 'Trực quan hóa dữ liệu (Power BI / Tableau)', 'Thống kê ứng dụng']
    },
    {
      name: 'Marketing & Digital Marketing',
      minSkills: ['Content Marketing', 'SEO / SEM', 'Quảng cáo số (Facebook / Google Ads)', 'Phân tích chỉ số chiến dịch', 'Nghiên cứu thị trường']
    },
    {
      name: 'Kế toán - Kiểm toán',
      minSkills: ['Báo cáo tài chính', 'Hạch toán kế toán', 'Thuế & Pháp luật kế toán', 'Excel kế toán', 'Phần mềm kế toán']
    },
    {
      name: 'Chăm sóc khách hàng & Bán hàng',
      minSkills: ['Chăm sóc khách hàng', 'CRM', 'Bán hàng', 'Kỹ năng giải quyết khiếu nại', 'Giao tiếp & Tư vấn']
    },
    {
      name: 'Kỹ thuật xây dựng',
      minSkills: ['AutoCAD', 'Bóc tách khối lượng', 'An toàn lao động', 'Đọc bản vẽ kỹ thuật', 'Lập tiến độ thi công']
    },
    {
      name: 'Logistics & Xuất nhập khẩu',
      minSkills: ['Chứng từ xuất nhập khẩu', 'Quản lý chuỗi cung ứng', 'Incoterms & Hải quan', 'Quản lý kho vận', 'Tiếng Anh thương mại']
    },
    {
      name: 'Điều dưỡng & Chăm sóc sức khỏe',
      minSkills: ['Chăm sóc bệnh nhân', 'An toàn người bệnh & Vệ sinh y tế', 'Theo dõi sinh hiệu', 'Giao tiếp y khoa', 'Sơ cứu cơ bản']
    }
  ];

  var majorCombo = document.getElementById('majorCombobox');
  var majorInput = document.getElementById('majorComboboxInput');
  var majorMenu = document.getElementById('majorComboboxMenu');
  var btnClearMajor = document.getElementById('btnClearMajor');
  var hiddenMajorInput = document.getElementById('selectedMajorHidden');
  var recSection = document.getElementById('recommendedSkillsSection');
  var recGrid = document.getElementById('recommendedSkillGrid');
  var activeMajorHeading = document.getElementById('activeMajorHeading');
  var noMajorPrompt = document.getElementById('noMajorPrompt');

  var newSkillNameInput = document.getElementById('newCustomSkillName');
  var newSkillLevelSelect = document.getElementById('newCustomSkillLevel');
  var btnAddCustomSkill = document.getElementById('btnAddCustomSkill');
  var customSection = document.getElementById('customSkillsSection');
  var customGrid = document.getElementById('customSkillGrid');
  var customSkillsJsonInput = document.getElementById('customSkillsJson');
  var skillsForm = document.getElementById('skillsForm');
  var skillsWarningNotice = document.getElementById('skillsWarningNotice');
  var skillsSavedNotice = document.getElementById('skillsSavedNotice');
  var skillsSavedNoticeText = document.getElementById('skillsSavedNoticeText');
  var suitableJobsLink = document.getElementById('suitableJobsLink');

  var customSkills = [];
  var savedLevelMap = {};

  function normalizeText(str) {
    return String(str || '')
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .replace(/đ/g, 'd')
      .trim();
  }

  function loadJsonSafe(key, fallback) {
    try {
      var raw = localStorage.getItem(key);
      if (raw) return JSON.parse(raw);
    } catch (e) {}
    return fallback;
  }

  function saveJsonSafe(key, val) {
    try {
      localStorage.setItem(key, JSON.stringify(val));
    } catch (e) {}
  }

  function hideSkillMessages() {
    if (skillsWarningNotice) skillsWarningNotice.style.display = 'none';
    if (skillsSavedNotice) skillsSavedNotice.style.display = 'none';
  }

  function hideSuitableJobsLink() {
    if (suitableJobsLink) suitableJobsLink.style.display = 'none';
  }

  function showSuitableJobsLink() {
    if (suitableJobsLink) suitableJobsLink.style.display = 'inline-flex';
  }

  function hasAnyRatedSkill() {
    if (recGrid) {
      var recSelects = recGrid.querySelectorAll('select');
      for (var i = 0; i < recSelects.length; i++) {
        if (String(recSelects[i].value || '').trim() !== '') return true;
      }
    }
    if (Array.isArray(customSkills)) {
      for (var j = 0; j < customSkills.length; j++) {
        if (String((customSkills[j] && customSkills[j].level) || '').trim() !== '') return true;
      }
    }
    return false;
  }

  function buildLevelSelect(nameAttr, currentVal, onChangeFn) {
    var sel = document.createElement('select');
    if (nameAttr) sel.name = nameAttr;

    var opts = [
      { v: '', t: 'Chưa khai báo' },
      { v: '0', t: 'Mức 0' },
      { v: '1', t: 'Mức 1' },
      { v: '2', t: 'Mức 2' },
      { v: '3', t: 'Mức 3' },
      { v: '4', t: 'Mức 4' },
      { v: '5', t: 'Mức 5' }
    ];
    opts.forEach(function (o) {
      var opt = document.createElement('option');
      opt.value = o.v;
      opt.textContent = o.t;
      if (String(currentVal || '') === o.v) opt.selected = true;
      sel.appendChild(opt);
    });

    sel.addEventListener('change', function () {
      hideSkillMessages();
      hideSuitableJobsLink();
      if (typeof onChangeFn === 'function') {
        onChangeFn(sel.value);
      }
    });
    return sel;
  }

  function findMajorEntry(nameQuery) {
    var q = normalizeText(nameQuery);
    if (!q) return null;
    for (var i = 0; i < MAJOR_CATALOG.length; i++) {
      if (normalizeText(MAJOR_CATALOG[i].name) === q) {
        return MAJOR_CATALOG[i];
      }
    }
    return null;
  }

  function renderMajorOptions(filterText) {
    if (!majorMenu) return;
    var q = normalizeText(filterText);
    majorMenu.innerHTML = '';

    var matches = MAJOR_CATALOG.filter(function (m) {
      if (!q) return true;
      var inName = normalizeText(m.name).indexOf(q) !== -1;
      var inSkills = m.minSkills.some(function (sk) {
        return normalizeText(sk).indexOf(q) !== -1;
      });
      return inName || inSkills;
    });

    if (matches.length === 0) {
      var emptyOpt = document.createElement('div');
      emptyOpt.className = 'major-combo-empty';
      emptyOpt.textContent = 'Không tìm thấy ngành khớp — bạn có thể thêm kỹ năng thủ công bên dưới.';
      majorMenu.appendChild(emptyOpt);
      return;
    }

    matches.forEach(function (m) {
      var opt = document.createElement('button');
      opt.type = 'button';
      opt.className = 'major-combo-opt';
      opt.setAttribute('role', 'option');

      var titleSpan = document.createElement('span');
      titleSpan.className = 'major-opt-name';
      titleSpan.textContent = m.name;

      var subSpan = document.createElement('small');
      subSpan.className = 'major-opt-sub';
      subSpan.textContent = m.minSkills.join(' · ');

      opt.appendChild(titleSpan);
      opt.appendChild(subSpan);

      opt.addEventListener('click', function () {
        selectMajor(m.name, true);
        closeMajorMenu();
      });

      majorMenu.appendChild(opt);
    });
  }

  function openMajorMenu() {
    if (!majorCombo) return;
    renderMajorOptions(majorInput ? majorInput.value : '');
    majorCombo.classList.add('open');
  }

  function closeMajorMenu() {
    if (!majorCombo) return;
    majorCombo.classList.remove('open');
  }

  function renderRecommendedSkillsForMajor(majorName) {
    if (!recSection || !recGrid) return;
    var entry = findMajorEntry(majorName);
    var trimmedName = String(majorName || '').trim();

    if (btnClearMajor) {
      btnClearMajor.style.display = trimmedName ? 'inline-flex' : 'none';
    }
    if (hiddenMajorInput) {
      hiddenMajorInput.value = trimmedName;
    }

    if (!trimmedName || !entry) {
      recSection.style.display = 'none';
      recGrid.innerHTML = '';
      if (noMajorPrompt) noMajorPrompt.style.display = 'block';
      return;
    }

    if (noMajorPrompt) noMajorPrompt.style.display = 'none';
    if (activeMajorHeading) activeMajorHeading.textContent = entry.name;

    recGrid.innerHTML = '';
    entry.minSkills.forEach(function (skName, idx) {
      var card = document.createElement('label');
      card.className = 'skill-edit skill-rec-card';

      var nameSpan = document.createElement('span');
      nameSpan.className = 'skill-rec-name';
      nameSpan.textContent = skName;

      var mapKey = 'req_' + normalizeText(entry.name) + '_' + idx;
      var savedVal = savedLevelMap[mapKey] !== undefined ? savedLevelMap[mapKey] : '';
      var sel = buildLevelSelect('req_skill_' + idx, savedVal, function (newVal) {
        savedLevelMap[mapKey] = newVal;
        saveJsonSafe(skillLevelsStorageKey, savedLevelMap);
      });

      card.appendChild(nameSpan);
      card.appendChild(sel);
      recGrid.appendChild(card);
    });

    recSection.style.display = 'block';
  }

  function selectMajor(nameVal, persist) {
    var clean = String(nameVal || '').trim();
    if (majorInput) majorInput.value = clean;
    renderRecommendedSkillsForMajor(clean);
    if (persist) {
      try {
        if (clean) localStorage.setItem(majorStorageKey, clean);
        else localStorage.removeItem(majorStorageKey);
      } catch (e) {}
    }
  }

  function renderCustomSkills() {
    if (!customSection || !customGrid) return;
    customGrid.innerHTML = '';

    customSkills.forEach(function (item, idx) {
      var card = document.createElement('div');
      card.className = 'skill-edit skill-custom-card';

      var infoWrap = document.createElement('div');
      infoWrap.className = 'skill-custom-info';

      var nameSpan = document.createElement('span');
      nameSpan.className = 'skill-custom-name';
      nameSpan.textContent = item.name;

      var delBtn = document.createElement('button');
      delBtn.type = 'button';
      delBtn.className = 'skill-custom-del';
      delBtn.title = 'Xóa kỹ năng này';
      delBtn.setAttribute('aria-label', 'Xóa kỹ năng ' + item.name);
      delBtn.textContent = '×';
      delBtn.addEventListener('click', function () {
        hideSkillMessages();
        hideSuitableJobsLink();
        customSkills.splice(idx, 1);
        saveJsonSafe(customSkillsStorageKey, customSkills);
        renderCustomSkills();
      });

      infoWrap.appendChild(nameSpan);
      infoWrap.appendChild(delBtn);

      var sel = buildLevelSelect('custom_level_' + idx, item.level, function (nextLevel) {
        customSkills[idx].level = nextLevel;
        saveJsonSafe(customSkillsStorageKey, customSkills);
        syncCustomSkillsHidden();
      });

      card.appendChild(infoWrap);
      card.appendChild(sel);
      customGrid.appendChild(card);
    });

    customSection.style.display = customSkills.length > 0 ? 'block' : 'none';
    syncCustomSkillsHidden();
  }

  function syncCustomSkillsHidden() {
    if (customSkillsJsonInput) {
      customSkillsJsonInput.value = JSON.stringify(customSkills);
    }
  }

  function handleAddCustomSkill() {
    if (!newSkillNameInput) return;
    var rawName = newSkillNameInput.value.trim();
    if (!rawName) {
      alert('Vui lòng nhập tên kỹ năng muốn thêm.');
      newSkillNameInput.focus();
      return;
    }

    var normNew = normalizeText(rawName);
    var duplicated = customSkills.some(function (s) {
      return normalizeText(s.name) === normNew;
    });
    if (duplicated) {
      alert('Kỹ năng này đã có trong danh sách tự thêm.');
      newSkillNameInput.focus();
      return;
    }

    var levelVal = newSkillLevelSelect ? newSkillLevelSelect.value : '';
    customSkills.push({
      id: 'csk_' + Date.now() + '_' + Math.random().toString(36).slice(2, 6),
      name: rawName,
      level: levelVal
    });

    hideSkillMessages();
    hideSuitableJobsLink();
    saveJsonSafe(customSkillsStorageKey, customSkills);
    renderCustomSkills();

    newSkillNameInput.value = '';
    if (newSkillLevelSelect) newSkillLevelSelect.value = '';
    newSkillNameInput.focus();
  }

  if (majorInput) {
    majorInput.addEventListener('focus', openMajorMenu);
    majorInput.addEventListener('click', openMajorMenu);
    majorInput.addEventListener('input', function () {
      hideSkillMessages();
      hideSuitableJobsLink();
      openMajorMenu();
      var exact = findMajorEntry(majorInput.value);
      if (exact) {
        selectMajor(exact.name, true);
      } else {
        if (hiddenMajorInput) hiddenMajorInput.value = majorInput.value.trim();
        renderRecommendedSkillsForMajor('');
        try {
          var v = majorInput.value.trim();
          if (v) localStorage.setItem(majorStorageKey, v);
          else localStorage.removeItem(majorStorageKey);
        } catch (e) {}
      }
    });
  }

  if (btnClearMajor) {
    btnClearMajor.addEventListener('click', function () {
      hideSkillMessages();
      hideSuitableJobsLink();
      selectMajor('', true);
      if (majorInput) {
        majorInput.focus();
        openMajorMenu();
      }
    });
  }

  document.addEventListener('click', function (ev) {
    if (majorCombo && !majorCombo.contains(ev.target)) {
      closeMajorMenu();
    }
  });

  if (btnAddCustomSkill) {
    btnAddCustomSkill.addEventListener('click', handleAddCustomSkill);
  }
  if (newSkillNameInput) {
    newSkillNameInput.addEventListener('keydown', function (ev) {
      if (ev.key === 'Enter') {
        ev.preventDefault();
        handleAddCustomSkill();
      }
    });
  }

  if (skillsForm) {
    skillsForm.addEventListener('submit', function (ev) {
      ev.preventDefault();
      syncCustomSkillsHidden();

      if (!hasAnyRatedSkill()) {
        hideSuitableJobsLink();
        if (skillsSavedNotice) skillsSavedNotice.style.display = 'none';
        if (skillsWarningNotice) {
          skillsWarningNotice.textContent = 'Bạn chưa nhập hoặc chọn mức thành thạo kỹ năng nào. Vui lòng đánh giá ít nhất một kỹ năng trước khi lưu.';
          skillsWarningNotice.style.display = 'block';
        }
        return;
      }

      if (skillsWarningNotice) skillsWarningNotice.style.display = 'none';
      saveJsonSafe(skillLevelsStorageKey, savedLevelMap);
      saveJsonSafe(customSkillsStorageKey, customSkills);
      if (majorInput && majorInput.value.trim()) {
        try {
          localStorage.setItem(majorStorageKey, majorInput.value.trim());
        } catch (e) {}
      }
      if (skillsSavedNotice && skillsSavedNoticeText) {
        skillsSavedNoticeText.textContent = 'Đã lưu kỹ năng và ngành học!';
        skillsSavedNotice.style.display = 'flex';
      }
      showSuitableJobsLink();
    });
  }

  savedLevelMap = loadJsonSafe(skillLevelsStorageKey, {});
  customSkills = loadJsonSafe(customSkillsStorageKey, []);
  renderCustomSkills();

  var initialMajor = '';
  try {
    initialMajor = localStorage.getItem(majorStorageKey) || '';
  } catch (e) {}
  if (initialMajor) {
    selectMajor(initialMajor, false);
  } else {
    renderRecommendedSkillsForMajor('');
  }
  hideSuitableJobsLink();
})();
</script>
<%@ include file="footer.jspf" %>