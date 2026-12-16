package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.StakeTier
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import kotlinx.coroutines.launch

@Composable
fun StakeScreen(
  balance: Int,
  isPlayStoreFunMode: Boolean = false,
  isLoggedIn: Boolean = true,
  onRequireLogin: () -> Unit = {},
  onBackClick: () -> Unit,
  onSelectStake: (Int) -> Unit,
  onOpenWallet: () -> Unit,
) {
  val stakes = remember(isPlayStoreFunMode) {
    if (isPlayStoreFunMode) {
      listOf(StakeTier(0))
    } else {
      listOf(0, 100, 200, 500, 1000).map(::StakeTier)
    }
  }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = stringResource(R.string.stake_screen_title),
        onBackClick = onBackClick,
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
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = CardIvory,
            shadowElevation = 4.dp,
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (isPlayStoreFunMode) "Virtual Coins" else "Your Balance",
                  style = MaterialTheme.typography.titleMedium,
                  color = RoyalPurple,
                )
                Text(
                  text = if (isPlayStoreFunMode) "$balance Coins" else "₦$balance",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 22.sp,
                  color = RoyalPurpleDeep,
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = if (isPlayStoreFunMode) {
                  "Fun Mode: Virtual coins only. Free to play vs Computer."
                } else {
                  "Owner Commission: 10% for ALL games.\nIf you win, you take Pot minus 10%."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = RoyalPurpleDeep.copy(alpha = 0.85f),
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          stakes.forEach { tier ->
            val canAfford = tier.isFree || balance >= tier.amount
            ElevatedButton(
              onClick = {
                if (!tier.isFree && !isLoggedIn) {
                  onRequireLogin()
                } else if (!canAfford) {
                  scope.launch {
                    val result = snackbarHostState.showSnackbar(
                      message = "Balance no reach. Go Wallet - Deposit first.",
                      actionLabel = "Wallet",
                      duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                      onOpenWallet()
                    }
                  }
                } else {
                  onSelectStake(tier.amount)
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("stake_option_${tier.amount}"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.elevatedButtonColors(
                containerColor = if (tier.isFree) NaijaGold else CrispWhite,
                contentColor = RoyalPurpleDeep,
              ),
              border = if (canAfford) {
                BorderStroke(1.5.dp, if (tier.isFree) RoyalPurple else NaijaGold.copy(alpha = 0.6f))
              } else {
                BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
              },
              elevation = ButtonDefaults.elevatedButtonElevation(
                defaultElevation = if (canAfford) 4.dp else 1.dp,
              ),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            ) {
              if (tier.isFree) {
                Column(modifier = Modifier.fillMaxWidth()) {
                  Text(
                    text = if (isPlayStoreFunMode) "FUN MODE - Virtual Coins" else "FREE - Win ₦0",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalPurpleDeep,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "For Fun + Leaderboard",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalPurpleDeep.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "Stake ₦${tier.amount}",
                      style = MaterialTheme.typography.titleLarge,
                      color = RoyalPurpleDeep,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "Pot ₦${tier.pot} • Owner 10% ₦${tier.ownerCommission}",
                      style = MaterialTheme.typography.bodySmall,
                      color = RoyalPurple.copy(alpha = 0.8f),
                    )
                  }
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (canAfford) RoyalPurple else Color.Gray.copy(alpha = 0.35f),
                  ) {
                    Text(
                      text = "Win ₦${tier.winnerPayout}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                      color = if (canAfford) NaijaGoldSoft else RoyalPurpleDeep,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
