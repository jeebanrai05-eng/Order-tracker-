package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderDayEntity
import com.example.ui.DaySaveStatus
import com.example.ui.theme.MaterialThemeColors
import com.example.ui.theme.ProfitGreen
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayEditSheet(
  day: Int,
  monthName: String,
  year: Int,
  currency: String,
  currentRecord: OrderDayEntity?,
  saveStatus: DaySaveStatus = DaySaveStatus.IDLE,
  prevMonthDayOrders: Int? = null,
  prevMonthName: String = "",
  onDismiss: () -> Unit,
  onSave: (day: Int, orders: Int, tip: Double, gas: Double, notes: String) -> Unit,
  onClear: (day: Int) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val themeColors = MaterialThemeColors
  val haptic = LocalHapticFeedback.current

  var ordersText by remember(day, year, monthName) {
    mutableStateOf(if ((currentRecord?.orders ?: 0) > 0) currentRecord?.orders.toString() else "")
  }
  var tipText by remember(day, year, monthName) {
    mutableStateOf(if ((currentRecord?.tip ?: 0.0) > 0.0) String.format(Locale.US, "%.3f", currentRecord?.tip) else "")
  }
  var gasText by remember(day, year, monthName) {
    mutableStateOf(if ((currentRecord?.gas ?: 0.0) > 0.0) String.format(Locale.US, "%.3f", currentRecord?.gas) else "")
  }
  var notesText by remember(day, year, monthName) {
    mutableStateOf(currentRecord?.notes ?: "")
  }

  // Track last saved values so we only auto-save real changes and never lose edits on close
  var lastSavedSnapshot by remember(day, year, monthName) {
    mutableStateOf(
      listOf(
        currentRecord?.orders ?: 0,
        currentRecord?.tip ?: 0.0,
        currentRecord?.gas ?: 0.0,
        currentRecord?.notes ?: ""
      )
    )
  }
  var hasUserEdited by remember(day, year, monthName) { mutableStateOf(false) }

  val currentOrdersCount = ordersText.toIntOrNull() ?: 0
  val currentTipAmount = tipText.replace(",", ".").toDoubleOrNull() ?: 0.0
  val currentGasAmount = gasText.replace(",", ".").toDoubleOrNull() ?: 0.0

  val latestOnSave by rememberUpdatedState(onSave)
  val latestSnapshot by rememberUpdatedState(
    listOf(currentOrdersCount, currentTipAmount, currentGasAmount, notesText)
  )

  fun flushIfDirty() {
    if (!hasUserEdited) return
    val snap = latestSnapshot
    if (snap != lastSavedSnapshot) {
      lastSavedSnapshot = snap
      latestOnSave(
        day,
        snap[0] as Int,
        snap[1] as Double,
        snap[2] as Double,
        snap[3] as String
      )
    }
  }

  // Real-time debounced Auto-Save directly to Room + Cloud Firestore
  LaunchedEffect(ordersText, tipText, gasText, notesText) {
    if (!hasUserEdited) return@LaunchedEffect
    val snap = listOf(currentOrdersCount, currentTipAmount, currentGasAmount, notesText)
    if (snap == lastSavedSnapshot) return@LaunchedEffect
    delay(260)
    lastSavedSnapshot = snap
    latestOnSave(day, currentOrdersCount, currentTipAmount, currentGasAmount, notesText)
  }

  // Ensure any last-millisecond edits flush directly to DB when closing/swiping sheet away
  DisposableEffect(day, year, monthName) {
    onDispose {
      flushIfDirty()
    }
  }

  ModalBottomSheet(
    onDismissRequest = {
      flushIfDirty()
      onDismiss()
    },
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    dragHandle = { BottomSheetDefaults.DragHandle() }
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp)
        .padding(bottom = 36.dp)
        .navigationBarsPadding()
    ) {
      // Header + Live Auto-Save Status Pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "Day $day",
              fontSize = 24.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            AutoSaveStatusPill(
              saveStatus = saveStatus,
              hasUserEdited = hasUserEdited
            )
          }

          Text(
            text = "$monthName $day, $year",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          if ((prevMonthDayOrders ?: 0) > 0) {
            Text(
              text = "🔥 Benchmark ($prevMonthName Day $day): $prevMonthDayOrders orders",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = themeColors.primary
            )
          }
        }
        IconButton(
          onClick = {
            flushIfDirty()
            onDismiss()
          }
        ) {
          Icon(Icons.Default.Close, contentDescription = "Close")
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 1. Orders Input with +/- quick buttons
      Text(
        text = "🛍️ Orders Count",
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = ordersText,
          onValueChange = {
            hasUserEdited = true
            ordersText = it.filter { char -> char.isDigit() }
          },
          placeholder = { Text("0") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("input_day_orders")
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            hasUserEdited = true
            val current = ordersText.toIntOrNull() ?: 0
            if (current > 0) ordersText = (current - 1).toString()
          },
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
          Icon(Icons.Default.Remove, contentDescription = "Minus Order")
        }
        Spacer(modifier = Modifier.width(6.dp))
        IconButton(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            hasUserEdited = true
            val current = ordersText.toIntOrNull() ?: 0
            ordersText = (current + 1).toString()
          },
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(themeColors.primary.copy(alpha = 0.16f))
        ) {
          Icon(Icons.Default.Add, contentDescription = "Plus Order", tint = themeColors.primary)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 2. Tip Input
      Text(
        text = "💵 Tip Amount ($currency)",
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = tipText,
        onValueChange = {
          hasUserEdited = true
          tipText = it
        },
        placeholder = { Text("0.000") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("input_day_tip")
      )
      // Quick chips for Tip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf(0.500, 1.000, 2.000, 5.000).forEach { inc ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                hasUserEdited = true
                val current = tipText.replace(",", ".").toDoubleOrNull() ?: 0.0
                tipText = String.format(Locale.US, "%.3f", current + inc)
              }
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Text("+$inc", fontSize = 12.sp, fontWeight = FontWeight.Medium)
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 3. Gas Input
      Text(
        text = "⛽ Fuel / Gas ($currency)",
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = gasText,
        onValueChange = {
          hasUserEdited = true
          gasText = it
        },
        placeholder = { Text("0.000") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("input_day_gas")
      )
      // Quick chips for Gas
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf(1.000, 2.000, 3.000, 5.000).forEach { inc ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                hasUserEdited = true
                val current = gasText.replace(",", ".").toDoubleOrNull() ?: 0.0
                gasText = String.format(Locale.US, "%.3f", current + inc)
              }
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Text("+$inc", fontSize = 12.sp, fontWeight = FontWeight.Medium)
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 4. Shift Notes (Auto-Saved)
      Text(
        text = "📝 Shift Note (Optional)",
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = notesText,
        onValueChange = {
          hasUserEdited = true
          notesText = it
        },
        placeholder = { Text("e.g. Busy dinner rush, bonus zone") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("input_day_notes")
      )

      Spacer(modifier = Modifier.height(16.dp))

      val dayNetTipsGas = (currentTipAmount - currentGasAmount).toFloat()
      val animatedNetBalance by animateFloatAsState(
        targetValue = dayNetTipsGas,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "shift_net_balance"
      )

      // Live Shift Net Balance Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Shift Net Balance (Tips - Gas)",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "$currentOrdersCount Orders • Auto-save active",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = themeColors.primary
            )
          }

          Text(
            text = "${if (animatedNetBalance >= 0f) "+" else ""}${String.format(Locale.US, "%.3f", animatedNetBalance)} $currency",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (dayNetTipsGas >= 0f) ProfitGreen else Color(0xFFFF5252)
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Action buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedButton(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            hasUserEdited = false
            ordersText = ""
            tipText = ""
            gasText = ""
            notesText = ""
            lastSavedSnapshot = listOf(0, 0.0, 0.0, "")
            onClear(day)
            onDismiss()
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("btn_clear_day")
        ) {
          Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
          Text("Clear")
        }

        Button(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            hasUserEdited = true
            flushIfDirty()
            onDismiss()
          },
          colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary, contentColor = Color.Black),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(2f)
            .height(50.dp)
            .testTag("btn_save_day")
        ) {
          Text(
            text = if (hasUserEdited) "Done • Auto-Saved" else "Done",
            fontWeight = FontWeight.Bold,
            fontSize = 15.5.sp
          )
        }
      }
    }
  }
}

