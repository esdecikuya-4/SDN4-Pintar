<?php
require_once __DIR__ . '/common.php';

$action = $_GET['action'] ?? $_POST['action'] ?? 'list';
$habits = get_json_data('habits.json');
$currentUser = get_current_user_session();

if ($action === 'list') {
    usort($habits, function ($a, $b) {
        return (int)($b['updatedAt'] ?? 0) - (int)($a['updatedAt'] ?? 0);
    });
    json_response(true, ['habits' => $habits]);
}

if ($action === 'save') {
    $studentId = (int)($_POST['studentId'] ?? ($currentUser['id'] ?? 0));
    $studentName = trim($_POST['studentName'] ?? ($currentUser['fullName'] ?? 'Siswa SDN 4'));
    $gradeLevel = trim($_POST['gradeLevel'] ?? ($currentUser['studentNumber'] ?? 'Kelas 4'));
    $date = trim($_POST['date'] ?? date('Y-m-d'));
    $readBook15Min = filter_var($_POST['readBook15Min'] ?? false, FILTER_VALIDATE_BOOLEAN);
    $prayersOrWorship = filter_var($_POST['prayersOrWorship'] ?? false, FILTER_VALIDATE_BOOLEAN);
    $homeworkDone = filter_var($_POST['homeworkDone'] ?? false, FILTER_VALIDATE_BOOLEAN);
    $helpedParents = filter_var($_POST['helpedParents'] ?? false, FILTER_VALIDATE_BOOLEAN);
    $note = trim($_POST['parentOrTeacherNote'] ?? '');

    if ($studentId <= 0) {
        json_response(false, [], 'Data siswa tidak valid');
    }

    $found = false;
    foreach ($habits as &$h) {
        if ((int)$h['studentId'] === $studentId && ($h['date'] ?? '') === $date) {
            $h['readBook15Min'] = $readBook15Min;
            $h['prayersOrWorship'] = $prayersOrWorship;
            $h['homeworkDone'] = $homeworkDone;
            $h['helpedParents'] = $helpedParents;
            $h['parentOrTeacherNote'] = $note;
            $h['updatedAt'] = now_ms();
            $found = true;
            $saved = $h;
            break;
        }
    }

    if (!$found) {
        $saved = [
            'id' => empty($habits) ? 1 : max(array_column($habits, 'id')) + 1,
            'studentId' => $studentId,
            'studentName' => $studentName,
            'gradeLevel' => $gradeLevel,
            'date' => $date,
            'readBook15Min' => $readBook15Min,
            'prayersOrWorship' => $prayersOrWorship,
            'homeworkDone' => $homeworkDone,
            'helpedParents' => $helpedParents,
            'parentOrTeacherNote' => $note,
            'updatedAt' => now_ms()
        ];
        array_unshift($habits, $saved);
    }

    save_json_data('habits.json', $habits);
    json_response(true, ['habit' => $saved], 'Buku Penghubung berhasil disimpan');
}

json_response(false, [], 'Aksi tidak dikenal');
