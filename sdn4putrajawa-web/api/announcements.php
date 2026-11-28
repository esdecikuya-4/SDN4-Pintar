<?php
require_once __DIR__ . '/common.php';

$action = $_GET['action'] ?? $_POST['action'] ?? 'list';
$announcements = get_json_data('announcements.json');
$currentUser = get_current_user_session();

if ($action === 'list') {
    usort($announcements, function ($a, $b) {
        $pinCmp = (int)($b['isPinned'] ?? false) - (int)($a['isPinned'] ?? false);
        if ($pinCmp !== 0) return $pinCmp;
        return (int)($b['createdAt'] ?? 0) - (int)($a['createdAt'] ?? 0);
    });
    json_response(true, ['announcements' => $announcements]);
}

if ($action === 'create') {
    $title = trim($_POST['title'] ?? '');
    $content = trim($_POST['content'] ?? '');
    $category = trim($_POST['category'] ?? 'UMUM');
    $targetGrade = trim($_POST['targetGrade'] ?? 'Semua Kelas');
    $authorName = trim($_POST['authorName'] ?? ($currentUser['fullName'] ?? 'Teten Kurniawan, S.Pd.'));
    $isPinned = filter_var($_POST['isPinned'] ?? false, FILTER_VALIDATE_BOOLEAN);

    if ($title === '' || $content === '') {
        json_response(false, [], 'Judul dan isi pengumuman wajib diisi');
    }

    $newId = empty($announcements) ? 1 : max(array_column($announcements, 'id')) + 1;
    $item = [
        'id' => (int)$newId,
        'title' => $title,
        'content' => $content,
        'category' => $category ?: 'UMUM',
        'targetGrade' => $targetGrade ?: 'Semua Kelas',
        'authorName' => $authorName,
        'authorRole' => 'Wali Kelas / Guru',
        'isPinned' => $isPinned,
        'createdAt' => now_ms()
    ];

    array_unshift($announcements, $item);
    save_json_data('announcements.json', $announcements);
    json_response(true, ['announcement' => $item], 'Pengumuman diterbitkan');
}

if ($action === 'delete') {
    if (!$currentUser || ($currentUser['role'] ?? '') !== 'WALI_KELAS') {
        json_response(false, [], 'Hanya guru yang dapat menghapus pengumuman');
    }
    $id = (int)($_POST['id'] ?? $_GET['id'] ?? 0);
    $title = trim($_POST['title'] ?? $_GET['title'] ?? '');
    $filtered = array_values(array_filter($announcements, function ($item) use ($id, $title) {
        if ($id > 0 && (int)($item['id'] ?? 0) === $id) {
            return false;
        }
        if ($title !== '' && strcasecmp(trim($item['title'] ?? ''), $title) === 0) {
            return false;
        }
        return true;
    }));
    save_json_data('announcements.json', $filtered);
    json_response(true, [], 'Pengumuman dihapus');
}

json_response(false, [], 'Aksi tidak dikenal');
