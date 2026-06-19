(function () {
  "use strict";

  if (!window.CyberAuth || !CyberAuth.requireAuth()) return;

  const API = CyberAuth.apiBase;

  const cache = { lophoc: [], giaovien: [] };

  async function request(path, options = {}) {
    const headers = CyberAuth.authHeaders({
      "Content-Type": "application/json",
      ...options.headers,
    });
    const res = await fetch(API + path, { ...options, headers });
    const text = await res.text();
    let data = null;
    if (text) {
      try { data = JSON.parse(text); } catch { data = text; }
    }
    if (res.status === 401) { CyberAuth.logout(); return null; }
    if (!res.ok) {
      if (data && typeof data === "object" && data.errors) {
        const err = new Error(data.message || "Dữ liệu không hợp lệ");
        err.fieldErrors = data.errors;
        throw err;
      }
      let msg = res.statusText;
      if (data && typeof data === "object" && data.message) msg = data.message;
      else if (typeof data === "string" && data) msg = data;
      throw new Error(msg || "Yêu cầu thất bại");
    }
    return data;
  }

  function escapeHtml(str) {
    if (str == null) return "";
    return String(str)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;")
      .replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }

  function showToast(message, isError) {
    const container = document.getElementById("toast-container");
    const el = document.createElement("div");
    el.className = "toast" + (isError ? " error" : "");
    el.textContent = message;
    container.appendChild(el);
    setTimeout(() => el.remove(), 3500);
  }

  function renderTable(container, columns, rows, rowActions) {
    if (!rows || !rows.length) {
      container.innerHTML = '<p class="empty-state">Không có dữ liệu.</p>';
      return;
    }
    const head = columns.map((c) => `<th>${escapeHtml(c.label)}</th>`).join("");
    const actionHead = rowActions ? "<th>Thao tác</th>" : "";
    const body = rows.map((row, index) => {
      const cells = columns
        .map((c) => `<td>${escapeHtml(c.format ? c.format(row) : row[c.key])}</td>`)
        .join("");
      const actions = rowActions ? `<td class="actions">${rowActions(row)}</td>` : "";
      const delay = index * 0.05; // 50ms delay per row
      return `<tr style="animation-delay: ${delay}s">${cells}${actions}</tr>`;
    }).join("");
    container.innerHTML = `<table><thead><tr>${head}${actionHead}</tr></thead><tbody>${body}</tbody></table>`;
  }

  function renderPagination(containerId, pageData, onPageChange) {
    const container = document.getElementById(containerId);
    if (!container || pageData.totalPages <= 1) {
      if (container) container.innerHTML = "";
      return;
    }
    const { page, totalPages } = pageData;
    const prev = `<button class="btn btn-secondary btn-sm" ${page === 0 ? "disabled" : ""} data-page="${page - 1}">‹</button>`;
    const next = `<button class="btn btn-secondary btn-sm" ${page >= totalPages - 1 ? "disabled" : ""} data-page="${page + 1}">›</button>`;
    const info = `<span class="page-info">Trang ${page + 1} / ${totalPages} (${pageData.totalElements} bản ghi)</span>`;
    container.innerHTML = `<div class="pagination">${prev}${info}${next}</div>`;
    container.querySelectorAll("[data-page]").forEach((btn) => {
      if (!btn.disabled) btn.addEventListener("click", () => onPageChange(parseInt(btn.dataset.page)));
    });
  }

  function setLoading(container) {
    container.innerHTML = '<p class="loading-state">Đang tải…</p>';
  }
  function setError(container, message) {
    container.innerHTML = `<p class="error-state">${escapeHtml(message)}</p>`;
  }

  function setupImport(btnId, inputId, endpoint) {
    const btn = document.getElementById(btnId);
    const input = document.getElementById(inputId);
    if (!btn || !input) return;

    btn.addEventListener("click", () => input.click());
    input.addEventListener("change", async (e) => {
      const file = e.target.files[0];
      if (!file) return;

      const fd = new FormData();
      fd.append("file", file);

      try {
        const token = CyberAuth.getToken();
        const res = await fetch(`${API}/${endpoint}/import`, {
          method: "POST",
          headers: { "Authorization": `Bearer ${token}` },
          body: fd
        });
        
        const text = await res.text();
        if (!res.ok) throw new Error(text || "Lỗi tải file");
        
        showToast(text);
        input.value = ""; // reset input
        
        // Auto refresh after 3 seconds
        setTimeout(() => {
          if (endpoint === "hocsinh") loadHocSinh(0);
          if (endpoint === "giaovien") loadGiaoVien(0);
          if (endpoint === "lophoc") loadLopHoc(0);
        }, 3000);
      } catch (err) {
        showToast(err.message, true);
      }
    });
  }

  setupImport("btn-import-hocsinh", "file-import-hocsinh", "hocsinh");
  setupImport("btn-import-giaovien", "file-import-giaovien", "giaovien");
  setupImport("btn-import-lophoc", "file-import-lophoc", "lophoc");

  function field(name, label, opts = {}) {
    const { type = "text", value = "", disabled = false, hint = "", min, max } = opts;
    // Không dùng required/min/max trên HTML → tắt hoàn toàn browser validation
    // Backend (@NotBlank, @Min, @Max) sẽ validate và trả lỗi qua toast
    const dis      = disabled ? " disabled" : "";
    const hintHtml = hint ? `<p class="hint">${escapeHtml(hint)}</p>` : "";
    // Giữ lại hint tự động về khoảng giá trị cho number input (chỉ hiển thị, không block)
    const rangeHint = (type === "number" && (min !== undefined || max !== undefined))
      ? `<p class="hint">Giá trị hợp lệ: ${min ?? ""}${min !== undefined && max !== undefined ? " – " : ""}${max ?? ""}</p>`
      : "";

    if (type === "select" && opts.options) {
      const options = opts.options
        .map((o) => `<option value="${escapeHtml(o.value)}"${o.value === value ? " selected" : ""}>${escapeHtml(o.label)}</option>`)
        .join("");
      return `<div class="form-field">
        <label for="f-${name}">${escapeHtml(label)}</label>
        <select id="f-${name}" name="${name}"${dis}>${options}</select>${hintHtml}
      </div>`;
    }
    if (type === "textarea") {
      return `<div class="form-field">
        <label for="f-${name}">${escapeHtml(label)}</label>
        <textarea id="f-${name}" name="${name}" rows="2"${dis}>${escapeHtml(value)}</textarea>${hintHtml}
      </div>`;
    }
    return `<div class="form-field">
      <label for="f-${name}">${escapeHtml(label)}</label>
      <input id="f-${name}" type="${type}" name="${name}" value="${escapeHtml(value)}"${dis}>
      ${hintHtml}${rangeHint}
    </div>`;
  }

  function fieldCheckbox(name, label, checked = false) {
    return `<div class="form-field form-field-check">
      <label class="check-label" for="f-${name}">
        <input type="checkbox" id="f-${name}" name="${name}" value="true"${checked ? " checked" : ""}>
        <span>${escapeHtml(label)}</span>
      </label>
    </div>`;
  }

  function fieldFile(name, label, currentUrl) {
    const currentPreview = currentUrl
      ? `<div class="file-preview" id="file-preview-current">
           <img src="${currentUrl}?t=${Date.now()}" alt="Ảnh hiện tại" class="preview-img" onerror="this.closest('.file-preview').style.display='none'">
           <p class="hint">Ảnh hiện tại — bấm chọn ảnh mới để thay thế</p>
         </div>`
      : "";
    return `<div class="form-field">
      <label>${escapeHtml(label)}</label>
      ${currentPreview}
      <!-- Upload zone: nhấp hoặc kéo thả ảnh vào đây -->
      <div class="file-upload-zone" id="file-upload-zone" onclick="document.getElementById('f-${name}').click()">
        <button type="button" class="file-upload-btn">
          <i class='bx bx-image-add'></i> Chọn ảnh
        </button>
        <div class="file-upload-hint">hoặc kéo thả ảnh vào đây</div>
        <div class="file-upload-name" id="file-upload-name" hidden></div>
        <div id="file-preview-new" class="file-preview" hidden>
          <img id="preview-new-img" src="" alt="Xem trước" class="preview-img">
        </div>
      </div>
      <!-- Input file ẩn, được kích hoạt qua upload zone bên trên -->
      <input type="file" id="f-${name}" name="${name}" accept="image/*">
      <p class="hint">JPG, PNG, GIF, WebP · Tối đa 5MB</p>
    </div>`;
  }

  function bindFilePreview() {
    const fileInput = modal.body.querySelector('input[type="file"]');
    const zone = modal.body.querySelector('.file-upload-zone');
    if (!fileInput) return;

    // Xử lý khi chọn file
    fileInput.addEventListener("change", () => handleFile(fileInput.files[0]));

    // Drag & Drop vào upload zone
    if (zone) {
      zone.addEventListener("dragover", (e) => { e.preventDefault(); zone.classList.add("drag-over"); });
      zone.addEventListener("dragleave", ()  => zone.classList.remove("drag-over"));
      zone.addEventListener("drop", (e) => {
        e.preventDefault();
        zone.classList.remove("drag-over");
        const file = e.dataTransfer.files[0];
        if (file) handleFile(file);
      });
    }

    function handleFile(file) {
      if (!file) return;
      if (!file.type.startsWith("image/")) {
        showToast("File phải là ảnh (JPG, PNG, GIF, WebP)", true);
        return;
      }
      if (file.size > 5 * 1024 * 1024) {
        showToast(`Ảnh quá lớn (${(file.size / 1024 / 1024).toFixed(1)}MB). Tối đa 5MB.`, true);
        return;
      }
      // Hiện tên file
      const nameEl = document.getElementById("file-upload-name");
      if (nameEl) { nameEl.textContent = "✓ " + file.name; nameEl.hidden = false; }
      // Hiện preview ảnh
      const reader = new FileReader();
      reader.onload = (e) => {
        const div = document.getElementById("file-preview-new");
        const img = document.getElementById("preview-new-img");
        if (div && img) { img.src = e.target.result; div.hidden = false; }
        // Nếu đang sửa, ẩn ảnh cũ đi
        const oldPreview = document.getElementById("file-preview-current");
        if (oldPreview) oldPreview.style.display = "none";
      };
      reader.readAsDataURL(file);
      // Gán file vào input thực để form sử dụng
      const dt = new DataTransfer();
      dt.items.add(file);
      fileInput.files = dt.files;
    }
  }

  const modal = {
    backdrop: document.getElementById("modal-backdrop"),
    title:    document.getElementById("modal-title"),
    body:     document.getElementById("modal-body"),
    form:     document.getElementById("modal-form"),
    onSubmit: null,
  };

  function openModal(title, fieldsHtml, onSubmit, viewOnly = false) {
    modal.title.textContent = title;
    modal.body.innerHTML    = fieldsHtml;
    modal.onSubmit          = onSubmit;
    modal.backdrop.classList.add("open");
    modal.backdrop.setAttribute("aria-hidden", "false");
    document.getElementById("modal-submit").hidden = viewOnly;
    if (!viewOnly) {
      const first = modal.body.querySelector("input:not([disabled]):not([type=file]), select, textarea");
      if (first) first.focus();
    }
    bindFilePreview();
  }

  function closeModal() {
    modal.backdrop.classList.remove("open");
    modal.backdrop.setAttribute("aria-hidden", "true");
    modal.onSubmit = null;
    modal.form.reset();
    document.getElementById("modal-submit").hidden = false;
  }

  modal.form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!modal.onSubmit) return;
    const submitBtn = document.getElementById("modal-submit");
    submitBtn.disabled = true;
    submitBtn.textContent = "Đang lưu…";
    modal.form.querySelectorAll('.field-error').forEach(el => el.remove());
    try {
      await modal.onSubmit(new FormData(modal.form));
      closeModal();
    } catch (err) {
      if (err.fieldErrors) {
        for (const [field, msg] of Object.entries(err.fieldErrors)) {
          const input = modal.form.elements[field];
          if (input) {
            const errEl = document.createElement("div");
            errEl.className = "field-error";
            errEl.style.color = "var(--danger)";
            errEl.style.fontSize = "0.8rem";
            errEl.style.marginTop = "0.3rem";
            errEl.style.fontFamily = "var(--font-heading)";
            errEl.style.fontStyle = "italic";
            errEl.textContent = "⚠ " + msg;
            input.parentNode.appendChild(errEl);
          }
        }
        showToast("Vui lòng kiểm tra lại thông tin", true);
      } else {
        showToast(err.message || "Không lưu được dữ liệu", true);
      }
    } finally {
      submitBtn.disabled = false;
      submitBtn.textContent = "Lưu";
    }
  });

  document.getElementById("modal-cancel").addEventListener("click", closeModal);
  modal.backdrop.addEventListener("click", (e) => { if (e.target === modal.backdrop) closeModal(); });

  const panels = {
    hocsinh:        document.getElementById("panel-hocsinh"),
    lophoc:         document.getElementById("panel-lophoc"),
    giaovien:       document.getElementById("panel-giaovien"),
    "report-hs":    document.getElementById("panel-report-hs"),
    "report-dslop": document.getElementById("panel-report-dslop"),
    "report-gv2":   document.getElementById("panel-report-gv2"),
    admin:          document.getElementById("panel-admin"),
  };

  const loaders = {
    hocsinh:        () => loadHocSinh(0),
    lophoc:         () => loadLopHoc(0),
    giaovien:       () => loadGiaoVien(0),
    "report-hs":    () => loadReportHocSinh(0),
    "report-dslop": () => loadReportDSLop(0),
    "report-gv2":   loadReportGv2Lop,
    admin:          loadAdminData,
  };

  function switchPanel(id) {
    Object.values(panels).forEach((p) => p.classList.remove("active"));
    document.querySelectorAll(".app-nav button").forEach((b) => b.classList.remove("active"));
    panels[id].classList.add("active");
    document.querySelector(`.app-nav button[data-panel="${id}"]`)?.classList.add("active");
    loaders[id]?.();
  }

  document.querySelectorAll(".app-nav button[data-panel]").forEach((btn) => {
    btn.addEventListener("click", () => switchPanel(btn.dataset.panel));
  });

  function updateUserDisplay() {
    const user = CyberAuth.getUser();
    if (!user) return;
    const display = document.getElementById("user-display");
    const badge   = document.getElementById("role-badge");
    display.textContent = user.tenGv ? `${user.username} · ${user.tenGv}` : user.username;
    badge.textContent   = CyberAuth.roleLabel();
    badge.className     = "role-badge " + (CyberAuth.isAdmin() ? "admin" : "teacher");
  }

  function applyPermissionUi() {
    const admin = CyberAuth.isAdmin();
    document.body.classList.toggle("is-admin", admin);

    // Xử lý ẩn/hiện theo quyền
    document.querySelectorAll("[data-require-perm]").forEach(el => {
      const perm = el.dataset.requirePerm;
      if (!CyberAuth.hasPermission(perm)) {
        el.style.display = "none";
      } else {
        el.style.display = "";
      }
    });
  }

  async function checkApiStatus() {
    const bar  = document.getElementById("status-bar");
    const text = document.getElementById("status-text");
    try {
      const me = await request("/auth/me");
      if (!me) return;
      CyberAuth.saveSession({ ...me, role: typeof me.role === "string" ? me.role : (me.role?.name ?? ""), token: CyberAuth.getToken() });
      updateUserDisplay();
      applyPermissionUi();
      bar.classList.add("online"); bar.classList.remove("offline");
      text.textContent = "Đã kết nối · " + CyberAuth.roleLabel();
    } catch {
      applyPermissionUi();
      bar.classList.add("offline"); bar.classList.remove("online");
      text.textContent = "Không kết nối được API";
    }
  }

  async function refreshLookups() {
    // Gọi API độc lập, không dùng Promise.all để tránh sập toàn bộ nếu thiếu 1 quyền
    try {
      const lh = await request("/lophoc?size=200").catch(() => null);
      cache.lophoc = lh?.content ?? [];
    } catch { cache.lophoc = []; }

    try {
      const gv = await request("/giaovien?size=200").catch(() => null);
      cache.giaovien = gv?.content ?? [];
    } catch { cache.giaovien = []; }

    populateFilterSelects();
  }

  function populateFilterSelects() {
    const selHsLop  = document.getElementById("filter-hs-malop");
    const selLhGv   = document.getElementById("filter-lh-magv");
    const selDsLop  = document.getElementById("filter-dslop-malop");
    if (selHsLop) {
      selHsLop.innerHTML = '<option value="">— Tất cả —</option>' +
        cache.lophoc.map((l) => `<option value="${escapeHtml(l.maLop)}">${escapeHtml(l.maLop)} — ${escapeHtml(l.tenLop)}</option>`).join("");
    }
    if (selLhGv) {
      selLhGv.innerHTML = '<option value="">— Tất cả —</option>' +
        cache.giaovien.map((g) => `<option value="${escapeHtml(g.maGv)}">${escapeHtml(g.maGv)} — ${escapeHtml(g.tenGv)}</option>`).join("");
    }
    if (selDsLop) {
      selDsLop.innerHTML = '<option value="">— Tất cả lớp —</option>' +
        cache.lophoc.map((l) => `<option value="${escapeHtml(l.maLop)}">${escapeHtml(l.maLop)} — ${escapeHtml(l.tenLop)}</option>`).join("");
    }
  }

  function lopOptions() {
    return [{ value: "", label: "— Tất cả lớp —" }].concat(
      cache.lophoc.map((l) => ({ value: l.maLop, label: `${l.maLop} — ${l.tenLop}` }))
    );
  }
  function gvOptions() {
    return [{ value: "", label: "— Chọn giáo viên —" }].concat(
      cache.giaovien.map((g) => ({ value: g.maGv, label: `${g.maGv} — ${g.tenGv}` }))
    );
  }

  function detailRow(label, value) {
    return `<div class="detail-row">
      <span class="detail-label">${escapeHtml(label)}</span>
      <span class="detail-value">${escapeHtml(value)}</span>
    </div>`;
  }
  function detailRowRaw(label, valueHtml) {
    return `<div class="detail-row">
      <span class="detail-label">${escapeHtml(label)}</span>
      <span class="detail-value">${valueHtml}</span>
    </div>`;
  }

  function buildFilterQuery(formId) {
    const form = document.getElementById(formId);
    if (!form) return "";
    const params = new URLSearchParams();
    new FormData(form).forEach((v, k) => { if (v) params.set(k, v); });
    return params.toString() ? "&" + params.toString() : "";
  }

  async function loadHocSinh(page = 0) {
    const el = document.getElementById("table-hocsinh");
    setLoading(el);
    const filter = buildFilterQuery("filter-hocsinh");
    try {
      const data = await request(`/hocsinh?page=${page}${filter}`);
      const rows = data.content;

      renderTable(el, [
        { key: "maHs",   label: "Mã HS" },
        { key: "tenHs",  label: "Họ tên" },
        { key: "ngaySinh", label: "Ngày sinh", format: (r) => r.ngaySinh ? r.ngaySinh.split('-').reverse().join('/') : "-" },
        { key: "maLop",  label: "Mã lớp", format: (r) => r.maLop || "—" },
        { key: "ghiChu", label: "Ghi chú", format: (r) => r.ghiChu || "—" },
      ], rows, (row) => {
        const detail = `<button type="button" class="btn btn-secondary btn-sm" data-view-hs="${escapeHtml(row.maHs)}">Chi tiết</button>`;
        const edit   = `<button type="button" class="btn btn-secondary btn-sm" data-edit-hs="${escapeHtml(row.maHs)}">Sửa</button>`;
        const del    = `<button type="button" class="btn btn-danger btn-sm" data-del-hs="${escapeHtml(row.maHs)}">Xóa</button>`;
        return detail + edit + del;
      });

      renderPagination("pagination-hocsinh", data, loadHocSinh);

      el.querySelectorAll("[data-view-hs]").forEach((btn) =>
        btn.addEventListener("click", () => viewHocSinh(btn.dataset.viewHs, rows)));
      el.querySelectorAll("[data-edit-hs]").forEach((btn) =>
        btn.addEventListener("click", () => editHocSinh(btn.dataset.editHs, rows)));
      el.querySelectorAll("[data-del-hs]").forEach((btn) =>
        btn.addEventListener("click", () => deleteHocSinh(btn.dataset.delHs, page)));
    } catch (err) { setError(el, err.message); }
  }

  function viewHocSinh(maHs, rows) {
    const item = rows.find((r) => r.maHs === maHs);
    if (!item) return;
    openModal(`Chi tiết học sinh — ${item.maHs}`,
      `<div class="detail-grid">
        ${detailRow("Mã học sinh", item.maHs)}
        ${detailRow("Họ và tên",   item.tenHs)}
        ${detailRow("Ngày sinh",   item.ngaySinh ? item.ngaySinh.split('-').reverse().join('/') : "-")}
        ${detailRow("Lớp",         item.maLop || "—")}
        ${detailRow("Ghi chú",     item.ghiChu || "—")}
      </div>`, null, true);
  }

  function formHocSinh(item, isEdit) {
    return (
      field("maHs",   "Mã học sinh", { value: item?.maHs || "", disabled: isEdit }) +
      field("tenHs",  "Họ và tên",   { value: item?.tenHs || "" }) +
      field("ngaySinh", "Ngày sinh", { type: "date", value: item?.ngaySinh || "", required: false }) +
      field("maLop",  "Lớp học",     { type: "select", options: lopOptions(), value: item?.maLop || "", required: false }) +
      field("ghiChu", "Ghi chú",     { type: "textarea", value: item?.ghiChu || "", required: false })
    );
  }

  function bodyHsFromForm(fd, maHsEditing) {
    return {
      maHs:   maHsEditing || fd.get("maHs")?.trim(),
      tenHs:  fd.get("tenHs")?.trim(),
      ngaySinh: fd.get("ngaySinh") || null,
      maLop:  fd.get("maLop")?.trim() || null,
      ghiChu: fd.get("ghiChu")?.trim() || null,
    };
  }

  document.getElementById("btn-add-hocsinh").addEventListener("click", async () => {
    await refreshLookups();
    openModal("Thêm học sinh", formHocSinh(null, false), async (fd) => {
      await request("/hocsinh", { method: "POST", body: JSON.stringify(bodyHsFromForm(fd)) });
      showToast("Đã thêm học sinh");
      loadHocSinh(0);
    });
  });
  const btnExport = document.getElementById("btn-export-hocsinh");
  if (btnExport && !btnExport._bound) {
      btnExport._bound = true;
      btnExport.addEventListener("click", () => {
        // Lấy keyword từ ô tìm kiếm của panel Báo cáo (nếu người dùng đang lọc)
        const filterForm = document.getElementById("filter-report-hs");
        let keyword = "";
        if (filterForm) {
            const fd = new FormData(filterForm);
            keyword = fd.get("keyword")?.trim() || "";
        }
        
        const query = keyword ? `?keyword=${encodeURIComponent(keyword)}` : "";
        const exportUrl = `${API}/hocsinh/export${query}`;
        
        showToast("Đang chuẩn bị file Excel, vui lòng chờ...");
        
        fetch(exportUrl, {
            headers: CyberAuth.authHeaders()
        })
        .then(res => {
            if (!res.ok) throw new Error("Lỗi khi tải file Excel");
            return res.blob();
        })
        .then(blob => {
          const url = window.URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = "bao_cao_hoc_sinh_chi_tiet.xlsx";
          document.body.appendChild(a);
          a.click();
          a.remove();
          window.URL.revokeObjectURL(url);
        })
        .catch(err => showToast(err.message, true));
      });
  }

  function editHocSinh(maHs, rows) {
    const item = rows.find((r) => r.maHs === maHs);
    if (!item) return;
    refreshLookups().then(() => {
      openModal("Sửa học sinh", formHocSinh(item, true), async (fd) => {
        await request(`/hocsinh/${encodeURIComponent(maHs)}`, { method: "PUT", body: JSON.stringify(bodyHsFromForm(fd, maHs)) });
        showToast("Đã cập nhật học sinh");
        loadHocSinh(0);
      });
    });
  }

  async function deleteHocSinh(maHs, currentPage) {
    if (!confirm(`Xóa học sinh ${maHs}?`)) return;
    try {
      await request(`/hocsinh/${encodeURIComponent(maHs)}`, { method: "DELETE" });
      showToast("Đã xóa học sinh");
      loadHocSinh(currentPage);
    } catch (err) { showToast(err.message, true); }
  }

  document.getElementById("filter-hocsinh").addEventListener("submit", (e) => {
    e.preventDefault();
    loadHocSinh(0);
  });
  document.getElementById("filter-hocsinh").addEventListener("reset", () => {
    setTimeout(() => loadHocSinh(0), 0);
  });

  async function loadLopHoc(page = 0) {
    const el = document.getElementById("table-lophoc");
    setLoading(el);
    const filter = buildFilterQuery("filter-lophoc");
    try {
      const data = await request(`/lophoc?page=${page}${filter}`);
      const rows = data.content;
      cache.lophoc = rows;

      renderTable(el, [
        { key: "maLop",       label: "Mã lớp" },
        { key: "tenLop",      label: "Tên lớp" },
        { key: "maGiangVien", label: "Mã GV",   format: (r) => r.maGiangVien || "—" },
        { key: "soHocSinh",   label: "Số HS",   format: (r) => `${r.soHocSinhHienTai}/${r.soHocSinh}` },
        { key: "loaiLop",     label: "Loại",    format: (r) => r.loaiLop ? "⭐ Chọn" : "Thường" },
        { key: "hasAnh",      label: "Ảnh",     format: (r) => r.hasAnh ? "✅" : "—" },
        { key: "ghiChu",      label: "Ghi chú", format: (r) => r.ghiChu || "—" },
      ], rows, (row) => {
        const detail = `<button type="button" class="btn btn-secondary btn-sm" data-view-lh="${escapeHtml(row.maLop)}">Chi tiết</button>`;
        const edit   = CyberAuth.hasPermission('WRITE_LOPHOC') ? `<button type="button" class="btn btn-secondary btn-sm" data-edit-lh="${escapeHtml(row.maLop)}">Sửa</button>` : "";
        const del    = CyberAuth.hasPermission('WRITE_LOPHOC') ? `<button type="button" class="btn btn-danger btn-sm" data-del-lh="${escapeHtml(row.maLop)}">Xóa</button>` : "";
        return detail + edit + del;
      });

      renderPagination("pagination-lophoc", data, loadLopHoc);

      el.querySelectorAll("[data-view-lh]").forEach((btn) =>
        btn.addEventListener("click", () => viewLopHoc(btn.dataset.viewLh, rows)));
      el.querySelectorAll("[data-edit-lh]").forEach((btn) =>
        btn.addEventListener("click", () => editLopHoc(btn.dataset.editLh, rows)));
      el.querySelectorAll("[data-del-lh]").forEach((btn) =>
        btn.addEventListener("click", () => deleteLopHoc(btn.dataset.delLh, page)));
    } catch (err) { setError(el, err.message); }
  }

  function formLopHoc(item, isEdit) {
    const anhUrl = (item?.hasAnh && item?.maLop) ? `${API}/lophoc/${encodeURIComponent(item.maLop)}/anh` : null;
    return (
      field("maLop",       "Mã lớp",       { value: item?.maLop || "", disabled: isEdit, hint: isEdit ? "Không thể thay đổi mã lớp" : "VD: L01, L10A…" }) +
      field("tenLop",      "Tên lớp",      { value: item?.tenLop || "" }) +
      field("soHocSinh",   "Số học sinh",  { type: "number", value: item?.soHocSinh ?? 0, min: 0, max: 200 }) +
      field("maGiangVien", "Giáo viên CN", { type: "select", options: gvOptions(), value: item?.maGiangVien || "", required: false }) +
      fieldCheckbox("loaiLop", "Lớp chọn", item?.loaiLop || false) +
      field("ghiChu",      "Ghi chú",      { type: "textarea", value: item?.ghiChu || "", required: false }) +
      fieldFile("anhLop", "Ảnh lớp học", anhUrl)
    );
  }

  async function submitLopHoc(fd, maLopEditing, isEdit) {
    const soHocSinhRaw = fd.get("soHocSinh")?.trim();
    const body = {
      maLop:       isEdit ? maLopEditing : fd.get("maLop")?.trim(),
      tenLop:      fd.get("tenLop")?.trim(),
      maGiangVien: fd.get("maGiangVien")?.trim() || null,
      soHocSinh:   soHocSinhRaw !== "" && soHocSinhRaw != null ? parseInt(soHocSinhRaw, 10) : null,
      loaiLop:     fd.get("loaiLop") === "true",
      ghiChu:      fd.get("ghiChu")?.trim() || null,
    };

    const method = isEdit ? "PUT" : "POST";
    const path   = isEdit ? `/lophoc/${encodeURIComponent(maLopEditing)}` : "/lophoc";
    await request(path, { method, body: JSON.stringify(body) });

    const fileInput = modal.body.querySelector('input[type="file"]');
    if (fileInput && fileInput.files.length > 0) {
      const savedMaLop = isEdit ? maLopEditing : body.maLop;
      const formData   = new FormData();
      formData.append("file", fileInput.files[0]);
      const token = CyberAuth.getToken();
      const imgRes = await fetch(`${API}/lophoc/${encodeURIComponent(savedMaLop)}/anh`, {
        method: "POST",
        headers: token ? { Authorization: "Bearer " + token } : {},
        body: formData,
      });
      if (!imgRes.ok) {
        const errBody = await imgRes.json().catch(() => ({}));
        throw new Error(errBody.message || "Lưu ảnh thất bại");
      }
    }
  }

  document.getElementById("btn-add-lophoc").addEventListener("click", async () => {
    await refreshLookups();
    openModal("Thêm lớp học", formLopHoc(null, false), async (fd) => {
      await submitLopHoc(fd, null, false);
      showToast("Đã thêm lớp học");
      loadLopHoc(0);
    });
  });

  function editLopHoc(maLop, rows) {
    const item = rows.find((r) => r.maLop === maLop);
    if (!item) return;
    refreshLookups().then(() => {
      openModal("Sửa lớp học", formLopHoc(item, true), async (fd) => {
        await submitLopHoc(fd, maLop, true);
        showToast("Đã cập nhật lớp học");
        loadLopHoc(0);
      });
    });
  }

  async function deleteLopHoc(maLop, currentPage) {
    if (!confirm(`Xóa lớp ${maLop}?`)) return;
    try {
      await request(`/lophoc/${encodeURIComponent(maLop)}`, { method: "DELETE" });
      showToast("Đã xóa lớp học");
      loadLopHoc(currentPage);
    } catch (err) { showToast(err.message, true); }
  }

  function viewLopHoc(maLop, rows) {
    const item = rows.find((r) => r.maLop === maLop);
    if (!item) return;

    const loaiHtml = item.loaiLop
      ? `<span class="badge-loai chon">⭐ Lớp chọn</span>`
      : `<span class="badge-loai thuong">Lớp thường</span>`;

    const anhHtml = item.hasAnh
      ? `<div class="detail-img-wrap">
           <p class="detail-label">Ảnh lớp học</p>
           <img id="detail-anh-lop" src="" alt="Ảnh lớp" class="detail-img" style="display:none">
           <p id="detail-anh-loading" class="hint">Đang tải ảnh…</p>
         </div>`
      : `<p class="hint">📷 Chưa có ảnh lớp</p>`;

    openModal(`Chi tiết lớp — ${item.tenLop}`,
      `<div class="detail-grid">
        ${detailRow("Mã lớp",       item.maLop)}
        ${detailRow("Tên lớp",      item.tenLop)}
        ${detailRow("Giáo viên CN", item.maGiangVien || "—")}
        ${detailRow("Số học sinh",  `${item.soHocSinhHienTai}/${item.soHocSinh}`)}
        ${detailRowRaw("Loại lớp",  loaiHtml)}
        ${detailRow("Ghi chú",      item.ghiChu || "—")}
      </div>${anhHtml}`, null, true);

    if (item.hasAnh) {
      const token = CyberAuth.getToken();
      fetch(`${API}/lophoc/${encodeURIComponent(maLop)}/anh`, {
        headers: token ? { Authorization: "Bearer " + token } : {}
      })
        .then((r) => r.ok ? r.blob() : null)
        .then((blob) => {
          const img     = document.getElementById("detail-anh-lop");
          const loading = document.getElementById("detail-anh-loading");
          if (!img) return;
          if (blob) { img.src = URL.createObjectURL(blob); img.style.display = "block"; }
          if (loading) loading.textContent = blob ? "" : "Không tải được ảnh";
        });
    }
  }

  document.getElementById("filter-lophoc").addEventListener("submit", (e) => {
    e.preventDefault();
    loadLopHoc(0);
  });
  document.getElementById("filter-lophoc").addEventListener("reset", () => {
    setTimeout(() => loadLopHoc(0), 0);
  });

  async function loadGiaoVien(page = 0) {
    const el = document.getElementById("table-giaovien");
    setLoading(el);
    const filter = buildFilterQuery("filter-giaovien");
    try {
      const data = await request(`/giaovien?page=${page}${filter}`);
      const rows = data.content;
      cache.giaovien = rows;

      renderTable(el, [
        { key: "maGv",   label: "Mã GV" },
        { key: "tenGv",  label: "Họ tên" },
        { key: "tuoi",   label: "Tuổi" },
        { key: "ghiChu", label: "Ghi chú", format: (r) => r.ghiChu || "—" },
      ], rows, (row) => {
        const detail = `<button type="button" class="btn btn-secondary btn-sm" data-view-gv="${escapeHtml(row.maGv)}">Chi tiết</button>`;
        const edit   = CyberAuth.hasPermission('WRITE_GIAOVIEN') ? `<button type="button" class="btn btn-secondary btn-sm" data-edit-gv="${escapeHtml(row.maGv)}">Sửa</button>` : "";
        const del    = CyberAuth.hasPermission('WRITE_GIAOVIEN') ? `<button type="button" class="btn btn-danger btn-sm" data-del-gv="${escapeHtml(row.maGv)}">Xóa</button>` : "";
        return detail + edit + del;
      });

      renderPagination("pagination-giaovien", data, loadGiaoVien);

      el.querySelectorAll("[data-view-gv]").forEach((btn) =>
        btn.addEventListener("click", () => viewGiaoVien(btn.dataset.viewGv, rows)));
      el.querySelectorAll("[data-edit-gv]").forEach((btn) =>
        btn.addEventListener("click", () => editGiaoVien(btn.dataset.editGv, rows)));
      el.querySelectorAll("[data-del-gv]").forEach((btn) =>
        btn.addEventListener("click", () => deleteGiaoVien(btn.dataset.delGv, page)));
    } catch (err) { setError(el, err.message); }
  }

  function viewGiaoVien(maGv, rows) {
    const item = rows.find((r) => r.maGv === maGv);
    if (!item) return;
    // Hiển thị ngày vào làm theo định dạng dd/mm/yyyy
    const ngayVaoLamStr = item.ngayVaoLam
      ? new Date(item.ngayVaoLam).toLocaleDateString("vi-VN", { day: "2-digit", month: "2-digit", year: "numeric" })
      : "—";
    openModal(`Chi tiết giáo viên — ${item.maGv}`,
      `<div class="detail-grid">
        ${detailRow("Mã giáo viên", item.maGv)}
        ${detailRow("Họ và tên",   item.tenGv)}
        ${detailRow("Tuổi",        String(item.tuoi))}
        ${detailRow("Ngày vào làm", ngayVaoLamStr)}
        ${detailRow("Ghi chú",     item.ghiChu || "—")}
      </div>`, null, true);
  }

  function formGiaoVien(item, isEdit) {
    return (
      field("maGv",        "Mã giáo viên", { value: item?.maGv || "", disabled: isEdit }) +
      field("tenGv",       "Họ và tên",    { value: item?.tenGv || "" }) +
      field("tuoi",        "Tuổi",          { type: "number", value: item?.tuoi ?? "", min: 18, max: 70 }) +
      field("ngayVaoLam",  "Ngày vào làm",  { type: "date",   value: item?.ngayVaoLam || "", required: false,
                                               hint: "Ngày bắt đầu công tác tại trường" }) +
      field("ghiChu",      "Ghi chú",        { type: "textarea", value: item?.ghiChu || "", required: false })
    );
  }

  function bodyGvFromForm(fd, maGvEditing) {
    const tuoiRaw = fd.get("tuoi")?.trim();
    return {
      maGv:       maGvEditing || fd.get("maGv")?.trim(),
      tenGv:      fd.get("tenGv")?.trim(),
      tuoi:       tuoiRaw !== "" && tuoiRaw != null ? parseInt(tuoiRaw, 10) : null,
      ghiChu:     fd.get("ghiChu")?.trim() || null,
      ngayVaoLam: fd.get("ngayVaoLam") || null,  // Giá trị dạng "2024-01-15", null nếu rỗng
    };
  }

  document.getElementById("btn-add-giaovien").addEventListener("click", () => {
    openModal("Thêm giáo viên", formGiaoVien(null, false), async (fd) => {
      await request("/giaovien", { method: "POST", body: JSON.stringify(bodyGvFromForm(fd)) });
      showToast("Đã thêm giáo viên");
      loadGiaoVien(0);
    });
  });

  function editGiaoVien(maGv, rows) {
    const item = rows.find((r) => r.maGv === maGv);
    if (!item) return;
    openModal("Sửa giáo viên", formGiaoVien(item, true), async (fd) => {
      await request(`/giaovien/${encodeURIComponent(maGv)}`, { method: "PUT", body: JSON.stringify(bodyGvFromForm(fd, maGv)) });
      showToast("Đã cập nhật giáo viên");
      loadGiaoVien(0);
    });
  }

  async function deleteGiaoVien(maGv, currentPage) {
    if (!confirm(`Xóa giáo viên ${maGv}?`)) return;
    try {
      await request(`/giaovien/${encodeURIComponent(maGv)}`, { method: "DELETE" });
      showToast("Đã xóa giáo viên");
      loadGiaoVien(currentPage);
    } catch (err) { showToast(err.message, true); }
  }

  document.getElementById("filter-giaovien").addEventListener("submit", (e) => {
    e.preventDefault();
    loadGiaoVien(0);
  });
  document.getElementById("filter-giaovien").addEventListener("reset", () => {
    setTimeout(() => loadGiaoVien(0), 0);
  });

  async function loadReportHocSinh(page = 0) {
    const el = document.getElementById("table-report-hs");
    setLoading(el);
    const filter = buildFilterQuery("filter-report-hs");
    try {
      const data = await request(`/hocsinh/chi-tiet?page=${page}${filter}`);
      renderTable(el, [
        { key: "maHs",  label: "Mã HS" },
        { key: "tenHs", label: "Họ tên" },
        { key: "maLop", label: "Mã lớp" },
        { key: "tenLop",label: "Tên lớp" },
        { key: "tenGv", label: "Giáo viên" },
      ], data.content);
      renderPagination("pagination-report-hs", data, loadReportHocSinh);
    } catch (err) { setError(el, err.message); }
  }

  async function loadReportDSLop(page = 0) {
    const el = document.getElementById("table-report-dslop");
    setLoading(el);
    const filter = buildFilterQuery("filter-report-dslop");
    try {
      const data = await request(`/hocsinh/danh-sach-lop?page=${page}${filter}`);
      renderTable(el, [
        { key: "tenLop", label: "Lớp" },
        { key: "tenHs",  label: "Học sinh" },
      ], data.content);
      renderPagination("pagination-report-dslop", data, loadReportDSLop);
    } catch (err) { setError(el, err.message); }
  }

  async function loadReportGv2Lop() {
    const el = document.getElementById("table-report-gv2");
    setLoading(el);
    try {
      const rows = await request("/giaovien/co-tu-2-lop");
      renderTable(el, [
        { key: "tenGv",    label: "Giáo viên" },
        { key: "soLopHoc", label: "Số lớp phụ trách" },
      ], rows);
    } catch (err) { setError(el, err.message); }
  }

  document.getElementById("btn-refresh-report-hs").addEventListener("click",    () => loadReportHocSinh(0));
  document.getElementById("btn-refresh-report-dslop").addEventListener("click", () => loadReportDSLop(0));
  document.getElementById("btn-refresh-report-gv2").addEventListener("click",   loadReportGv2Lop);

  document.getElementById("filter-report-hs").addEventListener("submit", (e) => { e.preventDefault(); loadReportHocSinh(0); });
  document.getElementById("filter-report-hs").addEventListener("reset",  () => setTimeout(() => loadReportHocSinh(0), 0));

  document.getElementById("filter-report-dslop").addEventListener("submit", (e) => { e.preventDefault(); loadReportDSLop(0); });
  document.getElementById("filter-report-dslop").addEventListener("reset",  () => setTimeout(() => loadReportDSLop(0), 0));

  // --- ADMIN LOGIC ---
  let adminCache = { roles: [], permissions: [] };

  async function loadAdminData() {
    await Promise.all([loadAdminUsers(), loadAdminRoles()]);
  }

  async function loadAdminUsers(keyword = "") {
    const el = document.getElementById("table-admin-users");
    setLoading(el);
    try {
      // Gọi backend với keyword — backend tự lọc trong DB
      const query = keyword ? `?keyword=${encodeURIComponent(keyword)}` : "";
      const [users, roles] = await Promise.all([
        request(`/admin/users${query}`),
        request("/admin/roles"),
      ]);
      adminCache.roles = roles;

      renderAdminUsersTable(users, roles, el, keyword);

      // Gắn sự kiện tìm kiếm — chỉ gắn 1 lần khi panel mở lần đầu
      const searchInput = document.getElementById("search-admin-users");
      const clearBtn    = document.getElementById("btn-clear-search-users");

      if (searchInput && !searchInput._bound) {
        searchInput._bound = true;
        let debounceTimer;
        searchInput.addEventListener("input", () => {
          // Debounce 350ms: đợi user gõ xong mới gọi API, tránh spam request
          clearTimeout(debounceTimer);
          debounceTimer = setTimeout(() => {
            loadAdminUsers(searchInput.value.trim());
          }, 350);
        });
      }
      if (clearBtn && !clearBtn._bound) {
        clearBtn._bound = true;
        clearBtn.addEventListener("click", () => {
          const searchInput = document.getElementById("search-admin-users");
          if (searchInput) searchInput.value = "";
          loadAdminUsers("");
        });
      }
    } catch (err) { setError(el, err.message); }
  }

  function renderAdminUsersTable(users, roles, el, keyword = "") {
    if (users.length === 0 && keyword) {
      el.innerHTML = `<p style="padding:1.5rem; color:var(--text-muted); text-align:center;">
        Không tìm thấy người dùng nào khớp với "<strong>${escapeHtml(keyword)}</strong>"
      </p>`;
      return;
    }

    renderTable(el, [
      { key: "username", label: "Tên đăng nhập" },
      { key: "maGv",     label: "Mã GV", format: (r) => r.maGv || "—" },
      { key: "role",     label: "Vai trò", format: (r) => r.role?.tenRole || "—" },
    ], users, (row) => {
      const roleOptions = roles.map(r =>
        `<option value="${r.id}" ${r.id === row.role?.id ? "selected" : ""}>${escapeHtml(r.tenRole)}</option>`
      ).join("");
      return `<select onchange="window.changeUserRole(${row.id}, this.value)" class="form-field">
                <option value="">— Chọn vai trò —</option>
                ${roleOptions}
              </select>`;
    });
  }


  window.changeUserRole = async function(userId, roleId) {
    if (!roleId) return;
    try {
      await request(`/admin/users/${userId}/role`, { method: "PUT", body: JSON.stringify({ roleId: parseInt(roleId) }) });
      showToast("Đã cập nhật vai trò người dùng");
    } catch (err) { 
      showToast(err.message, true); 
      loadAdminUsers();
    }
  };

  async function loadAdminRoles() {
    const el = document.getElementById("table-admin-roles");
    setLoading(el);
    try {
      const [roles, perms] = await Promise.all([
        request("/admin/roles"),
        request("/admin/permissions"),
      ]);
      adminCache.roles = roles;
      adminCache.permissions = perms;

      renderTable(el, [
        { key: "tenRole", label: "Tên Role" },
        { key: "moTa",    label: "Mô tả", format: (r) => r.moTa || "—" },
        { key: "perms",   label: "Quyền hiện tại", format: (r) => r.permissions.map(p => p.maQuyen).join(", ") || "—" },
      ], roles, (row) => {
        const isSystem = ["ADMIN", "GIAO_VIEN", "BAN_GIAM_HIEU"].includes(row.tenRole);
        const deleteBtn = isSystem
          ? `<button type="button" class="btn btn-secondary btn-sm" disabled title="Không thể xóa role hệ thống">Xóa</button>`
          : `<button type="button" class="btn btn-danger btn-sm" onclick="window.deleteRole(${row.id}, '${row.tenRole}')">Xóa</button>`;
        return `<div style="display:flex;gap:0.5rem;align-items:center;">
                  <button type="button" class="btn btn-secondary btn-sm" onclick="window.editRolePermissions(${row.id})">Sửa quyền</button>
                  ${deleteBtn}
                </div>`;
      });
    } catch (err) { setError(el, err.message); }
  }

  document.getElementById("btn-add-role").addEventListener("click", () => {
    openModal(
      "Thêm Role mới",
      field("tenRole", "Tên Role (VD: KETOAN)") + field("moTa", "Mô tả"),
      async (fd) => {
        // Toàn bộ validation (trùng tên, rỗng, chuẩn hóa) do backend xử lý
        await request("/admin/roles", { method: "POST", body: JSON.stringify({ tenRole: fd.get("tenRole"), moTa: fd.get("moTa") }) });
        showToast("Đã thêm Role thành công");
        loadAdminRoles();
      }
    );
  });

  window.editRolePermissions = function(roleId) {
    const role = adminCache.roles.find(r => r.id === roleId);
    if (!role) return;
    const currentPermIds = role.permissions.map(p => p.id);
    
    let html = `<div class="permissions-grid">`;
    adminCache.permissions.forEach(p => {
      html += fieldCheckbox(`perm_${p.id}`, `${p.maQuyen} — ${p.moTa}`, currentPermIds.includes(p.id));
    });
    html += `</div>`;

    openModal(`Cập nhật quyền cho: ${role.tenRole}`, html, async (fd) => {
      const selectedIds = adminCache.permissions.filter(p => fd.get(`perm_${p.id}`) === "true").map(p => p.id);
      await request(`/admin/roles/${roleId}/permissions`, { method: "PUT", body: JSON.stringify({ permissionIds: selectedIds }) });
      showToast("Đã cập nhật quyền");
      loadAdminRoles();
    });
  };

  window.deleteRole = async function(roleId, tenRole) {
    if (!confirm(`Bạn có chắc muốn xóa vai trò "${tenRole}" không?\nHành động này không thể hoàn tác!`)) return;
    try {
      await request(`/admin/roles/${roleId}`, { method: "DELETE" });
      showToast(`Đã xóa vai trò "${tenRole}"`);
      loadAdminRoles();
    } catch (err) {
      showToast(err.message || "Không thể xóa vai trò này", true);
    }
  };

  document.addEventListener("DOMContentLoaded", async () => {
    updateUserDisplay();
    document.getElementById("btn-logout").addEventListener("click", () => CyberAuth.logout());
    await checkApiStatus();
    await refreshLookups();
    loadHocSinh(0);
  });

  // Xuất Báo cáo Danh sách Lớp
  const btnExportDsLop = document.getElementById("btn-export-dslop");
  if (btnExportDsLop && !btnExportDsLop._bound) {
    btnExportDsLop._bound = true;
    btnExportDsLop.addEventListener("click", () => {
      const filterForm = document.getElementById("filter-report-dslop");
      const fd = filterForm ? new FormData(filterForm) : null;
      const maLop = fd?.get("maLop")?.trim() || "";

      const exportUrl = `${API}/hocsinh/export-dslop${maLop ? '?maLop=' + encodeURIComponent(maLop) : ''}`;
      showToast("Đang chuẩn bị file Excel, vui lòng chờ...");

      fetch(exportUrl, { headers: CyberAuth.authHeaders() })
          .then(res => res.ok ? res.blob() : Promise.reject("Lỗi tải file"))
          .then(blob => {
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = "bao_cao_ds_lop.xlsx";
            document.body.appendChild(a); a.click(); a.remove();
            window.URL.revokeObjectURL(url);
          }).catch(err => showToast(err, true));
    });
  }

  // Xuất Báo cáo GV dạy >= 2 lớp
  const btnExportGv2 = document.getElementById("btn-export-gv2");
  if (btnExportGv2 && !btnExportGv2._bound) {
    btnExportGv2._bound = true;
    btnExportGv2.addEventListener("click", () => {
      showToast("Đang chuẩn bị file Excel, vui lòng chờ...");
      fetch(`${API}/giaovien/export-gv2`, { headers: CyberAuth.authHeaders() })
          .then(res => res.ok ? res.blob() : Promise.reject("Lỗi tải file"))
          .then(blob => {
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = "bao_cao_gv_2_lop.xlsx";
            document.body.appendChild(a); a.click(); a.remove();
            window.URL.revokeObjectURL(url);
          }).catch(err => showToast(err, true));
    });
  }
})();
