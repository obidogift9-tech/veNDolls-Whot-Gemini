<?php
declare(strict_types=1);

// Prevent PHP warnings/HTML output from corrupting JSON responses
error_reporting(0);
ini_set('display_errors', '0');
ob_start();

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store, no-cache, must-revalidate');

function respondJson(array $payload, int $statusCode = 200): void {
    if (ob_get_length() !== false && ob_get_length() > 0) {
        ob_clean();
    }
    http_response_code($statusCode);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

// Keep all secrets ONLY on hosting side (never put real keys inside the Android app)
$opayMerchantId   = getenv('OPAY_MERCHANT_ID') ?: 'YOUR_OPAY_MERCHANT_ID_HERE';
$opayPublicKey    = getenv('OPAY_PUBLIC_KEY') ?: 'YOUR_OPAY_BUSINESS_KEY_HERE';
$opayPrivatePem   = getenv('OPAY_PRIVATE_KEY_PEM') ?: 'YOUR_OPAY_PRIVATE_KEY_CERT_HERE';

$rawInput = file_get_contents('php://input') ?: '';
$jsonBody = json_decode($rawInput, true);
if (!is_array($jsonBody)) {
    $jsonBody = [];
}

$action = $_GET['action'] ?? $_POST['action'] ?? ($jsonBody['action'] ?? '');

$isProviderConfigured =
    strpos($opayMerchantId, 'YOUR_') === false &&
    strpos($opayPublicKey, 'YOUR_') === false &&
    strpos($opayPrivatePem, 'YOUR_') === false;

if (!$isProviderConfigured) {
    respondJson([
        'reference' => '',
        'verified' => false,
        'accepted' => false,
        'amountCredited' => 0,
        'status' => 'not_connected',
        'message' => 'Payment provider not connected yet.',
    ], 200);
}

$packageMap = [
    'opay_business' => 'team.opay.pay',
    'palmpay'       => 'com.transsnet.palmpay',
    'moniepoint'    => 'com.moniepoint.personal',
    'bank_transfer' => null,
];

if ($action === 'create_payment') {
    $amount   = (int)($jsonBody['amount'] ?? $_POST['amount'] ?? 0);
    $method   = (string)($jsonBody['method'] ?? $_POST['method'] ?? 'opay_business');
    $playerId = (string)($jsonBody['playerId'] ?? $_POST['playerId'] ?? '');

    if ($amount <= 0) {
        respondJson([
            'reference' => '',
            'status' => 'invalid_amount',
            'message' => 'Select a valid deposit amount.',
        ], 400);
    }

    $reference = 'VND_' . time() . '_' . bin2hex(random_bytes(4));

    // TODO: Call OPay Business Cashier API on server with $opayMerchantId, $opayPublicKey,
    // and RSA-SHA256 signature using $opayPrivatePem, save $reference to database, and return appIntentUri.
    respondJson([
        'reference'     => $reference,
        'appIntentUri'  => null,
        'targetPackage' => $packageMap[$method] ?? null,
        'status'        => 'pending',
        'message'       => "Confirm ₦{$amount} payment to complete deposit.",
    ]);
}

if ($action === 'verify_payment') {
    $reference = (string)($_GET['reference'] ?? $jsonBody['reference'] ?? '');
    if ($reference === '') {
        respondJson([
            'reference' => '',
            'verified' => false,
            'amountCredited' => 0,
            'status' => 'invalid_reference',
            'message' => 'Missing payment reference.',
        ], 400);
    }

    // TODO: Query your database / OPay Business Order Status API for $reference.
    // Set 'verified' => true and 'amountCredited' => $paidAmount ONLY after real settlement.
    respondJson([
        'reference' => $reference,
        'verified' => false,
        'amountCredited' => 0,
        'status' => 'pending',
        'message' => 'Waiting for real payment confirmation.',
    ]);
}

if ($action === 'withdraw') {
    $amount        = (int)($jsonBody['amount'] ?? 0);
    $bankName      = trim((string)($jsonBody['bankName'] ?? ''));
    $accountNumber = trim((string)($jsonBody['accountNumber'] ?? ''));
    $accountName   = trim((string)($jsonBody['accountName'] ?? ''));

    if ($amount <= 0 || $bankName === '' || strlen($accountNumber) !== 10 || $accountName === '') {
        respondJson([
            'accepted' => false,
            'debitedAmount' => 0,
            'status' => 'invalid_details',
            'message' => 'Enter valid bank details and amount.',
        ], 400);
    }

    // TODO: Call OPay Business Bank Transfer API on server using your merchant certificate.
    respondJson([
        'reference' => 'WD_' . time(),
        'accepted' => false,
        'debitedAmount' => 0,
        'status' => 'not_connected',
        'message' => 'Payment provider not connected yet.',
    ]);
}

respondJson([
    'status' => 'unknown_action',
    'message' => 'Unsupported action.',
], 400);
