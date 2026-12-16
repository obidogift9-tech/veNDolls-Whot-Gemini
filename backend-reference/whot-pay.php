<?php
declare(strict_types=1);

// Keep output strictly JSON: suppress PHP notices, warnings, and HTML error pages.
error_reporting(0);
ini_set('display_errors', '0');
ob_start();

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store, no-cache, must-revalidate');

// Secret key MUST stay ONLY in whot-key.php in the same folder on your hosting server.
$PAYMENT_KEY = '';
if (is_file(__DIR__ . '/whot-key.php')) {
    @include __DIR__ . '/whot-key.php';
}
if (trim((string)$PAYMENT_KEY) === '' && defined('PAYMENT_KEY')) {
    $PAYMENT_KEY = (string)constant('PAYMENT_KEY');
}
if (trim((string)$PAYMENT_KEY) === '' && getenv('PAYMENT_KEY')) {
    $PAYMENT_KEY = (string)getenv('PAYMENT_KEY');
}

function respondJson(array $payload, int $statusCode = 200): void {
    while (ob_get_level() > 0) {
        ob_end_clean();
    }
    http_response_code($statusCode);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function readInputData(): array {
    $rawInput = file_get_contents('php://input');
    $jsonBody = is_string($rawInput) && $rawInput !== '' ? json_decode($rawInput, true) : null;
    return is_array($jsonBody) ? $jsonBody : [];
}

function getParam(array $jsonBody, string $key, string $default = ''): string {
    if (isset($_GET[$key]) && is_scalar($_GET[$key])) {
        return trim((string)$_GET[$key]);
    }
    if (isset($_POST[$key]) && is_scalar($_POST[$key])) {
        return trim((string)$_POST[$key]);
    }
    if (isset($jsonBody[$key]) && is_scalar($jsonBody[$key])) {
        return trim((string)$jsonBody[$key]);
    }
    return $default;
}

function sanitizePlayerId(string $raw): string {
    $clean = preg_replace('/[^a-zA-Z0-9_-]/', '', $raw);
    return ($clean !== null && $clean !== '') ? substr($clean, 0, 64) : 'player';
}

function storeFilePath(): string {
    $localDir = __DIR__;
    if (is_writable($localDir)) {
        return $localDir . '/.whot_wallet_store.json';
    }
    return rtrim(sys_get_temp_dir(), '/\\') . '/whot_wallet_store.json';
}

function loadWalletStore(): array {
    $path = storeFilePath();
    if (!is_file($path)) {
        return ['balances' => [], 'verifiedRefs' => [], 'pendingRefs' => []];
    }
    $raw = @file_get_contents($path);
    $decoded = is_string($raw) ? json_decode($raw, true) : null;
    if (!is_array($decoded)) {
        return ['balances' => [], 'verifiedRefs' => [], 'pendingRefs' => []];
    }
    $decoded['balances'] = is_array($decoded['balances'] ?? null) ? $decoded['balances'] : [];
    $decoded['verifiedRefs'] = is_array($decoded['verifiedRefs'] ?? null) ? $decoded['verifiedRefs'] : [];
    $decoded['pendingRefs'] = is_array($decoded['pendingRefs'] ?? null) ? $decoded['pendingRefs'] : [];
    return $decoded;
}

function saveWalletStore(array $store): void {
    $path = storeFilePath();
    @file_put_contents($path, json_encode($store, JSON_UNESCAPED_SLASHES), LOCK_EX);
}

function callPaystack(string $method, string $url, string $paymentKey, ?array $body = null): array {
    if (!function_exists('curl_init')) {
        return ['ok' => false, 'httpCode' => 0, 'data' => null, 'error' => 'curl_missing'];
    }

    $ch = curl_init($url);
    $headers = [
        'Authorization: Bearer ' . $paymentKey,
        'Content-Type: application/json',
        'Accept: application/json',
    ];
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
    curl_setopt($ch, CURLOPT_TIMEOUT, 25);
    curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, true);

    if (strtoupper($method) === 'POST') {
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($body ?? []));
    }

    $raw = curl_exec($ch);
    $httpCode = (int)curl_getinfo($ch, CURLINFO_HTTP_CODE);
    $curlErr = curl_error($ch);
    curl_close($ch);

    if ($raw === false || $curlErr !== '') {
        return ['ok' => false, 'httpCode' => $httpCode, 'data' => null, 'error' => $curlErr];
    }

    $decoded = json_decode((string)$raw, true);
    if (!is_array($decoded)) {
        return ['ok' => false, 'httpCode' => $httpCode, 'data' => null, 'error' => 'invalid_json'];
    }

    return ['ok' => true, 'httpCode' => $httpCode, 'data' => $decoded, 'error' => ''];
}

$jsonBody = readInputData();
$action = strtolower(getParam($jsonBody, 'action'));
$playerId = sanitizePlayerId(getParam($jsonBody, 'playerId', 'player'));

$trimmedKey = trim((string)$PAYMENT_KEY);
$isConfigured = $trimmedKey !== '' && stripos($trimmedKey, 'YOUR_') === false;

