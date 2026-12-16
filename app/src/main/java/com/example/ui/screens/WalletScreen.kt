package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.game.ProviderConnectionStatus
import com.example.game.WalletUiState
import com.example.model.PlayerStats
import com.example.ui.components.LogoutIconButton
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardWhotCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldRich
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleContainer
import com.example.ui.theme.RoyalPurpleDeep
import kotlinx.coroutines.launch

private data class DepositChannel(
  val id: String,
  val label: String,
  val subtitle: String,
  val isPrimary: Boolean,
  val icon: ImageVector,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
  stats: PlayerStats,
  walletState: WalletUiState,
  isPlayStoreFunMode: Boolean = false,
  isLoggedIn: Boolean = true,
  soundEnabled: Boolean = true,
  onToggleSound: () -> Unit = {},
  onAnnounceWallet: () -> Unit = {},
  onRequireLogin: () -> Unit = {},
  onLogoutConfirmed: () -> Unit = {},
  onBackClick: () -> Unit,
  onCheckConnection: () -> Unit,
  onStartDeposit: (amount: Int, method: String) -> Unit,
  onDismissCheckout: () -> Unit,
  onConsumePendingLaunch: () -> Unit,
  onLaunchUnavailable: (method: String) -> Unit,
  onVerifyPendingDeposit: () -> Unit,
  onSubmitWithdrawal: (amount: Int, bankName: String, accountNumber: String, accountName: String) -> Unit,
  onClearStatus: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var showLogoutConfirm by remember { mutableStateOf(false) }

  LaunchedEffect(isLoggedIn) {
    if (!isLoggedIn) {
      onRequireLogin()
    }
  }

  LaunchedEffect(isPlayStoreFunMode, isLoggedIn) {
    if (isLoggedIn && !isPlayStoreFunMode) {
      onCheckConnection()
      onAnnounceWallet()
    }
  }

  val amounts = remember { listOf(100, 200, 500, 1000) }
  val depositChannels = remember {
    listOf(
      DepositChannel(
        id = "opay_business",
        label = "OPay",
        subtitle = "Instant OPay Wallet",
        isPrimary = true,
        icon = Icons.Filled.AccountBalanceWallet,
      ),
      DepositChannel(
        id = "palmpay",
        label = "PalmPay",
        subtitle = "Instant PalmPay Wallet",
        isPrimary = false,
        icon = Icons.Filled.AccountBalanceWallet,
      ),
      DepositChannel(
        id = "moniepoint",
        label = "Moniepoint",
        subtitle = "Moniepoint Instant Pay",
        isPrimary = false,
        icon = Icons.Filled.AccountBalance,
      ),
      DepositChannel(
        id = "bank_transfer",
        label = "Bank Transfer",
        subtitle = "Any Nigerian Bank App",
        isPrimary = false,
        icon = Icons.Filled.SwapHoriz,
      ),
    )
  }
  val quickWithdrawBanks = remember { listOf("OPay", "PalmPay", "Moniepoint") }

  var selectedDepositAmount by remember { mutableStateOf<Int?>(null) }
  var selectedWithdrawAmount by remember { mutableStateOf<Int?>(null) }
  var customWithdrawAmountText by remember { mutableStateOf("") }
  var withdrawBankName by remember { mutableStateOf("") }
  var withdrawAccountNumber by remember { mutableStateOf("") }
  var withdrawAccountName by remember { mutableStateOf("") }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME && !isPlayStoreFunMode) {
        onVerifyPendingDeposit()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(walletState.pendingLaunch) {
    val launch = walletState.pendingLaunch ?: return@LaunchedEffect
    onConsumePendingLaunch()

    var launched = false
    val uriStr = launch.appIntentUri?.trim()
    if (!uriStr.isNullOrEmpty() && !uriStr.startsWith("http://") && !uriStr.startsWith("https://")) {
      runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        launched = true
      }
    }
    if (!launched && !launch.targetPackage.isNullOrBlank()) {
      runCatching {
        val pkgIntent = context.packageManager.getLaunchIntentForPackage(launch.targetPackage)
        if (pkgIntent != null) {
          pkgIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(pkgIntent)
          launched = true
        }
      }
    }
    if (!launched) {
      onLaunchUnavailable(launch.method)
    }
  }

  LaunchedEffect(walletState.statusMessage) {
    val message = walletState.statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(message)
    onClearStatus()
  }

  // Hidden in-app checkout container (no URL bar, no visible web link, no Paystack branding)
  val activeCheckoutUrl = walletState.activeCheckoutUrl
  if (!activeCheckoutUrl.isNullOrBlank() && activeCheckoutUrl.startsWith("https://")) {
    HiddenPaymentCheckoutDialog(
      checkoutUrl = activeCheckoutUrl,
      amount = walletState.pendingAmount,
      method = walletState.pendingMethod,
      onClose = onDismissCheckout,
    )
  }

  if (showLogoutConfirm) {
    LogoutConfirmDialog(
      onConfirmYes = {
        showLogoutConfirm = false
        onLogoutConfirmed()
      },
      onDismissNo = { showLogoutConfirm = false },
    )
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Wallet",
        onBackClick = onBackClick,
        actions = {
          SoundToggleIconButton(
            soundEnabled = soundEnabled,
            onToggle = onToggleSound,
          )
          LogoutIconButton(
            onClick = { showLogoutConfirm = true },
            modifier = Modifier.testTag("wallet_logout_button"),
          )
        },
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    NaijaFeltBackdrop {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        ) {
          // Balance Card
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardIvory,
            border = BorderStroke(1.5.dp, NaijaGold),
            shadowElevation = 6.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = if (isPlayStoreFunMode) "VIRTUAL COINS" else "YOUR BALANCE",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalPurple.copy(alpha = 0.75f),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = if (isPlayStoreFunMode) "${stats.balance} Coins" else "₦${stats.balance}",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = RoyalPurpleDeep,
                modifier = Modifier.testTag("wallet_balance_text"),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = RoyalPurple.copy(alpha = 0.08f),
              ) {
                Text(
                  text = if (isPlayStoreFunMode) {
                    "Fun Mode Edition — Virtual Coins Only"
                  } else {
                    "Owner Earnings: ₦${stats.ownerEarnings}"
                  },
                  style = MaterialTheme.typography.titleMedium,
                  color = NaijaGoldRich,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          if (isPlayStoreFunMode) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = RoyalPurple,
              border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.4f)),
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = "FUN MODE - Virtual Coins",
                  style = MaterialTheme.typography.titleMedium,
                  color = NaijaGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "This Play Store edition uses free virtual coins only for entertainment. No real-money deposits or cash withdrawals are enabled here.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = CrispWhite,
                )
              }
            }
          } else {
          // DEPOSIT SECTION
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = RoyalPurple,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.4f)),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "DEPOSIT - Choose Amount",
                  style = MaterialTheme.typography.titleMedium,
                  color = NaijaGold,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  ConnectionStatusBadge(
                    status = walletState.connectionStatus,
                    onRetry = onCheckConnection,
                  )
                  if (walletState.isLoading) {
                    CircularProgressIndicator(
                      color = NaijaGold,
                      strokeWidth = 2.5.dp,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              AmountGrid(
                amounts = amounts,
                selectedAmount = selectedDepositAmount,
                testTagPrefix = "deposit_button",
                onSelect = { amt ->
                  selectedDepositAmount = amt
                },
              )

              AnimatedVisibility(
                visible = selectedDepositAmount != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
              ) {
                val chosenAmount = selectedDepositAmount ?: 0
                Column(modifier = Modifier.padding(top = 16.dp)) {
                  Text(
                    text = "Tap Method to Pay ₦$chosenAmount Directly",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite,
                  )
                  Spacer(modifier = Modifier.height(10.dp))

                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    depositChannels.forEach { channel ->
                      ElevatedButton(
                        onClick = { onStartDeposit(chosenAmount, channel.id) },
                        enabled = !walletState.isLoading,
                        modifier = Modifier
                          .fillMaxWidth()
                          .testTag("deposit_bank_${channel.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.elevatedButtonColors(
                          containerColor = if (channel.isPrimary) NaijaGold else RoyalPurpleContainer,
                          contentColor = if (channel.isPrimary) RoyalPurpleDeep else CrispWhite,
                        ),
                        border = BorderStroke(
                          width = if (channel.isPrimary) 1.5.dp else 1.dp,
                          color = if (channel.isPrimary) CrispWhite else NaijaGold.copy(alpha = 0.25f),
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                              imageVector = channel.icon,
                              contentDescription = null,
                              tint = if (channel.isPrimary) RoyalPurpleDeep else NaijaGold,
                              modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                              Text(
                                text = "${channel.label} • ₦$chosenAmount",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (channel.isPrimary) RoyalPurpleDeep else CrispWhite,
                              )
                              Text(
                                text = channel.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (channel.isPrimary) {
                                  RoyalPurpleDeep.copy(alpha = 0.8f)
                                } else {
                                  MutedWhite
                                },
                              )
                            }
                          }
                          Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (channel.isPrimary) RoyalPurpleDeep else NaijaGold,
                          )
                        }
                      }
                    }
                  }

                  AnimatedVisibility(visible = walletState.pendingReference != null) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                      OutlinedButton(
                        onClick = onVerifyPendingDeposit,
                        enabled = !walletState.isLoading,
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(48.dp)
                          .testTag("verify_deposit_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, NaijaGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NaijaGold),
                      ) {
                        Text(
                          text = "Verify ₦${walletState.pendingAmount} Payment",
                          style = MaterialTheme.typography.labelLarge,
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          // WITHDRAW SECTION
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = RoyalPurple,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.4f)),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "WITHDRAW - Carry Money Go Bank",
                style = MaterialTheme.typography.titleMedium,
                color = NaijaGold,
              )
              Spacer(modifier = Modifier.height(10.dp))

              AmountGrid(
                amounts = amounts,
                selectedAmount = selectedWithdrawAmount,
                testTagPrefix = "withdraw_button",
                onSelect = { amt ->
                  selectedWithdrawAmount = amt
                  customWithdrawAmountText = amt.toString()
                },
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = customWithdrawAmountText,
                onValueChange = { input ->
                  val digits = input.filter { it.isDigit() }.take(6)
                  customWithdrawAmountText = digits
                  selectedWithdrawAmount = digits.toIntOrNull()
                },
                label = { Text("Type Your Own Amount (₦100 - ₦100,000)") },
                placeholder = { Text("100 to 100000", color = MutedWhite.copy(alpha = 0.6f)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = walletTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("withdraw_custom_amount_input"),
              )

              val parsedWithdrawAmount = customWithdrawAmountText.toIntOrNull() ?: selectedWithdrawAmount
              AnimatedVisibility(
                visible = parsedWithdrawAmount != null && parsedWithdrawAmount > 0,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
              ) {
                val withdrawAmt = parsedWithdrawAmount ?: 0
                Column(modifier = Modifier.padding(top = 16.dp)) {
                  Text(
                    text = "Enter Nigerian Bank / Wallet Details",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite,
                  )
                  Spacer(modifier = Modifier.height(8.dp))

                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    quickWithdrawBanks.forEach { walletName ->
                      FilterChip(
                        selected = withdrawBankName.equals(walletName, ignoreCase = true),
                        onClick = { withdrawBankName = walletName },
                        label = {
                          Text(
                            text = walletName,
                            style = MaterialTheme.typography.labelMedium,
                          )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                          containerColor = RoyalPurpleContainer,
                          labelColor = CrispWhite,
                          selectedContainerColor = NaijaGold,
                          selectedLabelColor = RoyalPurpleDeep,
                        ),
                        modifier = Modifier.testTag("withdraw_quick_bank_${walletName.lowercase()}"),
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  OutlinedTextField(
                    value = withdrawBankName,
                    onValueChange = { withdrawBankName = it },
                    label = { Text("Bank Name (e.g. OPay, PalmPay, Moniepoint, GTBank)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = walletTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("withdraw_bank_name_input"),
                  )

                  Spacer(modifier = Modifier.height(10.dp))

                  OutlinedTextField(
                    value = withdrawAccountNumber,
                    onValueChange = { input ->
                      withdrawAccountNumber = input.filter { it.isDigit() }.take(10)
                    },
                    label = { Text("Account Number (10 digits)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = walletTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("withdraw_account_number_input"),
                  )

                  Spacer(modifier = Modifier.height(10.dp))

                  OutlinedTextField(
                    value = withdrawAccountName,
                    onValueChange = { withdrawAccountName = it },
                    label = { Text("Account Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = walletTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("withdraw_account_name_input"),
                  )

                  if (!walletState.withdrawFeedback.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                      modifier = Modifier.fillMaxWidth(),
                      shape = RoundedCornerShape(10.dp),
                      color = if (walletState.withdrawFeedbackIsError) {
                        CardWhotCrimson.copy(alpha = 0.25f)
                      } else {
                        EmeraldFeltDark.copy(alpha = 0.85f)
                      },
                      border = BorderStroke(
                        1.dp,
                        if (walletState.withdrawFeedbackIsError) {
                          CardWhotCrimson.copy(alpha = 0.85f)
                        } else {
                          NaijaGold.copy(alpha = 0.65f)
                        },
                      ),
                    ) {
                      Text(
                        text = walletState.withdrawFeedback,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CrispWhite,
                        modifier = Modifier
                          .padding(horizontal = 12.dp, vertical = 10.dp)
                          .testTag("withdraw_feedback_text"),
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(14.dp))

                  Button(
                    onClick = {
                      val bank = withdrawBankName.trim()
                      val acctNo = withdrawAccountNumber.trim()
                      val acctName = withdrawAccountName.trim()
                      when {
                        withdrawAmt !in 100..100_000 -> scope.launch {
                          snackbarHostState.showSnackbar("Enter amount between ₦100 and ₦100,000.")
                        }
                        bank.isEmpty() -> scope.launch {
                          snackbarHostState.showSnackbar("Enter Bank Name.")
                        }
                        acctNo.length != 10 -> scope.launch {
                          snackbarHostState.showSnackbar("Wrong account number")
                        }
                        acctName.isEmpty() -> scope.launch {
                          snackbarHostState.showSnackbar("Enter Account Name.")
                        }
                        stats.balance < withdrawAmt -> scope.launch {
                          snackbarHostState.showSnackbar("Not enough balance")
                        }
                        else -> onSubmitWithdrawal(withdrawAmt, bank, acctNo, acctName)
                      }
                    },
                    enabled = !walletState.isLoading,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(52.dp)
                      .testTag("submit_withdraw_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = NaijaGold,
                      contentColor = RoyalPurpleDeep,
                    ),
                  ) {
                    Text(
                      text = if (walletState.isLoading) "Sending ₦$withdrawAmt..." else "Withdraw ₦$withdrawAmt",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.ExtraBold,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = EmeraldFeltDark.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.25f)),
          ) {
            Text(
              text = "Deposits & withdrawals verify securely with your payment server before updating balance. No secret keys or demo balances are stored in this app.",
              style = MaterialTheme.typography.bodySmall,
              color = MutedWhite,
              modifier = Modifier.padding(14.dp),
            )
          }
          }
        }
      }
    }
  }
}

@Composable
private fun ConnectionStatusBadge(
  status: ProviderConnectionStatus,
  onRetry: () -> Unit,
) {
  val (label, bgColor, textColor) = when (status) {
    ProviderConnectionStatus.CONNECTED -> Triple("CONNECTED", Color(0xFF1B5E20), Color(0xFFB9F6CA))
    ProviderConnectionStatus.CHECKING -> Triple("CHECKING", RoyalPurpleContainer, NaijaGoldSoft)
    ProviderConnectionStatus.DISCONNECTED -> Triple("SETUP NEEDED", Color(0xFF5D4037), NaijaGoldSoft)
    ProviderConnectionStatus.ERROR -> Triple("RETRY", Color(0xFF5D4037), NaijaGoldSoft)
  }
  Surface(
    onClick = onRetry,
    enabled = status != ProviderConnectionStatus.CONNECTED && status != ProviderConnectionStatus.CHECKING,
    shape = RoundedCornerShape(8.dp),
    color = bgColor,
    border = BorderStroke(1.dp, textColor.copy(alpha = 0.45f)),
    modifier = Modifier.testTag("deposit_connection_status"),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = textColor,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun HiddenPaymentCheckoutDialog(
  checkoutUrl: String,
  amount: Int,
  method: String?,
  onClose: () -> Unit,
) {
  val context = LocalContext.current
  val checkoutHint = remember(method) {
    when (method) {
      "moniepoint" -> "Tap Pay with Card, then pay with your Moniepoint card."
      "palmpay" -> "On next page, tap Pay with Bank, then choose PalmPay."
      "bank_transfer" -> "On next page, tap Pay with Bank, then choose your bank."
      else -> null
    }
  }
  Dialog(
    onDismissRequest = onClose,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxSize()
        .padding(12.dp),
      shape = RoundedCornerShape(18.dp),
      color = CardIvory,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = RoyalPurple) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Complete ₦$amount Deposit",
              style = MaterialTheme.typography.titleMedium,
              color = NaijaGold,
            )
            IconButton(
              onClick = onClose,
              modifier = Modifier.testTag("close_checkout_dialog_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = CrispWhite,
              )
            }
          }
        }

        if (checkoutHint != null) {
          Surface(
            color = NaijaGoldSoft,
            border = BorderStroke(1.dp, NaijaGoldRich.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = checkoutHint,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = RoyalPurpleDeep,
              modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("checkout_method_hint"),
            )
          }
        }

        AndroidView(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          factory = { ctx ->
            WebView(ctx).apply {
              CookieManager.getInstance().setAcceptCookie(true)
              CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
              settings.javaScriptEnabled = true
              settings.domStorageEnabled = true
              settings.javaScriptCanOpenWindowsAutomatically = true
              settings.setSupportMultipleWindows(false)
              settings.allowFileAccess = false
              settings.allowContentAccess = false
              webChromeClient = WebChromeClient()
              webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                  view: WebView?,
                  request: WebResourceRequest?,
                ): Boolean {
                  val url = request?.url ?: return false
                  val scheme = url.scheme?.lowercase()
                  if (scheme != null && scheme != "http" && scheme != "https") {
                    runCatching {
                      val intent = Intent(Intent.ACTION_VIEW, url).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                      }
                      context.startActivity(intent)
                    }
                    return true
                  }
                  return false
                }
              }
              loadUrl(checkoutUrl)
            }
          },
        )

        Surface(color = RoyalPurple) {
          Button(
            onClick = onClose,
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp)
              .height(48.dp)
              .testTag("done_verify_checkout_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaijaGold,
              contentColor = RoyalPurpleDeep,
            ),
          ) {
            Text(
              text = "I Have Paid - Verify ₦$amount",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AmountGrid(
  amounts: List<Int>,
  selectedAmount: Int?,
  testTagPrefix: String,
  onSelect: (Int) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    amounts.chunked(2).forEach { rowAmounts ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowAmounts.forEach { amt ->
          val isSelected = selectedAmount == amt
          Button(
            onClick = { onSelect(amt) },
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("${testTagPrefix}_$amt"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isSelected) NaijaGold else CardIvory,
              contentColor = RoyalPurpleDeep,
            ),
            border = if (isSelected) BorderStroke(2.dp, CrispWhite) else null,
          ) {
            Text(
              text = "₦$amt",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun walletTextFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedTextColor = CrispWhite,
  unfocusedTextColor = CrispWhite,
  focusedBorderColor = NaijaGold,
  unfocusedBorderColor = NaijaGold.copy(alpha = 0.45f),
  focusedLabelColor = NaijaGoldSoft,
  unfocusedLabelColor = MutedWhite,
  cursorColor = NaijaGold,
  focusedContainerColor = RoyalPurpleDeep.copy(alpha = 0.55f),
  unfocusedContainerColor = RoyalPurpleDeep.copy(alpha = 0.35f),
)
