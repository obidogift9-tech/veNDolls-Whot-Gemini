<?php
declare(strict_types=1);

// Prevent PHP warnings or HTML output from corrupting JSON responses
error_reporting(0);
ini_set('display_errors', '0');
ob_start();

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store, no-cache, must-revalidate');

// Keep your Paystack Secret Key ONLY here on your hosting server (never inside the Android app).
// If $PAYMENT_KEY is already defined above on your hosting file, it will be preserved.
if (!isset($PAYMENT_KEY) || trim((string)$PAYMENT_KEY) === '') {
    $PAYMENT_KEY = getenv('PAYMENT_KEY') ?: 'YOUR_PAYSTACK_SECRET_KEY_HERE';
}

function respondJson(array $payload, int $statusCode = 200): void {
    if (ob_get_length() !== false && ob_get_length() > 0) {
        ob_clean();
    }
    http_response_code($statusCode);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function callPaystack(string $method, string $url, string $paymentKey, ?array $body = null): array {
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
        return ['ok' => false, 'httpCode' => $httpCode, 'data' => null];
    }

    $decoded = json_decode((string)$raw, true);
    if (!is_array($decoded)) {
        return ['ok' => false, 'httpCode' => $httpCode, 'data' => null];
    }

    return ['ok' => true, 'httpCode' => $httpCode, 'data' => $decoded];
}

$rawInput = file_get_contents('php://input') ?: '';
$jsonBody = json_decode($rawInput, true);
if (!is_array($jsonBody)) {
    $jsonBody = [];
}

$action = (string)($_GET['action'] ?? $_POST['action'] ?? ($jsonBody['action'] ?? ''));

$isConfigured =
    trim((string)$PAYMENT_KEY) !== '' &&
    strpos((string)$PAYMENT_KEY, 'YOUR_') === false;

if (!$isConfigured) {
    respondJson([
        'ok' => false,
        'verified' => false,
        'accepted' => false,
        'amountCredited' => 0,
        'status' => 'not_connected',
        'message' => 'Payment provider not connected yet.',
    ], 200);
}

if ($action === 'create_payment') {
    $amount   = (int)($jsonBody['amount'] ?? $_POST['amount'] ?? 0);
    $method   = (string)($jsonBody['method'] ?? $_POST['method'] ?? 'opay_business');
    $playerId = preg_replace('/[^a-zA-Z0-9_-]/', '', (string)($jsonBody['playerId'] ?? $_POST['playerId'] ?? 'player'));
    if ($playerId === '') {
        $playerId = 'player';
    }

    if ($amount <= 0) {
        respondJson([
            'ok' => false,
            'status' => 'invalid_amount',
            'message' => 'Select a valid deposit amount.',
        ], 400);
    }

    $email = (string)($jsonBody['email'] ?? $_POST['email'] ?? ($playerId . '@vendollswhot.app'));
    $amountKobo = $amount * 100;
    $reference = 'WHOT' . time();

    $res = callPaystack(
        'POST',
        'https://api.paystack.co/transaction/initialize',
        (string)$PAYMENT_KEY,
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
    $authUrl = $ps['data']['authorization_url'] ?? '';
    $psRef   = $ps['data']['reference'] ?? $reference;

    if ($res['ok'] && !empty($ps['status']) && $authUrl !== '') {
        respondJson([
            'ok' => true,
            'reference' => (string)$psRef,
            'paymentUrl' => (string)$authUrl,
            'status' => 'pending',
        ]);
    }

    respondJson([
        'ok' => false,
        'reference' => '',
        'paymentUrl' => null,
        'status' => 'failed',
        'message' => 'Unable to start payment right now. Try again.',
    ], 502);
}

if ($action === 'confirm-deposit' || $action === 'verify_payment') {
    $reference = trim((string)($_GET['reference'] ?? $_POST['reference'] ?? ($jsonBody['reference'] ?? '')));
    if ($reference === '') {
        respondJson([
            'ok' => false,
            'reference' => '',
            'verified' => false,
            'amountCredited' => 0,
            'status' => 'invalid_reference',
            'message' => 'Missing payment reference.',
        ], 400);
    }

    $verifyUrl = 'https://api.paystack.co/transaction/verify/' . rawurlencode($reference);
    $res = callPaystack('GET', $verifyUrl, (string)$PAYMENT_KEY);
    $ps = $res['data'];

    $txData = is_array($ps['data'] ?? null) ? $ps['data'] : [];
    $txStatus = strtolower((string)($txData['status'] ?? 'pending'));
    $amountKobo = (int)($txData['amount'] ?? 0);
    $amountNaira = (int)floor($amountKobo / 100);

    if ($res['ok'] && !empty($ps['status']) && $txStatus === 'success' && $amountNaira > 0) {
        respondJson([
            'ok' => true,
            'reference' => (string)($txData['reference'] ?? $reference),
            'verified' => true,
            'amountCredited' => $amountNaira,
            'status' => 'success',
        ]);
    }

    respondJson([
        'ok' => false,
        'reference' => $reference,
        'verified' => false,
        'amountCredited' => 0,
        'status' => $txStatus !== '' ? $txStatus : 'pending',
        'message' => 'Payment not confirmed yet.',
    ]);
}

if ($action === 'withdraw') {
    $amount        = (int)($jsonBody['amount'] ?? 0);
    $bankName      = trim((string)($jsonBody['bankName'] ?? ''));
    $accountNumber = trim((string)($jsonBody['accountNumber'] ?? ''));
    $accountName   = trim((string)($jsonBody['accountName'] ?? ''));

    if ($amount <= 0 || $bankName === '' || strlen($accountNumber) !== 10 || $accountName === '') {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'debitedAmount' => 0,
            'status' => 'invalid_details',
            'message' => 'Enter valid bank details and amount.',
        ], 400);
    }

    respondJson([
        'ok' => false,
        'reference' => 'WD' . time(),
        'accepted' => false,
        'debitedAmount' => 0,
        'status' => 'not_connected',
        'message' => 'Payment provider not connected yet.',
    ]);
}

respondJson([
    'ok' => false,
    'status' => 'unknown_action',
    'message' => 'Unsupported action.',
], 400);
