package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderDayEntity
import com.example.ui.MainViewModel
import com.example.ui.MonthComparisonState
import com.example.ui.SmartInsightState
import com.example.ui.components.DayEditSheet
import com.example.ui.components.MONTH_NAMES
import com.example.ui.components.MonthSelectorHeader
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MaterialThemeColors
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.WarningRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

private val SHORT_DAYS = arrayOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")

@Composable
fun OrdersScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val year by viewModel.selectedYear.collectAsState()
  val month by viewModel.selectedMonth.collectAsState()
  val todayYear by viewModel.todayYear.collectAsState()
  val todayMonth by viewModel.todayMonth.collectAsState()
  val todayDay by viewModel.todayDay.collectAsState()
  val ordersMap by viewModel.ordersMap.collectAsState()
  val previousOrdersMap by viewModel.previousMonthOrdersMap.collectAsState()
  val monthComparison by viewModel.monthComparison.collectAsState()
  val smartInsight by viewModel.smartInsight.collectAsState()
  val daySaveStatus by viewModel.daySaveStatus.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val monthName = MONTH_NAMES.getOrElse(month - 1) { "January" }
  val themeColors = MaterialThemeColors
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()
  val haptic = LocalHapticFeedback.current

  val editingDayFromVm by viewModel.editingDay.collectAsState()
  var editingDay by remember { mutableStateOf<Int?>(null) }
  var highlightReplayToken by remember { mutableIntStateOf(1) }

  // Track month navigation direction for smooth slide transition
  var navDirection by remember { mutableIntStateOf(1) }

  // Ensure present date/month/year stay fresh whenever screen enters composition
  LaunchedEffect(Unit) {
    viewModel.refreshCurrentDateIfChanged(snapToTodayIfDateChanged = true)
  }

  LaunchedEffect(editingDayFromVm) {
    val dayToEdit = editingDayFromVm
    if (dayToEdit != null) {
      editingDay = dayToEdit
      viewModel.setEditingDay(null)
    }
  }

  val isViewingCurrentMonth = (year == todayYear && month == todayMonth)
  val daysInMonth = viewModel.getDaysInSelectedMonth()

  // Live formatted Bar, Gate, Mahina string (e.g. "Wed, 9 Dec 2026")
  val todayFullDateLabel = remember(todayYear, todayMonth, todayDay) {
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, todayYear)
      set(Calendar.MONTH, todayMonth - 1)
      set(Calendar.DAY_OF_MONTH, todayDay)
    }
    SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(cal.time)
  }

  // Auto-scroll smoothly down to today's row when opening/switching to current month
  LaunchedEffect(isViewingCurrentMonth, year, month, todayDay, highlightReplayToken) {
    if (isViewingCurrentMonth && todayDay in 1..daysInMonth) {
      delay(160)
      val targetIndex = (todayDay - 4).coerceAtLeast(0)
      listState.animateScrollToItem(targetIndex)
    }
  }

  // Track whether Today's row is currently visible so we can show a floating scroll-to-today pill
  val isTodayVisibleInViewport by remember(isViewingCurrentMonth, todayDay) {
    derivedStateOf {
      if (!isViewingCurrentMonth) true
      else {
        val todayIndex = (todayDay - 1).coerceAtLeast(0)
        listState.layoutInfo.visibleItemsInfo.any { it.index == todayIndex }
      }
    }
  }

  val isScrolledDown by remember {
    derivedStateOf {
      listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(themeColors.backgroundDark)
      .statusBarsPadding()
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
    Spacer(modifier = Modifier.height(6.dp))

    // 1. Centered Month Selector Header: ( < )  December 2026 ▾  ( > )
    MonthSelectorHeader(
      year = year,
      month = month,
      onPreviousMonth = {
        navDirection = -1
        viewModel.previousMonth()
      },
      onNextMonth = {
        navDirection = 1
        viewModel.nextMonth()
      },
      onSelectYearMonth = { y, m ->
        navDirection = if (y * 12 + m >= year * 12 + month) 1 else -1
        viewModel.setYearAndMonth(y, m)
      },
      onTodayClick = {
        navDirection = if (todayYear * 12 + todayMonth >= year * 12 + month) 1 else -1
        viewModel.refreshCurrentDateIfChanged(snapToTodayIfDateChanged = false)
        viewModel.setYearAndMonth(todayYear, todayMonth)
        highlightReplayToken++
        scope.launch {
          delay(140)
          val targetIndex = (todayDay - 4).coerceAtLeast(0)
          listState.animateScrollToItem(targetIndex)
        }
      }
    )

    // 1b. Live Today Pill + Month-End Performance Intro Launcher
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        modifier = Modifier
          .testTag("btn_live_today_pill")
          .clip(RoundedCornerShape(50))
          .background(
            themeColors.primary.copy(alpha = if (themeColors.isDark) 0.16f else 0.10f)
          )
          .border(
            1.dp,
            themeColors.primary.copy(alpha = 0.35f),
            RoundedCornerShape(50)
          )
          .clickable {
            navDirection = if (todayYear * 12 + todayMonth >= year * 12 + month) 1 else -1
            viewModel.refreshCurrentDateIfChanged(snapToTodayIfDateChanged = false)
            viewModel.setYearAndMonth(todayYear, todayMonth)
            highlightReplayToken++
            scope.launch {
              delay(140)
              val targetIndex = (todayDay - 4).coerceAtLeast(0)
              listState.animateScrollToItem(targetIndex)
            }
          }
          .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.CalendarToday,
          contentDescription = "Today",
          tint = themeColors.primary,
          modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isViewingCurrentMonth) {
            "Today: $todayFullDateLabel"
          } else {
            "Jump to Today • $todayFullDateLabel"
          },
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = themeColors.primary
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      // Quick Month-End Performance & Welcome Intro Button
      Row(
        modifier = Modifier
          .testTag("btn_month_wrap_intro")
          .clip(RoundedCornerShape(50))
          .background(
            if (themeColors.isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
          )
          .border(
            1.dp,
            themeColors.primary.copy(alpha = 0.25f),
            RoundedCornerShape(50)
          )
          .clickable { viewModel.launchMonthEndingIntro() }
          .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = "Month Wrap Intro",
          tint = GoldPrimary,
          modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Month Wrap",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = themeColors.textPrimary
        )
      }
    }

    // 1c. Compact Live Day-by-Day & Month-vs-Previous-Month Comparison Strip + Streak/Earnings
    LiveComparisonBanner(
      comparison = monthComparison,
      smartInsight = smartInsight,
      currency = settings.currency,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
    )

    // 2. Clean Table Headers:   [🛍️ Orders]   [💵 Tip]   [⛽ Gas]
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Spacer(modifier = Modifier.width(60.dp))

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

    // 3. Smooth Month-Switching Animated Daily Cards List
    AnimatedContent(
      targetState = Pair(year, month),
      transitionSpec = {
        val slideOffset = if (navDirection >= 0) 1 else -1
        (slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { fullWidth ->
          slideOffset * (fullWidth / 3)
        } + fadeIn(tween(300))) togetherWith (
          slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { fullWidth ->
            -slideOffset * (fullWidth / 3)
          } + fadeOut(tween(200))
        )
      },
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      label = "month_list_switch"
    ) { (animYear, animMonth) ->
      val animCal = remember(animYear, animMonth) {
        Calendar.getInstance().apply {
          set(Calendar.YEAR, animYear)
          set(Calendar.MONTH, animMonth - 1)
          set(Calendar.DAY_OF_MONTH, 1)
        }
      }
      val animDaysInMonth = animCal.getActualMaximum(Calendar.DAY_OF_MONTH)
      val animDayLabels = remember(animYear, animMonth, animDaysInMonth) {
        val c = Calendar.getInstance()
        (1..animDaysInMonth).map { d ->
          c.set(animYear, animMonth - 1, d)
          SHORT_DAYS.getOrElse(c.get(Calendar.DAY_OF_WEEK) - 1) { "" }
        }
      }
      val animIsCurrentMonth = (animYear == todayYear && animMonth == todayMonth)

      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(animDaysInMonth, key = { it + 1 }) { idx ->
          val dayNum = idx + 1
          val dayOfWeek = animDayLabels.getOrElse(idx) { "" }
          val record = ordersMap[dayNum]
          val prevDayOrders = previousOrdersMap[dayNum]?.orders
          val isToday = (animIsCurrentMonth && dayNum == todayDay)

          // Smooth GPU depth-scroll scale & alpha based on item position in viewport
          val scrollFraction by remember(idx) {
            derivedStateOf {
              computeViewportFocusFactor(listState, idx)
            }
          }
          val scrollScale = 0.945f + (0.055f * scrollFraction)
          val scrollAlpha = 0.76f + (0.24f * scrollFraction)

          SimpleOrderDayRow(
            day = dayNum,
            dayOfWeek = dayOfWeek,
            isToday = isToday,
            highlightReplayToken = highlightReplayToken,
            record = record,
            prevMonthDayOrders = prevDayOrders,
            prevMonthShortName = monthComparison.previousMonthName.take(3),
            onClick = {
              viewModel.resetDaySaveStatus()
              editingDay = dayNum
            },
            onQuickAddOrder = if (isToday) {
              {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.quickIncrementOrder(dayNum, 1)
              }
            } else null,
            modifier = Modifier
              .animateItem(
                fadeInSpec = tween(240),
                fadeOutSpec = tween(180),
                placementSpec = spring(stiffness = 380f, dampingRatio = 0.82f)
              )
              .graphicsLayer {
                scaleX = scrollScale
                scaleY = scrollScale
                alpha = scrollAlpha
              }
          )
        }
      }
    }
    }

    // Floating Jump-to-Today Pill when user scrolls away from Today's row
    AnimatedVisibility(
      visible = isViewingCurrentMonth && !isTodayVisibleInViewport && isScrolledDown,
      enter = slideInVertically(tween(260)) { it / 2 } + scaleIn(spring(dampingRatio = 0.72f)) + fadeIn(tween(220)),
      exit = slideOutVertically(tween(200)) { it / 2 } + scaleOut(tween(180)) + fadeOut(tween(180)),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 18.dp, bottom = 104.dp)
    ) {
      Row(
        modifier = Modifier
          .testTag("btn_scroll_to_today_fab")
          .shadow(8.dp, CircleShape, ambientColor = themeColors.primary.copy(alpha = 0.4f))
          .clip(CircleShape)
          .background(themeColors.primary)
          .clickable {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            highlightReplayToken++
            scope.launch {
              val targetIndex = (todayDay - 4).coerceAtLeast(0)
              listState.animateScrollToItem(targetIndex)
            }
          }
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Icon(
          imageVector = Icons.Default.MyLocation,
          contentDescription = "Scroll to Today",
          tint = Color.Black,
          modifier = Modifier.size(16.dp)
        )
        Text(
          text = "Today ($todayDay)",
          fontSize = 12.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color.Black
        )
      }
    }
  }

  // Edit Bottom Sheet Modal (with Real-Time Auto-Save to Room & Cloud Firestore)
  editingDay?.let { day ->
    DayEditSheet(
      day = day,
      monthName = monthName,
      year = year,
      currency = settings.currency,
      currentRecord = ordersMap[day],
      saveStatus = daySaveStatus,
      prevMonthDayOrders = previousOrdersMap[day]?.orders,
      prevMonthName = monthComparison.previousMonthName.take(3),
      onDismiss = {
        editingDay = null
        viewModel.resetDaySaveStatus()
      },
      onSave = { d, orders, tip, gas, notes ->
        viewModel.saveDayRecord(d, orders, tip, gas, notes)
      },
      onClear = { d ->
        viewModel.saveDayRecord(d, 0, 0.0, 0.0, "")
      }
    )
  }
}

