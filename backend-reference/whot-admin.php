<?php
declare(strict_types=1);

// veNDolls-Whot Owner Admin Panel — Version 1.0
// Hosting-only file: upload to htdocs/whot-admin.php in the same folder as whot-pay.php and whot-key.php.
// Never add Admin links, Admin screens, or Admin passwords inside the Android app or GitHub.

error_reporting(0);
ini_set('display_errors', '0');
date_default_timezone_set('Africa/Lagos');

const ADMIN_VERSION = '1.0';

// Security Headers
header('Content-Type: text/html; charset=utf-8');
header('Cache-Control: no-store, no-cache, must-revalidate, max-age=0');
header('X-Frame-Options: DENY');
header('X-Content-Type-Options: nosniff');
header('Referrer-Policy: no-referrer');
header("Content-Security-Policy: default-src 'self'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; form-action 'self'; frame-ancestors 'none';");

$isHttps = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off')
    || (($_SERVER['HTTP_X_FORWARDED_PROTO'] ?? '') === 'https');

session_name('VENDOLLS_WHOT_ADMIN');
session_set_cookie_params([
    'lifetime' => 0,
    'path' => '/',
    'secure' => $isHttps,
    'httponly' => true,
    'samesite' => 'Lax',
]);
session_start();

if (empty($_SESSION['csrf_token'])) {
    $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
}

