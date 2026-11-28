<?php
require_once __DIR__ . '/common.php';

$action = $_GET['action'] ?? $_POST['action'] ?? 'get_quizzes';
$quizzes = get_json_data('quizzes.json');
$submissions = get_json_data('quiz_submissions.json');
$currentUser = get_current_user_session();

if ($action === 'get_quizzes') {
    $myId = $currentUser ? (int)$currentUser['id'] : 0;
    $list = [];
    foreach ($quizzes as $q) {
        $mySub = null;
        foreach ($submissions as $s) {
            if ((int)$s['quizId'] === (int)$q['id'] && (int)$s['studentId'] === $myId) {
                $mySub = $s;
                break;
            }
        }
        $subCount = count(array_filter($submissions, function ($s) use ($q) {
            return (int)$s['quizId'] === (int)$q['id'];
        }));
        $item = $q;
        $item['mySubmission'] = $mySub;
        $item['totalSubmissions'] = $subCount;
        $list[] = $item;
    }
    json_response(true, ['quizzes' => $list]);
}

if ($action === 'get_submissions') {
    if (!$currentUser || ($currentUser['role'] ?? '') !== 'WALI_KELAS') {
        json_response(false, [], 'Akses khusus Guru');
    }
    $quizId = (int)($_GET['quizId'] ?? 0);
    $subs = array_values(array_filter($submissions, function ($s) use ($quizId) {
        return $quizId === 0 || (int)$s['quizId'] === $quizId;
    }));
    json_response(true, ['submissions' => $subs]);
}

if ($action === 'create_quiz') {
    if (!$currentUser || ($currentUser['role'] ?? '') !== 'WALI_KELAS') {
        json_response(false, [], 'Hanya guru yang dapat membuat kuis');
    }
    $title = trim($_POST['title'] ?? '');
    $subject = trim($_POST['subject'] ?? 'IPAS');
    $description = trim($_POST['description'] ?? '');
    $timeLimit = max(3, (int)($_POST['timeLimitMinutes'] ?? 15));
    $dueDate = trim($_POST['dueDate'] ?? 'Minggu Ini');
    $rawQuestions = $_POST['questions'] ?? '[]';
    $questions = is_array($rawQuestions) ? $rawQuestions : (json_decode($rawQuestions, true) ?: []);

    if ($title === '' || empty($questions)) {
        json_response(false, [], 'Judul dan soal kuis wajib diisi');
    }

    $newId = empty($quizzes) ? 1 : max(array_column($quizzes, 'id')) + 1;
    $newQuiz = [
        'id' => (int)$newId,
        'title' => $title,
        'subject' => $subject,
        'description' => $description,
        'timeLimitMinutes' => $timeLimit,
        'dueDate' => $dueDate,
        'createdByName' => $currentUser['fullName'],
        'createdAt' => now_ms(),
        'questions' => $questions
    ];
    array_unshift($quizzes, $newQuiz);
    save_json_data('quizzes.json', $quizzes);
    json_response(true, ['quiz' => $newQuiz], 'Kuis berhasil dibuat');
}

if ($action === 'submit_quiz') {
    if (!$currentUser) {
        json_response(false, [], 'Silakan masuk terlebih dahulu');
    }
    $quizId = (int)($_POST['quizId'] ?? 0);
    $rawAnswers = $_POST['answers'] ?? '[]';
    $answers = is_array($rawAnswers) ? $rawAnswers : (json_decode($rawAnswers, true) ?: []);

    $targetQuiz = null;
    foreach ($quizzes as $q) {
        if ((int)$q['id'] === $quizId) {
            $targetQuiz = $q;
            break;
        }
    }
    if (!$targetQuiz) {
        json_response(false, [], 'Kuis tidak ditemukan');
    }

    $correct = 0;
    $total = count($targetQuiz['questions']);
    foreach ($targetQuiz['questions'] as $idx => $quest) {
        $userAns = isset($answers[$idx]) ? (int)$answers[$idx] : -1;
        if ($userAns === (int)$quest['correctIndex']) {
            $correct++;
        }
    }
    $score = $total > 0 ? (int)round(($correct / $total) * 100) : 0;

    $subId = empty($submissions) ? 1 : max(array_column($submissions, 'id')) + 1;
    $submission = [
        'id' => (int)$subId,
        'quizId' => $quizId,
        'studentId' => (int)$currentUser['id'],
        'studentName' => $currentUser['fullName'],
        'studentNumber' => $currentUser['studentNumber'] ?? '',
        'score' => $score,
        'totalQuestions' => $total,
        'correctAnswers' => $correct,
        'submittedAt' => now_ms()
    ];

    $submissions[] = $submission;
    save_json_data('quiz_submissions.json', $submissions);
    json_response(true, ['submission' => $submission], 'Kuis selesai! Nilai kamu: ' . $score);
}

if ($action === 'delete_quiz') {
    if (!$currentUser || ($currentUser['role'] ?? '') !== 'WALI_KELAS') {
        json_response(false, [], 'Akses khusus Guru');
    }
    $quizId = (int)($_POST['quizId'] ?? 0);
    $quizzes = array_values(array_filter($quizzes, function ($q) use ($quizId) {
        return (int)$q['id'] !== $quizId;
    }));
    save_json_data('quizzes.json', $quizzes);
    json_response(true, [], 'Kuis dihapus');
}

json_response(false, [], 'Aksi tidak dikenal');
