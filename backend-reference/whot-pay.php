<?php
declare(strict_types=1);

// Keep output strictly JSON: suppress PHP notices, warnings, and HTML error pages.
error_reporting(0);
ini_set('display_errors', '0');
ob_start();

date_default_timezone_set('Africa/Lagos');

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

function sanitizeText(string $raw, int $maxLen = 80): string {
    $clean = trim(strip_tags($raw));
    $clean = preg_replace('/[\r\n\t]+/', ' ', $clean) ?? '';
    return substr($clean, 0, $maxLen);
}

function sanitizePhone(string $raw): string {
    $digits = preg_replace('/\D/', '', $raw) ?? '';
    return substr($digits, 0, 15);
}

function ensureProtectedDataDir(): string {
    $baseDir = is_writable(__DIR__) ? __DIR__ : rtrim(sys_get_temp_dir(), '/\\');
    $dataDir = $baseDir . '/.whot_data';
    if (!is_dir($dataDir)) {
        @mkdir($dataDir, 0700, true);
    }
    $htaccess = $dataDir . '/.htaccess';
    if (is_dir($dataDir) && !is_file($htaccess)) {
        @file_put_contents($htaccess, "<IfModule mod_authz_core.c>\nRequire all denied\n</IfModule>\n<IfModule !mod_authz_core.c>\nOrder allow,deny\nDeny from all\n</IfModule>\n");
    }
    $indexGuard = $dataDir . '/index.php';
    if (is_dir($dataDir) && !is_file($indexGuard)) {
        @file_put_contents($indexGuard, "<?php http_response_code(403); exit;\n");
    }
    return is_dir($dataDir) ? $dataDir : $baseDir;
}

function storeFilePath(): string {
    $dataDir = ensureProtectedDataDir();
    $protectedPath = $dataDir . '/whot_wallet_store.json';
    if (is_file($protectedPath)) {
        return $protectedPath;
    }
    // Migrate existing legacy store file seamlessly if present
    $legacyPaths = [
        __DIR__ . '/.whot_wallet_store.json',
        rtrim(sys_get_temp_dir(), '/\\') . '/whot_wallet_store.json',
    ];
    foreach ($legacyPaths as $legacy) {
        if (is_file($legacy)) {
            $raw = @file_get_contents($legacy);
            if (is_string($raw) && $raw !== '') {
                @file_put_contents($protectedPath, $raw, LOCK_EX);
                @chmod($protectedPath, 0600);
                return $protectedPath;
            }
        }
    }
    return $protectedPath;
}

function emptyStore(): array {
    return [
        'balances' => [],
        'verifiedRefs' => [],
        'pendingRefs' => [],
        'players' => [],
        'deposits' => [],
        'withdrawals' => [],
        'earnings' => [],
    ];
}

function loadWalletStore(): array {
    $path = storeFilePath();
    if (!is_file($path)) {
        return emptyStore();
    }
    $raw = @file_get_contents($path);
    $decoded = is_string($raw) ? json_decode($raw, true) : null;
    if (!is_array($decoded)) {
        return emptyStore();
    }
    foreach (['balances', 'verifiedRefs', 'pendingRefs', 'players', 'deposits', 'withdrawals', 'earnings'] as $key) {
        $decoded[$key] = is_array($decoded[$key] ?? null) ? $decoded[$key] : [];
    }
    return $decoded;
}

function saveWalletStore(array $store): void {
    $path = storeFilePath();
    @file_put_contents($path, json_encode($store, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE), LOCK_EX);
    @chmod($path, 0600);
}

