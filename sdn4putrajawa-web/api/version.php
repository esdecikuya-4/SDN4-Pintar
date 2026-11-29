<?php
require_once __DIR__ . '/common.php';

$versionData = get_json_data('app_version.json');
if (empty($versionData)) {
    $versionData = [
        'versionCode' => 7,
        'versionName' => '1.0',
        'apkUrl' => 'https://github.com/esdecikuya-4/SDN4-Pintar/releases/latest/download/sdn4pintar.apk',
        'apkSizeMb' => '25 MB',
        'releaseNotes' => 'SDN 4 Pintar v1.0 - Portal Sekolah & Pembelajaran Resmi SDN 4 Putrajawa.',
        'releaseDate' => '2026-11-27',
        'forceUpdate' => false
    ];
}

json_response(true, $versionData);
