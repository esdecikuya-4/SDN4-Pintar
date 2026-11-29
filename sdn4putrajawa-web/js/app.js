// SDN 4 Pintar Web Portal v1.0 (https://sdn4putrajawa.my.id)
const SUBJECTS = [
  'Matematika', 'B. Indonesia', 'IPAS', 'B. Sunda',
  'PAI & Budi Pekerti', 'Pend. Pancasila', 'PJOK', 'Seni Budaya'
];
const GRADES = ['Kelas 1', 'Kelas 2', 'Kelas 3', 'Kelas 4', 'Kelas 5', 'Kelas 6'];
const DAYS = ['Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];

const TIMETABLE = {
  Senin: [
    { time: '07:00 - 07:45', subject: 'Upacara Bendera', note: 'Lapangan SDN 4 Putrajawa', color: '#E11D48' },
    { time: '07:45 - 09:15', subject: 'Pendidikan Pancasila', note: 'Pembinaan Karakter', color: '#7C3AED' },
    { time: '09:30 - 11:00', subject: 'Bahasa Indonesia', note: 'Membaca & Menulis', color: '#E11D48' },
    { time: '11:00 - 12:00', subject: 'Matematika', note: 'Latihan Berhitung', color: '#0B63CE' }
  ],
  Selasa: [
    { time: '07:15 - 08:45', subject: 'Matematika', note: 'Konsep & Soal Cerita', color: '#0B63CE' },
    { time: '09:00 - 10:30', subject: 'IPAS', note: 'Sains & Lingkungan', color: '#059669' },
    { time: '10:30 - 12:00', subject: 'Bahasa Sunda', note: 'Aksara & Carita Sunda', color: '#D97706' }
  ],
  Rabu: [
    { time: '07:15 - 08:45', subject: 'PAI & Budi Pekerti', note: 'Akhlak & Hafalan', color: '#0D9488' },
    { time: '09:00 - 10:30', subject: 'Bahasa Indonesia', note: 'Literasi Cerita', color: '#E11D48' },
    { time: '10:30 - 12:00', subject: 'Seni Budaya', note: 'Gambar & Musik', color: '#DB2777' }
  ],
  Kamis: [
    { time: '07:15 - 08:45', subject: 'PJOK', note: 'Olahraga Lapangan', color: '#EA580C' },
    { time: '09:00 - 10:30', subject: 'Matematika', note: 'Pemecahan Masalah', color: '#0B63CE' },
    { time: '10:30 - 12:00', subject: 'IPAS', note: 'Praktikum Kelas', color: '#059669' }
  ],
  Jumat: [
    { time: '07:00 - 07:45', subject: 'Jumat Bersih & Yasinan', note: 'Halaman Sekolah', color: '#0D9488' },
    { time: '07:45 - 09:30', subject: 'Bahasa Sunda', note: 'Ngamumule Basa Sunda', color: '#D97706' },
    { time: '09:45 - 11:00', subject: 'P5 / Proyek Karakter', note: 'Profil Pelajar Pancasila', color: '#7C3AED' }
  ],
  Sabtu: [
    { time: '07:30 - 09:00', subject: 'Senam Pagi & Ekstrakurikuler', note: 'Lapangan SDN 4 Putrajawa', color: '#EA580C' },
    { time: '09:15 - 11:00', subject: 'Pramuka Siaga & Penggalang', note: 'Halaman Sekolah', color: '#059669' }
  ]
};

const state = {
  currentUser: null,
  allUsers: [],
  announcements: [],
  materials: [],
  quizzes: [],
  attendanceRecords: [],
  habits: [],
  activeTab: 'beranda',
  selectedDay: getTodayIndonesianDay(),
  selectedScheduleGrade: 'Kelas 4',
  materialSearch: '',
  materialGradeFilter: 'Semua',
  materialSubjectFilter: 'Semua',
  attendanceTab: 'kehadiran', // 'kehadiran' | 'penghubung'
  attendanceDate: getTodayDate(),
  completedMaterialIds: loadCompletedMaterialIds(),
  quizDraftAnswers: {},
  appVersion: null
};

function getTodayDate() {
  return new Date().toISOString().slice(0, 10);
}

function getTodayIndonesianDay() {
  const map = ['Senin', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
  return map[new Date().getDay()] || 'Senin';
}

function loadCompletedMaterialIds() {
  try {
    return JSON.parse(localStorage.getItem('sdn4_completed_materials') || '[]');
  } catch {
    return [];
  }
}

function saveCompletedMaterialIds(ids) {
  state.completedMaterialIds = ids;
  localStorage.setItem('sdn4_completed_materials', JSON.stringify(ids));
}

function esc(str) {
  return String(str || '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function isTeacher() {
  return state.currentUser && state.currentUser.role === 'WALI_KELAS';
}

function getAvatarHtml(user, sizePx = 42) {
  const custom = (user && user.customPhotoUri) ? user.customPhotoUri.trim() : '';
  const icon = (user && user.avatarIcon) ? user.avatarIcon : 'messi_kid';
  const name = (user && user.fullName) ? user.fullName : 'Siswa';
  let imgSrc = '';
  if (custom) {
    imgSrc = custom;
  } else if (icon === 'teacher' || name.toLowerCase().includes('teten')) {
    return `<div class="avatar-circle" style="width:${sizePx}px;height:${sizePx}px;background:#DC2626;font-size:${Math.round(sizePx * 0.42)}px;" title="${esc(name)}">TK</div>`;
  } else {
    imgSrc = 'images/default_messi_kid_avatar.jpg';
  }
  return `<div class="avatar-circle" style="width:${sizePx}px;height:${sizePx}px;"><img src="${esc(imgSrc)}" alt="${esc(name)}" /></div>`;
}

async function apiFetch(url, options = {}) {
  const res = await fetch(url, { credentials: 'same-origin', ...options });
  return await res.json();
}

// Auth UI
function switchAuthMode(mode) {
  const isReg = mode === 'register';
  document.getElementById('login-form').classList.toggle('hidden', isReg);
  document.getElementById('register-form').classList.toggle('hidden', !isReg);
  document.getElementById('tab-btn-login').classList.toggle('active', !isReg);
  document.getElementById('tab-btn-register').classList.toggle('active', isReg);
  showAuthAlert('', '');
}

function toggleGradeField() {
  const role = document.getElementById('reg-role').value;
  document.getElementById('reg-grade-wrap').classList.toggle('hidden', role === 'WALI_KELAS');
}

function showAuthAlert(msg, type) {
  const el = document.getElementById('auth-alert');
  if (!msg) {
    el.className = 'alert-box hidden';
    el.textContent = '';
    return;
  }
  el.className = `alert-box ${type === 'success' ? 'alert-success' : 'alert-error'}`;
  el.textContent = msg;
}

async function handleLogin(e) {
  e.preventDefault();
  const username = document.getElementById('login-username').value.trim();
  const password = document.getElementById('login-password').value.trim();
  const res = await apiFetch('api/auth.php?action=login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password })
  });
  if (res.status && res.user) {
    state.currentUser = res.user;
    enterApp();
  } else {
    showAuthAlert(res.message || 'Gagal masuk', 'error');
  }
}

async function handleRegister(e) {
  e.preventDefault();
  const fullName = document.getElementById('reg-fullname').value.trim();
  const username = document.getElementById('reg-username').value.trim();
  const password = document.getElementById('reg-password').value.trim();
  const role = document.getElementById('reg-role').value;
  const studentNumber = role === 'WALI_KELAS' ? 'Guru' : document.getElementById('reg-grade').value;
  const bio = document.getElementById('reg-bio').value.trim();
  const res = await apiFetch('api/auth.php?action=register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      fullName, username, password, role, studentNumber,
      avatarIcon: role === 'WALI_KELAS' ? 'teacher' : 'messi_kid',
      bio
    })
  });
  if (res.status && res.user) {
    state.currentUser = res.user;
    enterApp();
  } else {
    showAuthAlert(res.message || 'Pendaftaran gagal', 'error');
  }
}