function upsertPlayerRecord(
    array &$store,
    string $playerId,
    string $name = '',
    string $phone = '',
    ?int $wins = null,
    ?int $games = null,
    ?int $balance = null,
    ?int $ownerEarnings = null
): void {
    $existing = is_array($store['players'][$playerId] ?? null) ? $store['players'][$playerId] : [];
    $nowIso = date('Y-m-d H:i:s');
    $currentBalance = $balance !== null
        ? max(0, $balance)
        : (int)($store['balances'][$playerId] ?? ($existing['balance'] ?? 0));

    $store['balances'][$playerId] = $currentBalance;
    $store['players'][$playerId] = [
        'playerId' => $playerId,
        'name' => $name !== '' ? $name : (string)($existing['name'] ?? 'Player'),
        'phone' => $phone !== '' ? $phone : (string)($existing['phone'] ?? ''),
        'balance' => $currentBalance,
        'wins' => $wins !== null ? max(0, $wins) : (int)($existing['wins'] ?? 0),
        'games' => $games !== null ? max(0, $games) : (int)($existing['games'] ?? 0),
        'ownerEarnings' => $ownerEarnings !== null ? max(0, $ownerEarnings) : (int)($existing['ownerEarnings'] ?? 0),
        'lastActive' => $nowIso,
    ];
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

// 2. action=sync-account (never stores plaintext PIN; admin never sees any PIN)
if ($action === 'sync-account') {
    $fullName = sanitizeText(getParam($jsonBody, 'fullName', 'Player'), 80);
    $phone = sanitizePhone(getParam($jsonBody, 'phone', ''));
    $store = loadWalletStore();
    upsertPlayerRecord($store, $playerId, $fullName, $phone);
    saveWalletStore($store);
    respondJson([
        'ok' => true,
        'playerId' => $playerId,
        'status' => 'synced',
    ]);
}

// 3. action=record-match (syncs wins, games, balance, and 10% owner earnings for Admin dashboard)
if ($action === 'record-match') {
    $fullName = sanitizeText(getParam($jsonBody, 'fullName', ''), 80);
    $phone = sanitizePhone(getParam($jsonBody, 'phone', ''));
    $wins = (int)getParam($jsonBody, 'wins', '0');
    $games = (int)getParam($jsonBody, 'games', '0');
    $balance = (int)getParam($jsonBody, 'balance', '0');
    $ownerEarnings = (int)getParam($jsonBody, 'ownerEarnings', '0');
    $ownerEarningsAdded = max(0, (int)getParam($jsonBody, 'ownerEarningsAdded', '0'));
    $stake = max(0, (int)getParam($jsonBody, 'stake', '0'));
    $result = sanitizeText(getParam($jsonBody, 'result', ''), 24);

    $store = loadWalletStore();
    upsertPlayerRecord($store, $playerId, $fullName, $phone, $wins, $games, $balance, $ownerEarnings);
    if ($ownerEarningsAdded > 0) {
        $store['earnings'][] = [
            'playerId' => $playerId,
            'name' => $store['players'][$playerId]['name'] ?? 'Player',
            'phone' => $store['players'][$playerId]['phone'] ?? '',
            'stake' => $stake,
            'result' => $result,
            'amount' => $ownerEarningsAdded,
            'date' => date('Y-m-d'),
            'createdAt' => date('Y-m-d H:i:s'),
        ];
        if (count($store['earnings']) > 1000) {
            $store['earnings'] = array_slice($store['earnings'], -1000);
        }
    }
    saveWalletStore($store);
    respondJson(['ok' => true, 'status' => 'recorded']);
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

// 4. action=initialize
if ($action === 'initialize' || $action === 'start-deposit' || $action === 'create_payment') {
    $amount = (int)getParam($jsonBody, 'amount', '0');
    $method = sanitizeText(getParam($jsonBody, 'method', 'opay_business'), 40);
    $fullName = sanitizeText(getParam($jsonBody, 'fullName', ''), 80);
    $phone = sanitizePhone(getParam($jsonBody, 'phone', ''));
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
        upsertPlayerRecord($store, $playerId, $fullName, $phone);
        $playerInfo = $store['players'][$playerId] ?? [];
        $store['pendingRefs'][$psRef] = $playerId;
        $store['deposits'][$psRef] = [
            'reference' => $psRef,
            'playerId' => $playerId,
            'name' => (string)($playerInfo['name'] ?? ($fullName !== '' ? $fullName : 'Player')),
            'phone' => (string)($playerInfo['phone'] ?? $phone),
            'amount' => $amount,
            'method' => $method,
            'status' => 'pending',
            'date' => date('Y-m-d'),
            'createdAt' => date('Y-m-d H:i:s'),
        ];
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

// 5. action=verify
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
            $nextBalance = (int)($store['balances'][$targetPlayer] ?? 0) + $amountNaira;
            $store['balances'][$targetPlayer] = $nextBalance;
            upsertPlayerRecord($store, $targetPlayer, '', '', null, null, $nextBalance, null);

            $existingDeposit = is_array($store['deposits'][$verifiedRef] ?? null) ? $store['deposits'][$verifiedRef] : [];
            $playerInfo = $store['players'][$targetPlayer] ?? [];
            $txMethod = sanitizeText((string)($txData['metadata']['method'] ?? ($existingDeposit['method'] ?? 'online')), 40);
            $store['deposits'][$verifiedRef] = [
                'reference' => $verifiedRef,
                'playerId' => $targetPlayer,
                'name' => (string)($existingDeposit['name'] ?? ($playerInfo['name'] ?? 'Player')),
                'phone' => (string)($existingDeposit['phone'] ?? ($playerInfo['phone'] ?? '')),
                'amount' => $amountNaira,
                'method' => $txMethod,
                'status' => 'success',
                'date' => (string)($existingDeposit['date'] ?? date('Y-m-d')),
                'createdAt' => (string)($existingDeposit['createdAt'] ?? date('Y-m-d H:i:s')),
                'verifiedAt' => date('Y-m-d H:i:s'),
            ];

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

// 6. action=withdraw
if ($action === 'withdraw') {
    $amount = (int)getParam($jsonBody, 'amount', '0');
    $bankName = sanitizeText(getParam($jsonBody, 'bankName', ''), 60);
    $accountNumber = sanitizePhone(getParam($jsonBody, 'accountNumber', ''));
    $accountName = sanitizeText(getParam($jsonBody, 'accountName', ''), 80);
    $fullName = sanitizeText(getParam($jsonBody, 'fullName', ''), 80);
    $phone = sanitizePhone(getParam($jsonBody, 'phone', ''));

    if ($amount <= 0 || $bankName === '' || strlen($accountNumber) !== 10 || $accountName === '') {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'success' => false,
            'debitedAmount' => 0,
            'status' => 'invalid_request',
            'message' => 'Enter valid bank details and withdrawal amount.',
        ], 400);
    }

    $store = loadWalletStore();
    upsertPlayerRecord($store, $playerId, $fullName !== '' ? $fullName : $accountName, $phone);
    $playerInfo = $store['players'][$playerId] ?? [];
    $currentServerBal = (int)($store['balances'][$playerId] ?? 0);
    $nextServerBal = max(0, $currentServerBal - $amount);
    upsertPlayerRecord($store, $playerId, '', '', null, null, $nextServerBal, null);

    $ref = 'WDR' . time() . '_' . substr(md5($playerId . microtime(true)), 0, 6);
    $store['withdrawals'][$ref] = [
        'reference' => $ref,
        'playerId' => $playerId,
        'name' => (string)($playerInfo['name'] ?? ($fullName !== '' ? $fullName : $accountName)),
        'phone' => (string)($playerInfo['phone'] ?? $phone),
        'amount' => $amount,
        'bankName' => $bankName,
        'accountNumber' => $accountNumber,
        'accountName' => $accountName,
        'status' => 'pending',
        'date' => date('Y-m-d'),
        'createdAt' => date('Y-m-d H:i:s'),
    ];
    saveWalletStore($store);

    respondJson([
        'ok' => true,
        'reference' => $ref,
        'accepted' => true,
        'success' => true,
        'debitedAmount' => $amount,
        'status' => 'pending',
        'message' => "₦$amount withdrawal request sent to $bankName ($accountNumber - $accountName).",
    ]);
}

respondJson([
    'ok' => false,
    'status' => 'unknown_action',
    'message' => 'Unsupported action.',
], 400);