private fun computeViewportFocusFactor(listState: LazyListState, itemIndex: Int): Float {
  val layoutInfo = listState.layoutInfo
  val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIndex } ?: return 0.55f
  val viewportStart = layoutInfo.viewportStartOffset
  val viewportEnd = layoutInfo.viewportEndOffset
  val viewportHeight = (viewportEnd - viewportStart).coerceAtLeast(1)
  val itemCenter = itemInfo.offset + itemInfo.size / 2f
  val edgeFadeZone = (viewportHeight * 0.16f).coerceAtLeast(1f)
  val distFromTop = (itemCenter - viewportStart).coerceAtLeast(0f)
  val distFromBottom = (viewportEnd - itemCenter).coerceAtLeast(0f)
  val edgeDist = minOf(distFromTop, distFromBottom)
  return (edgeDist / edgeFadeZone).coerceIn(0f, 1f)
}

@Composable
private fun LiveComparisonBanner(
  comparison: MonthComparisonState,
  smartInsight: SmartInsightState,
  currency: String,
  modifier: Modifier = Modifier
) {
  val themeColors = MaterialThemeColors
  val animatedTodayOrders by animateIntAsState(
    targetValue = comparison.todayOrders,
    animationSpec = tween(380, easing = FastOutSlowInEasing),
    label = "banner_today_orders"
  )
  val animatedMtdOrders by animateIntAsState(
    targetValue = comparison.currentMtdOrders,
    animationSpec = tween(420, easing = FastOutSlowInEasing),
    label = "banner_mtd_orders"
  )
  val mtdSign = if (comparison.mtdOrdersDelta >= 0) "+" else ""
  val todaySign = if (comparison.todayDelta >= 0) "+" else ""
  val mtdColor = when {
    comparison.mtdOrdersDelta > 0 -> ProfitGreen
    comparison.mtdOrdersDelta < 0 -> WarningRed
    else -> themeColors.textSecondary
  }
  val todayColor = when {
    comparison.todayDelta > 0 -> ProfitGreen
    comparison.todayDelta < 0 -> WarningRed
    else -> themeColors.textSecondary
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("card_live_comparison_banner"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = themeColors.cardBackground),
    elevation = CardDefaults.cardElevation(defaultElevation = if (themeColors.isDark) 0.dp else 1.5.dp),
    border = BorderStroke(
      1.dp,
      if (themeColors.isDark) themeColors.cardBorder else themeColors.primary.copy(alpha = 0.22f)
    )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.horizontalGradient(
            colors = listOf(
              themeColors.primary.copy(alpha = if (themeColors.isDark) 0.08f else 0.05f),
              Color.Transparent
            )
          )
        )
        .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Day-by-Day live comparison
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Text(text = "⚡", fontSize = 12.sp)
          Spacer(modifier = Modifier.width(4.dp))
          Column {
            Text(
              text = "Day ${comparison.todayDay} vs ${comparison.previousMonthName.take(3)}",
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              color = themeColors.textMuted
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "$animatedTodayOrders vs ${comparison.prevSameDayOrders}",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = themeColors.textPrimary
              )
              if (comparison.todayOrders > 0 || comparison.prevSameDayOrders > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "($todaySign${comparison.todayDelta})",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = todayColor
                )
              }
            }
          }
        }

        Box(
          modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(themeColors.dividerColor)
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Month-to-Date live pace comparison
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1.1f)
        ) {
          Text(text = "📊", fontSize = 12.sp)
          Spacer(modifier = Modifier.width(4.dp))
          Column {
            Text(
              text = "${comparison.currentMonthName.take(3)} vs ${comparison.previousMonthName.take(3)} (D1–${comparison.paceDayCutoff})",
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              color = themeColors.textMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "$animatedMtdOrders vs ${comparison.previousMtdOrders}",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = themeColors.textPrimary
              )
              if (comparison.currentMtdOrders > 0 || comparison.previousMtdOrders > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "($mtdSign${comparison.mtdOrdersDelta})",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = mtdColor
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(5.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = comparison.motivationHeadline,
          fontSize = 10.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = themeColors.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        if (smartInsight.activeStreakDays > 0 || smartInsight.todayEarnings > 0.0) {
          Spacer(modifier = Modifier.width(6.dp))
          val badgeText = if (smartInsight.activeStreakDays > 0) {
            "🔥${smartInsight.activeStreakDays}d • ${String.format(Locale.US, "%.1f", smartInsight.todayEarnings)} $currency"
          } else {
            "${String.format(Locale.US, "%.2f", smartInsight.todayEarnings)} $currency"
          }
          Text(
            text = badgeText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPrimary,
            maxLines = 1
          )
        }
      }
    }
  }
}

