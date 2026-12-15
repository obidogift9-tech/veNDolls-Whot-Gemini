package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlayerStats
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CardIvory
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
  val label: String,
  val subtitle: String,
  val icon: ImageVector,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
  stats: PlayerStats,
  onBackClick: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val amounts = remember { listOf(100, 200, 500, 1000) }
  val depositChannels = remember {
    listOf(
      DepositChannel("OPay", "Instant OPay Wallet", Icons.Filled.AccountBalanceWallet),
      DepositChannel("PalmPay", "Instant PalmPay App", Icons.Filled.AccountBalanceWallet),
      DepositChannel("Moniepoint", "Moniepoint Bank / App", Icons.Filled.AccountBalance),
      DepositChannel("Transfer", "Direct Bank Transfer", Icons.Filled.SwapHoriz),
      DepositChannel("Card", "Debit / ATM Card", Icons.Filled.CreditCard),
    )
  }
  val quickWithdrawBanks = remember { listOf("OPay", "PalmPay", "Moniepoint") }

  var selectedDepositAmount by remember { mutableStateOf<Int?>(null) }
  var selectedDepositBank by remember { mutableStateOf<String?>(null) }

  var selectedWithdrawAmount by remember { mutableStateOf<Int?>(null) }
  var withdrawBankName by remember { mutableStateOf("") }
  var withdrawAccountNumber by remember { mutableStateOf("") }
  var withdrawAccountName by remember { mutableStateOf("") }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(title = "Wallet", onBackClick = onBackClick)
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
                text = "YOUR BALANCE",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalPurple.copy(alpha = 0.75f),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "₦${stats.balance}",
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
                  text = "Owner Earnings (10%): ₦${stats.ownerEarnings}",
                  style = MaterialTheme.typography.titleMedium,
                  color = NaijaGoldRich,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          // DEPOSIT SECTION (SportyBet style)
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = RoyalPurple,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.4f)),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "DEPOSIT - Choose Amount",
                style = MaterialTheme.typography.titleMedium,
                color = NaijaGold,
              )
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
                Column(modifier = Modifier.padding(top = 16.dp)) {
                  Text(
                    text = "Choose Bank / Payment Method",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite,
                  )
                  Spacer(modifier = Modifier.height(10.dp))

                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    depositChannels.forEach { channel ->
                      val isSelected = selectedDepositBank == channel.label
                      ElevatedButton(
                        onClick = { selectedDepositBank = channel.label },
                        modifier = Modifier
                          .fillMaxWidth()
                          .testTag("deposit_bank_${channel.label.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.elevatedButtonColors(
                          containerColor = if (isSelected) NaijaGold else RoyalPurpleContainer,
                          contentColor = if (isSelected) RoyalPurpleDeep else CrispWhite,
                        ),
                        border = BorderStroke(
                          width = if (isSelected) 2.dp else 1.dp,
                          color = if (isSelected) CrispWhite else NaijaGold.copy(alpha = 0.25f),
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                          horizontal = 14.dp,
                          vertical = 12.dp,
                        ),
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
                              tint = if (isSelected) RoyalPurpleDeep else NaijaGold,
                              modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                              Text(
                                text = channel.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) RoyalPurpleDeep else CrispWhite,
                              )
                              Text(
                                text = channel.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) {
                                  RoyalPurpleDeep.copy(alpha = 0.78f)
                                } else {
                                  MutedWhite
                                },
                              )
                            }
                          }
                          if (isSelected) {
                            Icon(
                              imageVector = Icons.Filled.CheckCircle,
                              contentDescription = "Selected",
                              tint = RoyalPurpleDeep,
                              modifier = Modifier.size(22.dp),
                            )
                          }
                        }
                      }
                    }
                  }

                  AnimatedVisibility(
                    visible = selectedDepositBank != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                  ) {
                    val amount = selectedDepositAmount ?: 0
                    val bank = selectedDepositBank.orEmpty()
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                      Button(
                        onClick = {
                          scope.launch {
                            snackbarHostState.showSnackbar(
                              "Connect backend payment link to pay ₦$amount with $bank. No demo balance added."
                            )
                          }
                        },
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(52.dp)
                          .testTag("continue_pay_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                          containerColor = NaijaGold,
                          contentColor = RoyalPurpleDeep,
                        ),
                      ) {
                        Icon(
                          imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                          contentDescription = null,
                          modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text = "Continue to pay ₦$amount with $bank",
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.ExtraBold,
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
                },
              )

              AnimatedVisibility(
                visible = selectedWithdrawAmount != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
              ) {
                val withdrawAmt = selectedWithdrawAmount ?: 0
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

                  Spacer(modifier = Modifier.height(14.dp))

                  Button(
                    onClick = {
                      val bank = withdrawBankName.trim()
                      val acctNo = withdrawAccountNumber.trim()
                      val acctName = withdrawAccountName.trim()
                      scope.launch {
                        when {
                          bank.isEmpty() -> {
                            snackbarHostState.showSnackbar("Enter Bank Name.")
                          }
                          acctNo.length != 10 -> {
                            snackbarHostState.showSnackbar("Enter valid 10-digit Account Number.")
                          }
                          acctName.isEmpty() -> {
                            snackbarHostState.showSnackbar("Enter Account Name.")
                          }
                          stats.balance < withdrawAmt -> {
                            snackbarHostState.showSnackbar("Balance no reach (₦${stats.balance}).")
                          }
                          else -> {
                            snackbarHostState.showSnackbar(
                              "Connect backend payout API to send ₦$withdrawAmt to $bank ($acctNo - $acctName)."
                            )
                          }
                        }
                      }
                    },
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
                      text = "Withdraw ₦$withdrawAmt",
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
              text = "Deposits open your backend payment link for OPay, PalmPay, Moniepoint, Bank Transfer, or Card. Withdrawals support all Nigerian banks and wallets once connected to your backend payout server. No demo balance or secret keys are stored in this app.",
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
