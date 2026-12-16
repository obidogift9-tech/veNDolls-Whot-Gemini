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

function maskAccountLast4(string $accountNumber): string {
    $digits = preg_replace('/\D/', '', $accountNumber) ?? '';
    if (strlen($digits) <= 4) {
        return '******' . $digits;
    }
    return str_repeat('*', max(6, strlen($digits) - 4)) . substr($digits, -4);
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
        'transferLogs' => [],
        'recipients' => [],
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
    foreach (array_keys(emptyStore()) as $key) {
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

function loadPaystackBanks(string $paymentKey): array {
    $cachePath = ensureProtectedDataDir() . '/paystack_banks.json';
    if (is_file($cachePath) && (time() - (int)@filemtime($cachePath)) < 43200) {
        $cached = json_decode((string)@file_get_contents($cachePath), true);
        if (is_array($cached) && count($cached) > 5) {
            return $cached;
        }
    }
    $res = callPaystack('GET', 'https://api.paystack.co/bank?country=nigeria&use_cursor=false', $paymentKey);
    $list = ($res['ok'] && is_array($res['data']['data'] ?? null)) ? $res['data']['data'] : [];
    if (!empty($list)) {
        @file_put_contents($cachePath, json_encode($list, JSON_UNESCAPED_SLASHES), LOCK_EX);
        @chmod($cachePath, 0600);
        return $list;
    }
    return [];
}

function resolveNigerianBankCode(string $bankNameInput, string $paymentKey): ?array {
    $needle = strtolower(trim(preg_replace('/\s+/', ' ', $bankNameInput) ?? ''));
    if ($needle === '') return null;

    $aliases = [
        'opay' => ['opay', 'paycom'],
        'palmpay' => ['palmpay'],
        'moniepoint' => ['moniepoint'],
        'gtbank' => ['guaranty trust', 'gtb'],
        'gtb' => ['guaranty trust', 'gtbank'],
        'uba' => ['united bank for africa'],
        'fcmb' => ['first city monument'],
        'first bank' => ['first bank of nigeria'],
        'firstbank' => ['first bank of nigeria'],
        'access' => ['access bank'],
        'zenith' => ['zenith bank'],
        'kuda' => ['kuda'],
        'fidelity' => ['fidelity bank'],
        'wema' => ['wema bank', 'alat'],
        'alat' => ['wema bank'],
        'sterling' => ['sterling bank'],
        'stanbic' => ['stanbic ibtc'],
        'union' => ['union bank'],
        'ecobank' => ['ecobank'],
        'polaris' => ['polaris'],
        'keystone' => ['keystone'],
        'jaiz' => ['jaiz'],
        'providus' => ['providus'],
    ];

    $searchTerms = [$needle];
    foreach ($aliases as $alias => $expanded) {
        if ($needle === $alias || strpos($needle, $alias) !== false) {
            foreach ($expanded as $term) {
                $searchTerms[] = $term;
            }
        }
    }

    $banks = loadPaystackBanks($paymentKey);
    foreach ($banks as $bank) {
        if (!is_array($bank)) continue;
        $bName = strtolower((string)($bank['name'] ?? ''));
        $bSlug = strtolower((string)($bank['slug'] ?? ''));
        $bCode = trim((string)($bank['code'] ?? ''));
        if ($bCode === '') continue;
        if ($bName === $needle || $bSlug === $needle) {
            return ['code' => $bCode, 'name' => (string)$bank['name']];
        }
    }
    foreach ($banks as $bank) {
        if (!is_array($bank)) continue;
        $bName = strtolower((string)($bank['name'] ?? ''));
        $bSlug = strtolower((string)($bank['slug'] ?? ''));
        $bCode = trim((string)($bank['code'] ?? ''));
        if ($bCode === '') continue;
        foreach ($searchTerms as $term) {
            if ($term !== '' && (strpos($bName, $term) !== false || strpos($bSlug, $term) !== false)) {
                return ['code' => $bCode, 'name' => (string)$bank['name']];
            }
        }
    }

    // Fallback static Nigerian bank/wallet codes if live bank directory fetch was unavailable
    $fallbackCodes = [
        'opay' => ['code' => '999992', 'name' => 'OPay'],
        'palmpay' => ['code' => '999991', 'name' => 'PalmPay'],
        'moniepoint' => ['code' => '50515', 'name' => 'Moniepoint MFB'],
        'kuda' => ['code' => '50211', 'name' => 'Kuda Bank'],
        'gtbank' => ['code' => '058', 'name' => 'Guaranty Trust Bank'],
        'gtb' => ['code' => '058', 'name' => 'Guaranty Trust Bank'],
        'access' => ['code' => '044', 'name' => 'Access Bank'],
        'zenith' => ['code' => '057', 'name' => 'Zenith Bank'],
        'uba' => ['code' => '033', 'name' => 'United Bank For Africa'],
        'first bank' => ['code' => '011', 'name' => 'First Bank of Nigeria'],
        'firstbank' => ['code' => '011', 'name' => 'First Bank of Nigeria'],
        'fidelity' => ['code' => '070', 'name' => 'Fidelity Bank'],
        'fcmb' => ['code' => '214', 'name' => 'FCMB'],
        'union' => ['code' => '032', 'name' => 'Union Bank of Nigeria'],
        'sterling' => ['code' => '232', 'name' => 'Sterling Bank'],
        'stanbic' => ['code' => '221', 'name' => 'Stanbic IBTC Bank'],
        'wema' => ['code' => '035', 'name' => 'Wema Bank'],
        'polaris' => ['code' => '076', 'name' => 'Polaris Bank'],
        'ecobank' => ['code' => '050', 'name' => 'Ecobank Nigeria'],
        'keystone' => ['code' => '082', 'name' => 'Keystone Bank'],
        'jaiz' => ['code' => '301', 'name' => 'Jaiz Bank'],
        'providus' => ['code' => '101', 'name' => 'Providus Bank'],
    ];
    foreach ($fallbackCodes as $key => $info) {
        if (strpos($needle, $key) !== false) {
            return $info;
        }
    }

    return null;
}

function recordTransferLog(
    array &$store,
    string $playerId,
    string $name,
    string $phone,
    int $amount,
    string $bankName,
    string $accountNumber,
    string $status,
    string $transferRef,
    string $reason = ''
): void {
    $masked = maskAccountLast4($accountNumber);
    $nowDate = date('Y-m-d');
    $nowTime = date('Y-m-d H:i:s');

    $store['withdrawals'][$transferRef] = [
        'reference' => $transferRef,
        'transferReference' => $transferRef,
        'playerId' => $playerId,
        'name' => $name !== '' ? $name : 'Player',
        'phone' => $phone,
        'amount' => $amount,
        'bankName' => $bankName,
        'maskedAccount' => $masked,
        'status' => $status,
        'reason' => $reason,
        'date' => $nowDate,
        'createdAt' => $nowTime,
    ];

    $store['transferLogs'][] = [
        'date' => $nowTime,
        'phone' => $phone,
        'name' => $name !== '' ? $name : 'Player',
        'amount' => $amount,
        'bank' => $bankName,
        'account' => $masked,
        'status' => $status,
        'transferReference' => $transferRef,
    ];
    if (count($store['transferLogs']) > 500) {
        $store['transferLogs'] = array_slice($store['transferLogs'], -500);
    }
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
        'accepted' => false,
        'success' => false,
        'amountCredited' => 0,
        'debitedAmount' => 0,
        'status' => 'key_missing',
        'message' => 'Server key missing in whot-key.php.',
    ], 500);
}

