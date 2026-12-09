package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuthUiState
import com.example.data.CurrencyRegistry
import com.example.ui.MainViewModel
import com.example.ui.components.GoogleLogoIcon
import com.example.ui.components.ModernLoadingIndicator
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JadePrimary
import com.example.ui.theme.MaterialThemeColors
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.WarningRed
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  val authState by viewModel.authState.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val isSyncing by viewModel.isSyncing.collectAsState()
  val currentThemeColors = MaterialThemeColors

  var showDutyTimeDialog by remember { mutableStateOf(false) }

  var emailInput by remember { mutableStateOf("") }
  var passwordInput by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  // Salary configuration fields
  var currencyInput by remember(settings.currency) { mutableStateOf(settings.currency) }
  var showWorldwideCurrencyDialog by remember { mutableStateOf(false) }
  var currencySearchQuery by remember { mutableStateOf("") }
  var autoDetectedCountryName by remember { mutableStateOf<String?>(null) }

  var baseSalaryInput by remember(settings.baseSalary) {
    mutableStateOf(if (settings.baseSalary > 0) String.format("%.3f", settings.baseSalary) else "")
  }
  var targetOrdersInput by remember(settings.targetOrders) {
    mutableStateOf(settings.targetOrders.toString())
  }
  var maxOrdersInput by remember(settings.maxOrders) {
    mutableStateOf(settings.maxOrders.toString())
  }
  var normalCommInput by remember(settings.normalComm) {
    mutableStateOf(settings.normalComm.toString())
  }
  var extraCommInput by remember(settings.extraComm) {
    mutableStateOf(settings.extraComm.toString())
  }
  var dailyEarningsGoalInput by remember(settings.dailyEarningsGoal) {
    mutableStateOf(if (settings.dailyEarningsGoal > 0) String.format("%.3f", settings.dailyEarningsGoal) else "15.000")
  }

  var showClearConfirmDialog by remember { mutableStateOf(false) }

  val cardBorderStroke = BorderStroke(
    1.dp,
    if (currentThemeColors.isDark) currentThemeColors.cardBorder else Color(0xFFE2E8F0)
  )
  val cardElevation = CardDefaults.cardElevation(
    defaultElevation = if (currentThemeColors.isDark) 0.dp else 2.dp
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(currentThemeColors.backgroundDark)
  ) {
    // Soft Top-Right Decorative Circle matching Screenshot 2
    Box(
      modifier = Modifier
        .size(160.dp)
        .align(Alignment.TopEnd)
        .offset(x = 34.dp, y = (-26).dp)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(
              currentThemeColors.primary.copy(alpha = 0.55f),
              currentThemeColors.accent.copy(alpha = 0.25f),
              Color.Transparent
            )
          )
        )
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .verticalScroll(rememberScrollState())
        .imePadding()
        .padding(horizontal = 16.dp)
        .padding(bottom = 115.dp)
    ) {
      Spacer(modifier = Modifier.height(14.dp))

      // ==========================================
      // Header Title: Settings
      // ==========================================
      Text(
        text = "Settings",
        fontSize = 28.sp,
        fontWeight = FontWeight.Black,
        color = currentThemeColors.textPrimary,
        letterSpacing = (-0.5).sp
      )
      Text(
        text = "Manage your preferences and data",
        fontSize = 13.sp,
        color = currentThemeColors.textSecondary
      )

      Spacer(modifier = Modifier.height(20.dp))

      // ==========================================
      // 1. LIFETIME CLOUD BACKUP
      // ==========================================
      Text(
        text = "LIFETIME CLOUD BACKUP",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = currentThemeColors.textSecondary,
        letterSpacing = 0.6.sp
      )
      Spacer(modifier = Modifier.height(8.dp))

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("card_cloud_backup"),
        colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
        shape = RoundedCornerShape(18.dp),
        elevation = cardElevation,
        border = cardBorderStroke
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
        ) {
          when (val currentAuth = authState) {
            is AuthUiState.LoggedOut -> {
              Text(
                text = "Not Logged In. Data is at risk!",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = WarningRed,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
              )

              Spacer(modifier = Modifier.height(14.dp))

              if (isSyncing) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                  contentAlignment = Alignment.Center
                ) {
                  ModernLoadingIndicator(size = 44.dp, message = "Connecting to Cloud...")
                }
              } else {
                // Underlined Email Address input
                SimpleUnderlinedInput(
                  value = emailInput,
                  onValueChange = { emailInput = it },
                  placeholder = "Email Address",
                  keyboardType = KeyboardType.Email,
                  testTag = "input_auth_email"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Underlined Password input
                SimpleUnderlinedInput(
                  value = passwordInput,
                  onValueChange = { passwordInput = it },
                  placeholder = "Password (Min 6 chars)",
                  keyboardType = KeyboardType.Password,
                  isPassword = true,
                  passwordVisible = passwordVisible,
                  onTogglePassword = { passwordVisible = !passwordVisible },
                  testTag = "input_auth_password"
                )

                Spacer(modifier = Modifier.height(18.dp))

                // [ LOG IN ]  [ SIGN UP ] buttons matching Screenshot 2
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  Button(
                    onClick = { viewModel.login(emailInput, passwordInput) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (currentThemeColors.isDark) Color(0xFF1E293B) else Color(0xFFE5E7EB),
                      contentColor = currentThemeColors.textPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .height(44.dp)
                      .testTag("btn_auth_login")
                  ) {
                    Text(
                      text = "LOG IN",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      letterSpacing = 0.5.sp
                    )
                  }

                  Button(
                    onClick = { viewModel.signup(emailInput, passwordInput) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = currentThemeColors.primary,
                      contentColor = if (currentThemeColors.isDark) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .height(44.dp)
                      .testTag("btn_auth_signup")
                  ) {
                    Text(
                      text = "SIGN UP",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      letterSpacing = 0.5.sp
                    )
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                  text = "Forgot Password? Tap Here",
                  fontSize = 12.sp,
                  color = currentThemeColors.primary,
                  fontWeight = FontWeight.SemiBold,
                  textAlign = TextAlign.Center,
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.forgotPassword(emailInput) }
                    .padding(vertical = 4.dp)
                    .testTag("btn_forgot_password")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Clean Google Sign-In option
                OutlinedButton(
                  onClick = { viewModel.signInWithGoogle(context) },
                  shape = RoundedCornerShape(10.dp),
                  border = cardBorderStroke,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("btn_google_signin")
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    GoogleLogoIcon(size = 16.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "Continue with Google",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = currentThemeColors.textPrimary
                    )
                  }
                }
              }
            }

            is AuthUiState.LoggedIn -> {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.CloudDone,
                  contentDescription = null,
                  tint = ProfitGreen,
                  modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Cloud Backup Active",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfitGreen
                  )
                  Text(
                    text = currentAuth.email,
                    fontSize = 12.5.sp,
                    color = currentThemeColors.textSecondary
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Button(
                  onClick = { viewModel.syncCloudData() },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = currentThemeColors.primary,
                    contentColor = if (currentThemeColors.isDark) Color.Black else Color.White
                  ),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("btn_sync_now")
                ) {
                  Icon(imageVector = Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("SYNC NOW", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                  onClick = { viewModel.logout() },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = WarningRed,
                    contentColor = Color.White
                  ),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("btn_logout")
                ) {
                  Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("LOG OUT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ==========================================
      // 2. NIGHT MODE (DARK) CARD
      // ==========================================
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("card_night_mode"),
        colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
        shape = RoundedCornerShape(18.dp),
        elevation = cardElevation,
        border = cardBorderStroke
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (currentThemeColors.isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
              contentAlignment = Alignment.Center
            ) {
              Text(text = "🌙", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
              Text(
                text = "Night Mode (Dark)",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = currentThemeColors.textPrimary
              )
              Text(
                text = "Reduce eye strain in low light",
                fontSize = 11.5.sp,
                color = currentThemeColors.textSecondary
              )
            }
          }

          Switch(
            checked = settings.isDarkMode,
            onCheckedChange = { isDark -> viewModel.setDarkMode(isDark) },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = currentThemeColors.primary
            ),
            modifier = Modifier.testTag("switch_dark_mode")
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // ==========================================
      // 3. SALARY CONFIGURATION
      // ==========================================
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(text = "💳", fontSize = 16.sp)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Salary Configuration",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = currentThemeColors.textPrimary
          )
        }

        Text(
          text = autoDetectedCountryName ?: "Auto-Detect 🌍",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = currentThemeColors.primary,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable {
              val detected = viewModel.detectAndApplyCurrency()
              currencyInput = detected.currencyCode
              autoDetectedCountryName = "${detected.flagEmoji} ${detected.countryName}"
              scope.launch {
                viewModel.showSnackbar("🌍 Detected ${detected.flagEmoji} ${detected.countryName} (${detected.currencyCode})")
              }
            }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("btn_auto_detect_currency")
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("card_salary_config"),
        colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
        shape = RoundedCornerShape(18.dp),
        elevation = cardElevation,
        border = cardBorderStroke
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
        ) {
          val resolvedCurrency = remember(currencyInput) { CurrencyRegistry.resolveCurrency(currencyInput) }

          // Row 1: Currency & Base Salary
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            Column(
              modifier = Modifier
                .weight(0.9f)
                .clickable { showWorldwideCurrencyDialog = true }
            ) {
              Text("Currency", fontSize = 11.5.sp, color = currentThemeColors.textSecondary)
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = resolvedCurrency.flagEmoji, fontSize = 15.sp)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = currencyInput,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = currentThemeColors.textPrimary
                  )
                }
                Icon(
                  imageVector = Icons.Default.KeyboardArrowDown,
                  contentDescription = null,
                  tint = currentThemeColors.textMuted,
                  modifier = Modifier.size(16.dp)
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              HorizontalDivider(color = currentThemeColors.dividerColor, thickness = 1.dp)
            }

            Column(modifier = Modifier.weight(1.3f)) {
              Text("Base Salary", fontSize = 11.5.sp, color = currentThemeColors.textSecondary)
              Spacer(modifier = Modifier.height(6.dp))
              SimpleUnderlinedInput(
                value = baseSalaryInput,
                onValueChange = { baseSalaryInput = it },
                placeholder = "0.000",
                keyboardType = KeyboardType.Decimal,
                testTag = "input_base_salary"
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Row 2: Target Orders & Max Orders
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Target Orders", fontSize = 11.5.sp, color = currentThemeColors.textSecondary)
              Spacer(modifier = Modifier.height(6.dp))
              SimpleUnderlinedInput(
                value = targetOrdersInput,
                onValueChange = { targetOrdersInput = it.filter { c -> c.isDigit() } },
                placeholder = "400",
                keyboardType = KeyboardType.Number,
                testTag = "input_target_orders"
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text("Max Orders", fontSize = 11.5.sp, color = currentThemeColors.textSecondary)
              Spacer(modifier = Modifier.height(6.dp))
              SimpleUnderlinedInput(
                value = maxOrdersInput,
                onValueChange = { maxOrdersInput = it.filter { c -> c.isDigit() } },
                placeholder = "400",
                keyboardType = KeyboardType.Number,
                testTag = "input_max_orders"
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Row 3: Normal Comm & Extra Comm
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Normal Comm.", fontSize = 11.5.sp, color = currentThemeColors.textSecondary)
              Spacer(modifier = Modifier.height(6.dp))
              SimpleUnderlinedInput(
                value = normalCommInput,
                onValueChange = { normalCommInput = it },
                placeholder = "0.5",
                keyboardType = KeyboardType.Decimal,
                testTag = "input_normal_comm"
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text("Extra Comm.", fontSize = 11.5.sp, color = currentThemeColors.textSecondary)
              Spacer(modifier = Modifier.height(6.dp))
              SimpleUnderlinedInput(
                value = extraCommInput,
                onValueChange = { extraCommInput = it },
                placeholder = "0.8",
                keyboardType = KeyboardType.Decimal,
                testTag = "input_extra_comm"
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Row 4: Daily Earnings Goal
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "Daily Earnings Goal (${currencyInput.ifBlank { "K.D" }})",
              fontSize = 11.5.sp,
              color = currentThemeColors.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            SimpleUnderlinedInput(
              value = dailyEarningsGoalInput,
              onValueChange = { dailyEarningsGoalInput = it },
              placeholder = "15.000",
              keyboardType = KeyboardType.Decimal,
              testTag = "input_daily_earnings_goal"
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // ==========================================
      // 4. PREMIUM THEMES (Matches Screenshot 2 clean pill cards)
      // ==========================================
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(text = "🎨", fontSize = 16.sp)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Premium Themes",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = currentThemeColors.textPrimary
          )
        }

        Text(
          text = "All Themes ›",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = currentThemeColors.primary,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { viewModel.openThemeStudio() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("btn_open_theme_studio")
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        SimpleThemeChip(
          name = "Neon Cyan",
          color = CyanPrimary,
          isSelected = settings.selectedTheme == "Neon Cyan",
          onClick = { viewModel.updateTheme("Neon Cyan") }
        )
        SimpleThemeChip(
          name = "Mid Purple",
          color = PurplePrimary,
          isSelected = settings.selectedTheme == "Mid Purple",
          onClick = { viewModel.updateTheme("Mid Purple") }
        )
        SimpleThemeChip(
          name = "Luxury Gold",
          color = GoldPrimary,
          isSelected = settings.selectedTheme == "Luxury Gold",
          onClick = { viewModel.updateTheme("Luxury Gold") }
        )
        SimpleThemeChip(
          name = "Glass Neo",
          color = Color(0xFF00B4D8),
          isSelected = settings.selectedTheme == "Glass Neo",
          onClick = { viewModel.updateTheme("Glass Neo") }
        )
        SimpleThemeChip(
          name = "Imperial Jade",
          color = JadePrimary,
          isSelected = settings.selectedTheme == "Imperial Jade",
          onClick = { viewModel.updateTheme("Imperial Jade") }
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // ==========================================
      // 5. NOTIFICATIONS & DATA
      // ==========================================
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "🔔", fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Notifications & Data",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = currentThemeColors.textPrimary
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("card_duty_reminder"),
        colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
        shape = RoundedCornerShape(18.dp),
        elevation = cardElevation,
        border = cardBorderStroke
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
          // Auto Midnight Reminder
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Auto Midnight Reminder",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = currentThemeColors.primary
              )
              Text(
                text = "Get reminded automatically at midnight",
                fontSize = 11.5.sp,
                color = currentThemeColors.textSecondary
              )
            }

            Switch(
              checked = settings.autoMidnightReminder,
              onCheckedChange = { isChecked -> viewModel.updateAutoMidnightReminder(isChecked) },
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = currentThemeColors.primary
              ),
              modifier = Modifier.testTag("switch_midnight_reminder")
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          HorizontalDivider(color = currentThemeColors.dividerColor, thickness = 1.dp)
          Spacer(modifier = Modifier.height(10.dp))

          // Duty / Shift End Reminder
          val formattedHour = if (settings.dutyEndHour == 0) 12 else if (settings.dutyEndHour > 12) settings.dutyEndHour - 12 else settings.dutyEndHour
          val amPm = if (settings.dutyEndHour >= 12) "PM" else "AM"
          val formattedTime = String.format("%02d:%02d %s", formattedHour, settings.dutyEndMinute, amPm)

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(
              modifier = Modifier
                .weight(1f)
                .clickable { showDutyTimeDialog = true }
            ) {
              Text(
                text = "Shift End Reminder ($formattedTime)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = currentThemeColors.textPrimary
              )
              Text(
                text = "Tap to change time • Log deliveries & tips",
                fontSize = 11.5.sp,
                color = currentThemeColors.textSecondary
              )
            }

            Switch(
              checked = settings.dutyEndReminderEnabled,
              onCheckedChange = { isChecked ->
                viewModel.updateDutyEndReminder(isChecked, settings.dutyEndHour, settings.dutyEndMinute)
              },
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = currentThemeColors.primary
              ),
              modifier = Modifier.testTag("switch_duty_reminder")
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // [ EXPORT DATA ]  [ CLEAR DATA ] Buttons matching Screenshot 2
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Button(
          onClick = {
            scope.launch {
              val csvContent = viewModel.exportAllDataCsv()
              val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, csvContent)
                type = "text/csv"
              }
              context.startActivity(Intent.createChooser(sendIntent, "Export Order Records"))
            }
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (currentThemeColors.isDark) Color(0xFF1E293B) else Color(0xFFE5E7EB),
            contentColor = currentThemeColors.textPrimary
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(46.dp)
            .testTag("btn_export_data")
        ) {
          Text(text = "EXPORT DATA", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 0.5.sp)
        }

        Button(
          onClick = { showClearConfirmDialog = true },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (currentThemeColors.isDark) WarningRed.copy(alpha = 0.25f) else Color(0xFFFEE2E2),
            contentColor = WarningRed
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(46.dp)
            .testTag("btn_clear_data")
        ) {
          Text(text = "CLEAR DATA", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 0.5.sp)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ==========================================
      // 6. SAVE CONFIGURATION CTA BUTTON matching Screenshot 2
      // ==========================================
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .shadow(
            elevation = 6.dp,
            shape = RoundedCornerShape(14.dp),
            ambientColor = Color(0xFF7C3AED).copy(alpha = 0.35f)
          )
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.horizontalGradient(
              listOf(Color(0xFF8B5CF6), Color(0xFF6366F1))
            )
          )
          .clickable {
            viewModel.saveFullConfiguration(
              settings.copy(
                currency = currencyInput.trim().ifBlank { "K.D" },
                baseSalary = baseSalaryInput.replace(",", ".").toDoubleOrNull() ?: 0.0,
                targetOrders = targetOrdersInput.toIntOrNull() ?: 400,
                maxOrders = maxOrdersInput.toIntOrNull() ?: 400,
                normalComm = normalCommInput.replace(",", ".").toDoubleOrNull() ?: 0.5,
                extraComm = extraCommInput.replace(",", ".").toDoubleOrNull() ?: 0.8,
                dailyEarningsGoal = dailyEarningsGoalInput.replace(",", ".").toDoubleOrNull() ?: 15.0
              )
            )
          }
          .testTag("btn_save_configuration"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "SAVE CONFIGURATION",
          fontSize = 14.5.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
          letterSpacing = 0.6.sp
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      // ==========================================
      // 7. APP VERSION & SELF-UPDATE CARD (Compact)
      // ==========================================
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("card_self_update"),
        colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
        shape = RoundedCornerShape(16.dp),
        elevation = cardElevation,
        border = cardBorderStroke
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Order Tracker",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = currentThemeColors.textPrimary
            )
            Text(
              text = "Version ${viewModel.updateManager.currentVersionName} (Build ${viewModel.updateManager.currentVersionCode})",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = ProfitGreen
            )
          }

          Button(
            onClick = { viewModel.openUpdateCenter() },
            colors = ButtonDefaults.buttonColors(
              containerColor = currentThemeColors.primary,
              contentColor = if (currentThemeColors.isDark) Color.Black else Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("btn_check_updates")
          ) {
            Icon(imageVector = Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Updates", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }

  // Shift Finish Time Picker Dialog
  if (showDutyTimeDialog) {
    var tempHour by remember { mutableStateOf(settings.dutyEndHour) }
    var tempMinute by remember { mutableStateOf(settings.dutyEndMinute) }

    AlertDialog(
      onDismissRequest = { showDutyTimeDialog = false },
      title = {
        Text("Shift Finish Time", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = currentThemeColors.textPrimary)
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "Select when your delivery duty ends to receive the reminder:",
            fontSize = 12.sp,
            color = currentThemeColors.textSecondary
          )
          Spacer(modifier = Modifier.height(16.dp))

          val displayHour = if (tempHour == 0) 12 else if (tempHour > 12) tempHour - 12 else tempHour
          val isPm = tempHour >= 12

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("HOUR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = currentThemeColors.textMuted)
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { tempHour = (tempHour - 1 + 24) % 24 }) {
                  Text("▼", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary)
                }
                Text(
                  text = "%02d".format(displayHour),
                  fontSize = 22.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = currentThemeColors.primary
                )
                IconButton(onClick = { tempHour = (tempHour + 1) % 24 }) {
                  Text("▲", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary)
                }
              }
            }

            Text(":", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("MIN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = currentThemeColors.textMuted)
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { tempMinute = (tempMinute - 15 + 60) % 60 }) {
                  Text("▼", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary)
                }
                Text(
                  text = "%02d".format(tempMinute),
                  fontSize = 22.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = currentThemeColors.primary
                )
                IconButton(onClick = { tempMinute = (tempMinute + 15) % 60 }) {
                  Text("▲", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary)
                }
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = currentThemeColors.primary.copy(alpha = 0.15f),
              modifier = Modifier.clickable {
                tempHour = if (tempHour >= 12) tempHour - 12 else tempHour + 12
              }
            ) {
              Text(
                text = if (isPm) "PM" else "AM",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = currentThemeColors.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.updateDutyEndReminder(enabled = true, hour = tempHour, minute = tempMinute)
            showDutyTimeDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = currentThemeColors.primary, contentColor = Color.White)
        ) {
          Text("Set Reminder", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDutyTimeDialog = false }) {
          Text("Cancel", color = currentThemeColors.textSecondary)
        }
      },
      containerColor = currentThemeColors.cardBackground
    )
  }

  // Clear Data Confirmation Dialog
  if (showClearConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showClearConfirmDialog = false },
      title = { Text("Clear All Records?", fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary) },
      text = {
        Text(
          "This will permanently remove all orders, tips, and gas expense records. This action cannot be undone.",
          color = currentThemeColors.textSecondary
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.clearAllData()
            showClearConfirmDialog = false
          }
        ) {
          Text("Yes, Clear All", color = WarningRed, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirmDialog = false }) {
          Text("Cancel", color = currentThemeColors.textSecondary)
        }
      },
      containerColor = currentThemeColors.cardBackground
    )
  }

  // Worldwide Currency Selection Dialog
  if (showWorldwideCurrencyDialog) {
    val filteredCurrencies = remember(currencySearchQuery) {
      if (currencySearchQuery.isBlank()) {
        CurrencyRegistry.WORLD_CURRENCIES
      } else {
        CurrencyRegistry.WORLD_CURRENCIES.filter {
          it.countryName.contains(currencySearchQuery, ignoreCase = true) ||
            it.currencyCode.contains(currencySearchQuery, ignoreCase = true) ||
            it.currencyName.contains(currencySearchQuery, ignoreCase = true) ||
            it.symbol.contains(currencySearchQuery, ignoreCase = true)
        }
      }
    }

    AlertDialog(
      onDismissRequest = {
        showWorldwideCurrencyDialog = false
        currencySearchQuery = ""
      },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(text = "🌍", fontSize = 20.sp)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Select Country & Currency",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = currentThemeColors.textPrimary
          )
        }
      },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
        ) {
          OutlinedTextField(
            value = currencySearchQuery,
            onValueChange = { currencySearchQuery = it },
            placeholder = { Text("Search country or currency...", color = currentThemeColors.textMuted, fontSize = 12.sp) },
            leadingIcon = {
              Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = currentThemeColors.textSecondary, modifier = Modifier.size(18.dp))
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = if (currentThemeColors.isDark) Color(0xFF0F172A) else Color(0xFFF1F5F9),
              unfocusedContainerColor = if (currentThemeColors.isDark) Color(0xFF0F172A) else Color(0xFFF1F5F9),
              focusedBorderColor = currentThemeColors.primary,
              unfocusedBorderColor = currentThemeColors.cardBorder,
              focusedTextColor = currentThemeColors.textPrimary,
              unfocusedTextColor = currentThemeColors.textPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = currentThemeColors.primary.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, currentThemeColors.primary.copy(alpha = 0.4f)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                val detected = viewModel.detectAndApplyCurrency()
                currencyInput = detected.currencyCode
                autoDetectedCountryName = "${detected.flagEmoji} ${detected.countryName}"
                showWorldwideCurrencyDialog = false
                currencySearchQuery = ""
                scope.launch {
                  viewModel.showSnackbar("🌍 Auto-Detected: ${detected.flagEmoji} ${detected.countryName} (${detected.currencyCode})")
                }
              }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = "⚡", fontSize = 14.sp)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Auto-Detect My Current Location 📍",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = currentThemeColors.primary
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            filteredCurrencies.forEach { curr ->
              val isSelected = (currencyInput.equals(curr.currencyCode, ignoreCase = true) || currencyInput.startsWith(curr.currencyCode))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) currentThemeColors.primary.copy(alpha = 0.16f) else (if (currentThemeColors.isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, if (isSelected) currentThemeColors.primary else currentThemeColors.cardBorder),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    currencyInput = curr.currencyCode
                    viewModel.updateCurrency(curr.currencyCode)
                    showWorldwideCurrencyDialog = false
                    currencySearchQuery = ""
                  }
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = curr.flagEmoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = curr.countryName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = currentThemeColors.textPrimary
                      )
                      Text(
                        text = "${curr.currencyName} (${curr.symbol})",
                        fontSize = 11.sp,
                        color = currentThemeColors.textSecondary
                      )
                    }
                  }

                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) currentThemeColors.primary else (if (currentThemeColors.isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                  ) {
                    Text(
                      text = curr.currencyCode,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = if (isSelected) Color.White else currentThemeColors.textPrimary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          showWorldwideCurrencyDialog = false
          currencySearchQuery = ""
        }) {
          Text("Cancel", color = currentThemeColors.textSecondary)
        }
      },
      containerColor = currentThemeColors.cardBackground
    )
  }
}

