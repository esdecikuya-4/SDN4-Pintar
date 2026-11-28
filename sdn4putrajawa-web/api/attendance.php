<?php
require_once __DIR__ . '/common.php';

$action = $_GET['action'] ?? $_POST['action'] ?? 'list';
$records = get_json_data('attendance.json');
$users = get_json_data('users.json');
$currentUser = get_current_user_session();

if ($action === 'list') {
    $date = trim($_GET['date'] ?? date('Y-m-d'));
    $dayRecords = array_values(array_filter($records, function ($r) use ($date) {
        return ($r['date'] ?? '') === $date;
    }));
    json_response(true, ['date' => $date, 'records' => $dayRecords]);
}

if ($action === 'save') {
    if (!$currentUser) {
        json_response(false, [], 'Harus login terlebih dahulu');
    }
    $date = trim($_POST['date'] ?? date('Y-m-d'));
    $studentId = (int)($_POST['studentId'] ?? 0);
    $studentName = trim($_POST['studentName'] ?? '');
    $studentNumber = trim($_POST['studentNumber'] ?? '');
    $status = strtoupper(trim($_POST['status'] ?? 'HADIR'));
    $note = trim($_POST['note'] ?? '');

    if (!in_array($status, ['HADIR', 'IZIN', 'SAKIT', 'ALPA'], true)) {
        $status = 'HADIR';
    }

    $found = false;
    foreach ($records as &$r) {
        if (($r['date'] ?? '') === $date && (int)$r['studentId'] === $studentId) {
            $r['status'] = $status;
            $r['note'] = $note;
            $r['recordedBy'] = $currentUser['fullName'];
            $r['recordedAt'] = now_ms();
            $found = true;
            break;
        }
    }
    if (!$found) {
        $records[] = [
            'id' => empty($records) ? 1 : max(array_column($records, 'id')) + 1,
            'date' => $date,
            'studentId' => $studentId,
            'studentName' => $studentName,
            'studentNumber' => $studentNumber,
            'status' => $status,
            'note' => $note,
            'recordedBy' => $currentUser['fullName'],
            'recordedAt' => now_ms()
        ];
    }

    save_json_data('attendance.json', $records);
    json_response(true, [], 'Absensi disimpan');
}

if ($action === 'mark_all_present') {
    if (!$currentUser) {
        json_response(false, [], 'Harus login terlebih dahulu');
    }
    $date = trim($_POST['date'] ?? date('Y-m-d'));
    $students = array_filter($users, function ($u) {
        return ($u['role'] ?? '') !== 'WALI_KELAS';
    });

    foreach ($students as $s) {
        $sid = (int)$s['id'];
        $found = false;
        foreach ($records as &$r) {
            if (($r['date'] ?? '') === $date && (int)$r['studentId'] === $sid) {
                $r['status'] = 'HADIR';
                $r['recordedBy'] = $currentUser['fullName'];
                $r['recordedAt'] = now_ms();
                $found = true;
                break;
            }
        }
        if (!$found) {
            $records[] = [
                'id' => empty($records) ? 1 : max(array_column($records, 'id')) + 1,
                'date' => $date,
                'studentId' => $sid,
                'studentName' => $s['fullName'],
                'studentNumber' => $s['studentNumber'] ?? 'Siswa',
                'status' => 'HADIR',
                'note' => '',
                'recordedBy' => $currentUser['fullName'],
                'recordedAt' => now_ms()
            ];
        }
    }

    save_json_data('attendance.json', $records);
    json_response(true, [], 'Semua siswa ditandai HADIR');
}

json_response(false, [], 'Aksi tidak dikenal');
