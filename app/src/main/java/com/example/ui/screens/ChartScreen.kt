package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderDayEntity
import com.example.ui.MainViewModel
import com.example.ui.MonthComparisonState
import com.example.ui.SmartInsightState
import com.example.ui.components.MONTH_NAMES
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MaterialThemeColors
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.WarningRed
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

@Composable
fun ChartScreen(
  viewModel: MainViewModel,
  onOpenMenu: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  val year by viewModel.selectedYear.collectAsState()
  val month by viewModel.selectedMonth.collectAsState()
  val summary by viewModel.monthlySummary.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val ordersList by viewModel.ordersList.collectAsState()
  val previousOrdersList by viewModel.previousMonthOrdersList.collectAsState()
  val comparison by viewModel.monthComparison.collectAsState()
  val smartInsight by viewModel.smartInsight.collectAsState()
  val selectedMetric by viewModel.selectedMetric.collectAsState()
  val monthName = MONTH_NAMES.getOrElse(month - 1) { "January" }
  val currentThemeColors = MaterialThemeColors

  val animatedNetProfit by animateFloatAsState(
    targetValue = summary.netProfit.toFloat(),
    animationSpec = tween(550, easing = FastOutSlowInEasing),
    label = "hero_net_profit"
  )

  var showMetricDropdown by remember { mutableStateOf(false) }
  var showExportDialog by remember { mutableStateOf(false) }
  var showMonthPicker by remember { mutableStateOf(false) }
  var exportedText by remember { mutableStateOf("") }

  val daysInMonth = viewModel.getDaysInSelectedMonth()

  // Calculate Daily Required to hit Target cleanly
  val now = Calendar.getInstance()
  val remainingDays = if (year == now.get(Calendar.YEAR) && month == now.get(Calendar.MONTH) + 1) {
    (daysInMonth - now.get(Calendar.DAY_OF_MONTH) + 1).coerceAtLeast(1)
  } else {
    daysInMonth.coerceAtLeast(1)
  }
  val dailyRequired = summary.remainingOrders.toFloat() / remainingDays.toFloat()

  // Hero Net Profit Gradient
  val heroCardGradient = remember(currentThemeColors.primary, currentThemeColors.variant, currentThemeColors.isDark) {
    if (currentThemeColors.isDark) {
      Brush.horizontalGradient(
        colors = listOf(currentThemeColors.variant, currentThemeColors.primary.copy(alpha = 0.85f))
      )
    } else {
      Brush.horizontalGradient(
        colors = listOf(currentThemeColors.primary, currentThemeColors.accent, currentThemeColors.variant)
      )
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(currentThemeColors.backgroundDark)
      .statusBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp)
      .padding(bottom = 110.dp)
  ) {
    Spacer(modifier = Modifier.height(6.dp))

    // ==========================================
    // 1. Clean Top Header: ≡  December 2026 Report     [💾]
    // ==========================================
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        IconButton(
          onClick = onOpenMenu,
          modifier = Modifier
            .size(36.dp)
            .testTag("btn_chart_menu")
        ) {
          Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Menu",
            tint = currentThemeColors.textSecondary,
            modifier = Modifier.size(20.dp)
          )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Text(
          text = "$monthName $year Report",
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = currentThemeColors.textPrimary,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { showMonthPicker = true }
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag("btn_month_picker")
        )
      }

      // Month-End Intro Button + Save/Export Report Button
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .shadow(
              elevation = if (currentThemeColors.isDark) 2.dp else 3.dp,
              shape = CircleShape,
              ambientColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(CircleShape)
            .background(currentThemeColors.cardBackground)
            .border(1.dp, if (currentThemeColors.isDark) currentThemeColors.cardBorder else Color(0xFFE2E8F0), CircleShape)
            .clickable { viewModel.launchMonthEndingIntro(year, month) }
            .testTag("btn_chart_month_wrap"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = "Play Month Performance Intro",
            tint = GoldPrimary,
            modifier = Modifier.size(18.dp)
          )
        }

        Box(
          modifier = Modifier
            .size(40.dp)
            .shadow(
              elevation = if (currentThemeColors.isDark) 2.dp else 3.dp,
              shape = CircleShape,
              ambientColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(CircleShape)
            .background(currentThemeColors.cardBackground)
            .border(1.dp, if (currentThemeColors.isDark) currentThemeColors.cardBorder else Color(0xFFE2E8F0), CircleShape)
            .clickable {
              scope.launch {
                exportedText = viewModel.exportReport()
                showExportDialog = true
              }
            }
            .testTag("btn_export_report"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Save,
            contentDescription = "Export Report",
            tint = currentThemeColors.primary,
            modifier = Modifier.size(19.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // ==========================================
    // 2. HERO CARD: NET PROFIT
    // ==========================================
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(
          elevation = if (currentThemeColors.isDark) 6.dp else 8.dp,
          shape = RoundedCornerShape(20.dp),
          ambientColor = currentThemeColors.primary.copy(alpha = 0.25f),
          spotColor = currentThemeColors.primary.copy(alpha = 0.25f)
        )
        .clip(RoundedCornerShape(20.dp))
        .background(heroCardGradient)
        .padding(horizontal = 20.dp, vertical = 22.dp)
        .testTag("card_net_profit")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "NET PROFIT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.9f),
            letterSpacing = 0.8.sp
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "${settings.currency} ${String.format("%.3f", animatedNetProfit)}",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = (-0.5).sp
          )
        }

        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center
        ) {
          Text(text = "💰", fontSize = 26.sp)
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // ==========================================
    // 3. ORDER PERFORMANCE HEADER + CARD
    // ==========================================
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "📈", fontSize = 13.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "ORDER PERFORMANCE",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = currentThemeColors.textSecondary,
          letterSpacing = 0.5.sp
        )
      }

      Box {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { showMetricDropdown = true }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("btn_metric_dropdown"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = selectedMetric,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = currentThemeColors.textSecondary
          )
          Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "Select Metric",
            tint = currentThemeColors.textSecondary,
            modifier = Modifier.size(16.dp)
          )
        }

        DropdownMenu(
          expanded = showMetricDropdown,
          onDismissRequest = { showMetricDropdown = false },
          modifier = Modifier.background(currentThemeColors.cardBackground)
        ) {
          listOf("Daily Orders", "Daily Tips", "Daily Gas", "Daily Profit").forEach { metric ->
            DropdownMenuItem(
              text = { Text(metric, color = currentThemeColors.textPrimary, fontSize = 13.sp) },
              onClick = {
                viewModel.setMetric(metric)
                showMetricDropdown = false
              }
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    val dayMap = ordersList.associateBy { it.day }
    val prevDayMap = previousOrdersList.associateBy { it.day }

    val values = (1..daysInMonth).map { day ->
      val rec = dayMap[day]
      when (selectedMetric) {
        "Daily Tips" -> rec?.tip?.toFloat() ?: 0f
        "Daily Gas" -> rec?.gas?.toFloat() ?: 0f
        "Daily Profit" -> ((rec?.orders ?: 0) * settings.normalComm.toFloat() + (rec?.tip?.toFloat() ?: 0f) - (rec?.gas?.toFloat() ?: 0f)).coerceAtLeast(0f)
        else -> (rec?.orders ?: 0).toFloat()
      }
    }
    val prevValues = (1..daysInMonth).map { day ->
      val rec = prevDayMap[day]
      when (selectedMetric) {
        "Daily Tips" -> rec?.tip?.toFloat() ?: 0f
        "Daily Gas" -> rec?.gas?.toFloat() ?: 0f
        "Daily Profit" -> ((rec?.orders ?: 0) * settings.normalComm.toFloat() + (rec?.tip?.toFloat() ?: 0f) - (rec?.gas?.toFloat() ?: 0f)).coerceAtLeast(0f)
        else -> (rec?.orders ?: 0).toFloat()
      }
    }
    val hasAnyChartData = values.any { it > 0f } || prevValues.any { it > 0f }
    val total = values.sum()
    val avg = if (daysInMonth > 0) total / daysInMonth else 0f

    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("card_chart_container"),
      colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
      shape = RoundedCornerShape(18.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = if (currentThemeColors.isDark) 0.dp else 2.dp),
      border = BorderStroke(1.dp, if (currentThemeColors.isDark) currentThemeColors.cardBorder else Color(0xFFE2E8F0))
    ) {
      if (!hasAnyChartData) {
        // Empty State matching Screenshot 3
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 42.dp, horizontal = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(text = "📊", fontSize = 36.sp)
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "No chart data",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = currentThemeColors.textPrimary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "There is no data available for this period.",
            fontSize = 12.sp,
            color = currentThemeColors.textSecondary,
            textAlign = TextAlign.Center
          )
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Total: ${if (selectedMetric == "Daily Orders") total.toInt().toString() else "${settings.currency} ${String.format(Locale.US, "%.2f", total)}"}",
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              color = currentThemeColors.primary
            )
            Text(
              text = "Avg: ${if (selectedMetric == "Daily Orders") String.format(Locale.US, "%.1f", avg) else "${settings.currency} ${String.format(Locale.US, "%.2f", avg)}"}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = currentThemeColors.textSecondary
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Legend for Present vs Previous Month Day-by-Day Chart
          Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(currentThemeColors.primary))
              Spacer(modifier = Modifier.width(5.dp))
              Text(monthName.take(3), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = currentThemeColors.textSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(currentThemeColors.textMuted.copy(alpha = 0.4f)))
              Spacer(modifier = Modifier.width(5.dp))
              Text("${comparison.previousMonthName.take(3)} (Day-by-Day)", fontSize = 10.5.sp, color = currentThemeColors.textMuted)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          ThemedPerformanceBarChart(
            values = values,
            prevValues = prevValues,
            dayMap = dayMap,
            prevDayMap = prevDayMap,
            daysInMonth = daysInMonth,
            selectedMetric = selectedMetric,
            currency = settings.currency,
            primaryColor = currentThemeColors.primary,
            variantColor = currentThemeColors.variant,
            gridColor = currentThemeColors.dividerColor,
            labelColor = currentThemeColors.textMuted
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // ==========================================
    // 3b. SMART INSIGHTS, STREAK & PROJECTION
    // ==========================================
    SmartInsightsSection(
      smartInsight = smartInsight,
      currency = settings.currency,
      monthName = monthName
    )

    Spacer(modifier = Modifier.height(20.dp))

    // ==========================================
    // 3c. LIVE MONTH-OVER-MONTH & DAY-BY-DAY COMPARISON
    // ==========================================
    MonthComparisonSection(
      comparison = comparison,
      currency = settings.currency
    )

    Spacer(modifier = Modifier.height(20.dp))

    // ==========================================
    // 4. TARGET TRACKER SECTION
    // ==========================================
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 2.dp)
    ) {
      Text(text = "🎯", fontSize = 13.sp)
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "TARGET TRACKER",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = currentThemeColors.textSecondary,
        letterSpacing = 0.5.sp
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    val animatedCompleted by animateIntAsState(
      targetValue = summary.completedOrders,
      animationSpec = tween(420, easing = FastOutSlowInEasing),
      label = "target_completed"
    )
    val animatedRemaining by animateIntAsState(
      targetValue = summary.remainingOrders,
      animationSpec = tween(420, easing = FastOutSlowInEasing),
      label = "target_remaining"
    )
    val animatedDailyReq by animateFloatAsState(
      targetValue = dailyRequired,
      animationSpec = tween(420, easing = FastOutSlowInEasing),
      label = "target_daily_req"
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      SimpleStatBox(
        title = "Target",
        value = "${summary.targetOrders}",
        valueColor = currentThemeColors.textPrimary,
        icon = "🎯",
        modifier = Modifier.weight(1f)
      )
      SimpleStatBox(
        title = "Completed",
        value = "$animatedCompleted",
        valueColor = ProfitGreen,
        icon = "✅",
        modifier = Modifier.weight(1f)
      )
      SimpleStatBox(
        title = "Remaining",
        value = "$animatedRemaining",
        valueColor = WarningRed,
        icon = "⏳",
        modifier = Modifier.weight(1f)
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Daily Required Pill Banner matching Screenshot 3
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(
        containerColor = currentThemeColors.primary.copy(alpha = if (currentThemeColors.isDark) 0.14f else 0.08f)
      ),
      border = BorderStroke(1.dp, currentThemeColors.primary.copy(alpha = 0.18f))
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(text = "🎯", fontSize = 16.sp)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Daily Required to hit Target",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = currentThemeColors.textPrimary
          )
        }

        Text(
          text = String.format("%.1f", animatedDailyReq),
          fontSize = 18.sp,
          fontWeight = FontWeight.ExtraBold,
          color = currentThemeColors.primary
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // ==========================================
    // 5. FINANCIAL STATS SECTION
    // ==========================================
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 2.dp)
    ) {
      Text(text = "💼", fontSize = 13.sp)
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "FINANCIAL STATS",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = currentThemeColors.textSecondary,
        letterSpacing = 0.5.sp
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      SimpleFinancialCard(
        icon = "💵",
        label = "Tips",
        value = "${settings.currency} ${String.format("%.3f", summary.totalTips)}",
        valueColor = ProfitGreen,
        modifier = Modifier.weight(1f)
      )
      SimpleFinancialCard(
        icon = "⛽",
        label = "Gas Expense",
        value = "-${settings.currency} ${String.format("%.3f", summary.totalGas)}",
        valueColor = WarningRed,
        modifier = Modifier.weight(1f)
      )
    }

    Spacer(modifier = Modifier.height(16.dp))
  }

  // Month Picker Dialog
  if (showMonthPicker) {
    AlertDialog(
      onDismissRequest = { showMonthPicker = false },
      title = { Text("Select Report Month", fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary) },
      text = {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text("Choose a month to review earnings and delivery trends:", fontSize = 12.sp, color = currentThemeColors.textSecondary)
          Spacer(modifier = Modifier.height(12.dp))
          MONTH_NAMES.chunked(3).forEachIndexed { rowIdx, rowMonths ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              rowMonths.forEachIndexed { colIdx, mName ->
                val targetM = rowIdx * 3 + colIdx + 1
                val isSelected = (targetM == month)
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) currentThemeColors.primary else (if (currentThemeColors.isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)))
                    .border(1.dp, if (isSelected) currentThemeColors.primary else currentThemeColors.cardBorder, RoundedCornerShape(10.dp))
                    .clickable {
                      viewModel.setYearAndMonth(year, targetM)
                      showMonthPicker = false
                    }
                    .padding(vertical = 10.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = mName.take(3),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else currentThemeColors.textPrimary
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showMonthPicker = false }) {
          Text("Done", color = currentThemeColors.primary, fontWeight = FontWeight.Bold)
        }
      },
      containerColor = currentThemeColors.cardBackground
    )
  }

  // Export Report Dialog
  if (showExportDialog) {
    AlertDialog(
      onDismissRequest = { showExportDialog = false },
      title = { Text("$monthName $year Report Summary", fontWeight = FontWeight.Bold, color = currentThemeColors.textPrimary) },
      text = {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(text = exportedText, fontSize = 12.sp, color = currentThemeColors.textSecondary, lineHeight = 16.sp)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val sendIntent = Intent().apply {
              action = Intent.ACTION_SEND
              putExtra(Intent.EXTRA_TEXT, exportedText)
              type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share Monthly Report"))
            showExportDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = currentThemeColors.primary, contentColor = Color.White)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share Report", fontWeight = FontWeight.Bold)
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { showExportDialog = false }) {
          Text("Close", color = currentThemeColors.textSecondary)
        }
      },
      containerColor = currentThemeColors.cardBackground
    )
  }
}

