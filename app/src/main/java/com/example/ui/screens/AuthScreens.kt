package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CardWhotCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep

@Composable
fun RegisterScreen(
  hasRegisteredAccount: Boolean,
  isBusy: Boolean,
  errorMessage: String?,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onClearError: () -> Unit,
  onRegister: (fullName: String, phone: String, pin: String, confirmPin: String) -> Unit,
  onGoToLogin: () -> Unit,
) {
  var fullName by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var pin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }

  LaunchedEffect(Unit) {
    onClearError()
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Register Account",
        actions = {
          SoundToggleIconButton(
            soundEnabled = soundEnabled,
            onToggle = onToggleSound,
          )
        },
      )
    },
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
            .widthIn(max = 520.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          AuthHeaderEmblem(subtitle = "Create your player account to save wallet & wins")

          Spacer(modifier = Modifier.height(16.dp))

          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = RoyalPurple,
            border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.45f)),
            shadowElevation = 6.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              OutlinedTextField(
                value = fullName,
                onValueChange = {
                  fullName = it
                  if (errorMessage != null) onClearError()
                },
                label = { Text("Full Name") },
                leadingIcon = {
                  Icon(Icons.Filled.Person, contentDescription = null, tint = NaijaGold)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = authTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("register_name_input"),
              )

              OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                  phone = input.filter { it.isDigit() }.take(11)
                  if (errorMessage != null) onClearError()
                },
                label = { Text("Phone Number (Nigeria, 11 digits)") },
                placeholder = { Text("e.g. 08012345678", color = MutedWhite.copy(alpha = 0.6f)) },
                leadingIcon = {
                  Icon(Icons.Filled.Phone, contentDescription = null, tint = NaijaGold)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = authTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("register_phone_input"),
              )

              OutlinedTextField(
                value = pin,
                onValueChange = { input ->
                  pin = input.filter { it.isDigit() }.take(4)
                  if (errorMessage != null) onClearError()
                },
                label = { Text("Create 4-digit PIN") },
                leadingIcon = {
                  Icon(Icons.Filled.Lock, contentDescription = null, tint = NaijaGold)
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                colors = authTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("register_pin_input"),
              )

              OutlinedTextField(
                value = confirmPin,
                onValueChange = { input ->
                  confirmPin = input.filter { it.isDigit() }.take(4)
                  if (errorMessage != null) onClearError()
                },
                label = { Text("Confirm PIN") },
                leadingIcon = {
                  Icon(Icons.Filled.Lock, contentDescription = null, tint = NaijaGold)
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                colors = authTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("register_confirm_pin_input"),
              )

              if (!errorMessage.isNullOrBlank()) {
                AuthErrorBanner(
                  message = errorMessage,
                  testTag = "register_error_text",
                )
              }

              Button(
                onClick = { onRegister(fullName, phone, pin, confirmPin) },
                enabled = !isBusy,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("register_submit_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = NaijaGold,
                  contentColor = RoyalPurpleDeep,
                ),
              ) {
                if (isBusy) {
                  CircularProgressIndicator(
                    color = RoyalPurpleDeep,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp),
                  )
                } else {
                  Text(
                    text = "Register",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }
              }

              if (hasRegisteredAccount) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.Center,
                ) {
                  TextButton(
                    onClick = onGoToLogin,
                    modifier = Modifier
                      .height(48.dp)
                      .testTag("go_to_login_button"),
                  ) {
                    Text(
                      text = "Already have an account? Login",
                      color = NaijaGoldSoft,
                      style = MaterialTheme.typography.labelLarge,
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

@Composable
fun LoginScreen(
  isBusy: Boolean,
  errorMessage: String?,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onClearError: () -> Unit,
  onLogin: (phone: String, pin: String) -> Unit,
  onGoToRegister: () -> Unit,
) {
  var phone by remember { mutableStateOf("") }
  var pin by remember { mutableStateOf("") }

  LaunchedEffect(Unit) {
    onClearError()
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Login",
        actions = {
          SoundToggleIconButton(
            soundEnabled = soundEnabled,
            onToggle = onToggleSound,
          )
        },
      )
    },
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
            .widthIn(max = 520.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          AuthHeaderEmblem(subtitle = "Login with your 11-digit phone and 4-digit PIN")

          Spacer(modifier = Modifier.height(16.dp))

          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = RoyalPurple,
            border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.45f)),
            shadowElevation = 6.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                  phone = input.filter { it.isDigit() }.take(11)
                  if (errorMessage != null) onClearError()
                },
                label = { Text("Phone Number") },
                placeholder = { Text("e.g. 08012345678", color = MutedWhite.copy(alpha = 0.6f)) },
                leadingIcon = {
                  Icon(Icons.Filled.Phone, contentDescription = null, tint = NaijaGold)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = authTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("login_phone_input"),
              )

              OutlinedTextField(
                value = pin,
                onValueChange = { input ->
                  pin = input.filter { it.isDigit() }.take(4)
                  if (errorMessage != null) onClearError()
                },
                label = { Text("4-digit PIN") },
                leadingIcon = {
                  Icon(Icons.Filled.Lock, contentDescription = null, tint = NaijaGold)
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                colors = authTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("login_pin_input"),
              )

              if (!errorMessage.isNullOrBlank()) {
                AuthErrorBanner(
                  message = errorMessage,
                  testTag = "login_error_text",
                )
              }

              Button(
                onClick = { onLogin(phone, pin) },
                enabled = !isBusy,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("login_submit_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = NaijaGold,
                  contentColor = RoyalPurpleDeep,
                ),
              ) {
                if (isBusy) {
                  CircularProgressIndicator(
                    color = RoyalPurpleDeep,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp),
                  )
                } else {
                  Text(
                    text = "Login",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
              ) {
                TextButton(
                  onClick = onGoToRegister,
                  modifier = Modifier
                    .height(48.dp)
                    .testTag("new_here_register_button"),
                ) {
                  Text(
                    text = "New here? Register",
                    color = NaijaGold,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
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

@Composable
fun LogoutConfirmDialog(
  onConfirmYes: () -> Unit,
  onDismissNo: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismissNo,
    containerColor = RoyalPurple,
    title = {
      Text(
        text = "Logout",
        style = MaterialTheme.typography.headlineSmall,
        color = NaijaGold,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Text(
        text = "Are you sure you want to logout?",
        style = MaterialTheme.typography.bodyLarge,
        color = CrispWhite,
      )
    },
    dismissButton = {
      TextButton(
        onClick = onDismissNo,
        modifier = Modifier
          .height(48.dp)
          .testTag("confirm_logout_no"),
      ) {
        Text(
          text = "No",
          color = CrispWhite,
          style = MaterialTheme.typography.labelLarge,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirmYes,
        colors = ButtonDefaults.buttonColors(
          containerColor = NaijaGold,
          contentColor = RoyalPurpleDeep,
        ),
        modifier = Modifier
          .height(48.dp)
          .testTag("confirm_logout_yes"),
      ) {
        Text(
          text = "Yes",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    },
  )
}

@Composable
private fun AuthHeaderEmblem(subtitle: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Image(
      painter = painterResource(id = R.drawable.whot_launcher_emblem_1796797971699),
      contentDescription = stringResource(R.string.app_name),
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(84.dp)
        .clip(RoundedCornerShape(18.dp))
        .border(2.dp, NaijaGold.copy(alpha = 0.75f), RoundedCornerShape(18.dp)),
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = stringResource(R.string.app_name),
      style = MaterialTheme.typography.headlineMedium,
      color = NaijaGold,
      fontWeight = FontWeight.ExtraBold,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = CrispWhite.copy(alpha = 0.9f),
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun AuthErrorBanner(
  message: String,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = CardWhotCrimson.copy(alpha = 0.22f),
    border = BorderStroke(1.dp, CardWhotCrimson.copy(alpha = 0.8f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = CrispWhite,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .testTag(testTag),
    )
  }
}

@Composable
private fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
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