async function handleLogout() {
  await apiFetch('api/auth.php?action=logout');
  state.currentUser = null;
  document.getElementById('app-view').classList.add('hidden');
  document.getElementById('auth-view').classList.remove('hidden');
}

async function bootstrap() {
  const authRes = await apiFetch('api/auth.php?action=get_current');
  if (authRes.data && authRes.data.all_users) {
    state.allUsers = authRes.data.all_users;
  }
  if (authRes.data && authRes.data.user) {
    state.currentUser = authRes.data.user;
    enterApp();
  }
}

async function enterApp() {
  document.getElementById('auth-view').classList.add('hidden');
  document.getElementById('app-view').classList.remove('hidden');
  if (state.currentUser && GRADES.includes(state.currentUser.studentNumber)) {
    state.selectedScheduleGrade = state.currentUser.studentNumber;
  }
  updateSidebarProfile();
  await syncAllData();
}

function updateSidebarProfile() {
  const u = state.currentUser;
  if (!u) return;
  document.getElementById('sidebar-avatar').outerHTML = `<div id="sidebar-avatar">${getAvatarHtml(u, 40)}</div>`;
  document.getElementById('sidebar-username').textContent = u.fullName;
  document.getElementById('sidebar-role').textContent = u.role === 'WALI_KELAS' ? 'Guru / Wali Kelas' : (u.studentNumber || 'Siswa');
}

async function syncAllData() {
  const [authRes, annRes, matRes, quizRes, attRes, habitRes, verRes] = await Promise.all([
    apiFetch('api/auth.php?action=get_current'),
    apiFetch('api/announcements.php?action=list'),
    apiFetch('api/materials.php?action=list'),
    apiFetch('api/quizzes.php?action=get_quizzes'),
    apiFetch(`api/attendance.php?action=list&date=${encodeURIComponent(state.attendanceDate)}`),
    apiFetch('api/habits.php?action=list'),
    apiFetch('api/version.php').catch(() => ({}))
  ]);
  if (authRes.data?.all_users) state.allUsers = authRes.data.all_users;
  if (authRes.data?.user) {
    state.currentUser = authRes.data.user;
    updateSidebarProfile();
  }
  state.announcements = annRes.data?.announcements || [];
  state.materials = matRes.data?.materials || [];
  state.quizzes = quizRes.data?.quizzes || [];
  state.attendanceRecords = attRes.data?.records || [];
  state.habits = habitRes.data?.habits || [];
  if (verRes && verRes.data) state.appVersion = verRes.data;

  updateNavBadges();
  renderCurrentTab();
}

function updateNavBadges() {
  const pending = isTeacher() ? 0 : state.quizzes.filter(q => !q.mySubmission).length;
  const badge = document.getElementById('sidebar-quiz-badge');
  if (pending > 0) {
    badge.textContent = pending;
    badge.classList.remove('hidden');
  } else {
    badge.classList.add('hidden');
  }
}

function setActiveTab(tab) {
  state.activeTab = tab;
  document.querySelectorAll('.nav-item, .mnav-btn').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.tab === tab);
  });
  renderCurrentTab();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function renderCurrentTab() {
  const root = document.getElementById('main-content');
  if (!state.currentUser) return;
  if (state.activeTab === 'beranda') root.innerHTML = renderBerandaTab();
  else if (state.activeTab === 'belajar') root.innerHTML = renderBelajarTab();
  else if (state.activeTab === 'tugas') root.innerHTML = renderTugasTab();
  else if (state.activeTab === 'absensi') root.innerHTML = renderAbsensiTab();
  else if (state.activeTab === 'profil') root.innerHTML = renderProfilTab();
}

