<?php
require_once __DIR__ . '/common.php';

$action = $_GET['action'] ?? $_POST['action'] ?? '';
$users = get_json_data('users.json');

if ($action === 'get_current') {
    $user = get_current_user_session();
    if ($user) {
        foreach ($users as $u) {
            if ((int)$u['id'] === (int)$user['id']) {
                $user = $u;
                $_SESSION['user'] = $u;
                break;
            }
        }
        json_response(true, ['user' => $user, 'all_users' => $users]);
    } else {
        json_response(true, ['user' => null, 'all_users' => $users], 'Belum masuk');
    }
}

if ($action === 'login') {
    $username = trim($_POST['username'] ?? '');
    $password = trim($_POST['password'] ?? '');
    foreach ($users as $u) {
        if (strtolower($u['username']) === strtolower($username) && $u['password'] === $password) {
            $_SESSION['user'] = $u;
            json_response(true, ['user' => $u], 'Selamat datang, ' . $u['fullName']);
        }
    }
    json_response(false, [], 'Username atau kata sandi salah');
}

if ($action === 'switch_user') {
    $targetId = (int)($_POST['userId'] ?? 0);
    foreach ($users as $u) {
        if ((int)$u['id'] === $targetId) {
            $_SESSION['user'] = $u;
            json_response(true, ['user' => $u], 'Beralih ke akun ' . $u['fullName']);
        }
    }
    json_response(false, [], 'Akun tidak ditemukan');
}

if ($action === 'logout') {
    $_SESSION = [];
    if (ini_get('session.use_cookies')) {
        $params = session_get_cookie_params();
        setcookie(session_name(), '', time() - 42000, $params['path'], $params['domain'], $params['secure'], $params['httponly']);
    }
    session_destroy();
    json_response(true, ['user' => null], 'Berhasil keluar');
}

if ($action === 'register') {
    $fullName = trim($_POST['fullName'] ?? '');
    $username = trim($_POST['username'] ?? '');
    $password = trim($_POST['password'] ?? '');
    $studentNumber = trim($_POST['studentNumber'] ?? 'Kelas 4');
    $role = $_POST['role'] ?? 'MURID';
    $avatarColor = $_POST['avatarColor'] ?? '0xFF0B63CE';
    $avatarIcon = $_POST['avatarIcon'] ?? 'messi_kid';
    $bio = trim($_POST['bio'] ?? '');

    if ($fullName === '' || $username === '' || $password === '') {
        json_response(false, [], 'Nama lengkap, username, dan kata sandi wajib diisi');
    }

    foreach ($users as $u) {
        if (strtolower($u['username']) === strtolower($username)) {
            json_response(false, [], 'Username sudah digunakan, pilih username lain');
        }
    }

    $newId = empty($users) ? 1 : max(array_column($users, 'id')) + 1;
    $newUser = [
        'id' => (int)$newId,
        'username' => strtolower($username),
        'password' => $password,
        'fullName' => $fullName,
        'role' => $role === 'WALI_KELAS' ? 'WALI_KELAS' : 'MURID',
        'studentNumber' => $role === 'WALI_KELAS' ? 'Guru' : ($studentNumber ?: 'Kelas 4'),
        'avatarColor' => $avatarColor ?: '0xFF0B63CE',
        'avatarIcon' => $avatarIcon ?: 'messi_kid',
        'bio' => $bio ?: 'Semangat belajar di SDN 4 Putrajawa!',
        'customPhotoUri' => ''
    ];

    $users[] = $newUser;
    save_json_data('users.json', $users);
    $_SESSION['user'] = $newUser;

    json_response(true, ['user' => $newUser], 'Pendaftaran akun SDN 4 Pintar berhasil!');
}

if ($action === 'update_profile') {
    $currentUser = get_current_user_session();
    if (!$currentUser) {
        json_response(false, [], 'Silakan login terlebih dahulu');
    }

    $fullName = trim($_POST['fullName'] ?? $currentUser['fullName']);
    $studentNumber = trim($_POST['studentNumber'] ?? $currentUser['studentNumber']);
    $bio = trim($_POST['bio'] ?? $currentUser['bio']);
    $avatarColor = $_POST['avatarColor'] ?? $currentUser['avatarColor'];
    $avatarIcon = $_POST['avatarIcon'] ?? $currentUser['avatarIcon'];
    $customPhotoUri = $_POST['customPhotoUri'] ?? ($currentUser['customPhotoUri'] ?? '');

    if (isset($_FILES['photoFile']) && $_FILES['photoFile']['error'] === UPLOAD_ERR_OK) {
        $uploadsDir = __DIR__ . '/../uploads';
        if (!file_exists($uploadsDir)) {
            mkdir($uploadsDir, 0755, true);
        }
        $ext = strtolower(pathinfo($_FILES['photoFile']['name'], PATHINFO_EXTENSION));
        if (!in_array($ext, ['jpg', 'jpeg', 'png', 'webp'], true)) {
            $ext = 'jpg';
        }
        $fileName = 'avatar_' . $currentUser['id'] . '_' . time() . '.' . $ext;
        if (move_uploaded_file($_FILES['photoFile']['tmp_name'], $uploadsDir . '/' . $fileName)) {
            $customPhotoUri = 'uploads/' . $fileName;
        }
    } elseif (isset($_POST['removePhoto']) && $_POST['removePhoto'] === '1') {
        $customPhotoUri = '';
    }

    foreach ($users as &$u) {
        if ((int)$u['id'] === (int)$currentUser['id']) {
            $u['fullName'] = $fullName;
            $u['studentNumber'] = $studentNumber;
            $u['bio'] = $bio;
            $u['avatarColor'] = $avatarColor;
            $u['avatarIcon'] = $avatarIcon;
            $u['customPhotoUri'] = $customPhotoUri;
            $_SESSION['user'] = $u;
            $currentUser = $u;
            break;
        }
    }
    save_json_data('users.json', $users);
    json_response(true, ['user' => $currentUser], 'Profil berhasil diperbarui');
}

json_response(false, [], 'Aksi auth tidak dikenal');
