<?php
$verJson = @file_get_contents(__DIR__ . '/data/app_version.json');
$verData = json_decode($verJson ?: '', true);
$appVer = htmlspecialchars($verData['versionName'] ?? '1.0', ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>SDN 4 Pintar • Portal Sekolah &amp; Pembelajaran SDN 4 Putrajawa</title>
  <link rel="preconnect" href="https://fonts.googleapis.com" />
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
  <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;600;700;800&display=swap" rel="stylesheet" />
  <link rel="stylesheet" href="css/style.css?v=<?= urlencode($appVer) ?>" />
</head>
<body>

  <!-- AUTHENTICATION & SCHOOL PORTAL LANDING -->
  <div id="auth-view" class="auth-wrapper">
    <div class="auth-hero">
      <section class="school-showcase">
        <div class="showcase-banner"></div>
        <div class="showcase-brand">
          <div class="brand-row">
            <img src="images/fourbook_emblem_logo.svg" alt="Logo SDN 4 Putrajawa" class="brand-logo" />
            <div>
              <span class="brand-pill">PORTAL SEKOLAH • v<?= $appVer ?></span>
              <h1>SDN 4 PINTAR</h1>
              <div style="font-size:12.5px;font-weight:700;color:#FDE047;margin-top:2px;">SDN 4 PUTRAJAWA • Kec. Selaawi, Kab. Garut</div>
            </div>
          </div>
          <p class="showcase-desc">
            Portal resmi pembelajaran, jadwal pelajaran, pengumuman sekolah, tugas kuis interaktif, absensi kelas, dan buku penghubung siswa SDN 4 Putrajawa, Kec. Selaawi, Kab. Garut.
          </p>
          <div class="showcase-features">
            <div class="feature-chip">📅 Jadwal &amp; Pengumuman</div>
            <div class="feature-chip">📚 Modul Belajar Kelas 1–6</div>
            <div class="feature-chip">📝 Kuis &amp; Nilai Otomatis</div>
            <div class="feature-chip">✅ Absensi &amp; Penghubung</div>
          </div>
        </div>
      </section>

      <section class="auth-card">
        <div class="auth-tabs">
          <button id="tab-btn-login" class="auth-tab active" onclick="switchAuthMode('login')">Masuk Akun</button>
          <button id="tab-btn-register" class="auth-tab" onclick="switchAuthMode('register')">Daftar Baru</button>
        </div>

        <div id="auth-alert" class="alert-box hidden"></div>

        <!-- Login Form -->
        <form id="login-form" onsubmit="handleLogin(event)">
          <div class="form-group">
            <label for="login-username">Username</label>
            <input id="login-username" class="form-control" type="text" placeholder="Contoh: dimas atau admin" required />
          </div>
          <div class="form-group">
            <label for="login-password">Kata Sandi / PIN</label>
            <input id="login-password" class="form-control" type="password" placeholder="Masukkan kata sandi" required />
          </div>
          <button type="submit" class="btn btn-primary btn-block">Masuk ke Portal Sekolah</button>
        </form>

        <!-- Register Form -->
        <form id="register-form" class="hidden" onsubmit="handleRegister(event)">
          <div class="default-avatar-preview">
            <img src="images/default_messi_kid_avatar.jpg" alt="Avatar Default 3D" />
            <div>
              <strong style="font-size:12.5px;display:block;color:#084B9E;">Avatar Default Member Baru</strong>
              <span style="font-size:11.5px;color:#475569;">Avatar 3D aktif otomatis saat mendaftar (bisa diganti di Profil).</span>
            </div>
          </div>
          <div class="form-group">
            <label for="reg-fullname">Nama Lengkap Siswa / Guru *</label>
            <input id="reg-fullname" class="form-control" type="text" placeholder="Contoh: Dimas Aditya" required />
          </div>
          <div class="form-row-2">
            <div class="form-group">
              <label for="reg-username">Username *</label>
              <input id="reg-username" class="form-control" type="text" placeholder="dimas123" required />
            </div>
            <div class="form-group">
              <label for="reg-password">Kata Sandi *</label>
              <input id="reg-password" class="form-control" type="password" placeholder="123" required />
            </div>
          </div>
          <div class="form-row-2">
            <div class="form-group">
              <label for="reg-role">Peran</label>
              <select id="reg-role" class="form-control" onchange="toggleGradeField()">
                <option value="MURID">Siswa</option>
                <option value="WALI_KELAS">Guru / Wali Kelas</option>
              </select>
            </div>
            <div class="form-group" id="reg-grade-wrap">
              <label for="reg-grade">Kelas</label>
              <select id="reg-grade" class="form-control">
                <option value="Kelas 1">Kelas 1</option>
                <option value="Kelas 2">Kelas 2</option>
                <option value="Kelas 3">Kelas 3</option>
                <option value="Kelas 4" selected>Kelas 4</option>
                <option value="Kelas 5">Kelas 5</option>
                <option value="Kelas 6">Kelas 6</option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label for="reg-bio">Motto / Cita-cita</label>
            <input id="reg-bio" class="form-control" type="text" value="Semangat belajar di SDN 4 Putrajawa!" />
          </div>
          <button type="submit" class="btn btn-emerald btn-block">Daftar Akun Sekarang</button>
        </form>

        <div class="creator-note">
          <strong>SDN 4 Putrajawa</strong> • Portal Web Resmi <code>sdn4putrajawa.my.id</code> • <strong>v<?= $appVer ?></strong><br />
          Created by Teten Kurniawan, S.Pd.
        </div>
      </section>
    </div>
  </div>

  <!-- LOGGED-IN APP SHELL -->
  <div id="app-view" class="hidden">
    <!-- Mobile Top Bar -->
    <header class="mobile-topbar">
      <div style="display:flex;align-items:center;gap:8px;">
        <img src="images/fourbook_emblem_logo.svg" alt="Logo" style="width:32px;height:32px;" />
        <div>
          <strong style="font-size:15px;color:#0B63CE;display:block;line-height:1.1;">SDN 4 Pintar</strong>
          <span style="font-size:10.5px;color:#64748B;">SDN 4 Putrajawa</span>
        </div>
      </div>
      <div style="display:flex;align-items:center;gap:8px;">
        <button class="btn btn-soft btn-sm" onclick="syncAllData()">↻ Sinkron</button>
        <button class="btn btn-danger-soft btn-sm" onclick="handleLogout()">Keluar</button>
      </div>
    </header>

    <div class="app-shell">
      <!-- Desktop Sidebar -->
      <aside class="sidebar">
        <div class="sidebar-brand">
          <img src="images/fourbook_emblem_logo.svg" alt="Logo SDN 4" />
          <div>
            <h2>SDN 4 Pintar</h2>
            <span>sdn4putrajawa.my.id • v<?= $appVer ?></span>
          </div>
        </div>

        <nav class="nav-list">
          <button class="nav-item active" data-tab="beranda" onclick="setActiveTab('beranda')">🏫 Beranda Sekolah</button>
          <button class="nav-item" data-tab="belajar" onclick="setActiveTab('belajar')">📚 Belajar &amp; Materi</button>
          <button class="nav-item" data-tab="tugas" onclick="setActiveTab('tugas')">
            📝 Tugas &amp; Kuis
            <span id="sidebar-quiz-badge" class="nav-badge hidden">0</span>
          </button>
          <button class="nav-item" data-tab="absensi" onclick="setActiveTab('absensi')">✅ Absensi &amp; Penghubung</button>
          <button class="nav-item" data-tab="profil" onclick="setActiveTab('profil')">🏅 Profil &amp; Prestasi</button>
        </nav>

        <div class="sidebar-user">
          <div id="sidebar-avatar" class="avatar-circle"></div>
          <div style="min-width:0;flex:1;">
            <div id="sidebar-username" style="font-size:13px;font-weight:800;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"></div>
            <div id="sidebar-role" style="font-size:11px;color:#64748B;"></div>
          </div>
          <button class="btn btn-danger-soft btn-sm" title="Keluar" onclick="handleLogout()">Keluar</button>
        </div>
      </aside>

      <!-- Main Workspace -->
      <main id="main-content" class="main-area"></main>
    </div>

    <!-- Mobile Bottom Navigation -->
    <nav class="mobile-bottom-nav">
      <button class="mnav-btn active" data-tab="beranda" onclick="setActiveTab('beranda')">🏫<span>Beranda</span></button>
      <button class="mnav-btn" data-tab="belajar" onclick="setActiveTab('belajar')">📚<span>Belajar</span></button>
      <button class="mnav-btn" data-tab="tugas" onclick="setActiveTab('tugas')">📝<span>Tugas</span></button>
      <button class="mnav-btn" data-tab="absensi" onclick="setActiveTab('absensi')">✅<span>Absensi</span></button>
      <button class="mnav-btn" data-tab="profil" onclick="setActiveTab('profil')">🏅<span>Profil</span></button>
    </nav>
  </div>

  <!-- REUSABLE MODAL HOST -->
  <div id="modal-root" class="modal-backdrop hidden" onclick="closeModalOnBackdrop(event)">
    <div id="modal-box" class="modal-box"></div>
  </div>

  <script src="js/app.js?v=<?= urlencode($appVer) ?>"></script>
</body>
</html>