// 1. BERANDA SEKOLAH
function renderBerandaTab() {
  const u = state.currentUser;
  const completedCount = state.materials.filter(m => state.completedMaterialIds.includes(m.id)).length;
  const mySubs = state.quizzes.map(q => q.mySubmission).filter(Boolean);
  const avgScore = mySubs.length ? Math.round(mySubs.reduce((a, b) => a + b.score, 0) / mySubs.length) : 0;
  const pendingCount = isTeacher() ? state.quizzes.length : state.quizzes.filter(q => !q.mySubmission).length;
  const sched = TIMETABLE[state.selectedDay] || TIMETABLE.Senin;

  return `
    <section class="hero-banner">
      <div class="hero-sub">${isTeacher() ? 'WILUJENG SUMPING, GURU HEBAT' : 'SEMANGAT BELAJAR HARI INI!'}</div>
      <h1>${esc(u.fullName)}</h1>
      <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;">
        <span class="role-pill">${isTeacher() ? 'Guru / Wali Kelas' : esc(u.studentNumber || 'Siswa SDN 4')}</span>
        <span style="font-size:12.5px;color:#E2E8F0;">SDN 4 Putrajawa • Kec. Selaawi, Kab. Garut</span>
      </div>
    </section>

    <div class="kpi-grid">
      <div class="kpi-card" onclick="setActiveTab('belajar')">
        <div class="kpi-icon" style="background:var(--emerald-light);color:var(--emerald);">📚</div>
        <div>
          <div class="kpi-val">${completedCount}/${state.materials.length}</div>
          <div class="kpi-label">Materi Selesai</div>
        </div>
      </div>
      <div class="kpi-card" onclick="setActiveTab('tugas')">
        <div class="kpi-icon" style="background:var(--amber-light);color:var(--amber);">🏆</div>
        <div>
          <div class="kpi-val">${avgScore > 0 ? avgScore : '-'}</div>
          <div class="kpi-label">Rata-rata Nilai</div>
        </div>
      </div>
      <div class="kpi-card" onclick="setActiveTab('tugas')">
        <div class="kpi-icon" style="background:var(--primary-light);color:var(--primary);">📝</div>
        <div>
          <div class="kpi-val">${pendingCount}</div>
          <div class="kpi-label">${isTeacher() ? 'Total Kuis' : 'Tugas Aktif'}</div>
        </div>
      </div>
    </div>

    <section class="section-card">
      <div class="section-header">
        <h2>📅 Jadwal Pelajaran (${esc(state.selectedScheduleGrade)})</h2>
      </div>
      <div class="chip-row">
        ${GRADES.map(g => `<button class="chip ${state.selectedScheduleGrade === g ? 'active' : ''}" onclick="state.selectedScheduleGrade='${g}';renderCurrentTab();">${g}</button>`).join('')}
      </div>
      <div class="chip-row">
        ${DAYS.map(d => `<button class="chip ${state.selectedDay === d ? 'active' : ''}" onclick="state.selectedDay='${d}';renderCurrentTab();">${d}</button>`).join('')}
      </div>
      <div>
        ${sched.map(item => `
          <div class="schedule-row">
            <div style="display:flex;align-items:center;gap:12px;">
              <div class="schedule-dot" style="background:${item.color};"></div>
              <div>
                <div style="font-weight:800;font-size:14.5px;">${esc(item.subject)}</div>
                <div style="font-size:12px;color:var(--ink-muted);">${esc(item.note)} • ${esc(state.selectedScheduleGrade)}</div>
              </div>
            </div>
            <span class="time-badge">${esc(item.time)}</span>
          </div>
        `).join('')}
      </div>
    </section>

    <section class="section-card">
      <div class="section-header">
        <h2>📢 Pengumuman Resmi Sekolah</h2>
        ${isTeacher() ? `<button class="btn btn-primary btn-sm" onclick="openAnnouncementModal()">+ Buat Pengumuman</button>` : ''}
      </div>
      <div class="card-grid">
        ${state.announcements.map(ann => {
          const catMap = {
            PENTING: { label: 'Penting', cls: 'tag-rose' },
            UJIAN: { label: 'Ujian / Evaluasi', cls: 'tag-amber' },
            KEGIATAN: { label: 'Kegiatan Sekolah', cls: 'tag-emerald' },
            UMUM: { label: 'Informasi Umum', cls: 'tag-blue' }
          };
          const cat = catMap[ann.category] || catMap.UMUM;
          return `
            <article class="item-card ${ann.isPinned ? 'pinned' : ''}">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:6px;">
                <div style="display:flex;gap:6px;flex-wrap:wrap;">
                  <span class="tag ${cat.cls}">${cat.label}</span>
                  <span class="tag tag-slate">${esc(ann.targetGrade)}</span>
                </div>
                ${isTeacher() ? `<button class="btn btn-danger-soft btn-sm" onclick="deleteAnnouncement(${ann.id})">Hapus</button>` : ''}
              </div>
              <h3 style="font-size:15.5px;font-weight:800;">${ann.isPinned ? '📌 ' : ''}${esc(ann.title)}</h3>
              <p style="font-size:13px;color:var(--ink-muted);">${esc(ann.content)}</p>
              <div style="margin-top:auto;font-size:11.5px;color:var(--primary);font-weight:700;">
                ${esc(ann.authorName)} • ${new Date(ann.createdAt).toLocaleDateString('id-ID')}
              </div>
            </article>
          `;
        }).join('')}
      </div>
    </section>
  `;
}