@Composable
private fun SimpleOrderDayRow(
  day: Int,
  dayOfWeek: String,
  isToday: Boolean,
  highlightReplayToken: Int,
  record: OrderDayEntity?,
  prevMonthDayOrders: Int?,
  prevMonthShortName: String,
  onClick: () -> Unit,
  onQuickAddOrder: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val themeColors = MaterialThemeColors
  val hasOrders = record != null && record.orders > 0
  val hasTip = record != null && record.tip > 0.0
  val hasGas = record != null && record.gas > 0.0

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.985f else 1f,
    animationSpec = tween(100),
    label = "row_scale"
  )

  if (isToday) {
    val arrivalGlow = remember { Animatable(1f) }
    val arrivalPopScale = remember { Animatable(1f) }

    LaunchedEffect(highlightReplayToken, day) {
      delay(340)
      launch {
        arrivalPopScale.animateTo(1.022f, tween(220, easing = FastOutSlowInEasing))
        arrivalPopScale.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
      }
      // Smooth modern arrival blink/spotlight pulse
      arrivalGlow.animateTo(0.45f, tween(130, easing = FastOutSlowInEasing))
      arrivalGlow.animateTo(1.22f, tween(170, easing = FastOutSlowInEasing))
      arrivalGlow.animateTo(0.55f, tween(130, easing = FastOutSlowInEasing))
      arrivalGlow.animateTo(1.18f, tween(170, easing = FastOutSlowInEasing))
      arrivalGlow.animateTo(1.0f, tween(280, easing = FastOutSlowInEasing))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "today_silk_effects")

    // Slower, ultra-smooth luxury perimeter loop (5.2s per complete lap around borders & corners)
    val runningLightProgress by infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 5200, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
      ),
      label = "running_border_light_slow"
    )

    // Smooth, refined organic breathing/blink glow (replaces harsh flicker)
    val smoothBreathe by infiniteTransition.animateFloat(
      initialValue = 0.66f,
      targetValue = 1.0f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
      ),
      label = "today_smooth_breathe"
    )

    val combinedGlow = (smoothBreathe * arrivalGlow.value).coerceIn(0.45f, 1.25f)
    val bgAlpha = if (themeColors.isDark) {
      (0.14f + 0.08f * combinedGlow).coerceIn(0.12f, 0.28f)
    } else {
      (0.07f + 0.05f * combinedGlow).coerceIn(0.06f, 0.16f)
    }

    val borderPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }
    val segmentPath = remember { Path() }

    val primaryColor = themeColors.primary
    val accentColor = themeColors.accent
    val highlightSpotColor = lerp(primaryColor, Color.White, 0.72f)

    Box(
      modifier = modifier
        .fillMaxWidth()
        .graphicsLayer {
          val totalScale = pressScale * arrivalPopScale.value
          scaleX = totalScale
          scaleY = totalScale
        }
        .drawWithContent {
          drawContent()

          val cornerPx = 14.dp.toPx()
          val strokePx = 2.dp.toPx()
          val halfStroke = strokePx / 2f

          borderPath.reset()
          borderPath.addRoundRect(
            RoundRect(
              rect = Rect(
                left = halfStroke,
                top = halfStroke,
                right = size.width - halfStroke,
                bottom = size.height - halfStroke
              ),
              cornerRadius = CornerRadius(cornerPx, cornerPx)
            )
          )
          pathMeasure.setPath(borderPath, true)
          val totalLength = pathMeasure.length
          if (totalLength > 0f) {
            // 1. Soft refined base perimeter frame
            drawPath(
              path = borderPath,
              color = primaryColor.copy(alpha = (0.22f * combinedGlow).coerceIn(0.14f, 0.42f)),
              style = Stroke(width = 1.2.dp.toPx())
            )

            val headDist = runningLightProgress * totalLength

            // 2. Multi-layered silky tapered comet tail (glides smoothly around all 4 sides & corners)
            val layers = listOf(
              Triple(0.28f, 4.6.dp.toPx(), primaryColor.copy(alpha = (0.12f * combinedGlow).coerceIn(0.06f, 0.22f))),
              Triple(0.20f, 3.0.dp.toPx(), primaryColor.copy(alpha = (0.28f * combinedGlow).coerceIn(0.14f, 0.44f))),
              Triple(0.12f, 2.2.dp.toPx(), primaryColor.copy(alpha = (0.58f * smoothBreathe).coerceIn(0.35f, 0.78f))),
              Triple(0.06f, 2.0.dp.toPx(), lerp(primaryColor, highlightSpotColor, 0.55f).copy(alpha = 0.88f)),
              Triple(0.025f, 1.8.dp.toPx(), highlightSpotColor)
            )

            layers.forEach { (lenFrac, widthPx, color) ->
              extractWrappedPathSegment(
                pathMeasure = pathMeasure,
                totalLength = totalLength,
                startDist = headDist - totalLength * lenFrac,
                endDist = headDist,
                outPath = segmentPath
              )
              drawPath(
                path = segmentPath,
                color = color,
                style = Stroke(width = widthPx, cap = StrokeCap.Round)
              )
            }

            // 3. Soft pearl-white corner-gliding aura orb at the head
            val headPos = pathMeasure.getPosition(headDist)
            if (headPos != Offset.Unspecified) {
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(
                    Color.White.copy(alpha = 0.85f),
                    primaryColor.copy(alpha = 0.40f),
                    Color.Transparent
                  ),
                  center = headPos,
                  radius = 7.5.dp.toPx()
                ),
                radius = 7.5.dp.toPx(),
                center = headPos
              )
            }

            // 4. Gentle opposite perimeter tracer for balanced symmetry
            val echoHead = (headDist + totalLength * 0.5f) % totalLength
            extractWrappedPathSegment(
              pathMeasure = pathMeasure,
              totalLength = totalLength,
              startDist = echoHead - totalLength * 0.14f,
              endDist = echoHead,
              outPath = segmentPath
            )
            drawPath(
              path = segmentPath,
              color = accentColor.copy(alpha = (0.45f * smoothBreathe).coerceIn(0.25f, 0.65f)),
              style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
            )
            val echoPos = pathMeasure.getPosition(echoHead)
            if (echoPos != Offset.Unspecified) {
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(
                    Color.White.copy(alpha = 0.65f),
                    accentColor.copy(alpha = 0.25f),
                    Color.Transparent
                  ),
                  center = echoPos,
                  radius = 5.5.dp.toPx()
                ),
                radius = 5.5.dp.toPx(),
                center = echoPos
              )
            }
          }
        }
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
          )
          .testTag("day_row_$day"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = themeColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(themeColors.primary.copy(alpha = bgAlpha))
        ) {
          DayRowInnerContent(
            day = day,
            dayOfWeek = dayOfWeek,
            isToday = true,
            blinkGlowAlpha = combinedGlow,
            hasOrders = hasOrders,
            hasTip = hasTip,
            hasGas = hasGas,
            record = record,
            prevMonthDayOrders = prevMonthDayOrders,
            prevMonthShortName = prevMonthShortName,
            onQuickAddOrder = onQuickAddOrder
          )
        }
      }
    }
  } else {
    val borderStroke = if (themeColors.isDark) {
      BorderStroke(1.dp, themeColors.cardBorder)
    } else {
      BorderStroke(1.dp, Color(0xFFF1F5F9))
    }

    Card(
      modifier = modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(RoundedCornerShape(14.dp))
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick
        )
        .testTag("day_row_$day"),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = themeColors.cardBackground),
      elevation = CardDefaults.cardElevation(
        defaultElevation = if (themeColors.isDark) 0.dp else 1.5.dp
      ),
      border = borderStroke
    ) {
      DayRowInnerContent(
        day = day,
        dayOfWeek = dayOfWeek,
        isToday = false,
        blinkGlowAlpha = 1f,
        hasOrders = hasOrders,
        hasTip = hasTip,
        hasGas = hasGas,
        record = record,
        prevMonthDayOrders = prevMonthDayOrders,
        prevMonthShortName = prevMonthShortName,
        onQuickAddOrder = null
      )
    }
  }
}

