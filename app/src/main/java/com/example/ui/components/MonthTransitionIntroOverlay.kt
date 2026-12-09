package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.MonthEndingIntroData
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MaterialThemeColors
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.WarningRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private data class FloatingParticle(
  val xFraction: Float,
  val yFraction: Float,
  val radiusDp: Float,
  val speed: Float,
  val phase: Float,
  val isGold: Boolean
)

@Composable
fun MonthTransitionIntroOverlay(
  data: MonthEndingIntroData,
  onComplete: (switchToNextMonth: Boolean) -> Unit
) {
  val themeColors = MaterialThemeColors
  var stage by remember(data) { mutableIntStateOf(0) } // 0 = Month-End Performance, 1 = Welcome Next Month
  var showStageContent by remember(data) { mutableStateOf(false) }

  LaunchedEffect(data) {
    delay(80)
    showStageContent = true
  }

  val particles = remember {
    listOf(
      FloatingParticle(0.12f, 0.18f, 4f, 1.0f, 0.2f, true),
      FloatingParticle(0.85f, 0.14f, 5f, 1.3f, 1.1f, false),
      FloatingParticle(0.28f, 0.34f, 3f, 0.8f, 2.4f, false),
      FloatingParticle(0.74f, 0.42f, 4.5f, 1.1f, 0.7f, true),
      FloatingParticle(0.16f, 0.68f, 5.5f, 0.9f, 3.1f, true),
      FloatingParticle(0.88f, 0.72f, 3.5f, 1.4f, 1.8f, false),
      FloatingParticle(0.45f, 0.12f, 3f, 1.2f, 2.0f, true),
      FloatingParticle(0.62f, 0.85f, 4f, 0.85f, 0.5f, false),
      FloatingParticle(0.08f, 0.46f, 3.5f, 1.1f, 2.9f, false),
      FloatingParticle(0.92f, 0.48f, 4.5f, 0.95f, 1.4f, true)
    )
  }

  val infiniteTransition = rememberInfiniteTransition(label = "intro_cosmic")
  val driftPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (Math.PI * 2).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 7000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "particle_drift"
  )
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "badge_pulse"
  )

  Dialog(
    onDismissRequest = { onComplete(false) },
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false
    )
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0xFF060B16),
              Color(0xFF0D172B),
              Color(0xFF070C18)
            )
          )
        )
    ) {
      // Animated ambient glow & celebration particles
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              themeColors.primary.copy(alpha = 0.24f),
              Color.Transparent
            ),
            center = Offset(size.width * 0.5f, size.height * 0.22f),
            radius = size.width * 0.72f
          ),
          center = Offset(size.width * 0.5f, size.height * 0.22f),
          radius = size.width * 0.72f
        )

        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              themeColors.variant.copy(alpha = 0.18f),
              Color.Transparent
            ),
            center = Offset(size.width * 0.82f, size.height * 0.76f),
            radius = size.width * 0.55f
          ),
          center = Offset(size.width * 0.82f, size.height * 0.76f),
          radius = size.width * 0.55f
        )

        particles.forEach { p ->
          val angle = driftPhase * p.speed + p.phase
          val cx = size.width * p.xFraction + sin(angle) * 16.dp.toPx()
          val cy = size.height * p.yFraction + cos(angle) * 20.dp.toPx()
          val dotColor = if (p.isGold) GoldPrimary else themeColors.primary
          drawCircle(
            color = dotColor.copy(alpha = 0.32f),
            radius = p.radiusDp.dp.toPx(),
            center = Offset(cx, cy)
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 12.dp)
      ) {
        // Top Skip / Step Indicator Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .width(if (stage == 0) 24.dp else 8.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(if (stage == 0) themeColors.primary else Color.White.copy(alpha = 0.28f))
            )
            Box(
              modifier = Modifier
                .width(if (stage == 1) 24.dp else 8.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(if (stage == 1) themeColors.primary else Color.White.copy(alpha = 0.28f))
            )
          }

          TextButton(
            onClick = { onComplete(stage == 1) },
            modifier = Modifier.testTag("btn_skip_month_intro")
          ) {
            Text(
              text = "Skip",
              color = Color.White.copy(alpha = 0.72f),
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Skip Intro",
              tint = Color.White.copy(alpha = 0.72f),
              modifier = Modifier.size(16.dp)
            )
          }
        }

        AnimatedContent(
          targetState = stage,
          transitionSpec = {
            (slideInHorizontally(tween(460, easing = FastOutSlowInEasing)) { it / 2 } + fadeIn(tween(420))) togetherWith
              (slideOutHorizontally(tween(360)) { -it / 2 } + fadeOut(tween(300)))
          },
          modifier = Modifier.weight(1f),
          label = "intro_stage_transition"
        ) { currentStage ->
          if (currentStage == 0) {
            MonthEndingWrapStage(
              data = data,
              showContent = showStageContent,
              pulseScale = pulseScale,
              onContinue = { stage = 1 }
            )
          } else {
            WelcomeNextMonthStage(
              data = data,
              pulseScale = pulseScale,
              onStartMonth = { onComplete(true) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MonthEndingWrapStage(
  data: MonthEndingIntroData,
  showContent: Boolean,
  pulseScale: Float,
  onContinue: () -> Unit
) {
  val themeColors = MaterialThemeColors
  val summary = data.endedSummary
  val prior = data.priorSummary
  val targetHit = summary.totalOrders >= summary.targetOrders

  val animatedOrders = remember(data) { Animatable(0f) }
  val animatedProfit = remember(data) { Animatable(0f) }

  LaunchedEffect(data) {
    launch {
      animatedOrders.animateTo(
        targetValue = summary.totalOrders.toFloat(),
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
      )
    }
    launch {
      animatedProfit.animateTo(
        targetValue = summary.netProfit.toFloat(),
        animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
      )
    }
  }

  val ordersVsPrior = summary.totalOrders - prior.totalOrders
  val profitVsPrior = summary.netProfit - prior.netProfit

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(6.dp))

      AnimatedVisibility(
        visible = showContent,
        enter = scaleIn(spring(dampingRatio = 0.65f)) + fadeIn(tween(400))
      ) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                colors = if (targetHit) listOf(GoldPrimary, Color(0xFFFF8F00))
                else listOf(themeColors.primary, themeColors.variant)
              )
            ),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = "Month Wrap Trophy",
            tint = Color.White,
            modifier = Modifier.size(36.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "${data.endedMonthName.uppercase()} ${data.endedYear} PERFORMANCE",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        color = themeColors.primary
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = when {
          targetHit -> "Target Crushed! 🏆"
          summary.totalOrders > 0 -> "Month Wrapped Up! ✨"
          else -> "Ready for a Fresh Run! 🌟"
        },
        fontSize = 26.sp,
        fontWeight = FontWeight.Black,
        color = Color.White,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Hero Earnings Summary Card
      AnimatedVisibility(
        visible = showContent,
        enter = slideInVertically(tween(450, delayMillis = 120)) { 50 } + fadeIn(tween(450, delayMillis = 120))
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF111C33)),
          border = BorderStroke(1.dp, themeColors.primary.copy(alpha = 0.45f))
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(
                    themeColors.primary.copy(alpha = 0.22f),
                    themeColors.variant.copy(alpha = 0.16f)
                  )
                )
              )
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "TOTAL NET EARNINGS",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = Color.White.copy(alpha = 0.75f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "${data.currency} ${String.format(Locale.US, "%.3f", animatedProfit.value)}",
              fontSize = 32.sp,
              fontWeight = FontWeight.Black,
              color = Color.White
            )

            if (prior.netProfit > 0.0 || summary.netProfit > 0.0) {
              Spacer(modifier = Modifier.height(6.dp))
              val deltaSign = if (profitVsPrior >= 0) "+" else ""
              val deltaColor = if (profitVsPrior >= 0) ProfitGreen else WarningRed
              Text(
                text = "$deltaSign${String.format(Locale.US, "%.2f", profitVsPrior)} ${data.currency} vs prior month",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = deltaColor
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              IntroMiniPill(
                label = "Commission",
                value = "${data.currency} ${String.format(Locale.US, "%.2f", summary.commissionEarned)}",
                color = themeColors.primary,
                modifier = Modifier.weight(1f)
              )
              IntroMiniPill(
                label = "Tips 💵",
                value = "${data.currency} ${String.format(Locale.US, "%.2f", summary.totalTips)}",
                color = ProfitGreen,
                modifier = Modifier.weight(1f)
              )
              IntroMiniPill(
                label = "Gas ⛽",
                value = "-${String.format(Locale.US, "%.2f", summary.totalGas)}",
                color = WarningRed,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Orders & Target Progress Card
      AnimatedVisibility(
        visible = showContent,
        enter = slideInVertically(tween(500, delayMillis = 220)) { 50 } + fadeIn(tween(500, delayMillis = 220))
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF10192D)),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "TOTAL ORDERS COMPLETED",
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 0.8.sp,
                  color = Color.White.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                  Text(
                    text = "${animatedOrders.value.toInt()}",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "/ ${summary.targetOrders} goal",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 5.dp)
                  )
                }
              }

              val pct = ((summary.totalOrders.toFloat() / summary.targetOrders.coerceAtLeast(1)) * 100).toInt()
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .background(
                    if (pct >= 100) ProfitGreen.copy(alpha = 0.20f)
                    else themeColors.primary.copy(alpha = 0.18f)
                  )
                  .padding(horizontal = 12.dp, vertical = 6.dp)
              ) {
                Text(
                  text = "$pct%",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = if (pct >= 100) ProfitGreen else themeColors.primary
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
              progress = { summary.targetProgress },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
              color = if (targetHit) ProfitGreen else themeColors.primary,
              trackColor = Color.White.copy(alpha = 0.12f)
            )

            if (prior.totalOrders > 0 || summary.totalOrders > 0) {
              Spacer(modifier = Modifier.height(10.dp))
              val sign = if (ordersVsPrior >= 0) "+" else ""
              Text(
                text = "${if (ordersVsPrior >= 0) "📈" else "⚡"} $sign$ordersVsPrior orders compared to month prior (${prior.totalOrders})",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (ordersVsPrior >= 0) ProfitGreen else GoldPrimary
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 3-Column Highlights Row
      AnimatedVisibility(
        visible = showContent,
        enter = slideInVertically(tween(550, delayMillis = 320)) { 50 } + fadeIn(tween(550, delayMillis = 320))
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          IntroHighlightStat(
            emoji = "📅",
            label = "Active Days",
            value = "${summary.totalDaysWithData}",
            modifier = Modifier.weight(1f)
          )
          IntroHighlightStat(
            emoji = "🔥",
            label = "Best Day",
            value = if (summary.bestDay > 0) "D${summary.bestDay}: ${summary.bestDayOrders}" else "–",
            modifier = Modifier.weight(1f)
          )
          IntroHighlightStat(
            emoji = "⭐",
            label = "Goal Days",
            value = "${summary.daysHittingGoal}",
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    Button(
      onClick = onContinue,
      colors = ButtonDefaults.buttonColors(
        containerColor = themeColors.primary,
        contentColor = Color.Black
      ),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("btn_intro_welcome_next_month")
    ) {
      Text(
        text = "Welcome ${data.nextMonthName} ${data.nextYear}",
        fontSize = 15.5.sp,
        fontWeight = FontWeight.ExtraBold
      )
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        modifier = Modifier.size(18.dp)
      )
    }
  }
}

@Composable
private fun WelcomeNextMonthStage(
  data: MonthEndingIntroData,
  pulseScale: Float,
  onStartMonth: () -> Unit
) {
  val themeColors = MaterialThemeColors
  var entered by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    delay(60)
    entered = true
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Spacer(modifier = Modifier.height(12.dp))

    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      AnimatedVisibility(
        visible = entered,
        enter = scaleIn(spring(dampingRatio = 0.6f, stiffness = 240f)) + fadeIn(tween(450))
      ) {
        Box(
          modifier = Modifier
            .size(104.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(
                  themeColors.primary,
                  themeColors.variant.copy(alpha = 0.7f),
                  Color.Transparent
                )
              )
            )
            .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.RocketLaunch,
            contentDescription = "New Month Launch",
            tint = Color.White,
            modifier = Modifier.size(46.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      AnimatedVisibility(
        visible = entered,
        enter = slideInVertically(tween(480, delayMillis = 100)) { 40 } + fadeIn(tween(480, delayMillis = 100))
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "A FRESH CHAPTER BEGINS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            color = themeColors.primary
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Welcome to\n${data.nextMonthName} ${data.nextYear} ✨",
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Every delivery counts. Stay consistent, track live against ${data.endedMonthName}, and smash your monthly goals!",
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(26.dp))

      AnimatedVisibility(
        visible = entered,
        enter = slideInVertically(tween(520, delayMillis = 220)) { 50 } + fadeIn(tween(520, delayMillis = 220))
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF101B30)),
          border = BorderStroke(1.dp, themeColors.primary.copy(alpha = 0.38f))
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Text(
              text = "YOUR ${data.nextMonthName.uppercase()} GAME PLAN",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = themeColors.primary
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("🎯 Monthly Target", fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.85f))
              Text(
                text = "${data.endedSummary.targetOrders} Orders",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("⚡ Daily Pace Needed", fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.85f))
              Text(
                text = "${String.format(Locale.US, "%.1f", data.dailyTargetPace)} / day",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ProfitGreen
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("🏆 Benchmark to Beat", fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.85f))
              Text(
                text = "${data.endedMonthName}: ${data.endedSummary.totalOrders} ord",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GoldPrimary
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Button(
      onClick = onStartMonth,
      colors = ButtonDefaults.buttonColors(
        containerColor = themeColors.primary,
        contentColor = Color.Black
      ),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("btn_start_new_month")
    ) {
      Icon(
        imageVector = Icons.Default.RocketLaunch,
        contentDescription = null,
        modifier = Modifier.size(19.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Start ${data.nextMonthName} Now",
        fontSize = 16.sp,
        fontWeight = FontWeight.ExtraBold
      )
    }
  }
}

@Composable
private fun IntroMiniPill(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(Color.White.copy(alpha = 0.06f))
      .padding(horizontal = 8.dp, vertical = 9.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = label,
      fontSize = 10.sp,
      color = Color.White.copy(alpha = 0.65f),
      fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(3.dp))
    Text(
      text = value,
      fontSize = 11.5.sp,
      fontWeight = FontWeight.ExtraBold,
      color = color,
      maxLines = 1
    )
  }
}

@Composable
private fun IntroHighlightStat(
  emoji: String,
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF10192D))
      .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
      .padding(vertical = 12.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(text = emoji, fontSize = 18.sp)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = value,
      fontSize = 14.sp,
      fontWeight = FontWeight.ExtraBold,
      color = Color.White,
      maxLines = 1
    )
    Text(
      text = label,
      fontSize = 10.5.sp,
      color = Color.White.copy(alpha = 0.6f)
    )
  }
}