// 2. BELAJAR / MATERI
function renderBelajarTab() {
  const completedCount = state.materials.filter(m => state.completedMaterialIds.includes(m.id)).length;
  const pct = state.materials.length ? Math.round((completedCount / state.materials.length) * 100) : 0;

  const filtered = state.materials.filter(m => {
    const matchG = state.materialGradeFilter === 'Semua' || m.gradeLevel === state.materialGradeFilter;
    const matchS = state.materialSubjectFilter === 'Semua' || m.subject === state.materialSubjectFilter;
    const q = state.materialSearch.toLowerCase();
    const matchQ = !q || m.title.toLowerCase().includes(q) || m.summary.toLowerCase().includes(q) || m.subject.toLowerCase().includes(q);
    return matchG && matchS && matchQ;
  });

  return `
    <section class="section-card">
      <div class="section-header">
        <div>
          <h2>📚 Ruang Belajar Digital</h2>
          <span style="font-size:12.5px;color:var(--ink-muted);">Progres belajar kamu: <strong>${completedCount}/${state.materials.length}</strong> modul selesai (${pct}%)</span>
        </div>
        ${isTeacher() ? `<button class="btn btn-emerald btn-sm" onclick="openCreateMaterialModal()">+ Tambah Materi</button>` : ''}
      </div>
      <div class="progress-bar-wrap" style="margin-bottom:14px;">
        <div class="progress-bar-fill" style="width:${pct}%;"></div>
      </div>

      <div class="form-group">
        <input class="form-control" type="search" placeholder="Cari judul materi atau mata pelajaran..." value="${esc(state.materialSearch)}"
          oninput="state.materialSearch=this.value;renderCurrentTab();" />
      </div>

      <div class="chip-row">
        ${['Semua', ...GRADES].map(g => `<button class="chip ${state.materialGradeFilter === g ? 'active' : ''}" onclick="state.materialGradeFilter='${g}';renderCurrentTab();">${g}</button>`).join('')}
      </div>
      <div class="chip-row">
        ${['Semua', ...SUBJECTS].map(s => `<button class="chip ${state.materialSubjectFilter === s ? 'active' : ''}" onclick="state.materialSubjectFilter='${s}';renderCurrentTab();">${s}</button>`).join('')}
      </div>
    </section>

    <div class="card-grid">
      ${filtered.length === 0 ? `<div class="section-card" style="grid-column:1/-1;text-align:center;">Tidak ada materi yang sesuai filter.</div>` : filtered.map(mat => {
        const isDone = state.completedMaterialIds.includes(mat.id);
        return `
          <article class="item-card ${isDone ? 'completed' : ''}">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">
              <div style="display:flex;gap:6px;">
                <span class="tag tag-blue">${esc(mat.subject)}</span>
                <span class="tag tag-slate">${esc(mat.gradeLevel)}</span>
              </div>
              ${isDone ? `<span class="tag tag-emerald">✓ Selesai</span>` : ''}
            </div>
            <h3 style="font-size:15.5px;font-weight:800;">${esc(mat.title)}</h3>
            <p style="font-size:13px;color:var(--ink-muted);">${esc(mat.summary)}</p>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-top:auto;padding-top:8px;">
              <span style="font-size:11.5px;color:var(--ink-subtle);">⏱ ${mat.estimatedMinutes || 10} menit</span>
              <div style="display:flex;gap:6px;">
                ${isTeacher() ? `<button class="btn btn-danger-soft btn-sm" onclick="deleteMaterial(${mat.id})">Hapus</button>` : ''}
                <button class="btn btn-primary btn-sm" onclick="openMaterialReader(${mat.id})">${isDone ? 'Baca Lagi' : 'Pelajari'}</button>
              </div>
            </div>
          </article>
        `;
      }).join('')}
    </div>
  `;
}

// 3. TUGAS & KUIS
function renderTugasTab() {
  const mySubs = state.quizzes.map(q => q.mySubmission).filter(Boolean);
  const avgScore = mySubs.length ? Math.round(mySubs.reduce((a, b) => a + b.score, 0) / mySubs.length) : 0;
  const pendingCount = state.quizzes.filter(q => !q.mySubmission).length;

  return `
    <section class="section-card">
      <div class="section-header">
        <div>
          <h2>📝 Tugas &amp; Kuis Online</h2>
          <span style="font-size:12.5px;color:var(--ink-muted);">Evaluasi belajar interaktif SDN 4 Putrajawa</span>
        </div>
        ${isTeacher() ? `<button class="btn btn-primary btn-sm" onclick="openCreateQuizModal()">+ Buat Kuis Baru</button>` : ''}
      </div>

      <div class="kpi-grid" style="margin-bottom:0;">
        <div class="kpi-card">
          <div class="kpi-icon" style="background:var(--amber-light);color:var(--amber);">⭐</div>
          <div><div class="kpi-val">${avgScore > 0 ? avgScore : '-'}</div><div class="kpi-label">Rata Nilai</div></div>
        </div>
        <div class="kpi-card">
          <div class="kpi-icon" style="background:var(--emerald-light);color:var(--emerald);">✓</div>
          <div><div class="kpi-val">${mySubs.length}</div><div class="kpi-label">Sudah Selesai</div></div>
        </div>
        <div class="kpi-card">
          <div class="kpi-icon" style="background:var(--primary-light);color:var(--primary);">⏳</div>
          <div><div class="kpi-val">${pendingCount}</div><div class="kpi-label">Belum Dikerjakan</div></div>
        </div>
      </div>
    </section>

    <div class="card-grid">
      ${state.quizzes.map(q => `
        <article class="item-card">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <span class="tag tag-blue">${esc(q.subject)}</span>
            <span style="font-size:11.5px;color:var(--ink-subtle);">⏱ ${q.timeLimitMinutes} mnt • ${(q.questions || []).length} Soal</span>
          </div>
          <h3 style="font-size:16px;font-weight:800;">${esc(q.title)}</h3>
          <p style="font-size:13px;color:var(--ink-muted);">${esc(q.description)}</p>
          <div style="margin-top:auto;padding-top:10px;border-top:1px solid var(--surface-alt);display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
            ${isTeacher() ? `
              <span style="font-size:12px;font-weight:700;color:var(--primary);">${q.totalSubmissions || 0} Siswa Menjawab</span>
              <div style="display:flex;gap:6px;">
                <button class="btn btn-soft btn-sm" onclick="openQuizSubmissionsModal(${q.id})">Rekap Nilai</button>
                <button class="btn btn-danger-soft btn-sm" onclick="deleteQuiz(${q.id})">Hapus</button>
              </div>
            ` : (q.mySubmission ? `
              <span class="tag tag-emerald">Nilai Kamu: ${q.mySubmission.score}</span>
              <button class="btn btn-outline btn-sm" onclick="openQuizRunner(${q.id})">Ulangi Kuis</button>
            ` : `
              <span class="tag tag-rose">Wajib Dikerjakan</span>
              <button class="btn btn-primary btn-sm" onclick="openQuizRunner(${q.id})">Kerjakan Soal</button>
            `)}
          </div>
        </article>
      `).join('')}
    </div>
  `;
}