@Composable
private fun SimpleUnderlinedInput(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  keyboardType: KeyboardType = KeyboardType.Text,
  isPassword: Boolean = false,
  passwordVisible: Boolean = false,
  onTogglePassword: (() -> Unit)? = null,
  testTag: String = "",
  modifier: Modifier = Modifier
) {
  val themeColors = MaterialThemeColors
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(modifier = Modifier.weight(1f)) {
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            fontSize = 14.sp,
            color = themeColors.textMuted
          )
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = true,
          textStyle = TextStyle(
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = themeColors.textPrimary
          ),
          cursorBrush = SolidColor(themeColors.primary),
          visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
          keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
          modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
        )
      }

      if (isPassword && onTogglePassword != null) {
        IconButton(
          onClick = onTogglePassword,
          modifier = Modifier.size(28.dp)
        ) {
          Icon(
            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
            contentDescription = "Toggle Password",
            tint = themeColors.textMuted,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider(color = themeColors.dividerColor, thickness = 1.dp)
  }
}

@Composable
private fun SimpleThemeChip(
  name: String,
  color: Color,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val themeColors = MaterialThemeColors
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = themeColors.cardBackground,
    shadowElevation = if (themeColors.isDark) 0.dp else 1.5.dp,
    border = BorderStroke(
      width = if (isSelected) 1.8.dp else 1.dp,
      color = if (isSelected) color else (if (themeColors.isDark) themeColors.cardBorder else Color(0xFFE2E8F0))
    ),
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag("theme_btn_$name")
  ) {
    Text(
      text = name,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      color = color,
      modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
    )
  }
}
