<?php
require_once __DIR__ . '/common.php';

$action = $_GET['action'] ?? $_POST['action'] ?? 'list';
$materials = get_json_data('materials.json');
$currentUser = get_current_user_session();

if ($action === 'list') {
    usort($materials, function ($a, $b) {
        return (int)($b['createdAt'] ?? 0) - (int)($a['createdAt'] ?? 0);
    });
    json_response(true, ['materials' => $materials]);
}

if ($action === 'create') {
    $title = trim($_POST['title'] ?? '');
    $subject = trim($_POST['subject'] ?? 'IPAS');
    $gradeLevel = trim($_POST['gradeLevel'] ?? 'Kelas 4');
    $summary = trim($_POST['summary'] ?? '');
    $contentBody = trim($_POST['contentBody'] ?? '');
    $keyPoints = trim($_POST['keyPoints'] ?? '');
    $mediaUrl = trim($_POST['mediaUrl'] ?? '');
    $teacherName = trim($_POST['teacherName'] ?? ($currentUser['fullName'] ?? 'Teten Kurniawan, S.Pd.'));
    $estimatedMinutes = max(3, min(60, (int)($_POST['estimatedMinutes'] ?? 10)));

    if ($title === '' || $summary === '' || $contentBody === '') {
        json_response(false, [], 'Judul, ringkasan, dan isi materi wajib diisi');
    }

    $newId = empty($materials) ? 1 : max(array_column($materials, 'id')) + 1;
    $item = [
        'id' => (int)$newId,
        'title' => $title,
        'subject' => $subject,
        'gradeLevel' => $gradeLevel,
        'summary' => $summary,
        'contentBody' => $contentBody,
        'keyPoints' => $keyPoints,
        'mediaUrl' => $mediaUrl,
        'teacherName' => $teacherName,
        'estimatedMinutes' => $estimatedMinutes,
        'createdAt' => now_ms()
    ];

    array_unshift($materials, $item);
    save_json_data('materials.json', $materials);
    json_response(true, ['material' => $item], 'Materi berhasil ditambahkan');
}

if ($action === 'delete') {
    if (!$currentUser || ($currentUser['role'] ?? '') !== 'WALI_KELAS') {
        json_response(false, [], 'Hanya guru yang dapat menghapus materi');
    }
    $id = (int)($_POST['id'] ?? $_GET['id'] ?? 0);
    $title = trim($_POST['title'] ?? $_GET['title'] ?? '');
    $filtered = array_values(array_filter($materials, function ($item) use ($id, $title) {
        if ($id > 0 && (int)($item['id'] ?? 0) === $id) {
            return false;
        }
        if ($title !== '' && strcasecmp(trim($item['title'] ?? ''), $title) === 0) {
            return false;
        }
        return true;
    }));
    save_json_data('materials.json', $filtered);
    json_response(true, [], 'Materi dihapus');
}

json_response(false, [], 'Aksi tidak dikenal');