@Composable
private fun SimpleStatBox(
  title: String,
  value: String,
  valueColor: Color,
  icon: String,
  modifier: Modifier = Modifier
) {
  val currentThemeColors = MaterialThemeColors
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
    elevation = CardDefaults.cardElevation(defaultElevation = if (currentThemeColors.isDark) 0.dp else 1.5.dp),
    border = BorderStroke(1.dp, if (currentThemeColors.isDark) currentThemeColors.cardBorder else Color(0xFFE2E8F0))
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
      Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = currentThemeColors.textMuted
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = value,
          fontSize = 18.sp,
          fontWeight = FontWeight.ExtraBold,
          color = valueColor
        )
        Text(text = icon, fontSize = 15.sp)
      }
    }
  }
}

@Composable
private fun SimpleFinancialCard(
  icon: String,
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier
) {
  val currentThemeColors = MaterialThemeColors
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = currentThemeColors.cardBackground),
    elevation = CardDefaults.cardElevation(defaultElevation = if (currentThemeColors.isDark) 0.dp else 1.5.dp),
    border = BorderStroke(1.dp, if (currentThemeColors.isDark) currentThemeColors.cardBorder else Color(0xFFE2E8F0))
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(text = icon, fontSize = 20.sp)
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = label,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = currentThemeColors.textMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = value,
          fontSize = 15.sp,
          fontWeight = FontWeight.ExtraBold,
          color = valueColor
        )
      }
    }
  }
}