function h(string $value): string {
    return htmlspecialchars($value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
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

function adminAuthFilePath(): string {
    return ensureProtectedDataDir() . '/whot_admin_auth.json';
}

function walletStorePath(): string {
    $protectedPath = ensureProtectedDataDir() . '/whot_wallet_store.json';
    if (is_file($protectedPath)) {
        return $protectedPath;
    }
    foreach ([
        __DIR__ . '/.whot_wallet_store.json',
        rtrim(sys_get_temp_dir(), '/\\') . '/whot_wallet_store.json',
    ] as $legacy) {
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

function loadWalletStore(): array {
    $empty = [
        'balances' => [],
        'verifiedRefs' => [],
        'pendingRefs' => [],
        'players' => [],
        'deposits' => [],
        'withdrawals' => [],
        'earnings' => [],
    ];
    $path = walletStorePath();
    if (!is_file($path)) {
        return $empty;
    }
    $raw = @file_get_contents($path);
    $decoded = is_string($raw) ? json_decode($raw, true) : null;
    if (!is_array($decoded)) {
        return $empty;
    }
    foreach (array_keys($empty) as $k) {
        $decoded[$k] = is_array($decoded[$k] ?? null) ? $decoded[$k] : [];
    }
    return $decoded;
}

function saveWalletStore(array $store): void {
    $path = walletStorePath();
    @file_put_contents($path, json_encode($store, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE), LOCK_EX);
    @chmod($path, 0600);
}

/**
 * Resolves Admin credentials strictly from hosting environment / whot-admin-key.php / claimed server auth file.
 * Configured hosting-file credentials always take precedence over claimed setup.
 */
function resolveAdminConfig(): array {
    $envUser = trim((string)(getenv('WHOT_ADMIN_USER') ?: ''));
    $envHash = trim((string)(getenv('WHOT_ADMIN_PASSWORD_HASH') ?: ''));
    if ($envUser !== '' && $envHash !== '') {
        return ['configured' => true, 'source' => 'env', 'username' => $envUser, 'passwordHash' => $envHash];
    }

    $ADMIN_USERNAME = '';
    $ADMIN_PASSWORD_HASH = '';
    if (is_file(__DIR__ . '/whot-admin-key.php')) {
        @include __DIR__ . '/whot-admin-key.php';
    }
    $fileUser = trim((string)$ADMIN_USERNAME);
    $fileHash = trim((string)$ADMIN_PASSWORD_HASH);
    if ($fileUser !== '' && $fileHash !== '') {
        return ['configured' => true, 'source' => 'key_file', 'username' => $fileUser, 'passwordHash' => $fileHash];
    }

    $authPath = adminAuthFilePath();
    if (is_file($authPath)) {
        $raw = @file_get_contents($authPath);
        $data = is_string($raw) ? json_decode($raw, true) : null;
        if (is_array($data) && !empty($data['username']) && !empty($data['passwordHash'])) {
            return [
                'configured' => true,
                'source' => 'setup_store',
                'username' => (string)$data['username'],
                'passwordHash' => (string)$data['passwordHash'],
            ];
        }
    }

    return ['configured' => false, 'source' => 'none', 'username' => '', 'passwordHash' => ''];
}

function verifyCsrf(): bool {
    $posted = (string)($_POST['csrf_token'] ?? '');
    $sess = (string)($_SESSION['csrf_token'] ?? '');
    return $posted !== '' && $sess !== '' && hash_equals($sess, $posted);
}

function isStrongAdminPassword(string $password): bool {
    if (strlen($password) < 10) return false;
    $hasLetter = preg_match('/[A-Za-z]/', $password) === 1;
    $hasDigit = preg_match('/\d/', $password) === 1;
    return $hasLetter && $hasDigit;
}

function formatMethodLabel(string $method): string {
    switch (strtolower($method)) {
        case 'opay_business':
        case 'opay':
            return 'OPay';
        case 'palmpay':
            return 'PalmPay';
        case 'moniepoint':
            return 'Moniepoint';
        case 'bank_transfer':
            return 'Bank Transfer';
        default:
            return ucfirst($method !== '' ? $method : 'Online');
    }
}

function formatNaira(int $amount): string {
    return '₦' . number_format($amount);
}

$adminConfig = resolveAdminConfig();
$flashError = '';
$flashSuccess = '';

// Handle POST Actions
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!verifyCsrf()) {
        $flashError = 'Security check failed. Please refresh and try again.';
    } else {
        $postAction = (string)($_POST['admin_action'] ?? '');

        if ($postAction === 'first_setup') {
            if ($adminConfig['configured']) {
                $flashError = 'Admin account is already set up.';
            } else {
                $username = trim((string)($_POST['username'] ?? ''));
                $password = (string)($_POST['password'] ?? '');
                $confirm = (string)($_POST['confirm_password'] ?? '');

                if (strlen($username) < 4 || !preg_match('/^[a-zA-Z0-9._-]+$/', $username)) {
                    $flashError = 'Admin username must be at least 4 characters (letters, numbers, dot, underscore, or dash).';
                } elseif (!isStrongAdminPassword($password)) {
                    $flashError = 'Use a strong Admin password: at least 10 characters with letters and numbers.';
                } elseif (!hash_equals($password, $confirm)) {
                    $flashError = 'Passwords do not match.';
                } else {
                    $hash = password_hash($password, PASSWORD_DEFAULT);
                    $payload = [
                        'username' => $username,
                        'passwordHash' => $hash,
                        'createdAt' => date('Y-m-d H:i:s'),
                    ];
                    $authPath = adminAuthFilePath();
                    if (@file_put_contents($authPath, json_encode($payload, JSON_UNESCAPED_SLASHES), LOCK_EX) !== false) {
                        @chmod($authPath, 0600);
                        session_regenerate_id(true);
                        $_SESSION['admin_logged_in'] = true;
                        $_SESSION['admin_username'] = $username;
                        $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
                        $adminConfig = resolveAdminConfig();
                        $flashSuccess = 'Owner Admin account created and locked safely on hosting.';
                    } else {
                        $flashError = 'Could not save Admin credentials. Check folder write permissions on hosting.';
                    }
                }
            }
        } elseif ($postAction === 'login') {
            $failCount = (int)($_SESSION['login_fails'] ?? 0);
            $lockUntil = (int)($_SESSION['login_lock_until'] ?? 0);
            if ($lockUntil > time()) {
                $waitSec = $lockUntil - time();
                $flashError = "Too many failed attempts. Wait {$waitSec}s and try again.";
            } elseif (!$adminConfig['configured']) {
                $flashError = 'Admin credentials not configured yet.';
            } else {
                $username = trim((string)($_POST['username'] ?? ''));
                $password = (string)($_POST['password'] ?? '');
                $validUser = hash_equals($adminConfig['username'], $username);
                $validPass = password_verify($password, $adminConfig['passwordHash']);
                if ($validUser && $validPass) {
                    session_regenerate_id(true);
                    $_SESSION['admin_logged_in'] = true;
                    $_SESSION['admin_username'] = $adminConfig['username'];
                    $_SESSION['login_fails'] = 0;
                    $_SESSION['login_lock_until'] = 0;
                    $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
                } else {
                    $failCount++;
                    $_SESSION['login_fails'] = $failCount;
                    if ($failCount >= 5) {
                        $_SESSION['login_lock_until'] = time() + 60;
                        $_SESSION['login_fails'] = 0;
                    }
                    $flashError = 'Wrong Admin Username or Password.';
                }
            }
        } elseif ($postAction === 'logout') {
            $_SESSION = [];
            session_destroy();
            session_start();
            $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
            $flashSuccess = 'Logged out of Admin Panel.';
        } elseif ($postAction === 'update_withdrawal_status' && !empty($_SESSION['admin_logged_in'])) {
            $ref = trim((string)($_POST['reference'] ?? ''));
            $nextStatus = strtolower(trim((string)($_POST['next_status'] ?? '')));
            $confirmWord = strtoupper(trim((string)($_POST['confirm_word'] ?? '')));
            if ($confirmWord !== 'CONFIRM') {
                $flashError = 'Type CONFIRM before changing withdrawal status.';
            } elseif ($ref !== '' && in_array($nextStatus, ['pending', 'paid', 'rejected'], true)) {
                $store = loadWalletStore();
                if (isset($store['withdrawals'][$ref]) && is_array($store['withdrawals'][$ref])) {
                    $store['withdrawals'][$ref]['status'] = $nextStatus;
                    $store['withdrawals'][$ref]['updatedAt'] = date('Y-m-d H:i:s');
                    saveWalletStore($store);
                    $flashSuccess = "Withdrawal {$ref} updated to " . strtoupper($nextStatus) . '.';
                }
            }
        } elseif ($postAction === 'adjust_balance' && !empty($_SESSION['admin_logged_in'])) {
            // Two-step safeguard: requires explicit CONFIRM word so balance can never be deleted by mistake.
            $targetPlayerId = preg_replace('/[^a-zA-Z0-9_-]/', '', (string)($_POST['player_id'] ?? ''));
            $newBalanceRaw = trim((string)($_POST['new_balance'] ?? ''));
            $confirmWord = strtoupper(trim((string)($_POST['confirm_word'] ?? '')));

            if ($confirmWord !== 'CONFIRM') {
                $flashError = 'Balance NOT changed. You must type CONFIRM to apply any balance change.';
            } elseif ($targetPlayerId === '' || !ctype_digit($newBalanceRaw)) {
                $flashError = 'Enter a valid non-negative integer balance.';
            } else {
                $newBal = (int)$newBalanceRaw;
                $store = loadWalletStore();
                $store['balances'][$targetPlayerId] = $newBal;
                if (isset($store['players'][$targetPlayerId]) && is_array($store['players'][$targetPlayerId])) {
                    $store['players'][$targetPlayerId]['balance'] = $newBal;
                    $store['players'][$targetPlayerId]['lastActive'] = date('Y-m-d H:i:s');
                }
                saveWalletStore($store);
                $flashSuccess = 'Player balance updated after explicit confirmation.';
            }
        }
    }
}

$isLoggedIn = !empty($_SESSION['admin_logged_in']) && $adminConfig['configured'];
$todayDate = date('Y-m-d');

// Prepare dashboard metrics strictly without any PIN or pinHash fields
$totalPlayers = 0;
$totalPlayersBalance = 0;
$depositsToday = 0;
$depositsAllTime = 0;
$withdrawalsToday = 0;
$withdrawalsAllTime = 0;
$ownerEarningsToday = 0;
$ownerEarningsAllTime = 0;
$recentDeposits = [];
$recentWithdrawals = [];
$playersList = [];

if ($isLoggedIn) {
    $store = loadWalletStore();

    // Merge players + any balances without player entry (strip any unexpected keys; never touch PINs)
    $playerRowsById = [];
    foreach ($store['players'] as $pid => $p) {
        if (!is_array($p)) continue;
        $bal = (int)($store['balances'][$pid] ?? ($p['balance'] ?? 0));
        $playerRowsById[$pid] = [
            'playerId' => (string)$pid,
            'name' => (string)($p['name'] ?? 'Player'),
            'phone' => (string)($p['phone'] ?? '—'),
            'balance' => $bal,
            'wins' => (int)($p['wins'] ?? 0),
            'games' => (int)($p['games'] ?? 0),
            'ownerEarnings' => (int)($p['ownerEarnings'] ?? 0),
            'lastActive' => (string)($p['lastActive'] ?? '—'),
        ];
    }
    foreach ($store['balances'] as $pid => $bal) {
        if (!isset($playerRowsById[$pid])) {
            $playerRowsById[$pid] = [
                'playerId' => (string)$pid,
                'name' => 'Player',
                'phone' => '—',
                'balance' => (int)$bal,
                'wins' => 0,
                'games' => 0,
                'ownerEarnings' => 0,
                'lastActive' => '—',
            ];
        }
    }

    $playersList = array_values($playerRowsById);
    usort($playersList, function (array $a, array $b) {
        return strcmp($b['lastActive'], $a['lastActive']);
    });

    $totalPlayers = count($playersList);
    foreach ($playersList as $pl) {
        $totalPlayersBalance += $pl['balance'];
    }

    // Deposits (Today + All Time)
    foreach ($store['deposits'] as $dep) {
        if (!is_array($dep)) continue;
        $amt = (int)($dep['amount'] ?? 0);
        $status = strtolower((string)($dep['status'] ?? 'pending'));
        $dateStr = (string)($dep['date'] ?? substr((string)($dep['createdAt'] ?? ''), 0, 10));
        if ($status === 'success') {
            $depositsAllTime += $amt;
            if ($dateStr === $todayDate) {
                $depositsToday += $amt;
            }
        }
        $recentDeposits[] = [
            'reference' => (string)($dep['reference'] ?? ''),
            'name' => (string)($dep['name'] ?? 'Player'),
            'phone' => (string)($dep['phone'] ?? '—'),
            'amount' => $amt,
            'method' => formatMethodLabel((string)($dep['method'] ?? '')),
            'date' => (string)($dep['createdAt'] ?? $dateStr),
            'status' => strtoupper($status),
        ];
    }
    usort($recentDeposits, function (array $a, array $b) {
        return strcmp($b['date'], $a['date']);
    });
    $recentDeposits = array_slice($recentDeposits, 0, 50);

    // Withdrawals (Today + All Time)
    foreach ($store['withdrawals'] as $wdr) {
        if (!is_array($wdr)) continue;
        $amt = (int)($wdr['amount'] ?? 0);
        $status = strtolower((string)($wdr['status'] ?? 'pending'));
        $dateStr = (string)($wdr['date'] ?? substr((string)($wdr['createdAt'] ?? ''), 0, 10));
        if ($status !== 'rejected') {
            $withdrawalsAllTime += $amt;
            if ($dateStr === $todayDate) {
                $withdrawalsToday += $amt;
            }
        }
        $bankLabel = trim((string)($wdr['bankName'] ?? ''));
        $acctNo = trim((string)($wdr['accountNumber'] ?? ''));
        $bankWallet = $bankLabel !== '' ? ($acctNo !== '' ? "{$bankLabel} ({$acctNo})" : $bankLabel) : '—';
        $recentWithdrawals[] = [
            'reference' => (string)($wdr['reference'] ?? ''),
            'name' => (string)($wdr['name'] ?? 'Player'),
            'phone' => (string)($wdr['phone'] ?? '—'),
            'amount' => $amt,
            'bankWallet' => $bankWallet,
            'date' => (string)($wdr['createdAt'] ?? $dateStr),
            'status' => strtoupper($status),
        ];
    }
    usort($recentWithdrawals, function (array $a, array $b) {
        return strcmp($b['date'], $a['date']);
    });
    $recentWithdrawals = array_slice($recentWithdrawals, 0, 50);

    // Owner Earnings 10% (Today + All Time)
    if (!empty($store['earnings'])) {
        foreach ($store['earnings'] as $earn) {
            if (!is_array($earn)) continue;
            $amt = (int)($earn['amount'] ?? 0);
            $dateStr = (string)($earn['date'] ?? substr((string)($earn['createdAt'] ?? ''), 0, 10));
            $ownerEarningsAllTime += $amt;
            if ($dateStr === $todayDate) {
                $ownerEarningsToday += $amt;
            }
        }
    } else {
        foreach ($playersList as $pl) {
            $ownerEarningsAllTime += $pl['ownerEarnings'];
        }
    }
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>veNDolls-Whot Owner Admin Panel v<?php echo h(ADMIN_VERSION); ?></title>
  <style>
    :root {
      --bg-dark: #0e2e1d;
      --bg-card: #2c144b;
      --bg-card-alt: #1f0d36;
      --gold: #f2c14e;
      --gold-soft: #ffe08a;
      --ivory: #fffaf0;
      --white: #ffffff;
      --muted: #cfc4e3;
      --ok: #2e7d32;
      --warn: #b26a00;
      --danger: #b71c1c;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      background: radial-gradient(circle at top, #184e32, var(--bg-dark));
      color: var(--white);
      min-height: 100vh;
      padding-bottom: 32px;
    }
    .topbar {
      background: var(--bg-card);
      border-bottom: 2px solid rgba(242, 193, 78, 0.55);
      padding: 14px 16px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      position: sticky;
      top: 0;
      z-index: 10;
    }
    .brand { font-weight: 800; font-size: 18px; color: var(--gold); }
    .brand small { display: block; font-size: 11px; color: var(--muted); font-weight: 500; }
    .container { max-width: 980px; margin: 0 auto; padding: 16px; }
    .card {
      background: var(--bg-card);
      border: 1px solid rgba(242, 193, 78, 0.4);
      border-radius: 16px;
      padding: 18px;
      margin-bottom: 16px;
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
    }
    .card h2 {
      margin: 0 0 12px;
      font-size: 17px;
      color: var(--gold);
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .auth-box { max-width: 440px; margin: 28px auto; }
    label { display: block; font-size: 13px; color: var(--gold-soft); margin: 10px 0 6px; font-weight: 600; }
    input[type="text"], input[type="password"], input[type="number"], select {
      width: 100%;
      min-height: 48px;
      border-radius: 10px;
      border: 1px solid rgba(242, 193, 78, 0.45);
      background: var(--bg-card-alt);
      color: var(--white);
      padding: 10px 12px;
      font-size: 15px;
    }
    .btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      min-height: 48px;
      padding: 10px 16px;
      border-radius: 12px;
      border: none;
      font-weight: 700;
      font-size: 15px;
      cursor: pointer;
      background: var(--gold);
      color: var(--bg-card-alt);
      text-decoration: none;
    }
    .btn-block { width: 100%; margin-top: 14px; }
    .btn-outline {
      background: transparent;
      border: 1px solid var(--gold);
      color: var(--gold);
      min-height: 42px;
      padding: 8px 12px;
      font-size: 13px;
    }
    .btn-sm { min-height: 40px; padding: 6px 12px; font-size: 12px; border-radius: 8px; }
    .alert {
      padding: 12px 14px;
      border-radius: 10px;
      margin-bottom: 14px;
      font-size: 14px;
      font-weight: 600;
    }
    .alert-err { background: rgba(183, 28, 28, 0.35); border: 1px solid #ef5350; }
    .alert-ok { background: rgba(46, 125, 50, 0.35); border: 1px solid #66bb6a; }
    .kpi-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(175px, 1fr));
      gap: 12px;
      margin-bottom: 16px;
    }
    .kpi {
      background: var(--bg-card);
      border: 1px solid rgba(242, 193, 78, 0.45);
      border-radius: 14px;
      padding: 14px;
    }
    .kpi .label { font-size: 12px; color: var(--muted); text-transform: uppercase; letter-spacing: 0.4px; }
    .kpi .val { font-size: 24px; font-weight: 800; color: var(--gold); margin: 6px 0 4px; }
    .kpi .sub { font-size: 12px; color: var(--ivory); opacity: 0.9; }
    .table-wrap { overflow-x: auto; -webkit-overflow-scrolling: touch; }
    table { width: 100%; border-collapse: collapse; font-size: 13px; min-width: 560px; }
    th, td { padding: 10px 8px; text-align: left; border-bottom: 1px solid rgba(255, 255, 255, 0.1); }
    th { color: var(--gold-soft); font-weight: 700; font-size: 12px; text-transform: uppercase; }
    .badge {
      display: inline-block;
      padding: 3px 8px;
      border-radius: 999px;
      font-size: 11px;
      font-weight: 700;
    }
    .badge-ok { background: rgba(46, 125, 50, 0.45); color: #b9f6ca; border: 1px solid #66bb6a; }
    .badge-pending { background: rgba(178, 106, 0, 0.45); color: var(--gold-soft); border: 1px solid var(--gold); }
    .badge-bad { background: rgba(183, 28, 28, 0.45); color: #ffcdd2; border: 1px solid #ef5350; }
    details summary { cursor: pointer; color: var(--gold-soft); font-weight: 700; padding: 8px 0; }
    .hint { font-size: 12px; color: var(--muted); margin-top: 8px; line-height: 1.45; }
  </style>
</head>
<body>
  <header class="topbar">
    <div class="brand">
      veNDolls-Whot Admin
      <small>Owner Only • Version <?php echo h(ADMIN_VERSION); ?></small>
    </div>
    <?php if ($isLoggedIn): ?>
      <form method="post" style="margin:0;">
        <input type="hidden" name="csrf_token" value="<?php echo h($_SESSION['csrf_token']); ?>">
        <input type="hidden" name="admin_action" value="logout">
        <button type="submit" class="btn btn-outline">Logout (<?php echo h((string)($_SESSION['admin_username'] ?? 'Owner')); ?>)</button>
      </form>
    <?php endif; ?>
  </header>

  <main class="container">
    <?php if ($flashError !== ''): ?>
      <div class="alert alert-err"><?php echo h($flashError); ?></div>
    <?php endif; ?>
    <?php if ($flashSuccess !== ''): ?>
      <div class="alert alert-ok"><?php echo h($flashSuccess); ?></div>
    <?php endif; ?>

    <?php if (!$adminConfig['configured']): ?>
      <section class="card auth-box">
        <h2>Owner First-Time Setup</h2>
        <p class="hint">
          Create your strong Owner Admin login now. Your password is hashed safely on your hosting server and never stored in the app or GitHub.
        </p>
        <form method="post" autocomplete="off">
          <input type="hidden" name="csrf_token" value="<?php echo h($_SESSION['csrf_token']); ?>">
          <input type="hidden" name="admin_action" value="first_setup">

          <label for="setup_user">Admin Username</label>
          <input id="setup_user" type="text" name="username" required minlength="4" placeholder="e.g. ucha_owner">

          <label for="setup_pass">Strong Admin Password (10+ chars, letters & numbers)</label>
          <input id="setup_pass" type="password" name="password" required minlength="10">

          <label for="setup_confirm">Confirm Admin Password</label>
          <input id="setup_confirm" type="password" name="confirm_password" required minlength="10">

          <button type="submit" class="btn btn-block">Save Owner Admin Login</button>
        </form>
      </section>

    <?php elseif (!$isLoggedIn): ?>
      <section class="card auth-box">
        <h2>Owner Admin Login</h2>
        <p class="hint">Separate owner login. Player accounts cannot sign in here.</p>
        <form method="post" autocomplete="off">
          <input type="hidden" name="csrf_token" value="<?php echo h($_SESSION['csrf_token']); ?>">
          <input type="hidden" name="admin_action" value="login">

          <label for="login_user">Admin Username</label>
          <input id="login_user" type="text" name="username" required>

          <label for="login_pass">Admin Password</label>
          <input id="login_pass" type="password" name="password" required>

          <button type="submit" class="btn btn-block">Login to Admin Dashboard</button>
        </form>
      </section>

    <?php else: ?>
      <section class="kpi-grid">
        <div class="kpi">
          <div class="label">Total Players</div>
          <div class="val"><?php echo h(number_format($totalPlayers)); ?></div>
          <div class="sub">Registered / Active</div>
        </div>
        <div class="kpi">
          <div class="label">Total Players Balance</div>
          <div class="val"><?php echo h(formatNaira($totalPlayersBalance)); ?></div>
          <div class="sub">Combined wallets</div>
        </div>
        <div class="kpi">
          <div class="label">Total Deposits</div>
          <div class="val"><?php echo h(formatNaira($depositsAllTime)); ?></div>
          <div class="sub">Today: <?php echo h(formatNaira($depositsToday)); ?></div>
        </div>
        <div class="kpi">
          <div class="label">Total Withdrawals</div>
          <div class="val"><?php echo h(formatNaira($withdrawalsAllTime)); ?></div>
          <div class="sub">Today: <?php echo h(formatNaira($withdrawalsToday)); ?></div>
        </div>
        <div class="kpi">
          <div class="label">Owner Earnings 10%</div>
          <div class="val"><?php echo h(formatNaira($ownerEarningsAllTime)); ?></div>
          <div class="sub">Today: <?php echo h(formatNaira($ownerEarningsToday)); ?></div>
        </div>
      </section>

      <section class="card">
        <h2>Recent Deposits <small style="font-size:12px;color:var(--muted);">Latest <?php echo h((string)count($recentDeposits)); ?></small></h2>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Phone</th>
                <th>Amount</th>
                <th>Method</th>
                <th>Date</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              <?php if (empty($recentDeposits)): ?>
                <tr><td colspan="6" style="color:var(--muted);">No deposits recorded yet.</td></tr>
              <?php else: ?>
                <?php foreach ($recentDeposits as $dep): ?>
                  <?php
                    $badgeClass = $dep['status'] === 'SUCCESS' ? 'badge-ok' : ($dep['status'] === 'FAILED' ? 'badge-bad' : 'badge-pending');
                  ?>
                  <tr>
                    <td><?php echo h($dep['name']); ?></td>
                    <td><?php echo h($dep['phone'] !== '' ? $dep['phone'] : '—'); ?></td>
                    <td><strong><?php echo h(formatNaira($dep['amount'])); ?></strong></td>
                    <td><?php echo h($dep['method']); ?></td>
                    <td><?php echo h($dep['date']); ?></td>
                    <td><span class="badge <?php echo h($badgeClass); ?>"><?php echo h($dep['status']); ?></span></td>
                  </tr>
                <?php endforeach; ?>
              <?php endif; ?>
            </tbody>
          </table>
        </div>
      </section>

      <section class="card">
        <h2>Recent Withdrawals <small style="font-size:12px;color:var(--muted);">Latest <?php echo h((string)count($recentWithdrawals)); ?></small></h2>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Phone</th>
                <th>Amount</th>
                <th>Bank/Wallet</th>
                <th>Date</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              <?php if (empty($recentWithdrawals)): ?>
                <tr><td colspan="6" style="color:var(--muted);">No withdrawals requested yet.</td></tr>
              <?php else: ?>
                <?php foreach ($recentWithdrawals as $wdr): ?>
                  <?php
                    $badgeClass = $wdr['status'] === 'PAID' ? 'badge-ok' : ($wdr['status'] === 'REJECTED' ? 'badge-bad' : 'badge-pending');
                  ?>
                  <tr>
                    <td><?php echo h($wdr['name']); ?></td>
                    <td><?php echo h($wdr['phone'] !== '' ? $wdr['phone'] : '—'); ?></td>
                    <td><strong><?php echo h(formatNaira($wdr['amount'])); ?></strong></td>
                    <td><?php echo h($wdr['bankWallet']); ?></td>
                    <td><?php echo h($wdr['date']); ?></td>
                    <td><span class="badge <?php echo h($badgeClass); ?>"><?php echo h($wdr['status']); ?></span></td>
                  </tr>
                <?php endforeach; ?>
              <?php endif; ?>
            </tbody>
          </table>
        </div>
      </section>

      <section class="card">
        <h2>Players <small style="font-size:12px;color:var(--muted);"><?php echo h((string)$totalPlayers); ?> total • PINs hidden</small></h2>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Phone</th>
                <th>Balance</th>
                <th>WINS</th>
                <th>GAMES</th>
                <th>Last Active</th>
              </tr>
            </thead>
            <tbody>
              <?php if (empty($playersList)): ?>
                <tr><td colspan="6" style="color:var(--muted);">No players synced yet.</td></tr>
              <?php else: ?>
                <?php foreach ($playersList as $pl): ?>
                  <tr>
                    <td><?php echo h($pl['name']); ?></td>
                    <td><?php echo h($pl['phone'] !== '' ? $pl['phone'] : '—'); ?></td>
                    <td><strong><?php echo h(formatNaira($pl['balance'])); ?></strong></td>
                    <td><?php echo h((string)$pl['wins']); ?></td>
                    <td><?php echo h((string)$pl['games']); ?></td>
                    <td><?php echo h($pl['lastActive']); ?></td>
                  </tr>
                <?php endforeach; ?>
              <?php endif; ?>
            </tbody>
          </table>
        </div>
      </section>

      <?php if (!empty($playersList) || !empty($recentWithdrawals)): ?>
        <section class="card">
          <h2>Owner Controls (Confirmation Required)</h2>
          <p class="hint">
            Safety rule: Balances cannot be deleted by mistake. Any change requires typing <strong>CONFIRM</strong> and confirming the prompt.
          </p>

          <?php if (!empty($playersList)): ?>
            <details>
              <summary>Adjust a Player Balance (Requires CONFIRM)</summary>
              <form method="post" onsubmit="return confirm('Are you sure you want to change this player balance?');">
                <input type="hidden" name="csrf_token" value="<?php echo h($_SESSION['csrf_token']); ?>">
                <input type="hidden" name="admin_action" value="adjust_balance">

                <label for="adj_player">Select Player</label>
                <select id="adj_player" name="player_id" required>
                  <?php foreach ($playersList as $pl): ?>
                    <option value="<?php echo h($pl['playerId']); ?>">
                      <?php echo h($pl['name'] . ' (' . $pl['phone'] . ') — ' . formatNaira($pl['balance'])); ?>
                    </option>
                  <?php endforeach; ?>
                </select>

                <label for="adj_balance">New Balance (₦)</label>
                <input id="adj_balance" type="number" name="new_balance" min="0" required>

                <label for="adj_confirm">Type CONFIRM to apply</label>
                <input id="adj_confirm" type="text" name="confirm_word" required placeholder="CONFIRM">

                <button type="submit" class="btn btn-block">Confirm Balance Update</button>
              </form>
            </details>
          <?php endif; ?>

          <?php if (!empty($recentWithdrawals)): ?>
            <details>
              <summary>Update Withdrawal Status (Requires CONFIRM)</summary>
              <form method="post" onsubmit="return confirm('Are you sure you want to update this withdrawal status?');">
                <input type="hidden" name="csrf_token" value="<?php echo h($_SESSION['csrf_token']); ?>">
                <input type="hidden" name="admin_action" value="update_withdrawal_status">

                <label for="wdr_ref">Withdrawal Reference</label>
                <select id="wdr_ref" name="reference" required>
                  <?php foreach ($recentWithdrawals as $wdr): ?>
                    <option value="<?php echo h($wdr['reference']); ?>">
                      <?php echo h($wdr['name'] . ' • ' . formatNaira($wdr['amount']) . ' • ' . $wdr['status']); ?>
                    </option>
                  <?php endforeach; ?>
                </select>

                <label for="wdr_status">New Status</label>
                <select id="wdr_status" name="next_status" required>
                  <option value="paid">PAID</option>
                  <option value="pending">PENDING</option>
                  <option value="rejected">REJECTED</option>
                </select>

                <label for="wdr_confirm">Type CONFIRM to apply</label>
                <input id="wdr_confirm" type="text" name="confirm_word" required placeholder="CONFIRM">

                <button type="submit" class="btn btn-block">Confirm Status Update</button>
              </form>
            </details>
          <?php endif; ?>
        </section>
      <?php endif; ?>
    <?php endif; ?>
  </main>
</body>
</html>