@Composable
private fun DayRowInnerContent(
  day: Int,
  dayOfWeek: String,
  isToday: Boolean,
  blinkGlowAlpha: Float,
  hasOrders: Boolean,
  hasTip: Boolean,
  hasGas: Boolean,
  record: OrderDayEntity?,
  prevMonthDayOrders: Int?,
  prevMonthShortName: String,
  onQuickAddOrder: (() -> Unit)?
) {
  val themeColors = MaterialThemeColors
  val currentOrdersCount = record?.orders ?: 0
  val prevCount = prevMonthDayOrders ?: 0

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Left Rounded Square Date Badge with Gate (Day Number) + Bar (Day of Week)
    Box(
      modifier = Modifier
        .width(48.dp)
        .height(40.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(
          when {
            isToday -> themeColors.primary.copy(alpha = (0.88f + 0.12f * blinkGlowAlpha).coerceIn(0.80f, 1f))
            themeColors.isDark -> Color(0xFF1E293B)
            else -> Color(0xFFF1F5F9)
          }
        ),
      contentAlignment = Alignment.Center
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Text(
          text = "$day",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          lineHeight = 15.sp,
          color = if (isToday) Color.White else themeColors.textPrimary
        )
        if (dayOfWeek.isNotEmpty()) {
          Text(
            text = dayOfWeek,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 10.sp,
            color = if (isToday) {
              Color.White.copy(alpha = (0.82f + 0.18f * blinkGlowAlpha).coerceIn(0.75f, 1f))
            } else {
              themeColors.textSecondary
            }
          )
        }
      }

      // Smooth Live Indicator Dot on top-right corner of Today badge
      if (isToday) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(3.dp)
            .size(5.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = blinkGlowAlpha.coerceIn(0.35f, 1f)))
        )
      }
    }

    Spacer(modifier = Modifier.width(12.dp))

    // Orders Column + Subtle Live Day-by-Day Comparison Delta
    Column(
      modifier = Modifier.weight(1f),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = if (hasOrders) "$currentOrdersCount" else "Ord",
        fontSize = 14.sp,
        fontWeight = if (hasOrders) FontWeight.Bold else FontWeight.Medium,
        color = if (hasOrders) themeColors.textPrimary else themeColors.textMuted,
        textAlign = TextAlign.Center
      )

      if (hasOrders && prevCount > 0) {
        val diff = currentOrdersCount - prevCount
        val diffText = when {
          diff > 0 -> "▲ +$diff vs $prevMonthShortName"
          diff < 0 -> "▼ $diff vs $prevMonthShortName"
          else -> "= $prevMonthShortName"
        }
        val diffColor = when {
          diff > 0 -> ProfitGreen
          diff < 0 -> WarningRed
          else -> themeColors.textMuted
        }
        Text(
          text = diffText,
          fontSize = 9.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = diffColor,
          maxLines = 1
        )
      } else if (isToday && prevCount > 0 && !hasOrders) {
        Text(
          text = "$prevMonthShortName D$day: $prevCount",
          fontSize = 9.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = themeColors.primary,
          maxLines = 1
        )
      }
    }

    // Tip Column
    Text(
      text = if (hasTip) String.format(Locale.US, "%.2f", record?.tip) else "–",
      fontSize = 14.sp,
      fontWeight = if (hasTip) FontWeight.Bold else FontWeight.Medium,
      color = if (hasTip) ProfitGreen else themeColors.textMuted,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f)
    )

    // Gas Column
    Text(
      text = if (hasGas) String.format(Locale.US, "%.2f", record?.gas) else "–",
      fontSize = 14.sp,
      fontWeight = if (hasGas) FontWeight.Bold else FontWeight.Medium,
      color = if (hasGas) WarningRed else themeColors.textMuted,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f)
    )

    // Instant +1 Order Quick Auto-Save Button on Today's row
    if (onQuickAddOrder != null) {
      Spacer(modifier = Modifier.width(4.dp))
      val scopeQuick = rememberCoroutineScope()
      val popScale = remember { Animatable(1f) }
      Box(
        modifier = Modifier
          .testTag("btn_quick_add_today")
          .graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
          }
          .clip(RoundedCornerShape(10.dp))
          .background(themeColors.primary)
          .clickable {
            scopeQuick.launch {
              popScale.animateTo(1.18f, tween(90))
              popScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 420f))
            }
            onQuickAddOrder()
          }
          .padding(horizontal = 9.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Quick Add 1 Order",
            tint = Color.Black,
            modifier = Modifier.size(13.dp)
          )
          Text(
            text = "1",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            color = Color.Black
          )
        }
      }
    }
  }
}

private fun extractWrappedPathSegment(
  pathMeasure: PathMeasure,
  totalLength: Float,
  startDist: Float,
  endDist: Float,
  outPath: Path
) {
  outPath.reset()
  if (totalLength <= 0f) return
  var s = startDist % totalLength
  if (s < 0f) s += totalLength
  var e = endDist % totalLength
  if (e < 0f) e += totalLength

  if (s < e) {
    pathMeasure.getSegment(s, e, outPath, startWithMoveTo = true)
  } else {
    pathMeasure.getSegment(s, totalLength, outPath, startWithMoveTo = true)
    pathMeasure.getSegment(0f, e, outPath, startWithMoveTo = true)
  }
}