@Composable
private fun AutoSaveStatusPill(
  saveStatus: DaySaveStatus,
  hasUserEdited: Boolean
) {
  val themeColors = MaterialThemeColors
  val pillColor by animateColorAsState(
    targetValue = when {
      saveStatus == DaySaveStatus.SAVING -> themeColors.primary
      saveStatus == DaySaveStatus.SAVED_CLOUD -> ProfitGreen
      saveStatus == DaySaveStatus.SAVED_LOCAL -> ProfitGreen
      hasUserEdited -> themeColors.primary
      else -> themeColors.textMuted
    },
    animationSpec = tween(250),
    label = "autosave_pill_color"
  )

  AnimatedContent(
    targetState = Pair(saveStatus, hasUserEdited),
    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
    label = "autosave_badge_transition"
  ) { (status, edited) ->
    Row(
      modifier = Modifier
        .clip(CircleShape)
        .background(pillColor.copy(alpha = 0.14f))
        .border(1.dp, pillColor.copy(alpha = 0.35f), CircleShape)
        .padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      when {
        status == DaySaveStatus.SAVING -> {
          CircularProgressIndicator(
            strokeWidth = 1.6.dp,
            color = pillColor,
            modifier = Modifier.size(10.dp)
          )
          Text("Saving...", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = pillColor)
        }
        status == DaySaveStatus.SAVED_CLOUD -> {
          Icon(Icons.Default.CloudDone, contentDescription = null, tint = pillColor, modifier = Modifier.size(12.dp))
          Text("Synced DB & Cloud", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = pillColor)
        }
        status == DaySaveStatus.SAVED_LOCAL -> {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = pillColor, modifier = Modifier.size(12.dp))
          Text("Auto-Saved to DB", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = pillColor)
        }
        edited -> {
          Text("⚡ Auto-Save On", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = pillColor)
        }
        else -> {
          Text("⚡ Auto-Save", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = pillColor)
        }
      }
    }
  }
}