// 4. ABSENSI & BUKU PENGHUBUNG
function renderAbsensiTab() {
  const students = state.allUsers.filter(u => u.role !== 'WALI_KELAS');
  const statusMap = {};
  state.attendanceRecords.forEach(r => { statusMap[r.studentId] = r; });

  let hadir = 0, izin = 0, sakit = 0, alpa = 0;
  students.forEach(s => {
    const st = (statusMap[s.id]?.status) || 'HADIR';
    if (st === 'HADIR') hadir++;
    else if (st === 'IZIN') izin++;
    else if (st === 'SAKIT') sakit++;
    else alpa++;
  });

  const myHabit = state.habits.find(h => h.studentId === state.currentUser.id && h.date === getTodayDate()) || {};

  return `
    <section class="section-card">
      <div class="section-header">
        <h2>✅ Absensi &amp; Buku Penghubung</h2>
      </div>
      <div class="segmented">
        <button class="seg-btn ${state.attendanceTab === 'kehadiran' ? 'active' : ''}" onclick="state.attendanceTab='kehadiran';renderCurrentTab();">Kehadiran Kelas</button>
        <button class="seg-btn ${state.attendanceTab === 'penghubung' ? 'active' : ''}" onclick="state.attendanceTab='penghubung';renderCurrentTab();">Buku Penghubung</button>
      </div>

      ${state.attendanceTab === 'kehadiran' ? `
        <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;margin-bottom:14px;">
          <input type="date" class="form-control" style="max-width:200px;" value="${esc(state.attendanceDate)}"
            onchange="state.attendanceDate=this.value;syncAllData();" />
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <span class="tag tag-emerald">Hadir: ${hadir}</span>
            <span class="tag tag-amber">Izin: ${izin}</span>
            <span class="tag tag-blue">Sakit: ${sakit}</span>
            <span class="tag tag-rose">Alpa: ${alpa}</span>
          </div>
          <div style="display:flex;gap:8px;">
            <button class="btn btn-emerald btn-sm" onclick="markAllPresent()">Semua Hadir</button>
            <button class="btn btn-outline btn-sm" onclick="copyWaRecap()">Salin Rekap WA</button>
          </div>
        </div>

        <div class="card-grid">
          ${students.map(s => {
            const st = (statusMap[s.id]?.status) || 'HADIR';
            return `
              <div class="item-card">
                <div style="display:flex;align-items:center;gap:10px;">
                  ${getAvatarHtml(s, 40)}
                  <div>
                    <div style="font-weight:800;font-size:14px;">${esc(s.fullName)}</div>
                    <div style="font-size:11.5px;color:var(--ink-muted);">${esc(s.studentNumber || 'Siswa')}</div>
                  </div>
                </div>
                <div class="att-status-group">
                  ${['HADIR', 'IZIN', 'SAKIT', 'ALPA'].map(code => `
                    <button class="att-btn ${st === code ? 'active-' + code : ''}"
                      onclick="saveAttendance(${s.id}, '${esc(s.fullName)}', '${esc(s.studentNumber || 'Siswa')}', '${code}')">${code}</button>
                  `).join('')}
                </div>
              </div>
            `;
          }).join('')}
        </div>
      ` : `
        <form onsubmit="saveHabitForm(event)" style="margin-bottom:18px;">
          <h3 style="font-size:15.5px;font-weight:800;margin-bottom:10px;">Pembiasaan Baik Hari Ini (${getTodayDate()})</h3>
          <label class="habit-check"><input type="checkbox" id="h-read" ${myHabit.readBook15Min ? 'checked' : ''} /> Membaca Buku 15 Menit</label>
          <label class="habit-check"><input type="checkbox" id="h-worship" ${myHabit.prayersOrWorship ? 'checked' : ''} /> Sholat / Beribadah Tepat Waktu</label>
          <label class="habit-check"><input type="checkbox" id="h-hw" ${myHabit.homeworkDone ? 'checked' : ''} /> Mengerjakan PR &amp; Tugas Sekolah</label>
          <label class="habit-check"><input type="checkbox" id="h-parents" ${myHabit.helpedParents ? 'checked' : ''} /> Membantu Orang Tua di Rumah</label>
          <div class="form-group" style="margin-top:10px;">
            <label for="h-note">Catatan Orang Tua / Guru</label>
            <textarea id="h-note" class="form-control" rows="2" placeholder="Tulis pesan singkat perkembangan belajar di rumah...">${esc(myHabit.parentOrTeacherNote || '')}</textarea>
          </div>
          <button type="submit" class="btn btn-emerald">Simpan Buku Penghubung</button>
        </form>

        <h3 style="font-size:15px;font-weight:800;margin-bottom:10px;">Riwayat Pembiasaan Terbaru</h3>
        <div class="card-grid">
          ${state.habits.map(h => {
            const pts = [h.readBook15Min, h.prayersOrWorship, h.homeworkDone, h.helpedParents].filter(Boolean).length;
            return `
              <div class="item-card">
                <div style="display:flex;justify-content:space-between;align-items:center;">
                  <strong>${esc(h.studentName)}</strong>
                  <span class="tag tag-emerald">${pts}/4 Baik</span>
                </div>
                <span style="font-size:11.5px;color:var(--ink-subtle);">${esc(h.gradeLevel)} • ${esc(h.date)}</span>
                ${h.parentOrTeacherNote ? `<p style="font-size:12.5px;color:var(--ink-muted);">"${esc(h.parentOrTeacherNote)}"</p>` : ''}
              </div>
            `;
          }).join('')}
        </div>
      `}
    </section>
  `;
}

