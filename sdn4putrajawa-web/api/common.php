<?php
// sdn4putrajawa-web/api/common.php
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

$rawInput = file_get_contents('php://input');
if (!empty($rawInput)) {
    $jsonData = json_decode($rawInput, true);
    if (is_array($jsonData)) {
        foreach ($jsonData as $key => $value) {
            if (!isset($_POST[$key])) {
                $_POST[$key] = $value;
            }
        }
    }
}

function get_json_data($filename) {
    $filepath = __DIR__ . '/../data/' . $filename;
    if (!file_exists($filepath)) {
        return [];
    }
    $content = file_get_contents($filepath);
    $data = json_decode($content, true);
    return is_array($data) ? $data : [];
}

function save_json_data($filename, $data) {
    $dataDir = __DIR__ . '/../data';
    if (!file_exists($dataDir)) {
        mkdir($dataDir, 0755, true);
    }
    $filepath = $dataDir . '/' . $filename;
    $json = json_encode($data, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    return file_put_contents($filepath, $json, LOCK_EX);
}

function json_response($status, $data = [], $message = '') {
    $response = [
        'status' => (bool)$status,
        'success' => (bool)$status,
        'message' => $message,
        'data' => $data
    ];
    if (is_array($data)) {
        if (isset($data['user'])) {
            $response['user'] = $data['user'];
        }
        if (isset($data['posts'])) {
            $response['posts'] = $data['posts'];
        }
    }
    echo json_encode($response, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function get_current_user_session() {
    return $_SESSION['user'] ?? null;
}

function now_ms() {
    return (int)round(microtime(true) * 1000);
}