// 1. action=get-balance
if ($action === 'get-balance' || $action === '') {
    $store = loadWalletStore();
    $balance = (int)($store['balances'][$playerId] ?? 0);
    respondJson([
        'ok' => true,
        'playerId' => $playerId,
        'balance' => $balance,
        'currency' => 'NGN',
        'keyConnected' => $isConfigured,
    ]);
}

if (!$isConfigured) {
    respondJson([
        'ok' => false,
        'verified' => false,
        'amountCredited' => 0,
        'status' => 'key_missing',
        'message' => 'Server key missing in whot-key.php.',
    ], 500);
}

// 2. action=initialize
if ($action === 'initialize' || $action === 'start-deposit' || $action === 'create_payment') {
    $amount = (int)getParam($jsonBody, 'amount', '0');
    $method = getParam($jsonBody, 'method', 'opay_business');
    if ($amount <= 0) {
        respondJson([
            'ok' => false,
            'reference' => '',
            'authorization_url' => null,
            'paymentUrl' => null,
            'status' => 'invalid_amount',
            'message' => 'Select a valid deposit amount.',
        ], 400);
    }

    $email = getParam($jsonBody, 'email', $playerId . '@vendollswhot.app');
    if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        $email = $playerId . '@vendollswhot.app';
    }

    $amountKobo = $amount * 100;
    $reference = 'WHOT' . time() . '_' . substr(md5($playerId . microtime(true)), 0, 6);

    $res = callPaystack(
        'POST',
        'https://api.paystack.co/transaction/initialize',
        $trimmedKey,
        [
            'email' => $email,
            'amount' => $amountKobo,
            'reference' => $reference,
            'metadata' => [
                'playerId' => $playerId,
                'method' => $method,
            ],
        ]
    );

    $ps = $res['data'];
    $authUrl = is_array($ps) ? (string)($ps['data']['authorization_url'] ?? '') : '';
    $psRef = is_array($ps) ? (string)($ps['data']['reference'] ?? $reference) : $reference;

    if ($res['ok'] && !empty($ps['status']) && $authUrl !== '') {
        $store = loadWalletStore();
        $store['pendingRefs'][$psRef] = $playerId;
        saveWalletStore($store);

        respondJson([
            'ok' => true,
            'reference' => $psRef,
            'authorization_url' => $authUrl,
            'paymentUrl' => $authUrl,
            'status' => 'pending',
        ]);
    }

    $providerMsg = is_array($ps) && is_string($ps['message'] ?? null) ? trim($ps['message']) : '';
    respondJson([
        'ok' => false,
        'reference' => '',
        'authorization_url' => null,
        'paymentUrl' => null,
        'status' => 'failed',
        'message' => $providerMsg !== '' ? $providerMsg : 'Unable to start payment right now. Try again.',
    ], 502);
}

// 3. action=verify
if ($action === 'verify' || $action === 'confirm-deposit' || $action === 'verify_payment') {
    $reference = getParam($jsonBody, 'reference', '');
    if ($reference === '') {
        respondJson([
            'ok' => false,
            'reference' => '',
            'verified' => false,
            'paid' => false,
            'amountCredited' => 0,
            'status' => 'invalid_reference',
            'message' => 'Missing payment reference.',
        ], 400);
    }

    $verifyUrl = 'https://api.paystack.co/transaction/verify/' . rawurlencode($reference);
    $res = callPaystack('GET', $verifyUrl, $trimmedKey);
    $ps = $res['data'];

    $txData = (is_array($ps) && is_array($ps['data'] ?? null)) ? $ps['data'] : [];
    $txStatus = strtolower((string)($txData['status'] ?? 'pending'));
    $amountKobo = (int)($txData['amount'] ?? 0);
    $amountNaira = (int)floor($amountKobo / 100);
    $verifiedRef = (string)($txData['reference'] ?? $reference);

    if ($res['ok'] && !empty($ps['status']) && $txStatus === 'success' && $amountNaira > 0) {
        $store = loadWalletStore();
        $targetPlayer = sanitizePlayerId((string)($txData['metadata']['playerId'] ?? ($store['pendingRefs'][$verifiedRef] ?? $playerId)));
        $alreadyCredited = !empty($store['verifiedRefs'][$verifiedRef]);
        if (!$alreadyCredited) {
            $store['verifiedRefs'][$verifiedRef] = $amountNaira;
            $store['balances'][$targetPlayer] = (int)($store['balances'][$targetPlayer] ?? 0) + $amountNaira;
            unset($store['pendingRefs'][$verifiedRef]);
            saveWalletStore($store);
        }

        respondJson([
            'ok' => true,
            'reference' => $verifiedRef,
            'verified' => true,
            'paid' => true,
            'amountCredited' => $amountNaira,
            'amount' => $amountNaira,
            'balance' => (int)($store['balances'][$targetPlayer] ?? $amountNaira),
            'status' => 'success',
        ]);
    }

    respondJson([
        'ok' => false,
        'reference' => $reference,
        'verified' => false,
        'paid' => false,
        'amountCredited' => 0,
        'amount' => 0,
        'status' => $txStatus !== '' ? $txStatus : 'pending',
        'message' => 'Payment not confirmed yet.',
    ]);
}

respondJson([
    'ok' => false,
    'status' => 'unknown_action',
    'message' => 'Unsupported action.',
], 400);