@Composable
private fun MonthComparisonSection(
  comparison: MonthComparisonState,
  currency: String
) {
  val themeColors = MaterialThemeColors
  val mtdDelta = comparison.mtdOrdersDelta
  val mtdColor = when {
    mtdDelta > 0 -> ProfitGreen
    mtdDelta < 0 -> WarningRed
    else -> themeColors.textSecondary
  }
  val profitDelta = comparison.profitDelta
  val profitColor = when {
    profitDelta > 0.0 -> ProfitGreen
    profitDelta < 0.0 -> WarningRed
    else -> themeColors.textSecondary
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "⚡", fontSize = 13.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "LIVE MONTH COMPARISON",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = themeColors.textSecondary,
          letterSpacing = 0.5.sp
        )
      }

      Text(
        text = "${comparison.currentMonthName.take(3)} vs ${comparison.previousMonthName.take(3)}",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = themeColors.primary
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("card_month_comparison"),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = themeColors.cardBackground),
      elevation = CardDefaults.cardElevation(defaultElevation = if (themeColors.isDark) 0.dp else 2.dp),
      border = BorderStroke(1.dp, if (themeColors.isDark) themeColors.cardBorder else Color(0xFFE2E8F0))
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Motivational banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(themeColors.primary.copy(alpha = if (themeColors.isDark) 0.14f else 0.08f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
          Text(
            text = comparison.motivationHeadline,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = themeColors.primary
          )
        }

        // Row 1: Same-Pace Comparison + Day Comparison
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(if (themeColors.isDark) Color(0xFF152036) else Color(0xFFF8FAFC))
              .padding(12.dp)
          ) {
            Text(
              text = "Pace (Day 1–${comparison.paceDayCutoff})",
              fontSize = 10.5.sp,
              color = themeColors.textMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${comparison.currentMtdOrders} vs ${comparison.previousMtdOrders}",
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold,
              color = themeColors.textPrimary
            )
            val sign = if (mtdDelta >= 0) "+" else ""
            Text(
              text = "$sign$mtdDelta orders",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = mtdColor
            )
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(if (themeColors.isDark) Color(0xFF152036) else Color(0xFFF8FAFC))
              .padding(12.dp)
          ) {
            Text(
              text = "Day ${comparison.todayDay} Matchup",
              fontSize = 10.5.sp,
              color = themeColors.textMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${comparison.todayOrders} vs ${comparison.prevSameDayOrders}",
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold,
              color = themeColors.textPrimary
            )
            val daySign = if (comparison.todayDelta >= 0) "+" else ""
            val dayColor = when {
              comparison.todayDelta > 0 -> ProfitGreen
              comparison.todayDelta < 0 -> WarningRed
              else -> themeColors.textSecondary
            }
            Text(
              text = "$daySign${comparison.todayDelta} today",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = dayColor
            )
          }
        }

        // Row 2: Net Earnings & Win Days
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Net Profit Diff vs ${comparison.previousMonthName.take(3)}",
              fontSize = 11.sp,
              color = themeColors.textMuted
            )
            val pSign = if (profitDelta >= 0) "+" else ""
            Text(
              text = "$pSign${String.format(Locale.US, "%.2f", profitDelta)} $currency",
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              color = profitColor
            )
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "Days Winning",
              fontSize = 11.sp,
              color = themeColors.textMuted
            )
            Text(
              text = "🏆 ${comparison.daysBeatingLastMonth} days",
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              color = GoldPrimary
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SmartInsightsSection(
  smartInsight: SmartInsightState,
  currency: String,
  monthName: String
) {
  val themeColors = MaterialThemeColors
  val animatedProjectedOrders by animateIntAsState(
    targetValue = smartInsight.projectedMonthOrders,
    animationSpec = tween(480, easing = FastOutSlowInEasing),
    label = "proj_orders"
  )
  val animatedProjectedProfit by animateFloatAsState(
    targetValue = smartInsight.projectedMonthProfit.toFloat(),
    animationSpec = tween(520, easing = FastOutSlowInEasing),
    label = "proj_profit"
  )
  val monthProgress = (smartInsight.daysElapsedInMonth.toFloat() / smartInsight.totalDaysInMonth.coerceAtLeast(1).toFloat())
    .coerceIn(0f, 1f)

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "🔮", fontSize = 13.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "SMART INSIGHTS & PROJECTION",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = themeColors.textSecondary,
          letterSpacing = 0.5.sp
        )
      }

      Text(
        text = "Day ${smartInsight.daysElapsedInMonth}/${smartInsight.totalDaysInMonth}",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = themeColors.primary
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("card_smart_insights"),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = themeColors.cardBackground),
      elevation = CardDefaults.cardElevation(defaultElevation = if (themeColors.isDark) 0.dp else 2.dp),
      border = BorderStroke(1.dp, if (themeColors.isDark) themeColors.cardBorder else Color(0xFFE2E8F0))
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(if (themeColors.isDark) Color(0xFF152036) else Color(0xFFF8FAFC))
              .padding(12.dp)
          ) {
            Text(
              text = "Active Win Streak",
              fontSize = 10.5.sp,
              color = themeColors.textMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "🔥 ${smartInsight.activeStreakDays} days",
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (smartInsight.activeStreakDays > 0) GoldPrimary else themeColors.textSecondary
            )
            Text(
              text = "Avg ${String.format(Locale.US, "%.1f", smartInsight.avgOrdersPerActiveDay)} ord/day",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = themeColors.primary
            )
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(if (themeColors.isDark) Color(0xFF152036) else Color(0xFFF8FAFC))
              .padding(12.dp)
          ) {
            Text(
              text = "$monthName Pace Est.",
              fontSize = 10.5.sp,
              color = themeColors.textMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "$animatedProjectedOrders ord",
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold,
              color = ProfitGreen
            )
            Text(
              text = "$currency ${String.format(Locale.US, "%.2f", animatedProjectedProfit)}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = themeColors.textPrimary
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Today's Shift Net Earnings",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Medium,
              color = themeColors.textMuted
            )
            Text(
              text = "$currency ${String.format(Locale.US, "%.2f", smartInsight.todayEarnings)}",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (smartInsight.todayEarnings >= 0) ProfitGreen else WarningRed
            )
          }

          LinearProgressIndicator(
            progress = { monthProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(CircleShape),
            color = themeColors.primary,
            trackColor = themeColors.dividerColor.copy(alpha = 0.5f)
          )
        }
      }
    }
  }
}