// 4. action=initialize (Deposit - unchanged)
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

// 5. action=verify (Deposit Verify - unchanged)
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

// 6. action=withdraw-auto (Automatic Transfer via Paystack Transfers API; no manual approval)
if ($action === 'withdraw-auto' || $action === 'withdraw') {
    $amount = (int)getParam($jsonBody, 'amount', '0');
    $bankNameInput = sanitizeText(getParam($jsonBody, 'bankName', ''), 60);
    $accountNumber = preg_replace('/\D/', '', getParam($jsonBody, 'accountNumber', '')) ?? '';
    $accountName = sanitizeText(getParam($jsonBody, 'accountName', ''), 80);
    $fullName = sanitizeText(getParam($jsonBody, 'fullName', ''), 80);
    $phone = sanitizePhone(getParam($jsonBody, 'phone', ''));
    $isLoggedInParam = strtolower(getParam($jsonBody, 'loggedIn', 'true'));

    if ($isLoggedInParam === 'false' || $playerId === '' || $playerId === 'player' && $phone === '') {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'success' => false,
            'debitedAmount' => 0,
            'status' => 'not_logged_in',
            'message' => 'Please login first.',
        ], 401);
    }

    if ($amount < 100 || $amount > 100000) {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'success' => false,
            'debitedAmount' => 0,
            'status' => 'invalid_amount',
            'message' => 'Enter amount between ₦100 and ₦100,000.',
        ], 400);
    }

    if (strlen($accountNumber) !== 10) {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'success' => false,
            'debitedAmount' => 0,
            'status' => 'invalid_account',
            'message' => 'Wrong account number',
        ], 400);
    }

    if ($bankNameInput === '' || $accountName === '') {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'success' => false,
            'debitedAmount' => 0,
            'status' => 'invalid_bank',
            'message' => 'Enter valid Bank Name and Account Name.',
        ], 400);
    }

    $store = loadWalletStore();
    $playerRecord = $store['players'][$playerId] ?? [];
    $serverBalance = (int)($store['balances'][$playerId] ?? ($playerRecord['balance'] ?? 0));
    if ($amount > $serverBalance) {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'success' => false,
            'debitedAmount' => 0,
            'status' => 'insufficient_balance',
            'message' => 'Not enough balance',
        ], 400);
    }

    $bankInfo = resolveNigerianBankCode($bankNameInput, $trimmedKey);
    if ($bankInfo === null) {
        respondJson([
            'ok' => false,
            'accepted' => false,
            'success' => false,
            'debitedAmount' => 0,
            'status' => 'invalid_bank',
            'message' => 'Bank name not recognized. Check Bank Name and try again.',
        ], 400);
    }

    $bankCode = $bankInfo['code'];
    $resolvedBankName = $bankNameInput !== '' ? $bankNameInput : $bankInfo['name'];
    $playerName = $fullName !== '' ? $fullName : (string)($playerRecord['name'] ?? $accountName);
    $playerPhone = $phone !== '' ? $phone : (string)($playerRecord['phone'] ?? '');
    $transferRef = strtolower('wdr_' . time() . '_' . substr(md5($playerId . microtime(true)), 0, 8));

    // Step 6a: Resolve/Verify 10-digit account number with Paystack when supported
    $resolveUrl = 'https://api.paystack.co/bank/resolve?account_number=' . rawurlencode($accountNumber) . '&bank_code=' . rawurlencode($bankCode);
    $resolveRes = callPaystack('GET', $resolveUrl, $trimmedKey);
    $resolvedAccountName = $accountName;
    if ($resolveRes['ok'] && is_array($resolveRes['data'])) {
        $resolvePs = $resolveRes['data'];
        if (!empty($resolvePs['status']) && !empty($resolvePs['data']['account_name'])) {
            $resolvedAccountName = sanitizeText((string)$resolvePs['data']['account_name'], 80);
        } elseif (($resolveRes['httpCode'] === 422 || $resolveRes['httpCode'] === 400) && isset($resolvePs['status']) && $resolvePs['status'] === false) {
            recordTransferLog($store, $playerId, $playerName, $playerPhone, $amount, $resolvedBankName, $accountNumber, 'Failed', $transferRef, 'Wrong account number');
            saveWalletStore($store);
            respondJson([
                'ok' => false,
                'accepted' => false,
                'success' => false,
                'debitedAmount' => 0,
                'status' => 'invalid_account',
                'message' => 'Wrong account number',
            ], 400);
        }
    }

    // Step 6b: Create or reuse Paystack Transfer Recipient
    $recipientKey = $bankCode . '_' . $accountNumber;
    $recipientCode = (string)($store['recipients'][$recipientKey] ?? '');

    if ($recipientCode === '') {
        $recRes = callPaystack(
            'POST',
            'https://api.paystack.co/transferrecipient',
            $trimmedKey,
            [
                'type' => 'nuban',
                'name' => $resolvedAccountName,
                'account_number' => $accountNumber,
                'bank_code' => $bankCode,
                'currency' => 'NGN',
            ]
        );
        $recPs = $recRes['data'];
        $recipientCode = is_array($recPs) ? (string)($recPs['data']['recipient_code'] ?? '') : '';

        if (!$recRes['ok'] || empty($recPs['status']) || $recipientCode === '') {
            $recMsg = is_array($recPs) && is_string($recPs['message'] ?? null) ? trim($recPs['message']) : '';
            $isAccountErr = stripos($recMsg, 'account') !== false || stripos($recMsg, 'resolve') !== false || stripos($recMsg, 'invalid') !== false;
            $errMsg = $isAccountErr ? 'Wrong account number' : 'Transfer failed, money returned to Balance';
            recordTransferLog($store, $playerId, $playerName, $playerPhone, $amount, $resolvedBankName, $accountNumber, 'Failed', $transferRef, $errMsg);
            saveWalletStore($store);
            respondJson([
                'ok' => false,
                'accepted' => false,
                'success' => false,
                'debitedAmount' => 0,
                'status' => 'failed',
                'message' => $errMsg,
            ], 400);
        }

        $store['recipients'][$recipientKey] = $recipientCode;
    }

    // Step 6c: Initiate Paystack Transfer (in Kobo)
    $transferRes = callPaystack(
        'POST',
        'https://api.paystack.co/transfer',
        $trimmedKey,
        [
            'source' => 'balance',
            'amount' => $amount * 100,
            'recipient' => $recipientCode,
            'reference' => $transferRef,
            'reason' => 'veNDolls-Whot payout',
        ]
    );

    $trPs = $transferRes['data'];
    $trData = (is_array($trPs) && is_array($trPs['data'] ?? null)) ? $trPs['data'] : [];
    $trStatus = strtolower((string)($trData['status'] ?? ''));
    $trMessage = is_array($trPs) && is_string($trPs['message'] ?? null) ? trim($trPs['message']) : '';
    $returnedRef = (string)($trData['reference'] ?? $transferRef);
    $transferCode = (string)($trData['transfer_code'] ?? '');

    if ($transferRes['ok'] && !empty($trPs['status']) && in_array($trStatus, ['success', 'pending', 'queued', 'received'], true)) {
        // Transfer succeeded or queued -> deduct player balance now
        $finalStatusLabel = $trStatus === 'success' ? 'Paid' : 'Processing';
        $nextBalance = max(0, $serverBalance - $amount);
        upsertPlayerRecord($store, $playerId, $playerName, $playerPhone, null, null, $nextBalance, null);
        recordTransferLog($store, $playerId, $playerName, $playerPhone, $amount, $resolvedBankName, $accountNumber, $finalStatusLabel, $returnedRef);
        saveWalletStore($store);

        respondJson([
            'ok' => true,
            'accepted' => true,
            'success' => true,
            'debitedAmount' => $amount,
            'balance' => $nextBalance,
            'reference' => $returnedRef,
            'transferCode' => $transferCode,
            'status' => strtolower($finalStatusLabel),
            'message' => "Withdrawal successful! ₦{$amount} sent to your {$resolvedBankName} account.",
        ]);
    }

    // Step 6d: Transfer failed / OTP gated / insufficient Paystack balance -> DO NOT deduct player balance
    $isInsufficientProvider = stripos($trMessage, 'balance') !== false
        || stripos($trMessage, 'insufficient') !== false
        || stripos($trMessage, 'not enough') !== false;
    $isOtpRequired = $trStatus === 'otp' || stripos($trMessage, 'otp') !== false;

    $failureMessage = $isInsufficientProvider
        ? 'Insufficient funds, try later'
        : ($isOtpRequired
            ? 'Transfer failed, money returned to Balance'
            : 'Transfer failed, money returned to Balance');

    recordTransferLog($store, $playerId, $playerName, $playerPhone, $amount, $resolvedBankName, $accountNumber, 'Failed', $returnedRef, $failureMessage);
    saveWalletStore($store);

    respondJson([
        'ok' => false,
        'accepted' => false,
        'success' => false,
        'debitedAmount' => 0,
        'reference' => $returnedRef,
        'status' => $isInsufficientProvider ? 'insufficient_provider_funds' : 'failed',
        'message' => $failureMessage,
    ], 400);
}

respondJson([
    'ok' => false,
    'status' => 'unknown_action',
    'message' => 'Unsupported action.',
], 400);
