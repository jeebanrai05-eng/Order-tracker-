package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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
  val settings by viewModel.settings.collectAsState()
  val daysInMonth = viewModel.getDaysInSelectedMonth()
  val monthName = MONTH_NAMES.getOrElse(month - 1) { "January" }
  val themeColors = MaterialThemeColors
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()

  val editingDayFromVm by viewModel.editingDay.collectAsState()
  var editingDay by remember { mutableStateOf<Int?>(null) }
  var highlightReplayToken by remember { mutableIntStateOf(1) }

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

  // Live formatted Bar, Gate, Mahina string (e.g. "Wednesday, 9 Dec 2026")
  val todayFullDateLabel = remember(todayYear, todayMonth, todayDay) {
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, todayYear)
      set(Calendar.MONTH, todayMonth - 1)
      set(Calendar.DAY_OF_MONTH, todayDay)
    }
    SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(cal.time)
  }

  // Auto-scroll smoothly down to today's row & trigger arrival blink/flicker spotlight
  LaunchedEffect(isViewingCurrentMonth, year, month, todayDay, highlightReplayToken) {
    if (isViewingCurrentMonth && todayDay in 1..daysInMonth) {
      delay(140)
      val targetIndex = (todayDay - 4).coerceAtLeast(0)
      listState.animateScrollToItem(targetIndex)
    }
  }

  // Precompute Bar (Day-of-Week) for each day in the selected month
  val dayOfWeekLabels = remember(year, month, daysInMonth) {
    val cal = Calendar.getInstance()
    (1..daysInMonth).map { day ->
      cal.set(year, month - 1, day)
      val dow = cal.get(Calendar.DAY_OF_WEEK) - 1
      SHORT_DAYS.getOrElse(dow) { "" }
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

    // 1. Centered Month Selector Header: ( < )  Month Year ▾  ( > )
    MonthSelectorHeader(
      year = year,
      month = month,
      onPreviousMonth = { viewModel.previousMonth() },
      onNextMonth = { viewModel.nextMonth() },
      onSelectYearMonth = { y, m -> viewModel.setYearAndMonth(y, m) },
      onTodayClick = {
        viewModel.refreshCurrentDateIfChanged(snapToTodayIfDateChanged = false)
        viewModel.setYearAndMonth(todayYear, todayMonth)
        highlightReplayToken++
        scope.launch {
          delay(120)
          val targetIndex = (todayDay - 4).coerceAtLeast(0)
          listState.animateScrollToItem(targetIndex)
        }
      }
    )

    // 1b. Live Auto-Detected Today Pill (Bar • Gate • Mahina) - tap to auto-scroll & highlight Today
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 4.dp),
      contentAlignment = Alignment.Center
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
            viewModel.refreshCurrentDateIfChanged(snapToTodayIfDateChanged = false)
            viewModel.setYearAndMonth(todayYear, todayMonth)
            highlightReplayToken++
            scope.launch {
              delay(120)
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
    }

    // 2. Clean Table Headers:   [🛍️ Orders]   [💵 Tip]   [⛽ Gas]
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 6.dp),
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
        val dayOfWeek = dayOfWeekLabels.getOrElse(idx) { "" }
        val record = ordersMap[dayNum]
        val isToday = (isViewingCurrentMonth && dayNum == todayDay)

        SimpleOrderDayRow(
          day = dayNum,
          dayOfWeek = dayOfWeek,
          isToday = isToday,
          highlightReplayToken = highlightReplayToken,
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
  dayOfWeek: String,
  isToday: Boolean,
  highlightReplayToken: Int,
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
  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.985f else 1f,
    animationSpec = tween(100),
    label = "row_scale"
  )

  if (isToday) {
    // Arrival Blink/Flicker Burst after auto-scroll lands on Today
    val arrivalBurstAlpha = remember { Animatable(1f) }
    val arrivalPopScale = remember { Animatable(1f) }

    LaunchedEffect(highlightReplayToken, day) {
      delay(360)
      launch {
        arrivalPopScale.animateTo(1.028f, tween(140, easing = FastOutSlowInEasing))
        arrivalPopScale.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
      }
      // Sharp cyber flicker reveal (blink-blink-glow)
      arrivalBurstAlpha.animateTo(0.25f, tween(65))
      arrivalBurstAlpha.animateTo(1.40f, tween(85))
      arrivalBurstAlpha.animateTo(0.30f, tween(65))
      arrivalBurstAlpha.animateTo(1.35f, tween(85))
      arrivalBurstAlpha.animateTo(0.45f, tween(70))
      arrivalBurstAlpha.animateTo(1.0f, tween(160))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "today_effects")

    // Continuous smooth running light position around the entire rounded-rect perimeter (0f -> 1f)
    val runningLightProgress by infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 2600, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
      ),
      label = "running_border_light"
    )

    // Modern continuous blink / flicker modulation
    val blinkPulse by infiniteTransition.animateFloat(
      initialValue = 0.55f,
      targetValue = 1.0f,
      animationSpec = infiniteRepeatable(
        animation = keyframes {
          durationMillis = 1800
          0.60f at 0
          1.00f at 420
          0.45f at 620
          1.00f at 820
          0.85f at 1350
          0.55f at 1600
          0.60f at 1800
        },
        repeatMode = RepeatMode.Restart
      ),
      label = "today_blink_flicker"
    )

    val combinedGlow = (blinkPulse * arrivalBurstAlpha.value).coerceIn(0.25f, 1.35f)
    val bgAlpha = if (themeColors.isDark) {
      (0.16f + 0.12f * combinedGlow).coerceIn(0.14f, 0.34f)
    } else {
      (0.09f + 0.08f * combinedGlow).coerceIn(0.08f, 0.22f)
    }

    val borderPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }
    val primaryBeamPath = remember { Path() }
    val haloBeamPath = remember { Path() }
    val coreBeamPath = remember { Path() }
    val echoBeamPath = remember { Path() }

    val primaryColor = themeColors.primary
    val accentColor = themeColors.accent
    val highlightSpotColor = lerp(primaryColor, Color.White, 0.65f)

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
          val strokePx = 2.4.dp.toPx()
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
            // 1. Subtle breathing/blinking base perimeter border
            drawPath(
              path = borderPath,
              color = primaryColor.copy(alpha = (0.26f * combinedGlow).coerceIn(0.15f, 0.55f)),
              style = Stroke(width = 1.4.dp.toPx())
            )

            val headDist = runningLightProgress * totalLength

            // 2. Soft Wide Glowing Outer Halo Trail (~28% perimeter)
            extractWrappedPathSegment(
              pathMeasure = pathMeasure,
              totalLength = totalLength,
              startDist = headDist - totalLength * 0.28f,
              endDist = headDist,
              outPath = haloBeamPath
            )
            drawPath(
              path = haloBeamPath,
              color = primaryColor.copy(alpha = (0.30f * combinedGlow).coerceIn(0.18f, 0.52f)),
              style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )

            // 3. Vivid Running Border Light Beam (~16% perimeter)
            extractWrappedPathSegment(
              pathMeasure = pathMeasure,
              totalLength = totalLength,
              startDist = headDist - totalLength * 0.16f,
              endDist = headDist,
              outPath = primaryBeamPath
            )
            drawPath(
              path = primaryBeamPath,
              color = primaryColor.copy(alpha = (0.90f * blinkPulse.coerceAtLeast(0.7f)).coerceIn(0f, 1f)),
              style = Stroke(width = 2.7.dp.toPx(), cap = StrokeCap.Round)
            )

            // 4. White-Hot Core Streak (~5.5% perimeter) racing around corners
            extractWrappedPathSegment(
              pathMeasure = pathMeasure,
              totalLength = totalLength,
              startDist = headDist - totalLength * 0.055f,
              endDist = headDist,
              outPath = coreBeamPath
            )
            drawPath(
              path = coreBeamPath,
              color = highlightSpotColor,
              style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
            )

            // 5. Secondary Opposite Corner Echo Light (keeps opposite border/corner illuminated too)
            val echoHead = (headDist + totalLength * 0.5f) % totalLength
            extractWrappedPathSegment(
              pathMeasure = pathMeasure,
              totalLength = totalLength,
              startDist = echoHead - totalLength * 0.13f,
              endDist = echoHead,
              outPath = echoBeamPath
            )
            drawPath(
              path = echoBeamPath,
              color = accentColor.copy(alpha = (0.68f * combinedGlow).coerceIn(0.35f, 0.92f)),
              style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // 6. Glowing Spark Orbs at Primary & Opposite Light Heads
            val headPos = pathMeasure.getPosition(headDist)
            if (headPos != Offset.Unspecified) {
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(
                    Color.White.copy(alpha = 0.95f),
                    primaryColor.copy(alpha = 0.65f),
                    Color.Transparent
                  ),
                  center = headPos,
                  radius = 10.dp.toPx()
                ),
                radius = 10.dp.toPx(),
                center = headPos
              )
              drawCircle(
                color = Color.White,
                radius = 2.4.dp.toPx(),
                center = headPos
              )
            }

            val echoPos = pathMeasure.getPosition(echoHead)
            if (echoPos != Offset.Unspecified) {
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(
                    Color.White.copy(alpha = 0.80f),
                    accentColor.copy(alpha = 0.45f),
                    Color.Transparent
                  ),
                  center = echoPos,
                  radius = 7.dp.toPx()
                ),
                radius = 7.dp.toPx(),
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
            record = record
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
        record = record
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
  record: OrderDayEntity?
) {
  val themeColors = MaterialThemeColors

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
            isToday -> themeColors.primary.copy(alpha = (0.85f + 0.15f * blinkGlowAlpha).coerceIn(0.75f, 1f))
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
              Color.White.copy(alpha = (0.78f + 0.22f * blinkGlowAlpha).coerceIn(0.70f, 1f))
            } else {
              themeColors.textSecondary
            }
          )
        }
      }

      // Blinking Live Indicator Dot on top-right corner of Today badge
      if (isToday) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(3.dp)
            .size(5.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = blinkGlowAlpha.coerceIn(0.25f, 1f)))
        )
      }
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