@Composable
private fun ThemedPerformanceBarChart(
  values: List<Float>,
  prevValues: List<Float>,
  dayMap: Map<Int, OrderDayEntity>,
  prevDayMap: Map<Int, OrderDayEntity>,
  daysInMonth: Int,
  selectedMetric: String,
  currency: String,
  primaryColor: Color,
  variantColor: Color,
  gridColor: Color,
  labelColor: Color
) {
  val themeColors = MaterialThemeColors
  val haptic = LocalHapticFeedback.current
  val density = LocalDensity.current
  val maxCurrent = values.maxOrNull() ?: 0f
  val maxPrev = prevValues.maxOrNull() ?: 0f
  val maxValue = maxOf(maxCurrent, maxPrev).coerceAtLeast(10f)
  val scrollState = rememberScrollState()

  val barGrowth = remember { Animatable(0f) }
  LaunchedEffect(values, prevValues, selectedMetric) {
    barGrowth.snapTo(0f)
    barGrowth.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
    )
  }

  var inspectedDay by remember(values, selectedMetric) { mutableStateOf<Int?>(null) }

  val chartTotalWidthDp = (daysInMonth * 24).dp.coerceAtLeast(310.dp)
  val chartTotalWidthPx = with(density) { chartTotalWidthDp.toPx() }
  val pairWidthPx = with(density) { 13.dp.toPx() }
  val spacingPx = ((chartTotalWidthPx - (daysInMonth * pairWidthPx)) / (daysInMonth + 1)).coerceAtLeast(1f)

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(scrollState)
        .padding(vertical = 4.dp)
    ) {
      Canvas(
        modifier = Modifier
          .width(chartTotalWidthDp)
          .height(165.dp)
          .testTag("canvas_performance_chart")
          .pointerInput(daysInMonth, spacingPx, pairWidthPx) {
            detectTapGestures { offset ->
              val step = pairWidthPx + spacingPx
              val idx = ((offset.x - spacingPx * 0.5f) / step)
                .toInt()
                .coerceIn(0, (daysInMonth - 1).coerceAtLeast(0))
              val tappedDay = idx + 1
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              inspectedDay = if (inspectedDay == tappedDay) null else tappedDay
            }
          }
      ) {
        val chartHeight = size.height - 16.dp.toPx()
        val prevBarWidth = 5.dp.toPx()
        val currBarWidth = 7.dp.toPx()
        val growth = barGrowth.value

        listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
          val y = chartHeight * fraction
          drawLine(
            color = gridColor.copy(alpha = 0.6f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
          )
        }

        drawLine(
          color = gridColor,
          start = Offset(0f, chartHeight),
          end = Offset(size.width, chartHeight),
          strokeWidth = 1.5.dp.toPx()
        )

        values.forEachIndexed { i, v ->
          val dayNum = i + 1
          val isInspected = (inspectedDay == dayNum)
          val groupX = spacingPx + i * (pairWidthPx + spacingPx)
          val prevV = prevValues.getOrElse(i) { 0f }

          if (isInspected) {
            drawRoundRect(
              color = primaryColor.copy(alpha = 0.14f),
              topLeft = Offset(groupX - 3.dp.toPx(), 0f),
              size = Size(pairWidthPx + 6.dp.toPx(), chartHeight),
              cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
          }

          // Previous Month Ghost Comparison Bar (Left slim bar)
          if (prevV > 0f) {
            val prevH = ((prevV / maxValue) * (chartHeight - 10.dp.toPx()) * growth).coerceAtLeast(2.dp.toPx())
            val prevTop = chartHeight - prevH
            drawRoundRect(
              color = labelColor.copy(alpha = if (isInspected) 0.7f else 0.35f),
              topLeft = Offset(groupX, prevTop),
              size = Size(prevBarWidth, prevH),
              cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
          }

          // Current Month Bar (Right bright bar)
          val currX = groupX + prevBarWidth + 1.dp.toPx()
          val barHeight = (v / maxValue) * (chartHeight - 10.dp.toPx()) * growth
          val topY = chartHeight - barHeight

          if (v > 0f) {
            drawRoundRect(
              brush = Brush.verticalGradient(
                colors = if (isInspected) listOf(GoldPrimary, primaryColor) else listOf(primaryColor, variantColor),
                startY = topY,
                endY = chartHeight
              ),
              topLeft = Offset(currX, topY),
              size = Size(currBarWidth, barHeight),
              cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
          } else if (prevV <= 0f) {
            drawCircle(
              color = if (isInspected) primaryColor else gridColor,
              radius = if (isInspected) 2.5.dp.toPx() else 1.8.dp.toPx(),
              center = Offset(groupX + pairWidthPx / 2f, chartHeight - 2.dp.toPx())
            )
          }
        }
      }
    }

    // Tap-to-Inspect Day Breakdown Pill
    AnimatedVisibility(
      visible = inspectedDay != null,
      enter = expandVertically(tween(220)) + fadeIn(tween(200)),
      exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
    ) {
      val selDay = inspectedDay ?: 1
      val currRec = dayMap[selDay]
      val prevOrd = prevDayMap[selDay]?.orders ?: 0
      val currVal = values.getOrElse(selDay - 1) { 0f }
      val prevVal = prevValues.getOrElse(selDay - 1) { 0f }
      val formattedCurr = if (selectedMetric == "Daily Orders") "${currVal.toInt()}" else "$currency ${String.format(Locale.US, "%.2f", currVal)}"
      val formattedPrev = if (selectedMetric == "Daily Orders") "${prevVal.toInt()}" else "$currency ${String.format(Locale.US, "%.2f", prevVal)}"

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp, bottom = 4.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(themeColors.primary.copy(alpha = if (themeColors.isDark) 0.16f else 0.10f))
          .border(1.dp, themeColors.primary.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
          .padding(horizontal = 10.dp, vertical = 7.dp)
          .testTag("chart_day_inspector"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Day $selDay: $formattedCurr  (Prev: $formattedPrev)",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = themeColors.primary
          )
          Text(
            text = "Orders: ${currRec?.orders ?: 0} (vs $prevOrd) • Tip: $currency ${String.format(Locale.US, "%.2f", currRec?.tip ?: 0.0)} • Gas: $currency ${String.format(Locale.US, "%.2f", currRec?.gas ?: 0.0)}",
            fontSize = 10.sp,
            color = themeColors.textSecondary
          )
        }
        IconButton(
          onClick = { inspectedDay = null },
          modifier = Modifier.size(24.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close Inspector",
            tint = themeColors.textMuted,
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }

    if (inspectedDay == null) {
      Text(
        text = "Tap any day bar to inspect breakdown",
        fontSize = 10.sp,
        color = labelColor.copy(alpha = 0.75f),
        modifier = Modifier.padding(top = 2.dp)
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      listOf(1, 5, 10, 15, 20, 25, daysInMonth).forEach { d ->
        Text(
          text = "$d",
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (inspectedDay == d) primaryColor else labelColor
        )
      }
    }
  }
}