// 5. PROFIL & PRESTASI
function renderProfilTab() {
  const u = state.currentUser;
  const completedCount = state.completedMaterialIds.length;
  const mySubs = state.quizzes.map(q => q.mySubmission).filter(Boolean);
  const myHabits = state.habits.filter(h => h.studentId === u.id);

  const badges = [
    { title: 'Pembaca Rajin', desc: 'Menyelesaikan minimal 1 modul belajar', unlocked: completedCount >= 1 || isTeacher() },
    { title: 'Bintang Kuis', desc: 'Meraih nilai >= 80 pada kuis sekolah', unlocked: mySubs.some(s => s.score >= 80) || isTeacher() },
    { title: 'Anak Berkarakter', desc: 'Mengisi pembiasaan Buku Penghubung', unlocked: myHabits.length > 0 || isTeacher() },
    { title: 'Warga Teladan', desc: 'Aktif belajar di SDN 4 Pintar', unlocked: true }
  ];

  return `
    <section class="section-card">
      <div style="display:flex;align-items:center;gap:16px;flex-wrap:wrap;">
        ${getAvatarHtml(u, 76)}
        <div style="flex:1;min-width:200px;">
          <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
            <h2 style="font-size:20px;font-weight:800;">${esc(u.fullName)}</h2>
            <span class="tag tag-emerald">${isTeacher() ? 'Guru / Wali Kelas' : esc(u.studentNumber || 'Siswa')}</span>
          </div>
          <div style="font-size:12.5px;color:var(--ink-subtle);margin-top:2px;">@${esc(u.username)}</div>
          <p style="font-size:13px;color:var(--ink-muted);margin-top:6px;">"${esc(u.bio)}"</p>
        </div>
        <button class="btn btn-primary btn-sm" onclick="openEditProfileModal()">Edit Profil &amp; Foto</button>
      </div>
    </section>

    <section class="section-card">
      <div class="section-header"><h2>🏅 Lencana Prestasi</h2></div>
      <div class="badge-grid">
        ${badges.map(b => `
          <div class="badge-card ${b.unlocked ? 'unlocked' : ''}">
            <div style="font-size:24px;margin-bottom:4px;">${b.unlocked ? '🏆' : '🔒'}</div>
            <div style="font-weight:800;font-size:13.5px;">${b.title}</div>
            <div style="font-size:11.5px;color:var(--ink-muted);margin-top:2px;">${b.desc}</div>
          </div>
        `).join('')}
      </div>
    </section>

    <section class="section-card">
      <div class="section-header"><h2>📱 Aplikasi Android SDN 4 Pintar (v${esc(state.appVersion?.versionName || '1.0')})</h2></div>
      <p style="font-size:13px;color:var(--ink-muted);margin-bottom:10px;">
        Gunakan aplikasi Android resmi SDN 4 Pintar yang terhubung langsung dengan portal <strong>sdn4putrajawa.my.id</strong>.
      </p>
      <a class="btn btn-soft btn-sm" href="${esc(state.appVersion?.apkUrl || 'https://github.com/esdecikuya-4/SDN4-Pintar/releases/latest/download/sdn4pintar.apk')}" target="_blank" rel="noopener" style="text-decoration:none;">Unduh APK SDN 4 Pintar v${esc(state.appVersion?.versionName || '1.0')}</a>
    </section>
  `;
}

// Actions & Modals
function openModal(html) {
  document.getElementById('modal-box').innerHTML = html;
  document.getElementById('modal-root').classList.remove('hidden');
}

function closeModal() {
  document.getElementById('modal-root').classList.add('hidden');
}

function closeModalOnBackdrop(e) {
  if (e.target.id === 'modal-root') closeModal();
}

function openMaterialReader(id) {
  const mat = state.materials.find(m => m.id === id);
  if (!mat) return;
  const isDone = state.completedMaterialIds.includes(mat.id);
  const points = (mat.keyPoints || '').split(';').map(s => s.trim()).filter(Boolean);
  openModal(`
    <div class="modal-head">
      <div>
        <span class="tag tag-blue">${esc(mat.subject)} • ${esc(mat.gradeLevel)}</span>
        <h3 style="font-size:18px;font-weight:800;margin-top:4px;">${esc(mat.title)}</h3>
      </div>
      <button class="btn btn-soft btn-sm" onclick="closeModal()">Tutup</button>
    </div>
    <p style="font-size:13.5px;font-weight:600;color:var(--primary-dark);background:var(--primary-light);padding:12px;border-radius:12px;margin-bottom:12px;">
      ${esc(mat.summary)}
    </p>
    <div style="font-size:14px;white-space:pre-line;line-height:1.7;margin-bottom:14px;">${esc(mat.contentBody)}</div>
    ${points.length ? `
      <div style="background:#FEFCE8;border:1px solid #FDE047;border-radius:12px;padding:12px;margin-bottom:14px;">
        <strong style="font-size:13px;color:#92400E;">💡 Poin Penting:</strong>
        <ul style="margin:6px 0 0 18px;font-size:13px;">${points.map(p => `<li>${esc(p)}</li>`).join('')}</ul>
      </div>
    ` : ''}
    <button class="btn ${isDone ? 'btn-outline' : 'btn-emerald'} btn-block" onclick="toggleMaterialDone(${mat.id})">
      ${isDone ? 'Sudah Selesai Dipelajari ✓ (Klik untuk batal)' : 'Tandai Sudah Selesai'}
    </button>
  `);
}

function toggleMaterialDone(id) {
  const cur = state.completedMaterialIds;
  const next = cur.includes(id) ? cur.filter(x => x !== id) : [...cur, id];
  saveCompletedMaterialIds(next);
  closeModal();
  renderCurrentTab();
}

function openAnnouncementModal() {
  openModal(`
    <div class="modal-head">
      <h3>📢 Buat Pengumuman Sekolah</h3>
      <button class="btn btn-soft btn-sm" onclick="closeModal()">Tutup</button>
    </div>
    <form onsubmit="submitAnnouncement(event)">
      <div class="form-group"><label>Judul *</label><input id="ann-title" class="form-control" required /></div>
      <div class="form-row-2">
        <div class="form-group"><label>Kategori</label>
          <select id="ann-cat" class="form-control">
            <option value="UMUM">Informasi Umum</option>
            <option value="PENTING">Penting</option>
            <option value="UJIAN">Ujian / Evaluasi</option>
            <option value="KEGIATAN">Kegiatan Sekolah</option>
          </select>
        </div>
        <div class="form-group"><label>Kelas Sasaran</label>
          <select id="ann-grade" class="form-control">
            <option value="Semua Kelas">Semua Kelas</option>
            ${GRADES.map(g => `<option value="${g}">${g}</option>`).join('')}
          </select>
        </div>
      </div>
      <div class="form-group"><label>Isi Pengumuman *</label><textarea id="ann-content" class="form-control" rows="4" required></textarea></div>
      <label class="habit-check"><input type="checkbox" id="ann-pin" /> Sematkan di Paling Atas</label>
      <button type="submit" class="btn btn-primary btn-block">Terbitkan Pengumuman</button>
    </form>
  `);
}

