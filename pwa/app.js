(() => {
  const EVAL_LABELS = {
    EXCELLENT: { label: "ممتاز", cls: "sage" },
    VERY_GOOD: { label: "جيد جداً", cls: "gold" },
    GOOD: { label: "جيد", cls: "lavender" },
    NEEDS_REVIEW: { label: "يحتاج مراجعة", cls: "amber" }
  };

  const ATT_LABELS = {
    PRESENT: { label: "حاضرة", cls: "sage" },
    ABSENT: { label: "غائبة", cls: "crimson" },
    LATE: { label: "متأخرة", cls: "amber" }
  };

  const ICONS = {
    groups: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/></svg>`,
    person: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>`,
    check: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>`,
    absent: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5 13.59L15.59 17 12 13.41 8.41 17 7 15.59 10.59 12 7 8.41 8.41 7 12 10.59 15.59 7 17 8.41 13.41 12 17 15.59z"/></svg>`,
    heart: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>`,
    settings: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M19.14 12.94c.04-.31.06-.63.06-.94s-.02-.63-.06-.94l2.03-1.58a.5.5 0 0 0 .12-.64l-1.92-3.32a.5.5 0 0 0-.6-.22l-2.39.96a7.1 7.1 0 0 0-1.63-.94l-.36-2.54a.5.5 0 0 0-.49-.42h-3.84a.5.5 0 0 0-.49.42l-.36 2.54c-.58.23-1.12.55-1.63.94l-2.39-.96a.5.5 0 0 0-.6.22L2.7 8.84a.5.5 0 0 0 .12.64l2.03 1.58c-.04.31-.06.63-.06.94s.02.63.06.94L2.82 14.52a.5.5 0 0 0-.12.64l1.92 3.32c.14.24.43.34.68.22l2.39-.96c.5.39 1.05.71 1.63.94l.36 2.54c.05.24.25.42.49.42h3.84c.24 0 .44-.18.49-.42l.36-2.54c.58-.23 1.13-.55 1.63-.94l2.39.96c.25.12.54.02.68-.22l1.92-3.32a.5.5 0 0 0-.12-.64l-2.03-1.58zM12 15.6A3.6 3.6 0 1 1 12 8.4a3.6 3.6 0 0 1 0 7.2z"/></svg>`,
    book: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/></svg>`,
    chart: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M5 9.2h3V19H5zM10.6 5h2.8v14h-2.8zm5.6 8H19v6h-2.8z"/></svg>`,
    event: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M19 3h-1V1h-2v2H8V1H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 16H5V8h14v11z"/></svg>`,
    plus: `<svg viewBox="0 0 24 24" width="26" height="26" fill="currentColor"><path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/></svg>`,
    back: `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z"/></svg>`,
    edit: `<svg viewBox="0 0 24 24" width="19" height="19" fill="currentColor"><path d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"/></svg>`,
    trash: `<svg viewBox="0 0 24 24" width="19" height="19" fill="currentColor"><path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/></svg>`,
    pdf: `<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor"><path d="M19 8H5c-1.66 0-3 1.34-3 3v6h4v4h12v-4h4v-6c0-1.66-1.34-3-3-3zm-3 11H8v-5h8v5zm3-7c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm-1-9H6v4h12V3z"/></svg>`
  };

  const state = {
    route: "dashboard",
    selectedStudentId: null,
    studentDetailTab: "mem",
    circleExpandedId: null,
    studentSearch: "",
    studentCircleFilter: "all",
    attTab: "daily",
    attDate: todayIso(),
    attMonth: currentMonthIso(),
    attCircleFilter: "all",
    repType: "mem",
    repPeriod: "monthly",
    repSearch: "",
    circles: [],
    students: [],
    memorizations: [],
    revisions: [],
    attendances: [],
    teacherName: "",
    pinEnabled: false,
    pinHash: "",
    pinSalt: "",
    unlocked: true,
    enteredPin: ""
  };

  function todayIso() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
  }

  function currentMonthIso() {
    return todayIso().slice(0, 7);
  }

  function shiftDays(iso, delta) {
    const d = new Date(`${iso}T12:00:00`);
    d.setDate(d.getDate() + delta);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
  }

  function shiftMonths(monthIso, delta) {
    const [y, m] = monthIso.split("-").map(Number);
    const d = new Date(y, m - 1 + delta, 1);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
  }

  function formatArDate(iso) {
    if (!iso) return "";
    const d = new Date(`${iso}T12:00:00`);
    if (isNaN(d.getTime())) return iso;
    return d.toLocaleDateString("ar-EG", { day: "numeric", month: "long", year: "numeric" });
  }

  function formatArMonth(monthIso) {
    const [y, m] = monthIso.split("-").map(Number);
    const d = new Date(y, m - 1, 1);
    return d.toLocaleDateString("ar-EG", { month: "long", year: "numeric" });
  }

  function esc(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  let toastTimer = null;
  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 2800);
  }

  async function loadAll() {
    const [circles, students, mems, revs, atts, teacherName, pinEnabled, pinHash, pinSalt] = await Promise.all([
      MahabbatDB.getAll("circles"),
      MahabbatDB.getAll("students"),
      MahabbatDB.getAll("memorizations"),
      MahabbatDB.getAll("revisions"),
      MahabbatDB.getAll("attendances"),
      MahabbatDB.getSetting("teacherName", ""),
      MahabbatDB.getSetting("pinEnabled", false),
      MahabbatDB.getSetting("pinHash", ""),
      MahabbatDB.getSetting("pinSalt", "")
    ]);
    state.circles = circles.sort((a, b) => (b.createdAt || 0) - (a.createdAt || 0));
    state.students = students.sort((a, b) => (a.fullName || "").localeCompare(b.fullName || "", "ar"));
    state.memorizations = mems.sort((a, b) => (b.dateIso || "").localeCompare(a.dateIso || "") || (b.createdAt || 0) - (a.createdAt || 0));
    state.revisions = revs.sort((a, b) => (b.dateIso || "").localeCompare(a.dateIso || "") || (b.createdAt || 0) - (a.createdAt || 0));
    state.attendances = atts.sort((a, b) => (b.dateIso || "").localeCompare(a.dateIso || ""));
    state.teacherName = teacherName || "";
    state.pinEnabled = Boolean(pinEnabled && pinHash);
    state.pinHash = pinHash || "";
    state.pinSalt = pinSalt || "";
  }

  function avatarSrc(student) {
    return student && student.photoDataUrl ? student.photoDataUrl : "./images/student-placeholder.jpg";
  }

  function evalBadge(code) {
    const info = EVAL_LABELS[code] || EVAL_LABELS.GOOD;
    return `<span class="badge ${info.cls}">${info.label}</span>`;
  }

  function attBadge(code) {
    const info = ATT_LABELS[code] || ATT_LABELS.PRESENT;
    return `<span class="badge ${info.cls}">${info.label}</span>`;
  }

  function compressImage(file) {
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.onload = (e) => {
        const img = new Image();
        img.onload = () => {
          const maxSide = 320;
          const scale = Math.min(1, maxSide / Math.max(img.width, img.height));
          const canvas = document.createElement("canvas");
          canvas.width = Math.round(img.width * scale);
          canvas.height = Math.round(img.height * scale);
          const ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
          resolve(canvas.toDataURL("image/jpeg", 0.78));
        };
        img.onerror = () => resolve(null);
        img.src = e.target.result;
      };
      reader.onerror = () => resolve(null);
      reader.readAsDataURL(file);
    });
  }

  function navigate(route, studentId = null) {
    state.route = route;
    if (studentId !== null) state.selectedStudentId = studentId;
    window.scrollTo({ top: 0, behavior: "instant" });
    render();
  }

  function updateBottomNav() {
    const nav = document.getElementById("bottom-nav");
    const topRoutes = ["dashboard", "circles", "students", "attendance", "reports"];
    if (topRoutes.includes(state.route)) {
      nav.classList.remove("hidden");
      nav.querySelectorAll(".nav-btn").forEach((btn) => {
        btn.classList.toggle("active", btn.dataset.route === state.route);
      });
    } else {
      nav.classList.add("hidden");
    }
  }

  function render() {
    updateBottomNav();
    const main = document.getElementById("app-main");
    if (state.route === "dashboard") main.innerHTML = renderDashboard();
    else if (state.route === "circles") main.innerHTML = renderCircles();
    else if (state.route === "students") main.innerHTML = renderStudents();
    else if (state.route === "student_detail") main.innerHTML = renderStudentDetail();
    else if (state.route === "attendance") main.innerHTML = renderAttendance();
    else if (state.route === "reports") main.innerHTML = renderReports();
    else if (state.route === "settings") main.innerHTML = renderSettings();
    else if (state.route === "dedication") main.innerHTML = renderDedication();
    bindRouteEvents();
  }

  // ---- SCREENS ----
  function renderDashboard() {
    const today = todayIso();
    const todayAtt = state.attendances.filter((a) => a.dateIso === today);
    const present = todayAtt.filter((a) => a.status === "PRESENT").length;
    const absent = todayAtt.filter((a) => a.status === "ABSENT").length;
    const todayMems = state.memorizations.filter((m) => m.dateIso === today);
    const needsReview = state.revisions.filter((r) => r.needsReRevision).length;
    const greeting = state.teacherName.trim() || "معلمتي الفاضلة";
    const studentsById = Object.fromEntries(state.students.map((s) => [s.id, s]));

    return `
      <header class="top-header">
        <div>
          <h1 class="page-title">محبة القرآن</h1>
          <p class="page-subtitle">${formatArDate(today)} • يعمل محلياً دون إنترنت</p>
        </div>
        <div class="flex-row" style="gap:2px;">
          <button class="icon-btn primary" data-nav="dedication" aria-label="إهداء">${ICONS.heart}</button>
          <button class="icon-btn" data-nav="settings" aria-label="الإعدادات">${ICONS.settings}</button>
        </div>
      </header>

      <section class="hero-banner">
        <img src="./images/dashboard-banner.jpg" alt="" />
        <div class="hero-scrim">
          <span class="hero-pill">السلام عليكم ورحمة الله</span>
          <h2 class="hero-title">أهلاً بكِ يا ${esc(greeting)}</h2>
          <p class="hero-sub">بارك الله في وقتكِ وجهودكِ في تعليم كتاب الله الكريم.</p>
        </div>
      </section>

      <section class="kpi-grid">
        <div class="kpi-card" data-nav="circles">
          <div class="kpi-icon" style="background:var(--rose-soft);color:var(--rose);">${ICONS.groups}</div>
          <div><div class="kpi-val">${state.circles.length}</div><div class="kpi-lbl">عدد الحلقات</div></div>
        </div>
        <div class="kpi-card" data-nav="students">
          <div class="kpi-icon" style="background:var(--gold-soft);color:var(--on-gold-container);">${ICONS.person}</div>
          <div><div class="kpi-val">${state.students.length}</div><div class="kpi-lbl">إجمالي الطالبات</div></div>
        </div>
        <div class="kpi-card" data-nav="attendance">
          <div class="kpi-icon" style="background:var(--sage-bg);color:var(--sage);">${ICONS.check}</div>
          <div><div class="kpi-val">${present}</div><div class="kpi-lbl">الحاضرات اليوم</div></div>
        </div>
        <div class="kpi-card" data-nav="attendance">
          <div class="kpi-icon" style="background:var(--crimson-bg);color:var(--crimson);">${ICONS.absent}</div>
          <div><div class="kpi-val">${absent}</div><div class="kpi-lbl">الغائبات اليوم</div></div>
        </div>
      </section>

      <div class="section-header"><h3 class="section-title">الوصول السريع</h3></div>
      <div class="quick-grid">
        <button class="quick-tile" data-nav="circles"><span class="quick-circle">${ICONS.groups}</span><span>الحلقات</span></button>
        <button class="quick-tile" data-nav="students"><span class="quick-circle">${ICONS.person}</span><span>الطالبات</span></button>
        <button class="quick-tile" data-nav="attendance"><span class="quick-circle">${ICONS.event}</span><span>الحضور</span></button>
        <button class="quick-tile" data-nav="reports"><span class="quick-circle">${ICONS.chart}</span><span>التقارير</span></button>
      </div>

      ${needsReview > 0 ? `
        <div class="card amber-alert clickable mt-12" data-nav="reports">
          <div class="flex-row">
            ${ICONS.book}
            <div class="small bold">لديكِ ${needsReview} سجل مراجعة يحتاج إلى إعادة مراجعة</div>
          </div>
        </div>
      ` : ""}

      <div class="section-header">
        <h3 class="section-title">ملخص الحفظ اليومي (${todayMems.length})</h3>
        <button class="link-btn" data-nav="reports">التقارير</button>
      </div>

      ${todayMems.length === 0 ? `
        <div class="empty-state">
          <div class="empty-icon">${ICONS.book}</div>
          <h3>لا يوجد تسميع مسجّل اليوم بعد</h3>
          <p>ابدئي بإضافة حلقة وطالباتكِ لتوثيق الحفظ والمراجعة اليومية بكل يسر.</p>
          <button class="btn primary" data-nav="${state.circles.length === 0 ? "circles" : "students"}">
            ${state.circles.length === 0 ? "إدارة الحلقات" : "عرض الطالبات"}
          </button>
        </div>
      ` : todayMems.slice(0, 6).map((m) => `
        <div class="card clickable" data-open-student="${m.studentId}">
          <div class="flex-between">
            <div class="grow">
              <div class="bold">${esc(studentsById[m.studentId]?.fullName || "طالبة")}</div>
              <div class="small muted">سورة ${esc(m.surahName)} • من الآية ${m.fromAyah} إلى ${m.toAyah}</div>
              ${m.amountDescription ? `<div class="small gold-text">المقدار: ${esc(m.amountDescription)}</div>` : ""}
            </div>
            ${evalBadge(m.evaluation)}
          </div>
        </div>
      `).join("")}

      <div class="ornament-divider" style="margin:18px 0 12px;"><span>✦</span></div>
      <div class="card rose-tint clickable" data-nav="dedication">
        <div class="flex-row">
          <div class="quick-circle" style="background:#fff;width:44px;height:44px;">${ICONS.heart}</div>
          <div>
            <div class="bold rose-text">إهداء خاص</div>
            <div class="small" style="color:var(--on-rose-container);">رسالة محبة وتقدير لمعلمة كتاب الله الكريم</div>
          </div>
        </div>
      </div>
    `;
  }

  function renderCircles() {
    return `
      <header class="top-header">
        <div>
          <h1 class="page-title">الحلقات القرآنية</h1>
          <p class="page-subtitle">إدارة الحلقات والمستويات الدراسية وعرض طالبات كل حلقة</p>
        </div>
      </header>

      ${state.circles.length === 0 ? `
        <div class="empty-state">
          <div class="empty-icon">${ICONS.groups}</div>
          <h3>لم تضيفي أي حلقة قرآنية بعد</h3>
          <p>اضغطي على زر الإضافة لإنشاء أول حلقة وتحديد اسم المعلمة والمستوى الدراسي.</p>
          <button class="btn primary" id="empty-add-circle">إضافة حلقة جديدة</button>
        </div>
      ` : state.circles.map((c) => {
        const members = state.students.filter((s) => s.circleId === c.id);
        const expanded = state.circleExpandedId === c.id;
        return `
          <div class="card ${expanded ? "gold-border" : ""}">
            <div class="flex-row">
              <div class="kpi-icon" style="background:var(--rose-soft);color:var(--rose);">${ICONS.groups}</div>
              <div class="grow">
                <div class="bold">${esc(c.name)}</div>
                <div class="small muted">المعلمة: ${esc(c.teacherName || "غير محددة")}</div>
              </div>
              <button class="icon-btn gold" data-edit-circle="${c.id}" aria-label="تعديل">${ICONS.edit}</button>
              <button class="icon-btn danger" data-del-circle="${c.id}" aria-label="حذف">${ICONS.trash}</button>
            </div>
            <div class="flex-row mt-8" style="flex-wrap:wrap;gap:6px;">
              <span class="badge gold">المستوى: ${esc(c.level || "عام")}</span>
              <span class="badge rose">${members.length} طالبة</span>
            </div>
            ${c.scheduleNote ? `<div class="small muted mt-8">الموعد: ${esc(c.scheduleNote)}</div>` : ""}
            <div style="border-top:1px solid var(--divider);margin-top:10px;padding-top:6px;">
              <button class="link-btn" style="width:100%;display:flex;justify-content:space-between;align-items:center;" data-toggle-circle="${c.id}">
                <span>${expanded ? "إخفاء طالبات الحلقة" : `عرض طالبات الحلقة (${members.length})`}</span>
                <span>${expanded ? "▲" : "▼"}</span>
              </button>
              ${expanded ? (members.length === 0
                ? `<p class="small muted" style="margin:6px 0;">لا توجد طالبات في هذه الحلقة حالياً.</p>`
                : members.map((s) => `
                  <div class="card soft-tint clickable" style="padding:10px;margin:8px 0 0;" data-open-student="${s.id}">
                    <div class="flex-row">
                      <img class="avatar sm" src="${avatarSrc(s)}" alt="${esc(s.fullName)}" />
                      <div>
                        <div class="small bold">${esc(s.fullName)}</div>
                        <div style="font-size:11px;" class="muted">التسجيل: ${esc(s.enrollmentDate)}</div>
                      </div>
                    </div>
                  </div>
                `).join("")) : ""}
            </div>
          </div>
        `;
      }).join("")}

      <button class="fab" id="fab-add-circle" aria-label="إضافة حلقة جديدة">${ICONS.plus}</button>
    `;
  }

  function renderStudents() {
    const circlesById = Object.fromEntries(state.circles.map((c) => [c.id, c]));
    const filtered = state.students.filter((s) => {
      const okCircle = state.studentCircleFilter === "all" || String(s.circleId) === String(state.studentCircleFilter);
      const q = state.studentSearch.trim();
      const okQ = !q || (s.fullName || "").includes(q);
      return okCircle && okQ;
    });

    return `
      <header class="top-header">
        <div>
          <h1 class="page-title">إدارة الطالبات</h1>
          <p class="page-subtitle">إجمالي الطالبات: ${state.students.length} طالبة</p>
        </div>
      </header>

      <div class="field">
        <input class="input" id="student-search" type="search" placeholder="ابحثي عن طالبة بالاسم..." value="${esc(state.studentSearch)}" />
      </div>

      ${state.circles.length > 0 ? `
        <div class="chips-row">
          <button class="chip ${state.studentCircleFilter === "all" ? "active" : ""}" data-student-filter="all">الكل (${state.students.length})</button>
          ${state.circles.map((c) => {
            const cnt = state.students.filter((s) => s.circleId === c.id).length;
            return `<button class="chip ${String(state.studentCircleFilter) === String(c.id) ? "active" : ""}" data-student-filter="${c.id}">${esc(c.name)} (${cnt})</button>`;
          }).join("")}
        </div>
      ` : ""}

      ${filtered.length === 0 ? `
        <div class="empty-state">
          <div class="empty-icon">${ICONS.person}</div>
          <h3>${state.students.length === 0 ? "لا توجد طالبات مسجلات بعد" : "لا توجد نتائج مطابقة"}</h3>
          <p>${state.students.length === 0 ? "أضيفي بيانات الطالبات لمتابعة الحفظ والمراجعة وسجل الحضور لكل طالبة." : "جربي البحث باسم آخر أو اختاري حلقة أخرى."}</p>
          ${state.students.length === 0 ? `<button class="btn primary" id="empty-add-student">إضافة طالبة جديدة</button>` : ""}
        </div>
      ` : filtered.map((s) => {
        const cName = s.circleId != null ? (circlesById[s.circleId]?.name || "بدون حلقة") : "بدون حلقة";
        const mCnt = state.memorizations.filter((m) => m.studentId === s.id).length;
        const rCnt = state.revisions.filter((r) => r.studentId === s.id).length;
        return `
          <div class="card clickable" data-open-student="${s.id}">
            <div class="flex-row">
              <img class="avatar" src="${avatarSrc(s)}" alt="${esc(s.fullName)}" />
              <div class="grow">
                <div class="bold">${esc(s.fullName)}</div>
                <div class="small muted">${esc(cName)} • سجّلت: ${esc(s.enrollmentDate)}</div>
                <div class="flex-row" style="gap:6px;margin-top:5px;">
                  <span class="badge rose">حفظ: ${mCnt}</span>
                  <span class="badge gold">مراجعة: ${rCnt}</span>
                </div>
              </div>
              <span class="muted">‹</span>
            </div>
          </div>
        `;
      }).join("")}

      <button class="fab" id="fab-add-student" aria-label="إضافة طالبة جديدة">${ICONS.plus}</button>
    `;
  }

  function renderStudentDetail() {
    const s = state.students.find((st) => st.id === state.selectedStudentId);
    if (!s) {
      return `<div class="empty-state"><h3>الطالبة غير موجودة</h3><button class="btn primary" data-nav="students">عودة للطالبات</button></div>`;
    }
    const cName = s.circleId != null ? (state.circles.find((c) => c.id === s.circleId)?.name || "بدون حلقة") : "بدون حلقة";
    const mems = state.memorizations.filter((m) => m.studentId === s.id);
    const revs = state.revisions.filter((r) => r.studentId === s.id);
    const atts = state.attendances.filter((a) => a.studentId === s.id);
    const pCnt = atts.filter((a) => a.status === "PRESENT").length;
    const aCnt = atts.filter((a) => a.status === "ABSENT").length;
    const lCnt = atts.filter((a) => a.status === "LATE").length;

    let tabHtml = "";
    if (state.studentDetailTab === "mem") {
      tabHtml = mems.length === 0
        ? `<div class="empty-state"><div class="empty-icon">${ICONS.book}</div><h3>لا توجد سجلات حفظ بعد</h3><p>سجّلي أول تسميع مع اسم السورة ونطاق الآيات والتقييم.</p><button class="btn primary" id="empty-add-mem">تسجيل حفظ جديد</button></div>`
        : mems.map((m) => `
          <div class="card">
            <div class="flex-between">
              <div class="bold">سورة ${esc(m.surahName)}</div>
              ${evalBadge(m.evaluation)}
            </div>
            <div class="small muted mt-8">من الآية ${m.fromAyah} إلى الآية ${m.toAyah} • ${formatArDate(m.dateIso)}</div>
            ${m.amountDescription ? `<div class="small gold-text">مقدار الحفظ: ${esc(m.amountDescription)}</div>` : ""}
            ${m.teacherNotes ? `<div class="small mt-8">ملاحظة المعلمة: ${esc(m.teacherNotes)}</div>` : ""}
            <div class="flex-row" style="justify-content:flex-end;margin-top:4px;">
              <button class="icon-btn gold" data-edit-mem="${m.id}">${ICONS.edit}</button>
              <button class="icon-btn danger" data-del-mem="${m.id}">${ICONS.trash}</button>
            </div>
          </div>
        `).join("");
    } else if (state.studentDetailTab === "rev") {
      tabHtml = revs.length === 0
        ? `<div class="empty-state"><div class="empty-icon">${ICONS.book}</div><h3>لا توجد سجلات مراجعة بعد</h3><p>سجّلي السور التي تمت مراجعتها ومستوى الإتقان.</p><button class="btn primary" id="empty-add-rev">تسجيل مراجعة جديدة</button></div>`
        : revs.map((r) => `
          <div class="card" style="${r.needsReRevision ? "border-color:rgba(177,116,35,0.45);" : ""}">
            <div class="flex-between">
              <div class="bold grow">${esc(r.surahNames)}</div>
              ${evalBadge(r.masteryLevel)}
            </div>
            <div class="small muted mt-8">${formatArDate(r.dateIso)} • المقدار: ${esc(r.amountDescription || "غير محدد")}</div>
            ${r.needsReRevision ? `<div class="mt-8"><span class="badge amber">تحتاج إلى إعادة مراجعة</span></div>` : ""}
            ${r.teacherNotes ? `<div class="small mt-8">ملاحظة: ${esc(r.teacherNotes)}</div>` : ""}
            <div class="flex-between mt-8">
              <button class="link-btn" data-toggle-rev="${r.id}">${r.needsReRevision ? "إلغاء وسم الإعادة" : "وسم لإعادة المراجعة"}</button>
              <div class="flex-row" style="gap:0;">
                <button class="icon-btn gold" data-edit-rev="${r.id}">${ICONS.edit}</button>
                <button class="icon-btn danger" data-del-rev="${r.id}">${ICONS.trash}</button>
              </div>
            </div>
          </div>
        `).join("");
    } else {
      tabHtml = atts.length === 0
        ? `<div class="empty-state"><div class="empty-icon">${ICONS.event}</div><h3>لا يوجد سجل حضور بعد</h3><p>استخدمي قسم الحضور لتسجيل حضور الطالبة يومياً.</p></div>`
        : atts.map((a) => `
          <div class="card">
            <div class="flex-between">
              <div class="grow">
                <div class="bold small">${formatArDate(a.dateIso)}</div>
                ${a.note ? `<div class="small muted">${esc(a.note)}</div>` : ""}
              </div>
              ${attBadge(a.status)}
            </div>
          </div>
        `).join("");
    }

    return `
      <header class="top-header">
        <div class="flex-row" style="gap:4px;">
          <button class="icon-btn" data-nav="students" aria-label="رجوع">${ICONS.back}</button>
          <h1 class="page-title" style="font-size:24px;">${esc(s.fullName)}</h1>
        </div>
        <div class="flex-row" style="gap:0;">
          <button class="icon-btn primary" id="btn-student-pdf" aria-label="تصدير PDF">${ICONS.pdf}</button>
          <button class="icon-btn gold" id="btn-edit-student" aria-label="تعديل">${ICONS.edit}</button>
          <button class="icon-btn danger" id="btn-del-student" aria-label="حذف">${ICONS.trash}</button>
        </div>
      </header>

      <div class="card gold-border">
        <div class="flex-row">
          <img class="avatar lg" src="${avatarSrc(s)}" alt="${esc(s.fullName)}" />
          <div class="grow">
            <div class="bold" style="font-size:17px;">${esc(s.fullName)}</div>
            <div class="small rose-text bold">الحلقة: ${esc(cName)}</div>
            <div class="small muted">التسجيل: ${esc(s.enrollmentDate)}</div>
            ${s.phone ? `<div class="small muted">الهاتف: ${esc(s.phone)}</div>` : ""}
          </div>
        </div>
        ${s.notes ? `<div class="card soft-tint small mt-12" style="padding:10px;margin-bottom:0;">ملاحظات: ${esc(s.notes)}</div>` : ""}
        <div class="mini-stats">
          <div><div class="mini-stat-val">${mems.length}</div><div class="mini-stat-lbl">الحفظ</div></div>
          <div><div class="mini-stat-val">${revs.length}</div><div class="mini-stat-lbl">المراجعة</div></div>
          <div><div class="mini-stat-val">${pCnt}</div><div class="mini-stat-lbl">الحضور</div></div>
          <div><div class="mini-stat-val">${aCnt}</div><div class="mini-stat-lbl">الغياب</div></div>
          <div><div class="mini-stat-val">${lCnt}</div><div class="mini-stat-lbl">التأخر</div></div>
        </div>
      </div>

      <div class="tabs">
        <button class="tab-btn ${state.studentDetailTab === "mem" ? "active" : ""}" data-st-tab="mem">الحفظ (${mems.length})</button>
        <button class="tab-btn ${state.studentDetailTab === "rev" ? "active" : ""}" data-st-tab="rev">المراجعة (${revs.length})</button>
        <button class="tab-btn ${state.studentDetailTab === "att" ? "active" : ""}" data-st-tab="att">الحضور (${atts.length})</button>
      </div>

      ${tabHtml}

      ${state.studentDetailTab !== "att" ? `<button class="fab" id="fab-add-record" aria-label="إضافة">${ICONS.plus}</button>` : ""}
    `;
  }

  function renderAttendance() {
    const filteredStudents = state.students.filter((s) =>
      state.attCircleFilter === "all" || String(s.circleId) === String(state.attCircleFilter)
    );
    const dayMap = Object.fromEntries(
      state.attendances.filter((a) => a.dateIso === state.attDate).map((a) => [a.studentId, a])
    );
    const pDay = filteredStudents.filter((s) => dayMap[s.id]?.status === "PRESENT").length;
    const aDay = filteredStudents.filter((s) => dayMap[s.id]?.status === "ABSENT").length;
    const lDay = filteredStudents.filter((s) => dayMap[s.id]?.status === "LATE").length;

    return `
      <header class="top-header">
        <div>
          <h1 class="page-title">الحضور والغياب</h1>
          <p class="page-subtitle">تحضير الطالبات اليومي ومتابعة تقارير الحضور الشهرية</p>
        </div>
      </header>

      <div class="tabs">
        <button class="tab-btn ${state.attTab === "daily" ? "active" : ""}" data-att-tab="daily">التحضير اليومي</button>
        <button class="tab-btn ${state.attTab === "monthly" ? "active" : ""}" data-att-tab="monthly">التقرير الشهري</button>
      </div>

      ${state.circles.length > 0 ? `
        <div class="chips-row">
          <button class="chip ${state.attCircleFilter === "all" ? "active" : ""}" data-att-circle="all">جميع الحلقات</button>
          ${state.circles.map((c) => `
            <button class="chip ${String(state.attCircleFilter) === String(c.id) ? "active" : ""}" data-att-circle="${c.id}">${esc(c.name)}</button>
          `).join("")}
        </div>
      ` : ""}

      ${state.attTab === "daily" ? `
        <div class="card gold-border date-nav">
          <button class="icon-btn" id="att-prev-day" aria-label="السابق">›</button>
          <div class="date-nav-center">
            <div class="bold rose-text">${formatArDate(state.attDate)}</div>
            <div class="small muted">${state.attDate === todayIso() ? "اليوم" : state.attDate}</div>
          </div>
          <button class="icon-btn" id="att-next-day" aria-label="التالي">‹</button>
        </div>

        ${filteredStudents.length > 0 ? `
          <div class="att-row" style="margin-bottom:10px;">
            <div class="card" style="margin:0;padding:10px;text-align:center;background:var(--sage-bg);border-color:rgba(66,128,97,0.2);color:var(--sage);">
              <div class="bold" style="font-size:20px;">${pDay}</div><div class="small">حاضرة</div>
            </div>
            <div class="card" style="margin:0;padding:10px;text-align:center;background:var(--crimson-bg);border-color:rgba(178,71,86,0.2);color:var(--crimson);">
              <div class="bold" style="font-size:20px;">${aDay}</div><div class="small">غائبة</div>
            </div>
            <div class="card" style="margin:0;padding:10px;text-align:center;background:var(--amber-bg);border-color:rgba(177,116,35,0.2);color:var(--amber);">
              <div class="bold" style="font-size:20px;">${lDay}</div><div class="small">متأخرة</div>
            </div>
          </div>
          <button class="btn primary full" id="btn-mark-all-present" style="margin-bottom:12px;">تحضير جميع الطالبات دفعة واحدة</button>
        ` : ""}

        ${filteredStudents.length === 0 ? `
          <div class="empty-state"><div class="empty-icon">${ICONS.event}</div><h3>لا توجد طالبات للتحضير</h3><p>أضيفي طالبات في قسم الطالبات أولاً.</p></div>
        ` : filteredStudents.map((s) => {
          const rec = dayMap[s.id];
          return `
            <div class="card">
              <div class="flex-row" style="margin-bottom:10px;">
                <img class="avatar sm" src="${avatarSrc(s)}" alt="${esc(s.fullName)}" />
                <div class="grow">
                  <div class="bold small">${esc(s.fullName)}</div>
                  ${rec?.note ? `<div style="font-size:11.5px;" class="muted">ملاحظة: ${esc(rec.note)}</div>` : ""}
                </div>
                <button class="icon-btn primary" data-att-note="${s.id}" aria-label="إضافة ملاحظة">${ICONS.edit}</button>
              </div>
              <div class="att-row">
                ${["PRESENT", "ABSENT", "LATE"].map((st) => `
                  <button class="att-btn ${st} ${rec?.status === st ? "active" : ""}" data-set-att="${s.id}:${st}">
                    ${ATT_LABELS[st].label}
                  </button>
                `).join("")}
              </div>
            </div>
          `;
        }).join("")}
      ` : `
        <div class="card gold-border date-nav">
          <button class="icon-btn" id="att-prev-month" aria-label="الشهر السابق">›</button>
          <div class="bold rose-text">${formatArMonth(state.attMonth)}</div>
          <button class="icon-btn" id="att-next-month" aria-label="الشهر التالي">‹</button>
        </div>

        ${filteredStudents.length === 0 ? `
          <div class="empty-state"><div class="empty-icon">${ICONS.event}</div><h3>لا توجد بيانات حضور لهذا الشهر</h3></div>
        ` : filteredStudents.map((s) => {
          const recs = state.attendances.filter((a) => a.studentId === s.id && (a.dateIso || "").startsWith(state.attMonth));
          const p = recs.filter((a) => a.status === "PRESENT").length;
          const a = recs.filter((a) => a.status === "ABSENT").length;
          const l = recs.filter((a) => a.status === "LATE").length;
          const total = p + a + l;
          const pct = total === 0 ? null : Math.round(((p + l) * 100) / total);
          return `
            <div class="card clickable" data-open-student="${s.id}">
              <div class="flex-row">
                <img class="avatar sm" src="${avatarSrc(s)}" alt="${esc(s.fullName)}" />
                <div class="grow">
                  <div class="bold small">${esc(s.fullName)}</div>
                  <div style="font-size:12px;" class="muted">حضور: ${p} • غياب: ${a} • تأخر: ${l}</div>
                </div>
                <span class="badge ${pct !== null && pct >= 80 ? "sage" : "amber"}">${pct === null ? "—" : `${pct}%`}</span>
              </div>
            </div>
          `;
        }).join("")}
      `}
    `;
  }

  function getFilteredReportData() {
    const today = todayIso();
    const weekAgo = shiftDays(today, -6);
    const monthPrefix = currentMonthIso();
    const q = state.repSearch.trim();
    const studentsById = Object.fromEntries(state.students.map((s) => [s.id, s]));

    const inPeriod = (iso) => {
      if (state.repPeriod === "daily") return iso === today;
      if (state.repPeriod === "weekly") return iso >= weekAgo && iso <= today;
      return (iso || "").startsWith(monthPrefix);
    };
    const matchName = (sid) => !q || (studentsById[sid]?.fullName || "").includes(q);

    return {
      studentsById,
      mems: state.memorizations.filter((m) => inPeriod(m.dateIso) && matchName(m.studentId)),
      revs: state.revisions.filter((r) => inPeriod(r.dateIso) && matchName(r.studentId)),
      atts: state.attendances.filter((a) => inPeriod(a.dateIso) && matchName(a.studentId))
    };
  }

  function renderReports() {
    const { studentsById, mems, revs, atts } = getFilteredReportData();
    let kpis = [];
    let rowsHtml = "";

    if (state.repType === "mem") {
      kpis = [
        ["السجلات", mems.length],
        ["ممتاز", mems.filter((m) => m.evaluation === "EXCELLENT").length],
        ["يحتاج مراجعة", mems.filter((m) => m.evaluation === "NEEDS_REVIEW").length]
      ];
      rowsHtml = mems.length === 0
        ? `<div class="empty-state"><div class="empty-icon">${ICONS.chart}</div><h3>لا توجد سجلات حفظ في هذه الفترة</h3></div>`
        : mems.map((m) => `
          <div class="card clickable" data-open-student="${m.studentId}">
            <div class="flex-between">
              <div class="grow">
                <div class="bold small">${esc(studentsById[m.studentId]?.fullName || "طالبة")}</div>
                <div class="small muted">سورة ${esc(m.surahName)} (${m.fromAyah}-${m.toAyah}) • ${formatArDate(m.dateIso)}</div>
              </div>
              ${evalBadge(m.evaluation)}
            </div>
          </div>
        `).join("");
    } else if (state.repType === "rev") {
      kpis = [
        ["السجلات", revs.length],
        ["ممتاز", revs.filter((r) => r.masteryLevel === "EXCELLENT").length],
        ["تحتاج إعادة", revs.filter((r) => r.needsReRevision).length]
      ];
      rowsHtml = revs.length === 0
        ? `<div class="empty-state"><div class="empty-icon">${ICONS.chart}</div><h3>لا توجد سجلات مراجعة في هذه الفترة</h3></div>`
        : revs.map((r) => `
          <div class="card clickable" data-open-student="${r.studentId}">
            <div class="flex-between">
              <div class="grow">
                <div class="bold small">${esc(studentsById[r.studentId]?.fullName || "طالبة")}</div>
                <div class="small muted">${esc(r.surahNames)} • ${formatArDate(r.dateIso)}</div>
                ${r.needsReRevision ? `<span class="badge amber" style="margin-top:4px;">تحتاج إعادة مراجعة</span>` : ""}
              </div>
              ${evalBadge(r.masteryLevel)}
            </div>
          </div>
        `).join("");
    } else {
      kpis = [
        ["حاضرة", atts.filter((a) => a.status === "PRESENT").length],
        ["غائبة", atts.filter((a) => a.status === "ABSENT").length],
        ["متأخرة", atts.filter((a) => a.status === "LATE").length]
      ];
      rowsHtml = atts.length === 0
        ? `<div class="empty-state"><div class="empty-icon">${ICONS.chart}</div><h3>لا توجد سجلات حضور في هذه الفترة</h3></div>`
        : atts.map((a) => `
          <div class="card clickable" data-open-student="${a.studentId}">
            <div class="flex-between">
              <div class="grow">
                <div class="bold small">${esc(studentsById[a.studentId]?.fullName || "طالبة")}</div>
                <div class="small muted">${formatArDate(a.dateIso)}${a.note ? ` • ${esc(a.note)}` : ""}</div>
              </div>
              ${attBadge(a.status)}
            </div>
          </div>
        `).join("");
    }

    return `
      <header class="top-header">
        <div>
          <h1 class="page-title">التقارير والإحصائيات</h1>
          <p class="page-subtitle">تقارير يومية وأسبوعية وشهرية قابلة للحفظ بصيغة PDF</p>
        </div>
      </header>

      <div class="chips-row">
        <button class="chip ${state.repType === "mem" ? "active" : ""}" data-rep-type="mem">الحفظ</button>
        <button class="chip ${state.repType === "rev" ? "active" : ""}" data-rep-type="rev">المراجعة</button>
        <button class="chip ${state.repType === "att" ? "active" : ""}" data-rep-type="att">الحضور والغياب</button>
      </div>

      <div class="chips-row">
        <button class="chip gold ${state.repPeriod === "daily" ? "active" : ""}" data-rep-period="daily">يومي</button>
        <button class="chip gold ${state.repPeriod === "weekly" ? "active" : ""}" data-rep-period="weekly">أسبوعي</button>
        <button class="chip gold ${state.repPeriod === "monthly" ? "active" : ""}" data-rep-period="monthly">شهري</button>
      </div>

      <div class="field">
        <input class="input" id="reports-search" type="search" placeholder="تصفية حسب اسم الطالبة..." value="${esc(state.repSearch)}" />
      </div>

      <button class="btn primary full" id="btn-export-report-pdf" style="margin-bottom:12px;">
        ${ICONS.pdf} <span>طباعة أو حفظ التقرير PDF</span>
      </button>

      <div class="card gold-border">
        <div class="mini-stats" style="border:none;margin:0;padding:0;">
          ${kpis.map(([lbl, val]) => `<div><div class="mini-stat-val">${val}</div><div class="mini-stat-lbl">${lbl}</div></div>`).join("")}
        </div>
      </div>

      ${rowsHtml}
    `;
  }

  function renderSettings() {
    return `
      <header class="top-header">
        <div class="flex-row" style="gap:4px;">
          <button class="icon-btn" data-nav="dashboard" aria-label="رجوع">${ICONS.back}</button>
          <h1 class="page-title" style="font-size:26px;">الإعدادات والخصوصية</h1>
        </div>
      </header>

      <div class="card">
        <div class="bold" style="margin-bottom:10px;">بيانات المعلمة</div>
        <div class="field">
          <label for="teacher-name-input">اسم المعلمة الذي يظهر في الترحيب</label>
          <input class="input" id="teacher-name-input" value="${esc(state.teacherName)}" placeholder="مثال: أ. فاطمة" />
        </div>
        <button class="btn primary sm" id="btn-save-teacher">حفظ الاسم</button>
      </div>

      <div class="card gold-border">
        <div class="flex-between">
          <div>
            <div class="bold">حماية التطبيق برمز PIN</div>
            <div class="small muted">${state.pinEnabled ? "القفل مفعّل" : "القفل غير مفعّل"}</div>
          </div>
          <label class="switch">
            <input type="checkbox" id="toggle-pin" ${state.pinEnabled ? "checked" : ""} />
            <span class="slider"></span>
          </label>
        </div>
        ${state.pinEnabled ? `
          <div class="flex-row mt-12">
            <button class="btn outline sm grow" id="btn-change-pin">تغيير الرمز</button>
            <button class="btn primary sm grow" id="btn-lock-now">قفل الآن</button>
          </div>
        ` : ""}
      </div>

      <div class="card">
        <div class="bold" style="margin-bottom:6px;">النسخ الاحتياطي والاستعادة</div>
        <p class="small muted" style="margin:0 0 12px;line-height:1.7;">احفظي نسخة محلية من جميع الحلقات والطالبات وسجلات الحفظ والمراجعة والحضور في ملف JSON، واستعيديها متى شئتِ دون إنترنت.</p>
        <button class="btn primary full" id="btn-export-backup" style="margin-bottom:8px;">حفظ نسخة احتياطية (JSON)</button>
        <label class="btn outline full" style="cursor:pointer;">
          استعادة من ملف نسخة احتياطية
          <input type="file" id="input-import-backup" accept="application/json,.json" hidden />
        </label>
      </div>

      <div class="card soft-tint">
        <div class="bold small" style="margin-bottom:6px;">تثبيت التطبيق على iPhone</div>
        <p class="small muted" style="margin:0;line-height:1.8;">
          افتحي الرابط في <strong>Safari</strong> ← اضغطي زر <strong>المشاركة (Share)</strong> بالأسفل ← اختاري <strong>إضافة إلى الشاشة الرئيسية (Add to Home Screen)</strong>، وسيظهر تطبيق <strong>محبة القرآن</strong> بأيقونته الخاصة ويعمل دون إنترنت.
        </p>
      </div>

      <div class="card soft-tint">
        <div class="bold small" style="margin-bottom:4px;">الخصوصية والعمل دون إنترنت</div>
        <p class="small muted" style="margin:0;line-height:1.7;">تُحفظ جميع البيانات والصور محلياً داخل جهازكِ فقط (IndexedDB)، ولا تُرسل إلى أي جهة خارجية.</p>
      </div>

      <div class="card rose-tint clickable" data-nav="dedication">
        <div class="flex-row">
          <div class="quick-circle" style="background:#fff;">${ICONS.heart}</div>
          <div>
            <div class="bold rose-text">صفحة الإهداء</div>
            <div class="small" style="color:var(--on-rose-container);">عرض رسالة الإهداء الخاصة</div>
          </div>
        </div>
      </div>
    `;
  }

  function renderDedication() {
    return `
      <header class="top-header">
        <div class="flex-row" style="gap:4px;">
          <button class="icon-btn" data-nav="dashboard" aria-label="رجوع">${ICONS.back}</button>
          <h1 class="page-title" style="font-size:26px;">إهداء</h1>
        </div>
      </header>

      <article class="dedication-card">
        <img src="./images/dedication-bg.jpg" alt="" class="dedication-bg" />
        <div class="dedication-content">
          <div class="dedication-heart">${ICONS.heart}</div>
          <h2 class="dedication-heading">إهداء</h2>
          <div class="ornament-divider" style="width:150px;"><span>✦</span></div>
          <p class="dedication-text dedication-lead">إلى خطيبتي الغالية،</p>
          <p class="dedication-text">إلى من جعلت من تعليم كتاب الله رسالةً ونوراً في حياة الآخرين.</p>
          <p class="dedication-text">أهديكِ هذا العمل المتواضع، تقديراً لجهودكِ في تعليم القرآن الكريم، وأسأل الله أن يجعله عوناً لكِ في رسالتكِ المباركة، وأن يبارك في وقتكِ وعلمكِ وتلميذاتكِ.</p>
          <p class="dedication-text">أسأل الله أن يجعل كل حرف تعلّمينه في ميزان حسناتكِ، وأن يجمعنا دائماً على طاعته وتقواه.</p>
          <div class="ornament-divider" style="width:120px;"><span>✦</span></div>
          <p class="dedication-text dedication-sign">بكل المحبة والتقدير.</p>
        </div>
      </article>
    `;
  }

  // ---- MODAL HELPERS ----
  function openModal(html, onBind) {
    const root = document.getElementById("modal-root");
    root.innerHTML = `<div class="modal-card">${html}</div>`;
    root.classList.remove("hidden");
    root.onclick = (e) => { if (e.target === root) closeModal(); };
    if (onBind) onBind(root);
  }
  function closeModal() {
    const root = document.getElementById("modal-root");
    root.classList.add("hidden");
    root.innerHTML = "";
  }

  function openCircleModal(circle = null) {
    openModal(`
      <h3 class="modal-title">${circle ? "تعديل الحلقة" : "إضافة حلقة جديدة"}</h3>
      <div class="field"><label>اسم الحلقة *</label><input class="input" id="m-c-name" value="${esc(circle?.name || "")}" placeholder="مثال: حلقة النور" /></div>
      <div class="field"><label>اسم المعلمة *</label><input class="input" id="m-c-teacher" value="${esc(circle?.teacherName || state.teacherName)}" /></div>
      <div class="field"><label>المستوى الدراسي</label><input class="input" id="m-c-level" value="${esc(circle?.level || "")}" placeholder="مبتدئات / متوسط / متقدم" /></div>
      <div class="field"><label>أيام وموعد الحلقة (اختياري)</label><input class="input" id="m-c-sched" value="${esc(circle?.scheduleNote || "")}" placeholder="الأحد والثلاثاء - العصر" /></div>
      <div class="form-error" id="m-c-err"></div>
      <div class="modal-actions">
        <button class="btn primary" id="m-c-save">حفظ</button>
        <button class="btn outline" id="m-c-cancel">إلغاء</button>
      </div>
    `, (root) => {
      root.querySelector("#m-c-cancel").onclick = closeModal;
      root.querySelector("#m-c-save").onclick = async () => {
        const name = root.querySelector("#m-c-name").value.trim();
        const teacherName = root.querySelector("#m-c-teacher").value.trim();
        const level = root.querySelector("#m-c-level").value.trim() || "عام";
        const scheduleNote = root.querySelector("#m-c-sched").value.trim();
        if (!name) return (root.querySelector("#m-c-err").textContent = "يرجى إدخال اسم الحلقة");
        if (!teacherName) return (root.querySelector("#m-c-err").textContent = "يرجى إدخال اسم المعلمة");
        const payload = { name, teacherName, level, scheduleNote, createdAt: circle?.createdAt || Date.now() };
        if (circle) payload.id = circle.id;
        await MahabbatDB.put("circles", payload);
        await loadAll();
        closeModal();
        showToast(circle ? "تم تحديث الحلقة" : "تمت إضافة الحلقة بنجاح");
        render();
      };
    });
  }

  function openStudentModal(student = null) {
    let photoDataUrl = student?.photoDataUrl || null;
    const defaultCircleId = student?.circleId != null ? student.circleId : (state.circles[0]?.id ?? "");
    openModal(`
      <h3 class="modal-title">${student ? "تعديل بيانات الطالبة" : "إضافة طالبة جديدة"}</h3>
      <label class="photo-picker-wrap">
        <img id="m-s-preview" class="avatar lg" src="${photoDataUrl || "./images/student-placeholder.jpg"}" alt="صورة الطالبة" />
        <span class="photo-hint">اضغطي لاختيار صورة (تُحفظ محلياً فقط)</span>
        <input type="file" id="m-s-photo" accept="image/*" hidden />
      </label>
      <div class="field"><label>الاسم الكامل *</label><input class="input" id="m-s-name" value="${esc(student?.fullName || "")}" /></div>
      <div class="field">
        <label>الحلقة القرآنية</label>
        <select id="m-s-circle">
          <option value="">بدون حلقة</option>
          ${state.circles.map((c) => `<option value="${c.id}" ${String(defaultCircleId) === String(c.id) ? "selected" : ""}>${esc(c.name)}</option>`).join("")}
        </select>
      </div>
      <div class="field"><label>تاريخ التسجيل</label><input class="input" type="date" id="m-s-date" value="${esc(student?.enrollmentDate || todayIso())}" /></div>
      <div class="field"><label>رقم الهاتف (اختياري)</label><input class="input" type="tel" id="m-s-phone" value="${esc(student?.phone || "")}" /></div>
      <div class="field"><label>ملاحظات خاصة (اختياري)</label><textarea id="m-s-notes">${esc(student?.notes || "")}</textarea></div>
      <div class="form-error" id="m-s-err"></div>
      <div class="modal-actions">
        <button class="btn primary" id="m-s-save">حفظ</button>
        <button class="btn outline" id="m-s-cancel">إلغاء</button>
      </div>
    `, (root) => {
      root.querySelector("#m-s-photo").onchange = async (e) => {
        const f = e.target.files?.[0];
        if (!f) return;
        const compressed = await compressImage(f);
        if (compressed) {
          photoDataUrl = compressed;
          root.querySelector("#m-s-preview").src = compressed;
        }
      };
      root.querySelector("#m-s-cancel").onclick = closeModal;
      root.querySelector("#m-s-save").onclick = async () => {
        const fullName = root.querySelector("#m-s-name").value.trim();
        if (!fullName) return (root.querySelector("#m-s-err").textContent = "يرجى إدخال اسم الطالبة");
        const rawC = root.querySelector("#m-s-circle").value;
        const payload = {
          fullName,
          photoDataUrl,
          circleId: rawC ? Number(rawC) : null,
          enrollmentDate: root.querySelector("#m-s-date").value || todayIso(),
          phone: root.querySelector("#m-s-phone").value.trim(),
          notes: root.querySelector("#m-s-notes").value.trim(),
          createdAt: student?.createdAt || Date.now()
        };
        if (student) payload.id = student.id;
        await MahabbatDB.put("students", payload);
        await loadAll();
        closeModal();
        showToast(student ? "تم تحديث بيانات الطالبة" : "تمت إضافة الطالبة بنجاح");
        render();
      };
    });
  }

  function openMemModal(studentId, rec = null) {
    const surahNum = rec?.surahNumber || 78;
    openModal(`
      <h3 class="modal-title">${rec ? "تعديل سجل الحفظ" : "تسجيل حفظ يومي"}</h3>
      <div class="field">
        <label>السورة</label>
        <select id="m-m-surah">
          ${window.QURAN_SURAHS.map((s) => `<option value="${s.number}" ${s.number === surahNum ? "selected" : ""}>${s.number}. سورة ${s.name} (${s.ayahs} آية)</option>`).join("")}
        </select>
      </div>
      <div class="form-row">
        <div class="field"><label>من الآية</label><input class="input" type="number" min="1" id="m-m-from" value="${rec?.fromAyah || 1}" /></div>
        <div class="field"><label>إلى الآية</label><input class="input" type="number" min="1" id="m-m-to" value="${rec?.toAyah || 10}" /></div>
      </div>
      <div class="field"><label>مقدار الحفظ</label><input class="input" id="m-m-amt" value="${esc(rec?.amountDescription || "")}" placeholder="نصف صفحة / وجه كامل" /></div>
      <div class="field">
        <label>التقييم</label>
        <select id="m-m-eval">
          ${Object.entries(EVAL_LABELS).map(([k, v]) => `<option value="${k}" ${(rec?.evaluation || "EXCELLENT") === k ? "selected" : ""}>${v.label}</option>`).join("")}
        </select>
      </div>
      <div class="field"><label>تاريخ التسميع</label><input class="input" type="date" id="m-m-date" value="${esc(rec?.dateIso || todayIso())}" /></div>
      <div class="field"><label>ملاحظات المعلمة</label><textarea id="m-m-notes">${esc(rec?.teacherNotes || "")}</textarea></div>
      <div class="form-error" id="m-m-err"></div>
      <div class="modal-actions">
        <button class="btn primary" id="m-m-save">حفظ</button>
        <button class="btn outline" id="m-m-cancel">إلغاء</button>
      </div>
    `, (root) => {
      root.querySelector("#m-m-cancel").onclick = closeModal;
      root.querySelector("#m-m-save").onclick = async () => {
        const num = Number(root.querySelector("#m-m-surah").value);
        const surah = window.QURAN_SURAHS.find((x) => x.number === num) || window.QURAN_SURAHS[0];
        const fromAyah = Number(root.querySelector("#m-m-from").value);
        const toAyah = Number(root.querySelector("#m-m-to").value);
        const errEl = root.querySelector("#m-m-err");
        if (!fromAyah || !toAyah || fromAyah < 1 || toAyah > surah.ayahs) {
          return (errEl.textContent = `آيات سورة ${surah.name} بين 1 و ${surah.ayahs}`);
        }
        if (fromAyah > toAyah) {
          return (errEl.textContent = "يجب أن تكون آية البداية أقل من أو تساوي آية النهاية");
        }
        const payload = {
          studentId,
          surahNumber: surah.number,
          surahName: surah.name,
          fromAyah,
          toAyah,
          amountDescription: root.querySelector("#m-m-amt").value.trim(),
          evaluation: root.querySelector("#m-m-eval").value,
          dateIso: root.querySelector("#m-m-date").value || todayIso(),
          teacherNotes: root.querySelector("#m-m-notes").value.trim(),
          createdAt: rec?.createdAt || Date.now()
        };
        if (rec) payload.id = rec.id;
        await MahabbatDB.put("memorizations", payload);
        await loadAll();
        closeModal();
        showToast("تم حفظ سجل التسميع");
        render();
      };
    });
  }

  function openRevModal(studentId, rec = null) {
    openModal(`
      <h3 class="modal-title">${rec ? "تعديل سجل المراجعة" : "تسجيل مراجعة"}</h3>
      <div class="field"><label>السور التي تمت مراجعتها *</label><input class="input" id="m-r-surahs" value="${esc(rec?.surahNames || "")}" placeholder="مثال: النبأ، النازعات" /></div>
      <div class="field">
        <label>إضافة سورة من القائمة</label>
        <select id="m-r-pick">
          <option value="">— اختاري سورة لإضافتها —</option>
          ${window.QURAN_SURAHS.map((s) => `<option value="${esc(s.name)}">${s.number}. سورة ${esc(s.name)}</option>`).join("")}
        </select>
      </div>
      <div class="field"><label>مقدار المراجعة</label><input class="input" id="m-r-amt" value="${esc(rec?.amountDescription || "")}" placeholder="جزء كامل / نصف جزء" /></div>
      <div class="field">
        <label>مستوى الإتقان</label>
        <select id="m-r-eval">
          ${Object.entries(EVAL_LABELS).map(([k, v]) => `<option value="${k}" ${(rec?.masteryLevel || "VERY_GOOD") === k ? "selected" : ""}>${v.label}</option>`).join("")}
        </select>
      </div>
      <label class="flex-row small bold" style="margin-bottom:12px;cursor:pointer;">
        <input type="checkbox" id="m-r-re" ${rec?.needsReRevision ? "checked" : ""} />
        <span>تحتاج هذه السور إلى إعادة مراجعة</span>
      </label>
      <div class="field"><label>تاريخ المراجعة</label><input class="input" type="date" id="m-r-date" value="${esc(rec?.dateIso || todayIso())}" /></div>
      <div class="field"><label>ملاحظات المعلمة</label><textarea id="m-r-notes">${esc(rec?.teacherNotes || "")}</textarea></div>
      <div class="form-error" id="m-r-err"></div>
      <div class="modal-actions">
        <button class="btn primary" id="m-r-save">حفظ</button>
        <button class="btn outline" id="m-r-cancel">إلغاء</button>
      </div>
    `, (root) => {
      root.querySelector("#m-r-pick").onchange = (e) => {
        const val = e.target.value;
        if (!val) return;
        const input = root.querySelector("#m-r-surahs");
        input.value = input.value.trim() ? `${input.value.trim()}، ${val}` : val;
        e.target.value = "";
      };
      root.querySelector("#m-r-cancel").onclick = closeModal;
      root.querySelector("#m-r-save").onclick = async () => {
        const surahNames = root.querySelector("#m-r-surahs").value.trim();
        if (!surahNames) return (root.querySelector("#m-r-err").textContent = "يرجى إدخال اسم السورة أو السور");
        const payload = {
          studentId,
          surahNames,
          amountDescription: root.querySelector("#m-r-amt").value.trim(),
          masteryLevel: root.querySelector("#m-r-eval").value,
          needsReRevision: root.querySelector("#m-r-re").checked,
          dateIso: root.querySelector("#m-r-date").value || todayIso(),
          teacherNotes: root.querySelector("#m-r-notes").value.trim(),
          createdAt: rec?.createdAt || Date.now()
        };
        if (rec) payload.id = rec.id;
        await MahabbatDB.put("revisions", payload);
        await loadAll();
        closeModal();
        showToast("تم حفظ سجل المراجعة");
        render();
      };
    });
  }

  function openSetupPinModal(onCancel) {
    openModal(`
      <h3 class="modal-title">تعيين رمز PIN (4 أرقام)</h3>
      <div class="field"><label>الرمز الجديد</label><input class="input" type="password" inputmode="numeric" maxlength="4" id="m-p-1" /></div>
      <div class="field"><label>تأكيد الرمز</label><input class="input" type="password" inputmode="numeric" maxlength="4" id="m-p-2" /></div>
      <div class="form-error" id="m-p-err"></div>
      <div class="modal-actions">
        <button class="btn primary" id="m-p-save">تفعيل</button>
        <button class="btn outline" id="m-p-cancel">إلغاء</button>
      </div>
    `, (root) => {
      root.querySelector("#m-p-cancel").onclick = () => {
        closeModal();
        if (onCancel) onCancel();
      };
      root.querySelector("#m-p-save").onclick = async () => {
        const p1 = root.querySelector("#m-p-1").value.replace(/\D/g, "");
        const p2 = root.querySelector("#m-p-2").value.replace(/\D/g, "");
        if (p1.length !== 4) return (root.querySelector("#m-p-err").textContent = "يجب أن يتكون الرمز من 4 أرقام");
        if (p1 !== p2) return (root.querySelector("#m-p-err").textContent = "الرمزان غير متطابقين");
        const salt = MahabbatDB.randomSalt();
        const hash = await MahabbatDB.hashPin(p1, salt);
        await MahabbatDB.setSetting("pinSalt", salt);
        await MahabbatDB.setSetting("pinHash", hash);
        await MahabbatDB.setSetting("pinEnabled", true);
        await loadAll();
        state.unlocked = true;
        closeModal();
        showToast("تم تفعيل رمز PIN بنجاح");
        render();
      };
    });
  }

  function printPdfReport(title, subtitle, summary, sections) {
    const area = document.getElementById("print-area");
    area.innerHTML = `
      <div class="print-header">
        <h1>${esc(title)}</h1>
        <p>${esc(subtitle)}</p>
      </div>
      <div class="print-summary">
        ${summary.map(([lbl, val]) => `<div class="print-kpi"><strong>${esc(val)}</strong><span>${esc(lbl)}</span></div>`).join("")}
      </div>
      ${sections.map((sec) => `
        <div class="print-section">
          <h2>${esc(sec.heading)}</h2>
          ${sec.rows.length === 0 ? `<div class="print-row">لا توجد سجلات في هذه الفترة.</div>` : sec.rows.map((r) => `<div class="print-row">${esc(r)}</div>`).join("")}
        </div>
      `).join("")}
      <div class="print-footer">تطبيق محبة القرآن • تم الإنشاء محلياً في ${formatArDate(todayIso())}</div>
    `;
    window.print();
  }

  async function setAttendance(studentId, circleId, dateIso, status, note) {
    const existing = state.attendances.find((a) => a.studentId === studentId && a.dateIso === dateIso);
    const payload = {
      studentId,
      circleId,
      dateIso,
      status,
      note: note ?? existing?.note ?? "",
      updatedAt: Date.now()
    };
    if (existing) payload.id = existing.id;
    await MahabbatDB.put("attendances", payload);
    await loadAll();
    render();
  }

  // ---- EVENTS ----
  function bindRouteEvents() {
    document.querySelectorAll("[data-nav]").forEach((el) => {
      el.onclick = () => navigate(el.dataset.nav);
    });
    document.querySelectorAll("[data-open-student]").forEach((el) => {
      el.onclick = () => navigate("student_detail", Number(el.dataset.openStudent));
    });

    // Circles
    const fabCircle = document.getElementById("fab-add-circle");
    if (fabCircle) fabCircle.onclick = () => openCircleModal(null);
    const emptyCircle = document.getElementById("empty-add-circle");
    if (emptyCircle) emptyCircle.onclick = () => openCircleModal(null);
    document.querySelectorAll("[data-edit-circle]").forEach((btn) => {
      btn.onclick = () => openCircleModal(state.circles.find((c) => c.id === Number(btn.dataset.editCircle)));
    });
    document.querySelectorAll("[data-del-circle]").forEach((btn) => {
      btn.onclick = async () => {
        const c = state.circles.find((x) => x.id === Number(btn.dataset.delCircle));
        if (!c || !confirm(`هل أنتِ متأكدة من حذف حلقة «${c.name}»؟ ستبقى ملفات الطالبات محفوظة.`)) return;
        await MahabbatDB.remove("circles", c.id);
        await loadAll();
        showToast("تم حذف الحلقة");
        render();
      };
    });
    document.querySelectorAll("[data-toggle-circle]").forEach((btn) => {
      btn.onclick = () => {
        const id = Number(btn.dataset.toggleCircle);
        state.circleExpandedId = state.circleExpandedId === id ? null : id;
        render();
      };
    });

    // Students
    const fabStudent = document.getElementById("fab-add-student");
    if (fabStudent) fabStudent.onclick = () => openStudentModal(null);
    const emptyStudent = document.getElementById("empty-add-student");
    if (emptyStudent) emptyStudent.onclick = () => openStudentModal(null);
    const searchEl = document.getElementById("student-search");
    if (searchEl) {
      searchEl.oninput = () => {
        state.studentSearch = searchEl.value;
        const pos = searchEl.selectionStart;
        render();
        const next = document.getElementById("student-search");
        if (next) { next.focus(); next.setSelectionRange(pos, pos); }
      };
    }
    document.querySelectorAll("[data-student-filter]").forEach((btn) => {
      btn.onclick = () => { state.studentCircleFilter = btn.dataset.studentFilter; render(); };
    });

    // Student Detail
    const student = state.students.find((s) => s.id === state.selectedStudentId);
    const editStudentBtn = document.getElementById("btn-edit-student");
    if (editStudentBtn && student) editStudentBtn.onclick = () => openStudentModal(student);
    const delStudentBtn = document.getElementById("btn-del-student");
    if (delStudentBtn && student) {
      delStudentBtn.onclick = async () => {
        if (!confirm(`حذف ملف الطالبة «${student.fullName}» وجميع سجلاتها؟`)) return;
        for (const m of state.memorizations.filter((x) => x.studentId === student.id)) await MahabbatDB.remove("memorizations", m.id);
        for (const r of state.revisions.filter((x) => x.studentId === student.id)) await MahabbatDB.remove("revisions", r.id);
        for (const a of state.attendances.filter((x) => x.studentId === student.id)) await MahabbatDB.remove("attendances", a.id);
        await MahabbatDB.remove("students", student.id);
        await loadAll();
        showToast("تم حذف ملف الطالبة");
        navigate("students");
      };
    }
    const studentPdfBtn = document.getElementById("btn-student-pdf");
    if (studentPdfBtn && student) {
      studentPdfBtn.onclick = () => {
        const cName = student.circleId != null ? (state.circles.find((c) => c.id === student.circleId)?.name || "بدون حلقة") : "بدون حلقة";
        const mems = state.memorizations.filter((m) => m.studentId === student.id);
        const revs = state.revisions.filter((r) => r.studentId === student.id);
        const atts = state.attendances.filter((a) => a.studentId === student.id);
        printPdfReport(
          `تقرير الطالبة: ${student.fullName}`,
          `الحلقة: ${cName} • تاريخ التقرير: ${formatArDate(todayIso())}`,
          [
            ["سجلات الحفظ", mems.length],
            ["سجلات المراجعة", revs.length],
            ["الحضور", atts.filter((a) => a.status === "PRESENT").length],
            ["الغياب", atts.filter((a) => a.status === "ABSENT").length]
          ],
          [
            {
              heading: "سجل حفظ القرآن الكريم",
              rows: mems.map((m) => `${formatArDate(m.dateIso)} | سورة ${m.surahName} (${m.fromAyah}-${m.toAyah}) | ${m.amountDescription || "-"} | التقييم: ${EVAL_LABELS[m.evaluation]?.label || m.evaluation}`)
            },
            {
              heading: "سجل المراجعة",
              rows: revs.map((r) => `${formatArDate(r.dateIso)} | ${r.surahNames} | الإتقان: ${EVAL_LABELS[r.masteryLevel]?.label || r.masteryLevel}${r.needsReRevision ? " [تحتاج إعادة]" : ""}`)
            },
            {
              heading: "سجل الحضور والغياب",
              rows: atts.map((a) => `${formatArDate(a.dateIso)} | ${ATT_LABELS[a.status]?.label || a.status}${a.note ? ` — ${a.note}` : ""}`)
            }
          ]
        );
      };
    }

    document.querySelectorAll("[data-st-tab]").forEach((btn) => {
      btn.onclick = () => { state.studentDetailTab = btn.dataset.stTab; render(); };
    });
    const fabRec = document.getElementById("fab-add-record");
    if (fabRec && student) {
      fabRec.onclick = () => state.studentDetailTab === "mem" ? openMemModal(student.id) : openRevModal(student.id);
    }
    const emptyMem = document.getElementById("empty-add-mem");
    if (emptyMem && student) emptyMem.onclick = () => openMemModal(student.id);
    const emptyRev = document.getElementById("empty-add-rev");
    if (emptyRev && student) emptyRev.onclick = () => openRevModal(student.id);

    document.querySelectorAll("[data-edit-mem]").forEach((b) => {
      b.onclick = () => {
        const m = state.memorizations.find((x) => x.id === Number(b.dataset.editMem));
        if (m) openMemModal(m.studentId, m);
      };
    });
    document.querySelectorAll("[data-del-mem]").forEach((b) => {
      b.onclick = async () => {
        await MahabbatDB.remove("memorizations", Number(b.dataset.delMem));
        await loadAll();
        showToast("تم حذف سجل الحفظ");
        render();
      };
    });
    document.querySelectorAll("[data-edit-rev]").forEach((b) => {
      b.onclick = () => {
        const r = state.revisions.find((x) => x.id === Number(b.dataset.editRev));
        if (r) openRevModal(r.studentId, r);
      };
    });
    document.querySelectorAll("[data-toggle-rev]").forEach((b) => {
      b.onclick = async () => {
        const r = state.revisions.find((x) => x.id === Number(b.dataset.toggleRev));
        if (!r) return;
        await MahabbatDB.put("revisions", { ...r, needsReRevision: !r.needsReRevision });
        await loadAll();
        render();
      };
    });
    document.querySelectorAll("[data-del-rev]").forEach((b) => {
      b.onclick = async () => {
        await MahabbatDB.remove("revisions", Number(b.dataset.delRev));
        await loadAll();
        showToast("تم حذف سجل المراجعة");
        render();
      };
    });

    // Attendance
    document.querySelectorAll("[data-att-tab]").forEach((b) => {
      b.onclick = () => { state.attTab = b.dataset.attTab; render(); };
    });
    document.querySelectorAll("[data-att-circle]").forEach((b) => {
      b.onclick = () => { state.attCircleFilter = b.dataset.attCircle; render(); };
    });
    const prevDay = document.getElementById("att-prev-day");
    if (prevDay) prevDay.onclick = () => { state.attDate = shiftDays(state.attDate, -1); render(); };
    const nextDay = document.getElementById("att-next-day");
    if (nextDay) nextDay.onclick = () => { state.attDate = shiftDays(state.attDate, 1); render(); };
    const prevMonth = document.getElementById("att-prev-month");
    if (prevMonth) prevMonth.onclick = () => { state.attMonth = shiftMonths(state.attMonth, -1); render(); };
    const nextMonth = document.getElementById("att-next-month");
    if (nextMonth) nextMonth.onclick = () => { state.attMonth = shiftMonths(state.attMonth, 1); render(); };
    const markAll = document.getElementById("btn-mark-all-present");
    if (markAll) {
      markAll.onclick = async () => {
        const targets = state.students.filter((s) => state.attCircleFilter === "all" || String(s.circleId) === String(state.attCircleFilter));
        for (const s of targets) {
          const existing = state.attendances.find((a) => a.studentId === s.id && a.dateIso === state.attDate);
          await MahabbatDB.put("attendances", {
            ...(existing ? { id: existing.id } : {}),
            studentId: s.id,
            circleId: s.circleId,
            dateIso: state.attDate,
            status: "PRESENT",
            note: existing?.note || "",
            updatedAt: Date.now()
          });
        }
        await loadAll();
        showToast(`تم تحضير جميع الطالبات (${targets.length})`);
        render();
      };
    }
    document.querySelectorAll("[data-set-att]").forEach((b) => {
      b.onclick = () => {
        const [sidStr, status] = b.dataset.setAtt.split(":");
        const st = state.students.find((x) => x.id === Number(sidStr));
        if (st) setAttendance(st.id, st.circleId, state.attDate, status);
      };
    });
    document.querySelectorAll("[data-att-note]").forEach((b) => {
      b.onclick = () => {
        const st = state.students.find((x) => x.id === Number(b.dataset.attNote));
        if (!st) return;
        const existing = state.attendances.find((a) => a.studentId === st.id && a.dateIso === state.attDate);
        openModal(`
          <h3 class="modal-title">ملاحظة حضور: ${esc(st.fullName)}</h3>
          <div class="field">
            <label>الحالة</label>
            <select id="m-a-status">
              ${Object.entries(ATT_LABELS).map(([k, v]) => `<option value="${k}" ${(existing?.status || "PRESENT") === k ? "selected" : ""}>${v.label}</option>`).join("")}
            </select>
          </div>
          <div class="field"><label>الملاحظة</label><textarea id="m-a-note" placeholder="سبب الغياب أو التأخر...">${esc(existing?.note || "")}</textarea></div>
          <div class="modal-actions">
            <button class="btn primary" id="m-a-save">حفظ</button>
            <button class="btn outline" id="m-a-cancel">إلغاء</button>
          </div>
        `, (root) => {
          root.querySelector("#m-a-cancel").onclick = closeModal;
          root.querySelector("#m-a-save").onclick = async () => {
            await setAttendance(st.id, st.circleId, state.attDate, root.querySelector("#m-a-status").value, root.querySelector("#m-a-note").value.trim());
            closeModal();
            showToast("تم حفظ الملاحظة");
          };
        });
      };
    });

    // Reports
    document.querySelectorAll("[data-rep-type]").forEach((b) => {
      b.onclick = () => { state.repType = b.dataset.repType; render(); };
    });
    document.querySelectorAll("[data-rep-period]").forEach((b) => {
      b.onclick = () => { state.repPeriod = b.dataset.repPeriod; render(); };
    });
    const repSearch = document.getElementById("reports-search");
    if (repSearch) {
      repSearch.oninput = () => {
        state.repSearch = repSearch.value;
        const pos = repSearch.selectionStart;
        render();
        const next = document.getElementById("reports-search");
        if (next) { next.focus(); next.setSelectionRange(pos, pos); }
      };
    }
    const repPdfBtn = document.getElementById("btn-export-report-pdf");
    if (repPdfBtn) {
      repPdfBtn.onclick = () => {
        const { studentsById, mems, revs, atts } = getFilteredReportData();
        const pLabel = state.repPeriod === "daily" ? "اليومي" : state.repPeriod === "weekly" ? "الأسبوعي" : "الشهري";
        if (state.repType === "mem") {
          printPdfReport(
            `تقرير الحفظ ${pLabel}`,
            `تاريخ الإصدار: ${formatArDate(todayIso())} • إجمالي السجلات: ${mems.length}`,
            [
              ["السجلات", mems.length],
              ["ممتاز", mems.filter((m) => m.evaluation === "EXCELLENT").length],
              ["يحتاج مراجعة", mems.filter((m) => m.evaluation === "NEEDS_REVIEW").length]
            ],
            [{
              heading: "تفاصيل الحفظ",
              rows: mems.map((m) => `${studentsById[m.studentId]?.fullName || "طالبة"} | سورة ${m.surahName} (${m.fromAyah}-${m.toAyah}) | ${formatArDate(m.dateIso)} | ${EVAL_LABELS[m.evaluation]?.label || ""}`)
            }]
          );
        } else if (state.repType === "rev") {
          printPdfReport(
            `تقرير المراجعة ${pLabel}`,
            `تاريخ الإصدار: ${formatArDate(todayIso())} • إجمالي السجلات: ${revs.length}`,
            [
              ["السجلات", revs.length],
              ["ممتاز", revs.filter((r) => r.masteryLevel === "EXCELLENT").length],
              ["تحتاج إعادة", revs.filter((r) => r.needsReRevision).length]
            ],
            [{
              heading: "تفاصيل المراجعة",
              rows: revs.map((r) => `${studentsById[r.studentId]?.fullName || "طالبة"} | ${r.surahNames} | ${formatArDate(r.dateIso)} | ${EVAL_LABELS[r.masteryLevel]?.label || ""}${r.needsReRevision ? " [تحتاج إعادة]" : ""}`)
            }]
          );
        } else {
          printPdfReport(
            `تقرير الحضور والغياب ${pLabel}`,
            `تاريخ الإصدار: ${formatArDate(todayIso())} • إجمالي السجلات: ${atts.length}`,
            [
              ["حاضرة", atts.filter((a) => a.status === "PRESENT").length],
              ["غائبة", atts.filter((a) => a.status === "ABSENT").length],
              ["متأخرة", atts.filter((a) => a.status === "LATE").length]
            ],
            [{
              heading: "تفاصيل الحضور والغياب",
              rows: atts.map((a) => `${studentsById[a.studentId]?.fullName || "طالبة"} | ${formatArDate(a.dateIso)} | ${ATT_LABELS[a.status]?.label || ""}${a.note ? ` — ${a.note}` : ""}`)
            }]
          );
        }
      };
    }

    // Settings
    const saveTeacherBtn = document.getElementById("btn-save-teacher");
    if (saveTeacherBtn) {
      saveTeacherBtn.onclick = async () => {
        const val = document.getElementById("teacher-name-input").value.trim();
        await MahabbatDB.setSetting("teacherName", val);
        state.teacherName = val;
        showToast("تم حفظ الاسم");
      };
    }
    const togglePin = document.getElementById("toggle-pin");
    if (togglePin) {
      togglePin.onchange = async () => {
        if (togglePin.checked) {
          openSetupPinModal(() => { togglePin.checked = false; });
        } else {
          await MahabbatDB.setSetting("pinEnabled", false);
          await MahabbatDB.setSetting("pinHash", "");
          await MahabbatDB.setSetting("pinSalt", "");
          await loadAll();
          showToast("تم تعطيل رمز PIN");
          render();
        }
      };
    }
    const changePinBtn = document.getElementById("btn-change-pin");
    if (changePinBtn) changePinBtn.onclick = () => openSetupPinModal();
    const lockNowBtn = document.getElementById("btn-lock-now");
    if (lockNowBtn) {
      lockNowBtn.onclick = () => {
        state.unlocked = false;
        state.enteredPin = "";
        showPinScreen();
      };
    }
    const exportBtn = document.getElementById("btn-export-backup");
    if (exportBtn) {
      exportBtn.onclick = async () => {
        const data = await MahabbatDB.exportAllData();
        const blob = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `mahabbat_quran_backup_${todayIso()}.json`;
        a.click();
        URL.revokeObjectURL(url);
        showToast("تم تصدير النسخة الاحتياطية بنجاح");
      };
    }
    const importInput = document.getElementById("input-import-backup");
    if (importInput) {
      importInput.onchange = async (e) => {
        const file = e.target.files?.[0];
        if (!file) return;
        try {
          const text = await file.text();
          const res = await MahabbatDB.importAllData(JSON.parse(text));
          await loadAll();
          showToast(`تمت استعادة البيانات (${res.circles} حلقة، ${res.students} طالبة)`);
          render();
        } catch (err) {
          showToast(err.message || "فشلت استعادة الملف");
        }
      };
    }
  }

  // ---- PIN LOCK SCREEN ----
  function initPinKeypad() {
    const pad = document.getElementById("pin-keypad");
    const keys = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "⌫"];
    pad.innerHTML = keys.map((k) => {
      if (k === "") return `<button class="pin-key empty" tabindex="-1"></button>`;
      return `<button class="pin-key" data-pkey="${k}">${k}</button>`;
    }).join("");
    pad.querySelectorAll("[data-pkey]").forEach((btn) => {
      btn.onclick = async () => {
        const k = btn.dataset.pkey;
        const err = document.getElementById("pin-error");
        err.textContent = "";
        if (k === "⌫") {
          state.enteredPin = state.enteredPin.slice(0, -1);
          updatePinDots();
          return;
        }
        if (state.enteredPin.length >= 4) return;
        state.enteredPin += k;
        updatePinDots();
        if (state.enteredPin.length === 4) {
          const digest = await MahabbatDB.hashPin(state.enteredPin, state.pinSalt);
          if (digest === state.pinHash) {
            state.unlocked = true;
            state.enteredPin = "";
            document.getElementById("pin-lock-screen").classList.add("hidden");
            render();
          } else {
            err.textContent = "الرمز غير صحيح، حاولي مرة أخرى";
            state.enteredPin = "";
            updatePinDots();
          }
        }
      };
    });
  }

  function updatePinDots() {
    document.querySelectorAll("#pin-dots span").forEach((dot, i) => {
      dot.classList.toggle("filled", i < state.enteredPin.length);
    });
  }

  function showPinScreen() {
    updatePinDots();
    document.getElementById("pin-error").textContent = "";
    document.getElementById("pin-lock-screen").classList.remove("hidden");
  }

  // ---- BOOT ----
  async function boot() {
    if ("serviceWorker" in navigator) {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    }
    initPinKeypad();
    await loadAll();

    document.querySelectorAll("#bottom-nav .nav-btn").forEach((btn) => {
      btn.onclick = () => navigate(btn.dataset.route);
    });

    if (state.pinEnabled) {
      state.unlocked = false;
    }

    render();

    setTimeout(() => {
      const splash = document.getElementById("splash-screen");
      splash.style.opacity = "0";
      setTimeout(() => {
        splash.classList.add("hidden");
        if (state.pinEnabled && !state.unlocked) {
          showPinScreen();
        }
      }, 450);
    }, 1500);
  }

  boot();
})();
