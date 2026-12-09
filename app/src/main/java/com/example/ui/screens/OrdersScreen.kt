package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderDayEntity
import com.example.ui.MainViewModel
import com.example.ui.components.DayEditSheet
import com.example.ui.components.MONTH_NAMES
import com.example.ui.components.MonthSelectorHeader
import com.example.ui.theme.MaterialThemeColors
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.WarningRed
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun OrdersScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val year by viewModel.selectedYear.collectAsState()
  val month by viewModel.selectedMonth.collectAsState()
  val ordersMap by viewModel.ordersMap.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val daysInMonth = viewModel.getDaysInSelectedMonth()
  val monthName = MONTH_NAMES.getOrElse(month - 1) { "December" }
  val themeColors = MaterialThemeColors
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()

  val editingDayFromVm by viewModel.editingDay.collectAsState()
  var editingDay by remember { mutableStateOf<Int?>(null) }

  LaunchedEffect(editingDayFromVm) {
    val dayToEdit = editingDayFromVm
    if (dayToEdit != null) {
      editingDay = dayToEdit
      viewModel.setEditingDay(null)
    }
  }

  val now = Calendar.getInstance()
  val todayYear = now.get(Calendar.YEAR)
  val todayMonth = now.get(Calendar.MONTH) + 1
  val todayDay = now.get(Calendar.DAY_OF_MONTH)
  val isViewingCurrentMonth = (year == todayYear && month == todayMonth)

  // Auto-scroll comfortably near today when opening current month
  LaunchedEffect(isViewingCurrentMonth, year, month) {
    if (isViewingCurrentMonth && todayDay in 1..daysInMonth) {
      val targetIndex = (todayDay - 4).coerceAtLeast(0)
      listState.animateScrollToItem(targetIndex)
    }
  }

  val allDays = remember(daysInMonth) { (1..daysInMonth).toList() }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(themeColors.backgroundDark)
      .statusBarsPadding()
  ) {
    Spacer(modifier = Modifier.height(6.dp))

    // 1. Simple Centered Month Selector Header: ( < )  December 2026 ▾  ( > )
    MonthSelectorHeader(
      year = year,
      month = month,
      onPreviousMonth = { viewModel.previousMonth() },
      onNextMonth = { viewModel.nextMonth() },
      onSelectYearMonth = { y, m -> viewModel.setYearAndMonth(y, m) },
      onTodayClick = {
        viewModel.setYearAndMonth(todayYear, todayMonth)
        scope.launch {
          val targetIndex = (todayDay - 4).coerceAtLeast(0)
          listState.animateScrollToItem(targetIndex)
        }
      }
    )

    Spacer(modifier = Modifier.height(4.dp))

    // 2. Clean Table Headers:   [🛍️ Orders]   [💵 Tip]   [⛽ Gas]
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Spacer(modifier = Modifier.width(56.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.weight(1f)
      ) {
        Text(text = "🛍️", fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Orders",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = themeColors.textSecondary
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.weight(1f)
      ) {
        Text(text = "💵", fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Tip",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = themeColors.textSecondary
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.weight(1f)
      ) {
        Text(text = "⛽", fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Gas",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = themeColors.textSecondary
        )
      }
    }

    // 3. Clean Daily Cards List
    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 110.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(allDays.size, key = { allDays[it] }) { idx ->
        val dayNum = allDays[idx]
        val record = ordersMap[dayNum]
        val isToday = (isViewingCurrentMonth && dayNum == todayDay)

        SimpleOrderDayRow(
          day = dayNum,
          isToday = isToday,
          record = record,
          onClick = { editingDay = dayNum }
        )
      }
    }
  }

  // Edit Bottom Sheet Modal
  editingDay?.let { day ->
    DayEditSheet(
      day = day,
      monthName = monthName,
      year = year,
      currency = settings.currency,
      currentRecord = ordersMap[day],
      onDismiss = { editingDay = null },
      onSave = { d, orders, tip, gas, notes ->
        viewModel.saveDayRecord(d, orders, tip, gas, notes)
      },
      onClear = { d ->
        viewModel.saveDayRecord(d, 0, 0.0, 0.0, "")
      }
    )
  }
}

@Composable
private fun SimpleOrderDayRow(
  day: Int,
  isToday: Boolean,
  record: OrderDayEntity?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val themeColors = MaterialThemeColors
  val hasOrders = record != null && record.orders > 0
  val hasTip = record != null && record.tip > 0.0
  val hasGas = record != null && record.gas > 0.0

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.985f else 1f,
    animationSpec = tween(100),
    label = "row_scale"
  )

  val containerColor = when {
    isToday -> themeColors.primary.copy(alpha = if (themeColors.isDark) 0.20f else 0.14f)
    else -> themeColors.cardBackground
  }

  val borderStroke = when {
    isToday -> BorderStroke(2.dp, themeColors.primary)
    themeColors.isDark -> BorderStroke(1.dp, themeColors.cardBorder)
    else -> BorderStroke(1.dp, Color(0xFFF1F5F9))
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(14.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      )
      .testTag("day_row_$day"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    elevation = CardDefaults.cardElevation(
      defaultElevation = if (isToday || themeColors.isDark) 0.dp else 1.5.dp
    ),
    border = borderStroke
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Left Rounded Square Day Number Badge
      Box(
        modifier = Modifier
          .width(44.dp)
          .height(34.dp)
          .clip(RoundedCornerShape(9.dp))
          .background(
            when {
              isToday -> themeColors.primary
              themeColors.isDark -> Color(0xFF1E293B)
              else -> Color(0xFFF1F5F9)
            }
          ),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "$day",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = if (isToday) Color.White else themeColors.textPrimary
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      // Orders Column
      Text(
        text = if (hasOrders) "${record?.orders}" else "Ord",
        fontSize = 14.sp,
        fontWeight = if (hasOrders) FontWeight.Bold else FontWeight.Medium,
        color = if (hasOrders) themeColors.textPrimary else themeColors.textMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1f)
      )

      // Tip Column
      Text(
        text = if (hasTip) String.format("%.2f", record?.tip) else "–",
        fontSize = 14.sp,
        fontWeight = if (hasTip) FontWeight.Bold else FontWeight.Medium,
        color = if (hasTip) ProfitGreen else themeColors.textMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1f)
      )

      // Gas Column
      Text(
        text = if (hasGas) String.format("%.2f", record?.gas) else "–",
        fontSize = 14.sp,
        fontWeight = if (hasGas) FontWeight.Bold else FontWeight.Medium,
        color = if (hasGas) WarningRed else themeColors.textMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1f)
      )
    }
  }
}