async function submitAnnouncement(e) {
  e.preventDefault();
  const res = await apiFetch('api/announcements.php?action=create', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      title: document.getElementById('ann-title').value,
      category: document.getElementById('ann-cat').value,
      targetGrade: document.getElementById('ann-grade').value,
      content: document.getElementById('ann-content').value,
      isPinned: document.getElementById('ann-pin').checked,
      authorName: state.currentUser.fullName
    })
  });
  if (res.status) {
    closeModal();
    await syncAllData();
  } else {
    alert(res.message || 'Gagal menyimpan');
  }
}

async function deleteAnnouncement(id) {
  if (!confirm('Hapus pengumuman ini?')) return;
  await apiFetch('api/announcements.php?action=delete', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ id })
  });
  await syncAllData();
}

function openCreateMaterialModal() {
  openModal(`
    <div class="modal-head">
      <h3>📚 Tambah Materi Belajar</h3>
      <button class="btn btn-soft btn-sm" onclick="closeModal()">Tutup</button>
    </div>
    <form onsubmit="submitMaterial(event)">
      <div class="form-group"><label>Judul Materi *</label><input id="mat-title" class="form-control" required /></div>
      <div class="form-row-2">
        <div class="form-group"><label>Mata Pelajaran</label>
          <select id="mat-subject" class="form-control">${SUBJECTS.map(s => `<option value="${s}">${s}</option>`).join('')}</select>
        </div>
        <div class="form-group"><label>Kelas</label>
          <select id="mat-grade" class="form-control">${GRADES.map(g => `<option value="${g}">${g}</option>`).join('')}</select>
        </div>
      </div>
      <div class="form-group"><label>Ringkasan Singkat *</label><input id="mat-summary" class="form-control" required /></div>
      <div class="form-group"><label>Uraian Materi *</label><textarea id="mat-body" class="form-control" rows="4" required></textarea></div>
      <div class="form-group"><label>Poin Penting (pisahkan dengan ;)</label><input id="mat-points" class="form-control" /></div>
      <button type="submit" class="btn btn-emerald btn-block">Simpan Materi</button>
    </form>
  `);
}

async function submitMaterial(e) {
  e.preventDefault();
  const res = await apiFetch('api/materials.php?action=create', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      title: document.getElementById('mat-title').value,
      subject: document.getElementById('mat-subject').value,
      gradeLevel: document.getElementById('mat-grade').value,
      summary: document.getElementById('mat-summary').value,
      contentBody: document.getElementById('mat-body').value,
      keyPoints: document.getElementById('mat-points').value,
      teacherName: state.currentUser.fullName
    })
  });
  if (res.status) {
    closeModal();
    await syncAllData();
  } else {
    alert(res.message || 'Gagal menambah materi');
  }
}

async function deleteMaterial(id) {
  if (!confirm('Hapus materi ini?')) return;
  await apiFetch('api/materials.php?action=delete', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ id })
  });
  await syncAllData();
}

function openQuizRunner(quizId) {
  const quiz = state.quizzes.find(q => q.id === quizId);
  if (!quiz) return;
  state.quizDraftAnswers = {};
  openModal(`
    <div class="modal-head">
      <div>
        <span class="tag tag-blue">${esc(quiz.subject)}</span>
        <h3 style="font-size:17px;font-weight:800;margin-top:4px;">${esc(quiz.title)}</h3>
      </div>
      <button class="btn btn-soft btn-sm" onclick="closeModal()">Tutup</button>
    </div>
    <form onsubmit="submitQuiz(event, ${quiz.id})">
      ${(quiz.questions || []).map((q, idx) => `
        <div style="margin-bottom:16px;padding-bottom:12px;border-bottom:1px solid var(--surface-alt);">
          <div style="font-weight:700;font-size:14px;">${idx + 1}. ${esc(q.questionText)}</div>
          ${(q.options || []).map((opt, optIdx) => `
            <label class="quiz-option">
              <input type="radio" name="q_${idx}" value="${optIdx}" required />
              <span>${esc(opt)}</span>
            </label>
          `).join('')}
        </div>
      `).join('')}
      <button type="submit" class="btn btn-primary btn-block">Kumpulkan Jawaban</button>
    </form>
  `);
}

async function submitQuiz(e, quizId) {
  e.preventDefault();
  const quiz = state.quizzes.find(q => q.id === quizId);
  const answers = (quiz.questions || []).map((_, idx) => {
    const checked = document.querySelector(`input[name="q_${idx}"]:checked`);
    return checked ? parseInt(checked.value, 10) : -1;
  });
  const res = await apiFetch('api/quizzes.php?action=submit_quiz', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ quizId, answers })
  });
  if (res.status) {
    alert(res.message);
    closeModal();
    await syncAllData();
  } else {
    alert(res.message || 'Gagal mengirim kuis');
  }
}

async function openQuizSubmissionsModal(quizId) {
  const res = await apiFetch(`api/quizzes.php?action=get_submissions&quizId=${quizId}`);
  const subs = res.data?.submissions || [];
  openModal(`
    <div class="modal-head">
      <h3>📊 Rekap Nilai Siswa</h3>
      <button class="btn btn-soft btn-sm" onclick="closeModal()">Tutup</button>
    </div>
    ${subs.length === 0 ? '<p style="color:var(--ink-muted);">Belum ada siswa yang mengumpulkan jawaban.</p>' : subs.map(s => `
      <div class="schedule-row">
        <div>
          <strong>${esc(s.studentName)}</strong>
          <div style="font-size:11.5px;color:var(--ink-muted);">${esc(s.studentNumber)} • Benar ${s.correctAnswers}/${s.totalQuestions}</div>
        </div>
        <span class="tag ${s.score >= 70 ? 'tag-emerald' : 'tag-amber'}" style="font-size:15px;">${s.score}</span>
      </div>
    `).join('')}
  `);
}

function openCreateQuizModal() {
  openModal(`
    <div class="modal-head">
      <h3>📝 Buat Kuis Baru</h3>
      <button class="btn btn-soft btn-sm" onclick="closeModal()">Tutup</button>
    </div>
    <form onsubmit="submitNewQuiz(event)">
      <div class="form-group"><label>Judul Kuis *</label><input id="qz-title" class="form-control" required /></div>
      <div class="form-row-2">
        <div class="form-group"><label>Mapel</label>
          <select id="qz-subject" class="form-control">${SUBJECTS.map(s => `<option value="${s}">${s}</option>`).join('')}</select>
        </div>
        <div class="form-group"><label>Durasi (Menit)</label><input id="qz-time" class="form-control" type="number" value="15" /></div>
      </div>
      <div class="form-group"><label>Deskripsi</label><input id="qz-desc" class="form-control" /></div>
      <div class="form-group"><label>Pertanyaan #1 *</label><input id="qz-q1" class="form-control" required /></div>
      <div class="form-row-2">
        <div class="form-group"><label>Pilihan A *</label><input id="qz-a" class="form-control" required /></div>
        <div class="form-group"><label>Pilihan B *</label><input id="qz-b" class="form-control" required /></div>
        <div class="form-group"><label>Pilihan C *</label><input id="qz-c" class="form-control" required /></div>
        <div class="form-group"><label>Pilihan D *</label><input id="qz-d" class="form-control" required /></div>
      </div>
      <div class="form-group"><label>Jawaban Benar</label>
        <select id="qz-correct" class="form-control">
          <option value="0">Pilihan A</option>
          <option value="1">Pilihan B</option>
          <option value="2">Pilihan C</option>
          <option value="3">Pilihan D</option>
        </select>
      </div>
      <button type="submit" class="btn btn-primary btn-block">Terbitkan Kuis</button>
    </form>
  `);
}

async function submitNewQuiz(e) {
  e.preventDefault();
  const questions = [{
    id: 1,
    questionText: document.getElementById('qz-q1').value,
    options: [
      document.getElementById('qz-a').value,
      document.getElementById('qz-b').value,
      document.getElementById('qz-c').value,
      document.getElementById('qz-d').value
    ],
    correctIndex: parseInt(document.getElementById('qz-correct').value, 10)
  }];
  const res = await apiFetch('api/quizzes.php?action=create_quiz', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      title: document.getElementById('qz-title').value,
      subject: document.getElementById('qz-subject').value,
      description: document.getElementById('qz-desc').value,
      timeLimitMinutes: parseInt(document.getElementById('qz-time').value, 10) || 15,
      questions
    })
  });
  if (res.status) {
    closeModal();
    await syncAllData();
  } else {
    alert(res.message || 'Gagal membuat kuis');
  }
}

async function deleteQuiz(quizId) {
  if (!confirm('Hapus kuis ini?')) return;
  await apiFetch('api/quizzes.php?action=delete_quiz', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ quizId })
  });
  await syncAllData();
}

async function saveAttendance(studentId, studentName, studentNumber, status) {
  await apiFetch('api/attendance.php?action=save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ date: state.attendanceDate, studentId, studentName, studentNumber, status })
  });
  await syncAllData();
}

async function markAllPresent() {
  await apiFetch('api/attendance.php?action=mark_all_present', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ date: state.attendanceDate })
  });
  await syncAllData();
}

function copyWaRecap() {
  const students = state.allUsers.filter(u => u.role !== 'WALI_KELAS');
  const map = {};
  state.attendanceRecords.forEach(r => { map[r.studentId] = r.status; });
  const lines = students.map((s, i) => `${i + 1}. ${s.fullName} (${s.studentNumber || 'Siswa'}): ${map[s.id] || 'HADIR'}`);
  const text = `REKAP ABSENSI SDN 4 PUTRAJAWA\nTanggal: ${state.attendanceDate}\n\n${lines.join('\n')}`;
  navigator.clipboard?.writeText(text);
  alert('Rekap absensi disalin!');
}

async function saveHabitForm(e) {
  e.preventDefault();
  const res = await apiFetch('api/habits.php?action=save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      studentId: state.currentUser.id,
      studentName: state.currentUser.fullName,
      gradeLevel: state.currentUser.studentNumber || 'Kelas 4',
      date: getTodayDate(),
      readBook15Min: document.getElementById('h-read').checked,
      prayersOrWorship: document.getElementById('h-worship').checked,
      homeworkDone: document.getElementById('h-hw').checked,
      helpedParents: document.getElementById('h-parents').checked,
      parentOrTeacherNote: document.getElementById('h-note').value
    })
  });
  if (res.status) {
    alert(res.message);
    await syncAllData();
  }
}

function openEditProfileModal() {
  const u = state.currentUser;
  openModal(`
    <div class="modal-head">
      <h3>✏️ Edit Profil &amp; Foto</h3>
      <button class="btn btn-soft btn-sm" onclick="closeModal()">Tutup</button>
    </div>
    <form onsubmit="submitEditProfile(event)">
      <div class="form-group"><label>Nama Lengkap</label><input id="ep-name" class="form-control" value="${esc(u.fullName)}" required /></div>
      <div class="form-group"><label>Kelas / Jabatan</label><input id="ep-num" class="form-control" value="${esc(u.studentNumber)}" /></div>
      <div class="form-group"><label>Bio / Cita-cita</label><input id="ep-bio" class="form-control" value="${esc(u.bio)}" /></div>
      <div class="form-group"><label>Unggah Foto Profil Baru (Opsional)</label><input id="ep-photo" type="file" accept="image/*" class="form-control" /></div>
      <button type="submit" class="btn btn-primary btn-block">Simpan Perubahan</button>
    </form>
  `);
}

async function submitEditProfile(e) {
  e.preventDefault();
  const fd = new FormData();
  fd.append('fullName', document.getElementById('ep-name').value);
  fd.append('studentNumber', document.getElementById('ep-num').value);
  fd.append('bio', document.getElementById('ep-bio').value);
  const file = document.getElementById('ep-photo').files[0];
  if (file) fd.append('photoFile', file);
  const res = await fetch('api/auth.php?action=update_profile', { method: 'POST', body: fd, credentials: 'same-origin' });
  const json = await res.json();
  if (json.status) {
    state.currentUser = json.user;
    closeModal();
    await syncAllData();
  } else {
    alert(json.message || 'Gagal memperbarui profil');
  }
}

document.addEventListener('DOMContentLoaded', bootstrap);
